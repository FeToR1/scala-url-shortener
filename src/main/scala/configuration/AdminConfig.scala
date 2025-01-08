package configuration

import com.typesafe.config.{Config, ConfigFactory}
import domain.utils.Validators
import zio.{TaskLayer, ZIO, ZLayer}

final case class AdminConfigItem(email: String, password: String)

final case class AdminConfig(admins: List[AdminConfigItem])

object AdminConfig {

  def load(config: Config = ConfigFactory.load()): AdminConfig = {
    import scala.jdk.CollectionConverters.*
    val configuredAdmins = config
      .getConfigList("admins")
      .asScala
      .toList
      .map { adminConfig =>
        AdminConfigItem(
          email = adminConfig.getString("email"),
          password = adminConfig.getString("password")
        )
      }
    val admin = config.getConfig("bootstrap-admin")
    val hasEmail = admin.hasPath("email")
    val hasPassword = admin.hasPath("password")
    require(
      hasEmail == hasPassword,
      "Set both SHORTENER_ADMIN_EMAIL and SHORTENER_ADMIN_PASSWORD to bootstrap an administrator"
    )

    val bootstrapAdmin = Option.when(hasEmail) {
      val email = admin.getString("email")
      val password = admin.getString("password")
      require(
        (Validators.validEmail(email) ++ Validators.validPassword(
          password
        )).isEmpty,
        "Invalid bootstrap administrator email or password"
      )
      AdminConfigItem(email, password)
    }

    AdminConfig(configuredAdmins ++ bootstrapAdmin)
  }

  val layer: TaskLayer[AdminConfig] = ZLayer(ZIO.attempt(load()))
}
