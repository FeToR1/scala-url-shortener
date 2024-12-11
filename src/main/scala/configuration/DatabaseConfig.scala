package configuration

import io.getquill.*
import io.getquill.jdbczio.Quill
import zio.ZLayer

import javax.sql.DataSource

final case class DatabaseConfig(
    driver: String,
    url: String,
    username: String,
    password: String,
    maxConnections: Int
)

object DatabaseConfig {

  val layer: ZLayer[Any, Throwable, DataSource] =
    Quill.DataSource.fromPrefix("database")

}
