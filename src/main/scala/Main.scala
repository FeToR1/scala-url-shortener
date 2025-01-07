import SwaggerEndpoints.swaggerRoutes
import api.*
import configuration.*
import domain.traits.*
import domain.utils.*
import io.getquill.*
import io.getquill.jdbczio.Quill
import repositories.*
import services.*
import zio.*
import zio.http.*
import zio.http.endpoint.openapi.OpenAPI

object Main extends ZIOAppDefault {

  private val server =
    for {
      adminApi <- ZIO.service[AdminApi]
      linkApi <- ZIO.service[LinkApi]
      shortApi <- ZIO.service[ShortLinkApi]
      authApi <- ZIO.service[AuthApi]
      allRoutes =
        linkApi.routes ++ authApi.routes ++ shortApi.routes ++ adminApi.routes
      _ <- Server.serve(allRoutes ++ swaggerRoutes)
    } yield ()

  def run: ZIO[Any, Throwable, Unit] =
    (DatabaseMigration.run *> AdminInitialization.run *> server)
      .provide(
        Server.default,
        // Configuration
        DatabaseMigration.layer,
        AdminConfig.layer,
        AuthConfig.layer,
        DatabaseConfig.layer,
        Quill.Postgres.fromNamingStrategy(SnakeCase),
        // Utils
        BCryptPasswordEncoder.layer,
        ShortLinkGenerator.layer,
        // Repositories
        LinkRepositoryLive.layer,
        UserRepositoryLive.layer,
        // Services
        LinkServiceLive.layer,
        UserServiceLive.layer,
        JwtServiceLive.layer,
        AuthServiceLive.layer,
        // Api
        AdminApi.layer,
        LinkApi.layer,
        AuthApi.layer,
        ApiHandlerAspects.layer,
        ShortLinkApi.layer
      )
}
