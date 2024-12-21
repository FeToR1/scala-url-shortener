package api

import domain.exceptions.ApiError.{JsonDecodingError, RequestError}
import domain.exceptions.{ApiError, RepositoryError, ShortenerError}
import domain.traits.BaseDTO
import zio.http.codec.PathCodec
import zio.{IO, NonEmptyChunk, URIO, ZIO}
import zio.http.{HandlerAspect, Header, MediaType, Request, Response}
import zio.json.{JsonDecoder, JsonEncoder}
import zio.json.*

import java.util.UUID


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
      case err: (RepositoryError.NotFoundError | RepositoryError.DuplicateKeyError) =>
        ZIO.logDebug(err.message)  
      case err: ShortenerError =>
        ZIO.logError(err.message) 
    }
    .catchAll {
      case err: RepositoryError.DuplicateKeyError =>
        ZIO.succeed(ErrorResponse.conflict)
      case err: RepositoryError.NotFoundError =>
        ZIO.succeed(ErrorResponse.notFound)
      case err: RepositoryError.DatabaseError =>
        ZIO.succeed(ErrorResponse.internalServerError)
      case err: RepositoryError.ValidationError =>
        ZIO.succeed(ErrorResponse.badRequest)
      case err =>
        ZIO.succeed(ErrorResponse.internalServerError)
    }

val requireContentType: HandlerAspect[Any, Unit] =
  HandlerAspect
    .Allow(())
    .apply(req => req.headers.get(Header.ContentType).exists(_.mediaType == MediaType.application.json))

