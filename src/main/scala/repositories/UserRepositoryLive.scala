package repositories

import domain.exceptions.RepositoryError
import domain.models.*
import domain.traits.CrudRepository
import io.getquill.*
import io.getquill.jdbczio.Quill
import zio.*

import java.util.UUID

case class UserRepositoryLive(quill: Quill.Postgres[SnakeCase])
    extends CrudRepository[User] {
  import quill._

  def create(user: User): Task[Option[User]] =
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
      ex.printStackTrace()
      println(error.message)
      error
    }

  def delete(id: UUID): Task[Option[Unit]] =
    run {
      query[User].filter(user => user.userId == lift(id)).delete
    }.map {
      case 0 => None
      case _ => Some(())
    }.mapError { ex =>
      ex.printStackTrace()
      val error =
        RepositoryError.DatabaseError("Error during user deletion", Some(ex))
      println(error.message)
      error
    }

  def get(id: UUID): Task[Option[User]] =
    run {
      query[User].filter(user => user.userId == lift(id))
    }.map(_.headOption).mapError { ex =>
      ex.printStackTrace()
      val error = RepositoryError.NotFoundError(s"User with ID $id not found")
      println(error.message)
      error
    }

  def getAll: Task[List[User]] =
    run(query[User]).mapError { ex =>
      val error = RepositoryError.DatabaseError(
        "Error while fetching all users",
        Some(ex)
      )
      ex.printStackTrace()
      println(error.message)
      error
    }

  def update(user: User): Task[Option[User]] =
    run {
      query[User]
        .filter(_.userId == lift(user.userId))
        .update(
          _.email -> lift(user.email),
          _.password -> lift(user.password),
          _.updatedAt -> lift(user.updatedAt)
        )
        .returningMany(identity)
    }.map(_.headOption).mapError { ex =>
      ex.printStackTrace()
      val error =
        RepositoryError.DatabaseError("Error during user update", Some(ex))
      println(error.message)
      error
    }
}

object UserRepositoryLive {
  val layer: ZLayer[Quill.Postgres[SnakeCase], Nothing, CrudRepository[User]] =
    ZLayer.fromFunction(UserRepositoryLive.apply)
}
