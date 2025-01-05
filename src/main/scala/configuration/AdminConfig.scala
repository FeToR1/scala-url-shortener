package configuration

import com.typesafe.config.{Config, ConfigFactory}
import zio.{Layer, ZLayer}

final case class AdminConfigItem(email: String, password: String)

final case class AdminConfig(admins: List[AdminConfigItem])

object AdminConfig {

  def load(config: Config = ConfigFactory.load()): AdminConfig = {
    import scala.jdk.CollectionConverters.*
    val admins = config
      .getConfigList("admins")
      .asScala
      .toList
      .map { adminConfig =>
        AdminConfigItem(
          email = adminConfig.getString("email"),
          password = adminConfig.getString("password")
        )
      }
    AdminConfig(admins)
  }

  val layer: Layer[Nothing, AdminConfig] = ZLayer.succeed(load())
}
