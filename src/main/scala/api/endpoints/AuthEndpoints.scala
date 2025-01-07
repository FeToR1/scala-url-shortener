package api.endpoints

import domain.models.input.{LoginUserIDTO, RegisterUserIDTO}
import domain.models.output.TokenODTO
import zio.http.*
import zio.http.codec.*
import zio.http.codec.PathCodec._
import zio.http.endpoint.*
import zio.schema.DeriveSchema.gen

object AuthEndpoints {

  private val login =
    Endpoint(
      RoutePattern.POST / "auth" / "login" ?? Doc.p("User Login Endpoint")
    )
      .in[LoginUserIDTO]
      .out[TokenODTO]
      .tag("auth")

  private val register =
    Endpoint(
      RoutePattern.POST / "auth" / "register" ?? Doc.p(
        "User Registration Endpoint"
      )
    )
      .in[RegisterUserIDTO]
      .out[TokenODTO]
      .tag("auth")
    
  val endpoints = Seq(login, register)
}
