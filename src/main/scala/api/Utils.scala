package api

import com.typesafe.config.ConfigFactory
import configuration.AuthConfig
import domain.exceptions.ApiError.{JsonDecodingError, RequestError}
import domain.exceptions.RepositoryError.DatabaseError
import domain.exceptions.{ApiError, RepositoryError, ShortenerError, UnknownError}
import services.JwtServiceLive
import zio.http.codec.PathCodec
import zio.{IO, URIO, ZIO, ZLayer}
import zio.http.{Handler, HandlerAspect, Header, Headers, MediaType, Request, Response, Status}
import zio.json.*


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
    .tapError {
      case err: (RepositoryError.NotFoundError | RepositoryError.DuplicateKeyError | ApiError) =>
        ZIO.logDebug(err.message)
      case err: DatabaseError =>
        ZIO.logError(err.cause.map(_.getMessage).getOrElse(""))
      case err: ShortenerError =>
        ZIO.logError(err.message)
        ZIO.logError(err.getStackTrace.mkString("\n"))
    }
    .catchAll {
      case err: RepositoryError.DuplicateKeyError =>
        ZIO.succeed(ErrorResponse.conflict)
      case err: RepositoryError.NotFoundError =>
        ZIO.succeed(ErrorResponse.notFound)
      case err: RepositoryError.DatabaseError =>
        ZIO.succeed(ErrorResponse.internalServerError)
      case err: (RepositoryError.ValidationError | ApiError.RequestError | ApiError.JsonDecodingError) =>
        ZIO.succeed(ErrorResponse.badRequest)
      case err: ApiError.UnauthorizedError =>
        ZIO.succeed(ErrorResponse.unauthorized)
      case err =>
        ZIO.succeed(ErrorResponse.internalServerError)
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
            .mapError(_ => ErrorResponse.unauthorized)

        case _ =>
          ZIO.fail(ErrorResponse.unauthorized)
      }
    }
  )

