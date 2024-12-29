package domain.exceptions

import zio.json.{DeriveJsonEncoder, JsonEncoder}

sealed trait ShortenerError extends Throwable {
  def message: String
}

implicit val throwableEncoder: JsonEncoder[Throwable] =
  JsonEncoder[String].contramap(_.getMessage)
implicit val optionThrowableEncoder: JsonEncoder[Option[Throwable]] =
  JsonEncoder.option(throwableEncoder)

sealed trait RepositoryError extends ShortenerError

object RepositoryError {
  case class DatabaseError(message: String, cause: Option[Throwable] = None)
      extends RepositoryError
  case class ValidationError(message: String) extends RepositoryError
  case class NotFoundError(message: String) extends RepositoryError
  case class DuplicateKeyError(message: String) extends RepositoryError

  given JsonEncoder[RepositoryError] = DeriveJsonEncoder.gen[RepositoryError]
}

sealed trait ApiError extends ShortenerError

object ApiError {
  case class UnauthorizedError(message: String) extends ApiError
  case class JsonDecodingError(message: String) extends ApiError
  case class RequestError(message: String) extends ApiError

  case class TokenError(message: String) extends ApiError

  given JsonEncoder[ApiError] = DeriveJsonEncoder.gen[ApiError]
}

case class UnknownError(message: String) extends ShortenerError
