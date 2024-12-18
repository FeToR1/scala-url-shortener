package domain.exceptions

sealed trait RepositoryError extends Throwable {
  def message: String
}

object RepositoryError {
  case class DatabaseError(message: String, cause: Option[Throwable] = None)
      extends RepositoryError
  case class ValidationError(message: String) extends RepositoryError
  case class NotFoundError(message: String) extends RepositoryError
  case class DuplicateKeyError(message: String) extends RepositoryError
}
  