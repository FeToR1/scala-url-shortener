package repositories

import domain.models.*
import domain.traits.CrudRepository
import io.getquill.*
import io.getquill.jdbczio.Quill
import zio.*

import java.sql.SQLException
import java.util.UUID

case class LinkRepositoryLive(quill: Quill.Postgres[SnakeCase])
    extends CrudRepository[Link] {
  import quill._

  override def create(link: Link): Task[Link] =
    run {
      query[Link].insertValue(lift(link)).returning(identity)
    }.mapError { ex =>
      println("Ошибка при выполнении запроса:")
      ex.printStackTrace()
      new Exception(s"Ошибка базы данных: ${ex.getMessage}", ex)
    }

  override def delete(id: UUID): Task[Unit] =
    run {
      query[Link].filter(link => link.id == lift(id)).delete
    }.flatMap {
      case 0 => ZIO.fail(RuntimeException(s"Link not found: $id"))
      case _ => ZIO.unit
    }

  override def get(id: UUID): Task[Option[Link]] =
    run {
      query[Link].filter(link => link.id == lift(id))
    }.flatMap {
      case Nil    => ZIO.succeed(None)
      case i :: _ => ZIO.succeed(Some(i))
    }

  override def getAll: Task[List[Link]] =
    run(query[Link])

  override def update(link: Link): Task[Link] =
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
    }.flatMap {
      case Nil    => ZIO.fail(RuntimeException(s"Link not found: ${link.id}"))
      case i :: _ => ZIO.succeed(i)
    }
}

object LinkRepositoryLive {
  val layer: ZLayer[Quill.Postgres[SnakeCase], Nothing, CrudRepository[Link]] =
    ZLayer.fromFunction(LinkRepositoryLive.apply _)
}
