package domain.utils

import zio.{ULayer, ZLayer}

import java.util.UUID


final case class ShortLinkGenerator() {
  def generateShortUrl(): String = {
    UUID.randomUUID().toString.take(8)
  }
}


object ShortLinkGenerator {
    val layer: ULayer[ShortLinkGenerator] = ZLayer.succeed(ShortLinkGenerator())
}