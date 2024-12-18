package repositories

import domain.exceptions.RepositoryError
import domain.models.*
import domain.traits.CrudRepository
import io.getquill.*
import io.getquill.jdbczio.Quill
import zio.*

import java.util.UUID

case class LinkRepositoryLive(quill: Quill.Postgres[SnakeCase]) extends CrudRepository[Link] {
  import quill._

  def create(link: Link): Task[Option[Link]] =
    run {
      query[Link].insertValue(lift(link)).returning(identity)
    }.map(Some(_)).mapError { ex =>
      val error = ex match {
        case e: java.sql.SQLException if e.getMessage.contains("duplicate key") =>
          RepositoryError.DuplicateKeyError("Duplicate link found")
        case _ =>
          RepositoryError.DatabaseError("Error during link creation", Some(ex))
      }
      ex.printStackTrace()
      println(error.message)
      error
    }

  def delete(id: UUID): Task[Option[Unit]] =
    run {
      query[Link].filter(link => link.linkId == lift(id)).delete
    }.map {
      case 0 => None
      case _ => Some(())
    }.mapError { ex =>
      ex.printStackTrace()
      val error =
        RepositoryError.DatabaseError("Error during link deletion", Some(ex))
      println(error.message)
      error
    }

  def get(id: UUID): Task[Option[Link]] =
    run {
      query[Link].filter(link => link.linkId == lift(id))
    }.map(_.headOption).mapError { ex =>
      ex.printStackTrace()
      val error = RepositoryError.NotFoundError(s"Link with ID $id not found")
      println(error.message)
      error
    }

  def getAll: Task[List[Link]] =
    run(query[Link]).mapError { ex =>
      ex.printStackTrace()
      val error = RepositoryError.DatabaseError("Error while fetching all links", Some(ex))
      println(error.message)
      error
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
      ex.printStackTrace()
      val error =
        RepositoryError.DatabaseError("Error during link update", Some(ex))
      println(error.message)
      error
    }
}


object LinkRepositoryLive {
  val layer: ZLayer[Quill.Postgres[SnakeCase], Nothing, CrudRepository[Link]] =
    ZLayer.fromFunction(LinkRepositoryLive.apply)
}
