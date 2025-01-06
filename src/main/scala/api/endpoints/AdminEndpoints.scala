package api.endpoints

import domain.models.input.{CreateUserFullIDTO, GetUserIDTO}
import domain.models.output.{LinksListODTO, UserFullODTO, UsersListODTO}
import zio.http.*
import zio.http.codec.*
import zio.http.codec.PathCodec._
import zio.http.endpoint.*
import zio.schema.DeriveSchema.gen

object AdminEndpoints {

  private val getAllLinks =
    Endpoint(
      RoutePattern.GET / "admin" / "links" / "all" ?? Doc.p(
        "Get all links for admin"
      )
    )
      .out[LinksListODTO]

  private val getAllUsers =
    Endpoint(
      RoutePattern.GET / "admin" / "users" / "all" ?? Doc.p(
        "Get all users for admin"
      )
    )
      .out[UsersListODTO]

  private val getUserDetails =
    Endpoint(
      RoutePattern.GET / "admin" / "users" ?? Doc.p("Get user details")
    )
      .in[GetUserIDTO]
      .out[UserFullODTO]

  private val createUserDetails =
    Endpoint(
      RoutePattern.POST / "admin" / "users" ?? Doc.p("Create a new user")
    )
      .in[CreateUserFullIDTO]
      .out[UserFullODTO]

  val endpoints = Seq(
    getAllLinks,
    getAllUsers,
    getUserDetails,
    createUserDetails
  )
}
