package repositories

import domain.exceptions.RepositoryError.*
import domain.models.*
import domain.traits.UserRepository
import io.getquill.*
import io.getquill.jdbczio.Quill
import zio.*

import java.util.UUID

case class UserRepositoryLive(quill: Quill.Postgres[SnakeCase])
    extends UserRepository {
  import quill.*

  def create(user: User): Task[Option[User]] =
    run {
      querySchema[User]("users").insertValue(lift(user)).returning(identity)
    }.map(Some(_)).mapError { ex =>
      val error = ex match {
        case e: java.sql.SQLException
            if e.getMessage.contains("duplicate key") =>
          DuplicateKeyError("Duplicate user found")
        case _ =>
          DatabaseError("Error during user creation", Some(ex))
      }
      error
    }

  def delete(id: UUID): Task[Option[Boolean]] =
    run {
      querySchema[User]("users").filter(u => u.userId == lift(id)).delete
    }.map {
      case 0 => Some(false)
      case _ => Some(true)
    }.mapError { ex =>
      DatabaseError("Error during user deletion", Some(ex))
    }

  def get(id: UUID): Task[Option[User]] =
    run {
      querySchema[User]("users").filter(u => u.userId == lift(id))
    }
      .map(_.headOption)
      .mapError { ex =>
        DatabaseError("Error during user retrieval", Some(ex))
      }

  def getByEmail(email: String): Task[Option[User]] =
    run {
      querySchema[User]("users").filter(u => u.email == lift(email))
    }
      .map(_.headOption)
      .mapError { ex =>
        DatabaseError("Error during user retrieval", Some(ex))
      }
    
  def getAll: Task[List[User]] =
    run(querySchema[User]("users")).mapError { ex =>
      DatabaseError(
        "Error while fetching all users",
        Some(ex)
      )
    }

  def update(user: User): Task[Option[User]] =
    run {
      querySchema[User]("users")
        .filter(_.userId == lift(user.userId))
        .update(
          _.email -> lift(user.email),
          _.password -> lift(user.password),
          _.updatedAt -> lift(user.updatedAt)
        )
        .returningMany(identity)
    }.map(_.headOption).mapError { ex =>
      DatabaseError("Error during user update", Some(ex))
    }
}

object UserRepositoryLive {
  val layer: ZLayer[Quill.Postgres[SnakeCase], Nothing, UserRepository] =
    ZLayer.fromFunction(UserRepositoryLive.apply)
}
