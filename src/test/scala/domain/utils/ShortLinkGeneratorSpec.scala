package domain.utils

import zio.*
import zio.test.*
import zio.test.Assertion.{isFalse, isGreaterThan, isTrue}
import zio.test.TestAspect.*

object ShortLinkGeneratorSpec extends ZIOSpecDefault {

  val shortLinkGeneratorLayer: ULayer[ShortLinkGenerator] =
    ShortLinkGenerator.layer

  override def spec = suite("ShortLinkGenerator tests")(
    test("should generate short url") {
      for {
        generator <- ZIO.service[ShortLinkGenerator]
        shortUrl <- generator.generateShortUrl
      } yield assert(shortUrl.length == 1)(isTrue)
    },
    test("should increment url length") {
      for {
        generator <- ZIO.service[ShortLinkGenerator]
        _ <- generator.incrementUrlLength
        shortUrl <- generator.generateShortUrl
      } yield assert(shortUrl.length == 2)(isTrue)
    }
  ).provideLayer(shortLinkGeneratorLayer) @@ sequential
}
