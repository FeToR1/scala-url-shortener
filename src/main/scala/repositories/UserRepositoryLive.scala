package repositories

import domain.models.*
import domain.traits.CrudRepository
import io.getquill.*
import io.getquill.jdbczio.Quill
import zio.*

import java.util.UUID

import dev.zio.logging.{Logger, log}

case class UserRepositoryLive(quill: Quill.Postgres[SnakeCase]) {
  import quill._

  def create(user: User)(implicit logger: Logger[String]): Task[Option[User]] =
    run {
      query[User].insertValue(lift(user)).returning(identity)
    }.map(Some(_)).mapError { ex =>
      val error = ex match {
        case e: java.sql.SQLException
            if e.getMessage.contains("duplicate key") =>
          RepositoryError.DuplicateKeyError("Duplicate user found")
        case _ =>
          RepositoryError.DatabaseError("Error during user creation", Some(ex))
      }
      logger.error(error.message)
      error
    }

  def delete(id: UUID)(implicit logger: Logger[String]): Task[Option[Unit]] =
    run {
      query[User].filter(user => user.userId == lift(id)).delete
    }.map {
      case 0 => None
      case _ => Some(())
    }.mapError { ex =>
      val error =
        RepositoryError.DatabaseError("Error during user deletion", Some(ex))
      logger.error(error.message)
      error
    }

  def get(id: UUID)(implicit logger: Logger[String]): Task[Option[User]] =
    run {
      query[User].filter(user => user.userId == lift(id))
    }.map(_.headOption).mapError { ex =>
      val error = RepositoryError.NotFoundError(s"User with ID $id not found")
      logger.error(error.message)
      error
    }

  def getAll(implicit logger: Logger[String]): Task[List[User]] =
    run(query[User]).mapError { ex =>
      val error = RepositoryError.DatabaseError(
        "Error while fetching all users",
        Some(ex)
      )
      logger.error(error.message)
      error
    }

  def update(user: User)(implicit logger: Logger[String]): Task[Option[User]] =
    run {
      query[User]
        .filter(_.userId == lift(user.userId))
        .update(
          _.fullName -> lift(user.fullName),
          _.email -> lift(user.email),
          _.password -> lift(user.password),
          _.updatedAt -> lift(user.updatedAt)
        )
        .returningMany(identity)
    }.map(_.headOption).mapError { ex =>
      val error =
        RepositoryError.DatabaseError("Error during user update", Some(ex))
      logger.error(error.message)
      error
    }
}
