package api

import domain.models.*
import domain.models.input.GetLinkIDTO
import services.LinkServiceLive
import zio.*
import zio.http.*

final case class ShortLinkApi(
    apiAspects: ApiHandlerAspects,
    linkService: LinkServiceLive
) {

  val routes: Routes[Any, Response] =
    Routes(
      // GET /short/:short_url
      Method.GET / "short" / string("short_url") -> handler {
        (short_url: String, _: Request) =>
          val dto = GetLinkIDTO(short_url)
          linkService.getOriginalUrl(dto).toJsonResponse.handleErrors
      }
    )
}

object ShortLinkApi {
  val layer: URLayer[
    ApiHandlerAspects with LinkServiceLive,
    ShortLinkApi
  ] =
    ZLayer.fromFunction(ShortLinkApi.apply)
}
