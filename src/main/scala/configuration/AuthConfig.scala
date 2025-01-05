package configuration

import com.typesafe.config.{Config, ConfigFactory}
import zio.{Layer, ZLayer}

final case class AuthConfig(secretKey: String, expiration: Long)

object AuthConfig {
  def load(config: Config = ConfigFactory.load()): AuthConfig = {
    val authConfig = config.getConfig("auth")
    val secretKey = authConfig.getString("secret-key")
    val expiration = authConfig.getLong("expiration")

    AuthConfig(secretKey, expiration)
  }

  val layer: Layer[Nothing, AuthConfig] = ZLayer.succeed(load())
}
