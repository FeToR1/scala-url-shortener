package domain.utils

import domain.utils.Validators.*
import zio.*
import zio.test.*
import zio.test.Assertion.*
import zio.test.TestAspect.*

object ValidatorsSpec extends ZIOSpecDefault {

  def testValidEmail: Spec[Any, Nothing] =
    suite("Valid Email Validator")(
      test("valid email should pass validation") {
        assert(validEmail("test@example.com"))(equalTo(Nil))
      },
      test("invalid email should return error message") {
        assert(validEmail("invalid-email"))(
          equalTo(List("Invalid email format"))
        )
      },
      test("email with missing domain should return error message") {
        assert(validEmail("test@"))(equalTo(List("Invalid email format")))
      }
    )

  def testValidPassword: Spec[Any, Nothing] =
    suite("Valid Password Validator")(
      test("password with sufficient length should pass validation") {
        assert(validPassword("strongpassword"))(equalTo(Nil))
      },
      test("password that is too short should return error message") {
        assert(validPassword("123"))(equalTo(List("Too short password")))
      },
      test("password with exactly 4 characters should pass validation") {
        assert(validPassword("abcd"))(equalTo(Nil))
      }
    )

  def testValidUrl: Spec[Any, Nothing] =
    suite("Valid URL Validator")(
      test("valid http URL should pass validation") {
        assert(validUrl("http://example.com"))(equalTo(Nil))
      },
      test("valid https URL should pass validation") {
        assert(validUrl("https://example.com"))(equalTo(Nil))
      },
      test("invalid URL should return error message") {
        assert(validUrl("example.com"))(equalTo(List("Invalid url format")))
      },
      test("URL with incorrect protocol should return error message") {
        assert(validUrl("ftp://example.com"))(
          equalTo(List("Invalid url format"))
        )
      }
    )

  def testValidShortUrl: Spec[Any, Nothing] =
    suite("Valid Short URL Validator")(
      test("non-empty short URL should pass validation") {
        assert(validShortUrl("short.com"))(equalTo(Nil))
      },
      test("empty short URL should return error message") {
        assert(validShortUrl(""))(equalTo(List("Invalid url format")))
      }
    )

  override def spec: Spec[TestEnvironment, Any] = suite("Validator Tests")(
    testValidEmail,
    testValidPassword,
    testValidUrl,
    testValidShortUrl
  ) @@ sequential

}
