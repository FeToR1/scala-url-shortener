import api.endpoints.{
  AdminEndpoints,
  AuthEndpoints,
  LinkEndpoints,
  ShortLinkEndpoints
}
import zio.ZLayer
import zio.http.codec.Doc
import zio.http.endpoint.openapi.OpenAPI.SecurityScheme.SecurityRequirement
import zio.http.endpoint.openapi.OpenAPI.{Components, Key, ReferenceOr}
import zio.http.endpoint.openapi.{OpenAPI, OpenAPIGen, SwaggerUI}

import scala.collection.immutable.ListMap

object SwaggerEndpoints {
  private val allEndpoints =
    AuthEndpoints.endpoints ++ AdminEndpoints.endpoints ++
      LinkEndpoints.endpoints ++ ShortLinkEndpoints.endpoints

  private val bearerAuthScheme = OpenAPI.SecurityScheme.Http(
    scheme = "bearer",
    bearerFormat = Some("JWT"),
    description = Some(Doc.p("Use a Bearer token for authentication."))
  )

  private val openAPIFirst = OpenAPIGen.fromEndpoints(
    title = "Link shortener API",
    version = "1.0",
    allEndpoints
  )

  private val openAPI = openAPIFirst
    .copy(
      components = Some(
        Components(
          securitySchemes = ListMap(
            Key.fromString("BearerAuth").get -> ReferenceOr.Or(bearerAuthScheme)
          ),
          schemas = openAPIFirst.components.get.schemas
        )
      ),
      security = List(SecurityRequirement(Map("BearerAuth" -> Nil)))
    )

  val swaggerRoutes = SwaggerUI.routes("docs", openAPI)
}
