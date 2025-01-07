package domain.utils

import zio.*
import zio.test.*
import zio.test.Assertion.{isFalse, isTrue}
import zio.test.TestAspect.*

object BCryptPasswordEncoderSpec extends ZIOSpecDefault {

  val passwordEncoderLayer: RLayer[Any, PasswordEncoder] =
    BCryptPasswordEncoder.layer

  override def spec = suite("BCryptPasswordEncoder tests")(
    test("should encode password") {
      val rawPassword = "myPassword123"

      for {
        encoder <- ZIO.service[PasswordEncoder]
        encodedPassword = encoder.encode(rawPassword)
      } yield assert(encodedPassword == rawPassword)(isFalse)
    },
    test("should match correct raw password with encoded password") {
      val rawPassword = "myPassword123"

      for {
        encoder <- ZIO.service[PasswordEncoder]
        encodedPassword = encoder.encode(rawPassword)
        matches <- ZIO.succeed(encoder.matches(rawPassword, encodedPassword))
      } yield assert(matches)(isTrue)
    },
    test("should not match incorrect raw password with encoded password") {
      val rawPassword = "myPassword123"
      val wrongPassword = "wrongPassword"

      for {
        encoder <- ZIO.service[PasswordEncoder]
        encodedPassword = encoder.encode(rawPassword)
        matches <- ZIO.succeed(encoder.matches(wrongPassword, encodedPassword))
      } yield assert(matches)(isFalse)
    }
  ).provideLayer(passwordEncoderLayer) @@ sequential
}
