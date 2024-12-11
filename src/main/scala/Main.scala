import api.*
import configuration.*
import domain.models.*
import domain.traits.*
import services.*
import repositories.*
import zio.*
import zio.http.*
import io.getquill.*
import io.getquill.jdbczio.Quill

object Main extends ZIOAppDefault {
  private val server =
    for {
      linkApi <- ZIO.service[LinkApi]
      _ <- Server.serve(linkApi.routes)
    } yield ()

  def run: ZIO[Any, Throwable, Unit] =
    (DatabaseMigration.run *> server)
      .provide(
        Server.default,
        // Configuration
        ApplicationConfig.layer,
        Quill.Postgres.fromNamingStrategy(SnakeCase),
        Quill.DataSource.fromPrefix("dbConf"),
        // Repositories Layers
        LinkRepositoryLive.layer,
        // Converter Layers
        LinkConverter.layer,
        // Services Layers
        LinkServiceLive.layer,
        // API Layers
        LinkApi.layer
      )
}
