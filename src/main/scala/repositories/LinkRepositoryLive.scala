package repositories

import domain.exceptions.RepositoryError
import domain.models.*
import domain.traits.CrudRepository
import io.getquill.*
import io.getquill.jdbczio.Quill
import zio.*

import java.util.UUID

case class LinkRepositoryLive(quill: Quill.Postgres[SnakeCase])
    extends CrudRepository[Link] {
  import quill._

  def create(link: Link): Task[Option[Link]] =
    run {
      query[Link].insertValue(lift(link)).returning(identity)
    }
      .map(Some(_))
      .mapError {
        case e: java.sql.SQLException
            if e.getMessage.contains("duplicate key") =>
          RepositoryError.DuplicateKeyError("Duplicate link found")
        case ex =>
          RepositoryError.DatabaseError("Error during link creation", Some(ex))
      }

  def delete(id: UUID): Task[Option[Boolean]] =
    run {
      query[Link].filter(link => link.linkId == lift(id)).delete
    }.map {
      case 0 => Some(false)
      case _ => Some(true)
    }.mapError { ex =>
      RepositoryError.DatabaseError("Error during link deletion", Some(ex))
    }

  def get(id: UUID): Task[Option[Link]] =
    run {
      query[Link].filter(link => link.linkId == lift(id))
    }.map(_.headOption).mapError { ex =>
      RepositoryError.NotFoundError(s"Link with ID $id not found")
    }

  def getAll: Task[List[Link]] =
    run(query[Link]).mapError { ex =>
      RepositoryError.DatabaseError("Error while fetching all links", Some(ex))
    }

  def update(link: Link): Task[Option[Link]] =
    run {
      query[Link]
        .filter(_.linkId == lift(link.linkId))
        .update(
          _.originalUrl -> lift(link.originalUrl),
          _.shortUrl -> lift(link.shortUrl),
          _.clicksCount -> lift(link.clicksCount),
          _.updatedAt -> lift(link.updatedAt)
        )
        .returningMany(identity)
    }.map(_.headOption).mapError { ex =>
      RepositoryError.DatabaseError("Error during link update", Some(ex))
    }
}

object LinkRepositoryLive {
  val layer: ZLayer[Quill.Postgres[SnakeCase], Nothing, CrudRepository[Link]] =
    ZLayer.fromFunction(LinkRepositoryLive.apply)
}
