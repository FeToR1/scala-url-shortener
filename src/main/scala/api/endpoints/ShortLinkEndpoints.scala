package api.endpoints


import domain.models.input.GetLinkIDTO
import domain.models.output.OriginalUrlODTO
import zio.http.*
import zio.http.codec.*
import zio.http.codec.PathCodec._
import zio.http.endpoint.*
import zio.schema.DeriveSchema.gen

object ShortLinkEndpoints {

  private val getOriginalUrl =
    Endpoint(
      RoutePattern.GET / "short" ?? Doc.p("Get Original URL from Short URL")
    )
      .in[GetLinkIDTO]
      .out[OriginalUrlODTO]

  val endpoints = Seq(getOriginalUrl)
}
