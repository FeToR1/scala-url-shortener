package domain.utils

import zio.{UIO, ULayer, ZIO, ZLayer}

import java.util.UUID

final case class ShortLinkGenerator() {
  def generateShortUrl: UIO[String] =
    ZIO.succeed(UUID.randomUUID().toString.replace("-", "").take(12))
}

object ShortLinkGenerator {
  val layer: ULayer[ShortLinkGenerator] = ZLayer.succeed(ShortLinkGenerator())
}
