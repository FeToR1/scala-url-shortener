package api

import domain.models.*
import domain.models.input.{GetLinkIDTO, LoginUserIDTO, RegisterUserIDTO}
import services.LinkServiceLive
import zio.*
import zio.http.*
import zio.http.Charsets.Http

final case class ShortLinkApi(
    apiAspects: ApiHandlerAspects,
    linkService: LinkServiceLive
) {

  val routes: Routes[Any, Response] =
    Routes(
      // GET /short
      Method.GET / "short" -> handler {
        (request: Request) =>
            request
                .parseRequest[GetLinkIDTO]
                .flatMap(linkService.getOriginalUrl)
                .toJsonResponse
                .handleErrors
      }
    ) @@ apiAspects.requireContentType
}

object ShortLinkApi {
  val layer: URLayer[
    ApiHandlerAspects with LinkServiceLive,
    ShortLinkApi
  ] =
    ZLayer.fromFunction(ShortLinkApi.apply)
}
