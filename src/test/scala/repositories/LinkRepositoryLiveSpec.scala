package repositories

import configuration.{DatabaseConfig, DatabaseMigration}
import domain.models.Link
import domain.traits.LinkRepository
import io.getquill.SnakeCase
import io.getquill.jdbczio.Quill
import repositories.TestContainerLayers.{containerLayer, dataSourceLayer}
import zio.*
import zio.test.*
import zio.test.Assertion.{equalTo, isFalse, isGreaterThanEqualTo, isTrue}
import zio.test.TestAspect.*

import java.util.UUID

object LinkRepositoryLiveSpec extends ZIOSpecDefault {

  val linkRepositoryLayer
      : ZLayer[Quill.Postgres[SnakeCase], Nothing, LinkRepository] =
    LinkRepositoryLive.layer

  val link1: Link = Link(
    "admin1@example.com",
    "https://example.com",
    UUID.randomUUID().toString
  )
  val link2: Link = Link(
    "admin1@example.com",
    "https://example.com",
    UUID.randomUUID().toString
  )
  val link3: Link = Link(
    "admin2@example.com",
    "https://example.com",
    UUID.randomUUID().toString
  )

  override def spec: Spec[TestEnvironment, Any] = {
    suite("LinkRepository Tests")(
      test("should create a link") {
        for {
          linkRepository <- ZIO.service[LinkRepository]
          l1 <- linkRepository.create(link1)
          l2 <- linkRepository.create(link2)
          l3 <- linkRepository.create(link3)
        } yield assert(l1.isDefined)(isTrue)
          && assert(l2.isDefined)(isTrue)
          && assert(l3.isDefined)(isTrue)
      },
      test("should get a link") {
        for {
          linkRepository <- ZIO.service[LinkRepository]
          l1 <- linkRepository.get(link1.shortUrl)
          l2 <- linkRepository.get(link2.shortUrl)
          l3 <- linkRepository.get(link3.shortUrl)
        } yield assert(l1.isDefined)(isTrue)
          && assert(l2.isDefined)(isTrue)
          && assert(l3.isDefined)(isTrue)
      },
      test("should get all links") {
        for {
          linkRepository <- ZIO.service[LinkRepository]
          links <- linkRepository.getAll
        } yield assert(links.length)(isGreaterThanEqualTo(3))
      },
      test("should get all links by user email") {
        for {
          linkRepository <- ZIO.service[LinkRepository]
          _ <- linkRepository.delete(link1.shortUrl)
          links <- linkRepository.getAllByUserEmail("admin1@example.com")
          l1 <- linkRepository.create(link1)
          links2 <- linkRepository.getAllByUserEmail("admin1@example.com")
        } yield assert(links.length)(equalTo(links2.length - 1))
      },
      test("should get and increment click count") {
        for {
          linkRepository <- ZIO.service[LinkRepository]
          l1 <- linkRepository.get(link3.shortUrl)
          l2 <- linkRepository.getAndIncrementClickCount(link3.shortUrl)
        } yield assert(l2.get.clicksCount)(equalTo(l1.get.clicksCount + 1))
      },
      test("should delete a link by short url and user email") {
        for {
          linkRepository <- ZIO.service[LinkRepository]
          l1 <- linkRepository.deleteByShortUrlAndUserEmail(
            link1.shortUrl,
            "admin1@example.com"
          )
        } yield assert(l1.get)(isTrue)
      },
      test("should not delete a link by short url and user email") {
        for {
          linkRepository <- ZIO.service[LinkRepository]
          l1 <- linkRepository.deleteByShortUrlAndUserEmail(
            link1.shortUrl,
            "admin1@example.com"
          )
        } yield assert(l1.get)(isFalse)
      },
      test("should delete a link") {
        for {
          linkRepository <- ZIO.service[LinkRepository]
          l2 <- linkRepository.delete(link2.shortUrl)
          l3 <- linkRepository.delete(link3.shortUrl)
        } yield assert(l2.get)(isTrue)
          && assert(l3.get)(isTrue)
      }
    ) @@ sequential @@ beforeAll(DatabaseMigration.reset)
  }.provideShared(
    containerLayer,
    dataSourceLayer,
    linkRepositoryLayer,
    Quill.Postgres.fromNamingStrategy(SnakeCase),
    DatabaseMigration.layer
  )
}
