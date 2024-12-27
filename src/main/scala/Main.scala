import api.*
import configuration.*
import domain.utils.BCryptPasswordEncoder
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
      authApi <- ZIO.service[AuthApi]
      allRoutes = linkApi.routes ++ authApi.routes
      _ <- Server.serve(allRoutes)
    } yield ()

  def run: ZIO[Any, Throwable, Unit] =
    (DatabaseMigration.run *> server)
      .provide(
        Server.default,
        // Configuration
        ApplicationConfig.layer,
        AuthConfig.layer,
        Quill.Postgres.fromNamingStrategy(SnakeCase),
        Quill.DataSource.fromPrefix("dbConf"),
        // Repositories Layers
        LinkRepositoryLive.layer,
        UserRepositoryLive.layer,
        // Services Layers
        LinkServiceLive.layer,
        UserServiceLive.layer,
        BCryptPasswordEncoder.layer,
        JwtServiceLive.layer,
        AuthServiceLive.layer,
        // API Layers
        ApiHandlerAspects.layer,
        AuthApi.layer,
        LinkApi.layer
      )
}
