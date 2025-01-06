import api.*
import api.endpoints.*
import configuration.*
import domain.utils.*
import domain.traits.*
import services.*
import repositories.*
import zio.*
import zio.http.*
import io.getquill.*
import io.getquill.jdbczio.Quill
import zio.http.endpoint.openapi.{OpenAPIGen, SwaggerUI}

object Main extends ZIOAppDefault {

  private val allEndpoints =
    AuthEndpoints.endpoints ++ AdminEndpoints.endpoints ++
      LinkEndpoints.endpoints ++ ShortLinkEndpoints.endpoints
    
  private val openAPI = OpenAPIGen.fromEndpoints(
    title = "Link shortener API",
    version = "1.0",
    allEndpoints
  )
  private val swaggerRoutes = SwaggerUI.routes("docs", openAPI)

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
        AdminConfig.layer,
        ApplicationConfig.layer,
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
