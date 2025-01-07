package api.endpoints

import domain.models.input.{CreateUserFullIDTO, GetUserIDTO}
import domain.models.output.{LinksListODTO, UserFullODTO, UsersListODTO}
import zio.http.*
import zio.http.codec.*
import zio.http.codec.PathCodec.*
import zio.http.endpoint.*

import zio.schema.DeriveSchema.gen

object AdminEndpoints {

  private val getAllLinks =
    Endpoint(
      RoutePattern.GET / "admin" / "links" / "all" ?? Doc.p(
        "Get all links for admin"
      )
    )
      .header(HeaderCodec.authorization)
      .out[LinksListODTO]

  private val getAllUsers =
    Endpoint(
      RoutePattern.GET / "admin" / "users" / "all" ?? Doc.p(
        "Get all users for admin"
      )
    )
      .header(HeaderCodec.authorization)
      .out[UsersListODTO]

  private val getUserDetails =
    Endpoint(
      RoutePattern.GET / "admin" / "users" ?? Doc.p("Get user details")
    )
      .header(HeaderCodec.authorization)
      .in[GetUserIDTO]
      .out[UserFullODTO]

  private val createUserDetails =
    Endpoint(
      RoutePattern.POST / "admin" / "users" ?? Doc.p("Create a new user")
    )
      .header(HeaderCodec.authorization)
      .in[CreateUserFullIDTO]
      .out[UserFullODTO]

  val endpoints = Seq(
    getAllLinks,
    getAllUsers,
    getUserDetails,
    createUserDetails
  )
}
