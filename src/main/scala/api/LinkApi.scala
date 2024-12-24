package api

import domain.models.*
import domain.models.input.CreateLinkDTO
import domain.utils.ShortLinkGenerator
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
        Handler.fromFunctionZIO { (request: Request) =>
          (for {
            userId <- ZIO.service[String]
            createLinkDto <- request.parseRequest[CreateLinkDTO]
            _ <- ZIO.logInfo(s"Creating link for user with id: $userId")
            linkDto = createLinkDto.toLinkDTO(UUID.fromString(userId))
            _ <- ZIO.logInfo(s"Link DTO: $linkDto")
            response <- linkService.create(linkDto).toJsonResponse
          } yield response).handleErrors
        }
    ) @@ requireContentType @@ bearerAuthWithContext
}

object LinkApi {
  val layer: URLayer[LinkServiceLive, LinkApi] =
    ZLayer.fromFunction(LinkApi.apply)
}
