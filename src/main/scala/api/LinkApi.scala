package api

import domain.models.*
import domain.models.input.CreateLinkDTO
import services.LinkServiceLive
import zio.*
import zio.http.*
import zio.json.*

final case class LinkApi(linkService: LinkServiceLive, apiAspects: ApiHandlerAspects) {

  val routes: Routes[Any, Response] =
    Routes(
      // POST /links
      Method.POST / "links" ->
        Handler.fromFunctionZIO { (request: Request) =>
          (for {
            userEmail <- ZIO.service[String]
            createLinkDto <- request.parseRequest[CreateLinkDTO]
            _ <- ZIO.logInfo(s"Creating link for user with id: $userEmail")
            linkDto = createLinkDto.toLinkDTO(userEmail)
            _ <- ZIO.logInfo(s"Link DTO: $linkDto")
            response <- linkService.create(linkDto).toJsonResponse
          } yield response).handleErrors
        }
    ) @@ apiAspects.requireContentType @@ apiAspects.bearerAuthWithContext
}

object LinkApi {
  val layer: ZLayer[LinkServiceLive with ApiHandlerAspects, Nothing, LinkApi] =
    ZLayer.fromFunction(LinkApi.apply)
}
