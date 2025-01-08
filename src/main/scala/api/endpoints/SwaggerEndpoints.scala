import api.endpoints.{
  AdminEndpoints,
  AuthEndpoints,
  LinkEndpoints,
  ShortLinkEndpoints
}
import zio.http.codec.Doc
import zio.http.endpoint.openapi.OpenAPI.SecurityScheme.SecurityRequirement
import zio.http.endpoint.openapi.OpenAPI.{Key, Operation, ReferenceOr}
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

  private val generated = OpenAPIGen.fromEndpoints(
    title = "Link shortener API",
    version = "1.0",
    allEndpoints
  )

  private val bearerRequired = SecurityRequirement(Map("BearerAuth" -> Nil))

  private def attachSecurity(operation: Operation): Operation =
    if (operation.tags.exists(Set("links", "admin")))
      operation.copy(security = List(bearerRequired))
    else operation

  private val openAPI = generated.copy(
    components = generated.components.map(
      _.copy(
        securitySchemes = ListMap(
          Key.fromString("BearerAuth").get -> ReferenceOr.Or(bearerAuthScheme)
        )
      )
    ),
    paths = generated.paths.map { case (path, item) =>
      path -> item.copy(
        get = item.get.map(attachSecurity),
        post = item.post.map(attachSecurity),
        delete = item.delete.map(attachSecurity)
      )
    }
  )

  val swaggerRoutes = SwaggerUI.routes("docs", openAPI)
}
