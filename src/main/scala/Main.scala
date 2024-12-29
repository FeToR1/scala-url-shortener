import api.*
import configuration.*
import domain.utils.{BCryptPasswordEncoder, ShortLinkGenerator}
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
      shortApi <- ZIO.service[ShortLinkApi]
      authApi <- ZIO.service[AuthApi]
      allRoutes = linkApi.routes ++ authApi.routes ++ shortApi.routes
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
        ShortLinkGenerator.layer,
        LinkServiceLive.layer,
        UserServiceLive.layer,
        BCryptPasswordEncoder.layer,
        JwtServiceLive.layer,
        AuthServiceLive.layer,
        // API Layers
        ApiHandlerAspects.layer,
        ShortLinkApi.layer,
        AuthApi.layer,
        LinkApi.layer
      )
}
