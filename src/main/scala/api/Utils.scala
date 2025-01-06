package api

import domain.exceptions
import domain.exceptions.ApiError.{
  JsonDecodingError,
  RequestError,
  ValidationError
}
import domain.exceptions.{
  ApiError,
  RepositoryError,
  ShortenerError,
  UnknownError
}
import domain.utils.Validator
import zio.http.*
import zio.json.*
import zio.{IO, URIO, ZIO}

extension (request: Request)
  def parseRequest[A: JsonDecoder: Validator]: IO[ApiError, A] =
    request.body.asString
      .mapError(err => RequestError(err.getMessage))
      .flatMap(input =>
        ZIO.fromEither(input.fromJson[A]).mapError(JsonDecodingError.apply)
      )
      .flatMap { dto =>
        val errors = summon[Validator[A]].validate(dto)
        if (errors.isEmpty) ZIO.succeed(dto)
        else ZIO.fail(ValidationError(errors.mkString(", ")))
      }

extension [R](effect: URIO[R, String])
  def toTextResponse: URIO[R, Response] = effect.map(Response.text(_))

extension [R, E, A: JsonEncoder](effect: ZIO[R, E, A])
  def toJsonResponse: ZIO[R, E, Response] =
    effect.flatMap({
      case None => ZIO.succeed(ErrorResponse.notFound)
      case value =>
        ZIO.succeed(Response.json(value.toJson))
    })

extension [R](effect: ZIO[R, Throwable, Response])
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
        ZIO.logError(err.cause.map(_.getMessage).getOrElse("")) *> ZIO.succeed(
          ErrorResponse.internalServerError
        )
      case err: ApiError.ValidationError =>
        ZIO.succeed(ErrorResponse.validationError(Some(err.message)))
      case err: (ApiError.RequestError | ApiError.JsonDecodingError) =>
        ZIO.succeed(ErrorResponse.badRequest)
      case err: ApiError.UnauthorizedError =>
        ZIO.succeed(ErrorResponse.unauthorized)
      case err =>
        ZIO.logError(err.message) *> ZIO.logError(
          err.getStackTrace.mkString("\n")
        ) *> ZIO.succeed(ErrorResponse.internalServerError)
    }
