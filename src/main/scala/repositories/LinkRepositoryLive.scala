package repositories

import domain.exceptions.RepositoryError.*
import domain.models.*
import domain.traits.LinkRepository
import io.getquill.*
import io.getquill.jdbczio.Quill
import zio.*

case class LinkRepositoryLive(quill: Quill.Postgres[SnakeCase])
    extends LinkRepository {
  import quill._

  def create(link: Link): Task[Option[Link]] =
    run {
      querySchema[Link]("links").insertValue(lift(link)).returning(identity)
    }
      .map(Some(_))
      .mapError {
        case e: java.sql.SQLException if e.getSQLState == "23505" =>
          DuplicateKeyError("Duplicate link found")
        case ex =>
          DatabaseError("Error during link creation", Some(ex))
      }

  def delete(key: String): Task[Option[Boolean]] =
    run {
      querySchema[Link]("links").filter(_.shortUrl == lift(key)).delete
    }.map {
      case 0 => Some(false)
      case _ => Some(true)
    }.mapError { ex =>
      DatabaseError("Error during link deletion", Some(ex))
    }

  def get(key: String): Task[Option[Link]] =
    run {
      querySchema[Link]("links").filter(_.shortUrl == lift(key))
    }
      .map(_.headOption)
      .mapError { ex =>
        DatabaseError("Error during link retrieval", Some(ex))
      }

  def getAll: Task[List[Link]] =
    run(querySchema[Link]("links")).mapError { ex =>
      DatabaseError("Error while fetching all links", Some(ex))
    }

  def getAndIncrementClickCount(shortUrl: String): Task[Option[Link]] =
    run {
      quote {
        sql"SELECT * FROM increment_click_count(${lift(shortUrl)})"
          .as[Query[Link]]
      }
    }.map(_.headOption).mapError { ex =>
      DatabaseError("Error during link update", Some(ex))
    }

  def getAllByUserEmail(email: String): Task[List[Link]] =
    run {
      querySchema[Link]("links").filter(_.userEmail == lift(email))
    }.mapError { ex =>
      DatabaseError("Error while fetching user links", Some(ex))
    }

  def getByShortUrlAndUserEmail(
      shortUrl: String,
      email: String
  ): Task[Option[Link]] =
    run {
      querySchema[Link]("links")
        .filter(l => l.shortUrl == lift(shortUrl) && l.userEmail == lift(email))
    }.map(_.headOption).mapError { ex =>
      DatabaseError("Error during user-specific link retrieval", Some(ex))
    }

  def deleteByShortUrlAndUserEmail(
      shortUrl: String,
      email: String
  ): Task[Option[Boolean]] =
    run {
      querySchema[Link]("links")
        .filter(l => l.shortUrl == lift(shortUrl) && l.userEmail == lift(email))
        .delete
    }.map {
      case 0 => Some(false)
      case _ => Some(true)
    }.mapError { ex =>
      DatabaseError("Error during user-specific link deletion", Some(ex))
    }
}

object LinkRepositoryLive {
  val layer: ZLayer[Quill.Postgres[SnakeCase], Nothing, LinkRepository] =
    ZLayer.fromFunction(LinkRepositoryLive.apply)
}
