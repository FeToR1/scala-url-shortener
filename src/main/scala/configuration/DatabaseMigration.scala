package configuration

import org.flywaydb.core.Flyway
import zio.*

import javax.sql.DataSource

object DatabaseMigration {
  def run: RIO[DatabaseConfig, Unit] =
    ZIO.serviceWithZIO[DatabaseConfig] { dbConfig =>
      ZIO
        .attemptBlocking(
          Flyway.configure()
            .dataSource(dbConfig.url, dbConfig.user, dbConfig.password)
            .locations("classpath:/migration")
            .schemas("public")
            .baselineOnMigrate(true)
            .load()
            .migrate
        )
        .tapError(err => ZIO.logError(s"Migration error: ${err.getMessage}"))
        .unit
    }
}
