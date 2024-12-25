package api

import com.typesafe.config.ConfigFactory
import configuration.AuthConfig
import domain.exceptions.ApiError.{JsonDecodingError, RequestError}
import domain.exceptions.{ApiError, RepositoryError, ShortenerError, UnknownError}
import services.JwtServiceLive
import zio.http.*
import zio.json.*
import zio.{IO, URIO, ZIO}


extension(request: Request)
  def parseRequest[A: JsonDecoder]: IO[RequestError | JsonDecodingError, A] =
  request.body.asString
    .mapError(err => RequestError(err.getMessage))
    .flatMap(input =>
      ZIO.fromEither(input.fromJson[A]).mapError(JsonDecodingError.apply)
    )

extension[R](effect: URIO[R, String])
  def toTextResponse: URIO[R, Response] = effect.map(Response.text(_))

extension[R, E, A: JsonEncoder](effect: ZIO[R, E, A])
  def toJsonResponse: ZIO[R, E, Response] =
  effect.map(x => Response.json(x.toJson))
  
extension[R] (
  effect: ZIO[R, Throwable, Response] ) 
  def handleErrors: URIO[R, Response] = effect
    .mapError {
      case e: ShortenerError => e  
      case e: Throwable => UnknownError(s"Unexpected error: ${e.getMessage}")
    }
    .catchAll {
      case err: RepositoryError.DuplicateKeyError =>
        ZIO.logDebug(err.message) *> ZIO.succeed(ErrorResponse.conflict)
      case err: RepositoryError.NotFoundError =>
        ZIO.logDebug(err.message) *> ZIO.succeed(ErrorResponse.notFound)
      case err: RepositoryError.DatabaseError =>
        ZIO.logError(err.cause.map(_.getMessage).getOrElse("")) *> ZIO.succeed(ErrorResponse.internalServerError)
      case err: (RepositoryError.ValidationError | ApiError.RequestError | ApiError.JsonDecodingError) =>
        ZIO.succeed(ErrorResponse.badRequest)
      case err: ApiError.UnauthorizedError =>
        ZIO.succeed(ErrorResponse.unauthorized)
      case err =>
        ZIO.logError(err.message) *> ZIO.logError(err.getStackTrace.mkString("\n")) *> ZIO.succeed(ErrorResponse.internalServerError)
    }

val requireContentType: HandlerAspect[Any, Unit] =
  HandlerAspect
    .Allow(())
    .apply(req => req.headers.get(Header.ContentType).exists(_.mediaType == MediaType.application.json))

val authConfig: AuthConfig = AuthConfig.load(ConfigFactory.load())
val jwtServiceLive: JwtServiceLive = JwtServiceLive(authConfig)

val bearerAuthWithContext: HandlerAspect[Any, String] =
  HandlerAspect.interceptIncomingHandler(
    Handler.fromFunctionZIO[Request] { request =>
      request.header(Header.Authorization) match {
        case Some(Header.Authorization.Bearer(token)) =>
          (for {
            isExpired <- jwtServiceLive.isTokenExpired(token.value.mkString)
            _ <- ZIO.fail(ErrorResponse.tokenExpired) when isExpired
            subjectOpt <- jwtServiceLive.getSubjectClaim(token.value.mkString)
            subject <- ZIO.fromOption(subjectOpt).orElseFail(ErrorResponse.claimNotFound)
          } yield (request, subject))
            .mapError(error =>
              println(s"Error occurred: $error")
              ErrorResponse.unauthorized)

        case _ =>
          ZIO.fail(ErrorResponse.unauthorized)
      }
    }
  )

