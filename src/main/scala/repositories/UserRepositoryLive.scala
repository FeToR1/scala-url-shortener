package repositories

import domain.models.*
import domain.traits.CrudRepository
import io.getquill.*
import io.getquill.jdbczio.Quill
import zio.*

import java.util.UUID

case class UserRepositoryLive(quill: Quill.Postgres[SnakeCase])
  extends CrudRepository[User] {
  import quill._

  override def create(user: User): Task[Option[User]] =
    run {
      query[User].insertValue(lift(user)).returning(identity)
    }.map(Some(_)).mapError { ex =>
      println("Ошибка при выполнении запроса:")
      ex.printStackTrace()
      new Exception(s"Ошибка базы данных: ${ex.getMessage}", ex)
    }

  override def delete(id: UUID): Task[Option[Unit]] =
    run {
      query[User].filter(user => user.userId == lift(id)).delete
    }.map {
      case 0 => None
      case _ => Some(())
    }.mapError { ex =>
      println("Ошибка при удалении пользователя:")
      ex.printStackTrace()
      new Exception(s"Ошибка базы данных: ${ex.getMessage}", ex)
    }

  override def get(id: UUID): Task[Option[User]] =
    run {
      query[User].filter(user => user.userId == lift(id))
    }.map(_.headOption).mapError { ex =>
      println("Ошибка при получении пользователя:")
      ex.printStackTrace()
      new Exception(s"Ошибка базы данных: ${ex.getMessage}", ex)
    }

  override def getAll: Task[List[User]] =
    run(query[User]).mapError { ex =>
      println("Ошибка при получении всех пользователей:")
      ex.printStackTrace()
      new Exception(s"Ошибка базы данных: ${ex.getMessage}", ex)
    }

  override def update(user: User): Task[Option[User]] =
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
      println("Ошибка при обновлении пользователя:")
      ex.printStackTrace()
      new Exception(s"Ошибка базы данных: ${ex.getMessage}", ex)
    }
}

object UserRepositoryLive {
  val layer: ZLayer[Quill.Postgres[SnakeCase], Nothing, CrudRepository[User]] =
    ZLayer.fromFunction(UserRepositoryLive.apply)
}
