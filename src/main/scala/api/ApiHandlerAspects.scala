package api

import domain.models.input.GetUserIDTO
import domain.models.output.UserFullODTO
import services.{JwtServiceLive, UserServiceLive}
import zio.http.*
import zio.{ZIO, ZLayer}

final case class ApiHandlerAspects(
    jwtService: JwtServiceLive,
    userService: UserServiceLive
) {

  private def validateTokenAndExtractUser(
      token: String
  ): ZIO[Any, Throwable | zio.http.Response, (String, UserFullODTO)] =
    for {
      isExpired <- jwtService.isTokenExpired(token)
      _ <- ZIO.fail(ErrorResponse.tokenExpired) when isExpired
      subjectOpt <- jwtService.getSubjectClaim(token)
      subject <- ZIO
        .fromOption(subjectOpt)
        .orElseFail(ErrorResponse.claimNotFound)
      userOpt <- userService.getUserDetails(GetUserIDTO(subject))
      user <- ZIO
        .fromOption(userOpt)
        .orElseFail(ErrorResponse.unauthorized)
    } yield (subject, user)

  val requireContentType: HandlerAspect[Any, Unit] =
    HandlerAspect
      .Allow(())
      .apply(req =>
        req.headers
          .get(Header.ContentType)
          .exists(_.mediaType == MediaType.application.json)
      )

  val bearerAuthWithContext: HandlerAspect[Any, String] =
    HandlerAspect.interceptIncomingHandler(
      Handler.fromFunctionZIO[Request] { request =>
        request.header(Header.Authorization) match {
          case Some(Header.Authorization.Bearer(token)) =>
            validateTokenAndExtractUser(token.value.mkString)
              .map { case (subject, _) => (request, subject) }
              .mapError(_ => ErrorResponse.unauthorized)

          case _ =>
            ZIO.fail(ErrorResponse.unauthorized)
        }
      }
    )

  val requireAdmin: HandlerAspect[Any, Unit] =
    HandlerAspect.interceptIncomingHandler(
      Handler.fromFunctionZIO[Request] { request =>
        request.header(Header.Authorization) match {
          case Some(Header.Authorization.Bearer(token)) =>
            validateTokenAndExtractUser(token.value.mkString)
              .flatMap { case (_, user) =>
                ZIO.fail(ErrorResponse.forbidden) unless user.isAdmin
              }
              .map(_ => (request, ()))
              .mapError(_ => ErrorResponse.forbidden)

          case _ =>
            ZIO.fail(ErrorResponse.unauthorized)
        }
      }
    )

}

object ApiHandlerAspects {
  val layer
      : ZLayer[JwtServiceLive & UserServiceLive, Nothing, ApiHandlerAspects] =
    ZLayer.fromFunction(ApiHandlerAspects.apply)
}
