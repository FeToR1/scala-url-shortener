package repositories

import domain.models.*
import domain.traits.CrudRepository
import io.getquill.*
import io.getquill.jdbczio.Quill
import zio.*

import java.sql.SQLException
import java.util.UUID

case class UserRepositoryLive(quill: Quill.Postgres[SnakeCase])
    extends CrudRepository[User] {
  import quill._

  override def create(user: User): Task[User] =
    run {
      query[User].insertValue(lift(user)).returning(identity)
    }.mapError { ex =>
      println("Ошибка при выполнении запроса:")
      ex.printStackTrace()
      new Exception(s"Ошибка базы данных: ${ex.getMessage}", ex)
    }

  override def delete(id: UUID): Task[Unit] =
    run {
      query[User].filter(user => user.userId == lift(id)).delete
    }.flatMap {
      case 0 => ZIO.fail(RuntimeException(s"User not found: $id"))
      case _ => ZIO.unit
    }

  override def get(id: UUID): Task[Option[User]] =
    run {
      query[User].filter(user => user.userId == lift(id))
    }.flatMap {
      case Nil    => ZIO.succeed(None)
      case i :: _ => ZIO.succeed(Some(i))
    }

  override def getAll: Task[List[User]] =
    run(query[User])

  override def update(user: User): Task[User] =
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
    }.flatMap {
      case Nil    => ZIO.fail(RuntimeException(s"User not found: ${user.userId}"))
      case i :: _ => ZIO.succeed(i)
    }
}

object UserRepositoryLive {
  val layer: ZLayer[Quill.Postgres[SnakeCase], Nothing, CrudRepository[User]] =
    ZLayer.fromFunction(UserRepositoryLive.apply _)
}
