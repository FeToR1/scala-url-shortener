package configuration

import org.flywaydb.core.Flyway
import zio.*

import javax.sql.DataSource

object DatabaseMigration {
  def run: RIO[DatabaseConfig, Unit] =
    ZIO.serviceWithZIO[DatabaseConfig] { dbConfig =>
      ZIO
        .attemptBlocking(
          Flyway
            .configure
            .dataSource(dbConfig.url, dbConfig.username, dbConfig.password)
            .schemas("public")
            .baselineOnMigrate(true)
            .load
            .migrate
        )
        .tapError(err => ZIO.logError(s"Migration failure: ${err.getMessage}"))
        .unit
    }
}
