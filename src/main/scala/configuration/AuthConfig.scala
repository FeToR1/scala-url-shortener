package configuration

import com.typesafe.config.{Config, ConfigFactory}
import zio.{TaskLayer, ZIO, ZLayer}

import java.nio.charset.StandardCharsets.UTF_8

final case class AuthConfig(secretKey: String, expirationSeconds: Long)

object AuthConfig {
  def load(config: Config = ConfigFactory.load()): AuthConfig = {
    val authConfig = config.getConfig("auth")
    require(
      authConfig.hasPath("secret-key"),
      "Set SHORTENER_JWT_SECRET before starting the service"
    )
    val secretKey = authConfig.getString("secret-key")
    require(
      !secretKey.isBlank && secretKey.getBytes(UTF_8).length >= 64,
      "SHORTENER_JWT_SECRET must contain at least 64 bytes"
    )
    val expirationSeconds = authConfig.getLong("expiration-seconds")
    require(expirationSeconds > 0, "JWT expiration must be positive")

    AuthConfig(secretKey, expirationSeconds)
  }

  val layer: TaskLayer[AuthConfig] = ZLayer(ZIO.attempt(load()))
}
