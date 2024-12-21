package api

import domain.exceptions.RepositoryError
import domain.models.*
import services.LinkServiceLive
import zio.*
import zio.http.*
import zio.json.*

import java.util.UUID

final case class LinkApi(linkService: LinkServiceLive) {

  val routes: Routes[Any, Response] =
    Routes(
      // POST /links
      Method.POST / "links" ->
        handler { (req: Request) =>
          req
            .parseRequest[LinkDTO]
            .flatMap(linkService.create)
            .toJsonResponse
            .handleErrors
        },
      // DELETE /links
      Method.DELETE / "links" ->
        handler { (req: Request) =>
          req
            .parseRequest[UUID]
            .flatMap(linkService.delete)
            .toJsonResponse
            .handleErrors
        }
    ) @@ requireContentType
}

object LinkApi {

  val layer: URLayer[LinkServiceLive, LinkApi] =
    ZLayer.fromFunction(LinkApi.apply)
}
