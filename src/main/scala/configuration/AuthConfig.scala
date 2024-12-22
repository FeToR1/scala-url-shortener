package configuration

import zio.*
import zio.config.*
import zio.config.magnolia.*
import zio.config.typesafe.*

final case class AuthConfig(secretKey: String, expiration: Long)

object AuthConfig {
  val layer: TaskLayer[AuthConfig] =
    ZLayer(
      TypesafeConfigProvider
        .fromResourcePath()
        .kebabCase
        .load(deriveConfig[AuthConfig])
    ).mapError(e => new RuntimeException(e.prettyPrint()))
}
