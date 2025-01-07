package api.endpoints

import domain.models.input.{CreateLinkIDTO, DeleteLinkIDTO, GetLinkIDTO}
import domain.models.output.{DeleteODTO, LinkODTO, LinksListODTO}
import zio.http.*
import zio.http.codec.*
import zio.http.codec.PathCodec._
import zio.http.endpoint.*
import zio.schema.DeriveSchema.gen

object LinkEndpoints {

  // Endpoint: GET /links/all
  private val getAllLinks =
    Endpoint(
      RoutePattern.GET / "links" / "all" ?? Doc.p("Get all links for a user")
    )
      .header(HeaderCodec.authorization)
      .out[LinksListODTO]

  // Endpoint: POST /links
  private val createLink =
    Endpoint(
      RoutePattern.POST / "links" ?? Doc.p("Create a new link for a user")
    )
      .header(HeaderCodec.authorization)
      .in[CreateLinkIDTO]
      .out[LinkODTO]

  // Endpoint: GET /links
  private val getLink =
    Endpoint(
      RoutePattern.GET / "links" ?? Doc.p("Get a specific link for a user")
    )
      .header(HeaderCodec.authorization)
      .in[GetLinkIDTO]
      .out[LinkODTO]

  // Endpoint: DELETE /links
  private val deleteLink =
    Endpoint(
      RoutePattern.DELETE / "links" ?? Doc.p(
        "Delete a specific link for a user"
      )
    )
      .header(HeaderCodec.authorization)
      .in[DeleteLinkIDTO]
      .out[DeleteODTO]
      

  val endpoints =
    Seq(getAllLinks, createLink, getLink, deleteLink)
}
