package api

import domain.models.*
import domain.models.input.{LoginDTO, RegisterDTO}
import services.{AuthServiceLive, LinkServiceLive}
import zio.*
import zio.http.*
import zio.json.*

import java.util.UUID

final case class AuthApi(authService: AuthServiceLive) {

  val routes: Routes[Any, Response] =
    Routes(
      // POST /auth/login
      Method.POST / "auth" / "login" ->
        handler { (req: Request) =>
          req
            .parseRequest[LoginDTO]
            .flatMap(authService.login)
            .toJsonResponse
            .handleErrors
        },
      // POST /auth/register
      Method.POST / "auth" / "register" ->
        handler { (req: Request) =>
          req
            .parseRequest[RegisterDTO]
            .flatMap(authService.register)
            .toJsonResponse
            .handleErrors
        }
    ) @@ requireContentType
}

object AuthApi {

  val layer: URLayer[AuthServiceLive, AuthApi] =
    ZLayer.fromFunction(AuthApi.apply)
}
