package domain.utils

import zio.*
import zio.test.*

object ShortLinkGeneratorSpec extends ZIOSpecDefault {

  val shortLinkGeneratorLayer: ULayer[ShortLinkGenerator] =
    ShortLinkGenerator.layer

  override def spec = suite("ShortLinkGenerator tests")(
    test("generates URL-safe identifiers of a fixed length") {
      for {
        generator <- ZIO.service[ShortLinkGenerator]
        identifiers <- ZIO.collectAllPar(
          List.fill(8)(generator.generateShortUrl)
        )
      } yield assertTrue(identifiers.forall(_.matches("[0-9a-f]{12}")))
    }
  ).provideLayer(shortLinkGeneratorLayer)
}
