package repositories

import configuration.{DatabaseConfig, DatabaseMigration}
import domain.models.{Link, User}
import domain.traits.{LinkRepository, UserRepository}
import io.getquill.SnakeCase
import io.getquill.jdbczio.Quill
import repositories.TestContainerLayers.{containerLayer, dataSourceLayer}
import zio.*
import zio.test.*
import zio.test.Assertion.{equalTo, isFalse, isGreaterThanEqualTo, isTrue}
import zio.test.TestAspect.*

import java.util.UUID

object UserRepositoryLiveSpec extends ZIOSpecDefault {

  val userRepositoryLayer
      : ZLayer[Quill.Postgres[SnakeCase], Nothing, UserRepository] =
    UserRepositoryLive.layer

  val user1: User = User(
    s"${UUID.randomUUID().toString}@email.com",
    "hashed_password",
    isAdmin = false
  )

  val user2: User = User(
    s"${UUID.randomUUID().toString}@email.com",
    "hashed_password",
    isAdmin = false
  )

  val user3: User = User(
    s"${UUID.randomUUID().toString}@email.com",
    "hashed_password",
    isAdmin = false
  )

  override def spec: Spec[TestEnvironment, Any] = {
    suite("UserRepository Tests")(
      test("should create a user") {
        for {
          userRepository <- ZIO.service[UserRepository]
          u1 <- userRepository.create(user1)
          u2 <- userRepository.create(user2)
          u3 <- userRepository.create(user3)
        } yield assert(u1.isDefined)(isTrue)
          && assert(u2.isDefined)(isTrue)
          && assert(u3.isDefined)(isTrue)
      },
      test("should get a user") {
        for {
          userRepository <- ZIO.service[UserRepository]
          u1 <- userRepository.get(user1.email)
          u2 <- userRepository.get(user2.email)
          u3 <- userRepository.get(user3.email)
        } yield assert(u1.isDefined)(isTrue)
          && assert(u2.isDefined)(isTrue)
          && assert(u3.isDefined)(isTrue)
      },
      test("should get all users") {
        for {
          userRepository <- ZIO.service[UserRepository]
          users <- userRepository.getAll
        } yield assert(users.length)(isGreaterThanEqualTo(3))
      },
      test("should delete a user") {
        for {
          userRepository <- ZIO.service[UserRepository]
          u1 <- userRepository.delete(user1.email)
          u2 <- userRepository.delete(user2.email)
          u3 <- userRepository.delete(user3.email)
        } yield assert(u1.get)(isTrue)
          && assert(u2.get)(isTrue)
          && assert(u3.get)(isTrue)
      },
      test("should not delete a user") {
        for {
          userRepository <- ZIO.service[UserRepository]
          u1 <- userRepository.delete(user1.email)
          u2 <- userRepository.delete(user2.email)
          u3 <- userRepository.delete(user3.email)
        } yield assert(u1.get)(isFalse)
          && assert(u2.get)(isFalse)
          && assert(u3.get)(isFalse)
      }
    ) @@ sequential @@ beforeAll(DatabaseMigration.reset)
  }.provideShared(
    containerLayer,
    dataSourceLayer,
    userRepositoryLayer,
    Quill.Postgres.fromNamingStrategy(SnakeCase),
    DatabaseMigration.layer
  )

}
