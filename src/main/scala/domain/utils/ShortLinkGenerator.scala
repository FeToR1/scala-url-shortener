package domain.utils

import zio.{ULayer, ZLayer}

import java.util.UUID

object ShortLinkGenerator {
  def generateShortUrl(originalUrl: String): String = {
    UUID.randomUUID().toString.take(8)
  }
}