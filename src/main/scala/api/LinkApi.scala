package api

import domain.models.*
import domain.models.input.{CreateLinkIDTO, DeleteLinkIDTO, GetLinkIDTO}
import services.LinkServiceLive
import zio.*
import zio.http.*
import zio.json.*

final case class LinkApi(
    linkService: LinkServiceLive,
    apiAspects: ApiHandlerAspects
) {

  private val routesWithNoContent: Routes[Any, Response] = Routes(
    // GET /links/all
    Method.GET / "links" / "all" -> handler { (request: Request) =>
      (for {
        userEmail <- ZIO.service[String]
        response <- linkService.getAllLinksForUser(userEmail)
      } yield response).toJsonResponse.handleErrors
    }
  ) @@ apiAspects.bearerAuthWithContext

  private val routesWithContent: Routes[Any, Response] = Routes(
    // POST /links
    Method.POST / "links" -> handler { (request: Request) =>
      (for {
        userEmail <- ZIO.service[String]
        createLinkDto <- request.parseRequest[CreateLinkIDTO]
        response <- linkService.createLinkForUser(createLinkDto, userEmail)
      } yield response).toJsonResponse.handleErrors
    },

    // GET /links
    Method.GET / "links" -> handler { (request: Request) =>
      (for {
        userEmail <- ZIO.service[String]
        getLinkDto <- request.parseRequest[GetLinkIDTO]
        response <- linkService.getLinkForUser(getLinkDto, userEmail)
      } yield response).toJsonResponse.handleErrors
    },

    // DELETE /links
    Method.DELETE / "links" -> handler { (request: Request) =>
      (for {
        userEmail <- ZIO.service[String]
        deleteLinkDto <- request.parseRequest[DeleteLinkIDTO]
        response <- linkService.deleteLinkForUser(deleteLinkDto, userEmail)
      } yield response).toJsonResponse.handleErrors
    }
  ) @@ apiAspects.requireContentType @@ apiAspects.bearerAuthWithContext

  val routes: Routes[Any, Response] = routesWithNoContent ++ routesWithContent
}

object LinkApi {
  val layer: ZLayer[LinkServiceLive with ApiHandlerAspects, Nothing, LinkApi] =
    ZLayer.fromFunction(LinkApi.apply)
}
