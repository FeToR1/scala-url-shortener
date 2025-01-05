package domain.utils

import zio.{Task, ULayer, ZIO, ZLayer}

import java.util.UUID

final case class ShortLinkGenerator(private var urlLength: Int = 1) {
  def generateShortUrl: Task[String] = {
    ZIO.succeed(UUID.randomUUID().toString.take(urlLength))
  }

  def incrementUrlLength: Task[Unit] = {
    ZIO.succeed { urlLength += 1 }
  }
}

object ShortLinkGenerator {
  val layer: ULayer[ShortLinkGenerator] = ZLayer.succeed(ShortLinkGenerator())
}
