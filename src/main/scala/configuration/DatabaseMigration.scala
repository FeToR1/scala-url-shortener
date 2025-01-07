package configuration

import org.flywaydb.core.Flyway
import zio.*

import javax.sql.DataSource

final case class DatabaseMigration(dataSource: DataSource) {

  val migrate: Task[Unit] =
    for {
      flyway <- loadFlyway
      _ <- ZIO.attempt(flyway.migrate())
    } yield ()

  val reset: Task[Unit] =
    for {
      _ <- ZIO.debug("reset database!")
      flyway <- loadFlyway
      _ <- ZIO.attempt(flyway.clean())
      _ <- ZIO.attempt(flyway.migrate())
    } yield ()

  private lazy val loadFlyway: Task[Flyway] =
    ZIO.attempt {
      Flyway
        .configure()
        .dataSource(dataSource)
        .cleanDisabled(false)
        .baselineOnMigrate(true)
        .baselineVersion("0")
        .loggers("slf4j")
        .locations("classpath:/migration")
        .schemas("public")
        .load()
    }

}

object DatabaseMigration {

  def run: ZIO[DatabaseMigration, Throwable, Unit] =
    ZIO.serviceWithZIO[DatabaseMigration](_.migrate)

  def reset: ZIO[DatabaseMigration, Throwable, Unit] =
    ZIO.serviceWithZIO[DatabaseMigration](_.reset)

  val layer: URLayer[DataSource, DatabaseMigration] =
    ZLayer.fromFunction(DatabaseMigration.apply _)

}
