package configuration

import io.getquill.*
import io.getquill.jdbczio.Quill
import zio.ZLayer

import javax.sql.DataSource

final case class DatabaseConfig(
    driver: String,
    url: String,
    user: String,
    password: String,
    maxPoolSize: Int
)

object DatabaseConfig {

  val layer: ZLayer[Any, Throwable, DataSource] =
    Quill.DataSource.fromPrefix("dbConf")

}
