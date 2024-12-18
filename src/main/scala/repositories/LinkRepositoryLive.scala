package repositories

import domain.models.*
import domain.traits.CrudRepository
import io.getquill.*
import io.getquill.jdbczio.Quill
import zio.*

import java.util.UUID

case class LinkRepositoryLive(quill: Quill.Postgres[SnakeCase])
    extends CrudRepository[Link] {
  import quill._

  override def create(link: Link): Task[Option[Link]] =
    run {
      query[Link].insertValue(lift(link)).returning(identity)
    }.map(Some(_)).mapError { ex =>
      println("Ошибка при выполнении запроса:")
      ex.printStackTrace()
      new Exception(s"Ошибка базы данных: ${ex.getMessage}", ex)
    }

  override def delete(id: UUID): Task[Option[Unit]] =
    run {
      query[Link].filter(link => link.id == lift(id)).delete
    }.map {
      case 0 => None
      case _ => Some(())
    }.mapError { ex =>
      println("Ошибка при удалении:")
      ex.printStackTrace()
      new Exception(s"Ошибка базы данных: ${ex.getMessage}", ex)
    }

  override def get(id: UUID): Task[Option[Link]] =
    run {
      query[Link].filter(link => link.id == lift(id))
    }.map(_.headOption).mapError { ex =>
      println("Ошибка при получении записи:")
      ex.printStackTrace()
      new Exception(s"Ошибка базы данных: ${ex.getMessage}", ex)
    }

  override def getAll: Task[List[Link]] =
    run(query[Link]).mapError { ex =>
      println("Ошибка при получении всех записей:")
      ex.printStackTrace()
      new Exception(s"Ошибка базы данных: ${ex.getMessage}", ex)
    }

  override def update(link: Link): Task[Option[Link]] =
    run {
      query[Link]
        .filter(_.id == lift(link.id))
        .update(
          _.originalUrl -> lift(link.originalUrl),
          _.shortUrl -> lift(link.shortUrl),
          _.clicksCount -> lift(link.clicksCount),
          _.updatedAt -> lift(link.updatedAt)
        )
        .returningMany(identity)
    }.map(_.headOption).mapError { ex =>
      println("Ошибка при обновлении записи:")
      ex.printStackTrace()
      new Exception(s"Ошибка базы данных: ${ex.getMessage}", ex)
    }
}

object LinkRepositoryLive {
  val layer: ZLayer[Quill.Postgres[SnakeCase], Nothing, CrudRepository[Link]] =
    ZLayer.fromFunction(LinkRepositoryLive.apply)
}
