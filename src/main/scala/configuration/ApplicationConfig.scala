package configuration

import configuration.DatabaseConfig
import io.getquill.*
import zio.*
import zio.config.*
import zio.config.magnolia.*
import zio.config.typesafe.*

private final case class ApplicationConfig(database: DatabaseConfig)

object ApplicationConfig {
  val layer: TaskLayer[DatabaseConfig] =
    val configLayer = ZLayer(TypesafeConfigProvider.fromResourcePath().kebabCase.load(deriveConfig[ApplicationConfig]))
      .mapError(e => new RuntimeException(e.prettyPrint()))
    configLayer.project(_.database)
}