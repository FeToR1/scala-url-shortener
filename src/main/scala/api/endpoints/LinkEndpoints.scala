package api.endpoints

import domain.models.input.{CreateLinkIDTO, DeleteLinkIDTO, GetLinkIDTO}
import domain.models.output.{DeleteODTO, LinkODTO, LinksListODTO}
import zio.http.*
import zio.http.codec.*
import zio.http.codec.PathCodec.*
import zio.http.endpoint.*
import zio.http.endpoint.AuthType.Bearer
import zio.schema.DeriveSchema.gen

object LinkEndpoints {

  // Endpoint: GET /links/all
  private val getAllLinks =
    Endpoint(
      RoutePattern.GET / "links" / "all" ?? Doc.p("Get all links for a user")
    )
      .auth[Bearer](Bearer)
      .out[LinksListODTO]
      .tag("links")

  // Endpoint: POST /links
  private val createLink =
    Endpoint(
      RoutePattern.POST / "links" ?? Doc.p("Create a new link for a user")
    )
      .auth[Bearer](Bearer)
      .in[CreateLinkIDTO]
      .out[LinkODTO]
      .tag("links")

  // Endpoint: GET /links/:short_url
  private val getLink =
    Endpoint(
      RoutePattern.GET / "links" / PathCodec.string("short_url") ?? Doc.p(
        "Get a specific link for a user"
      )
    )
      .auth[Bearer](Bearer)
      .out[LinkODTO]
      .tag("links")

  // Endpoint: DELETE /links/:short_url
  private val deleteLink =
    Endpoint(
      RoutePattern.DELETE / "links" / PathCodec.string("short_url") ?? Doc.p(
        "Delete a specific link for a user"
      )
    )
      .auth[Bearer](Bearer)
      .out[DeleteODTO]
      .tag("links")

  val endpoints =
    Seq(getAllLinks, createLink, getLink, deleteLink)
}
