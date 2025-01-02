package api

import domain.models.input.GetUserIDTO
import services.{JwtServiceLive, UserServiceLive}
import zio.http.*
import zio.{ZIO, ZLayer}

final case class ApiHandlerAspects(
    jwtService: JwtServiceLive,
    userService: UserServiceLive
) {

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
            (for {
              isExpired <- jwtService.isTokenExpired(token.value.mkString)
              _ <- ZIO.fail(ErrorResponse.tokenExpired) when isExpired
              subjectOpt <- jwtService.getSubjectClaim(token.value.mkString)
              subject <- ZIO
                .fromOption(subjectOpt)
                .orElseFail(ErrorResponse.claimNotFound)
              userOpt <- userService.getUserDetails(GetUserIDTO(subject))
              user <- ZIO
                .fromOption(userOpt)
                .orElseFail(ErrorResponse.unauthorized)
            } yield (request, subject))
              .mapError(_ => ErrorResponse.unauthorized)

          case _ =>
            ZIO.fail(ErrorResponse.unauthorized)
        }
      }
    )
}

object ApiHandlerAspects {
  val layer: ZLayer[
    JwtServiceLive with UserServiceLive,
    Nothing,
    ApiHandlerAspects
  ] =
    ZLayer.fromFunction(ApiHandlerAspects.apply)
}
