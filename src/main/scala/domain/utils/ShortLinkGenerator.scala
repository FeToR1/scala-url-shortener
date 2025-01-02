package domain.utils

import zio.{Task, ULayer, ZIO, ZLayer}

import java.util.UUID

final case class ShortLinkGenerator() {
  def generateShortUrl(): Task[String] = {
    ZIO.succeed(UUID.randomUUID().toString.take(8))
  }
}

object ShortLinkGenerator {
  val layer: ULayer[ShortLinkGenerator] = ZLayer.succeed(ShortLinkGenerator())
}
