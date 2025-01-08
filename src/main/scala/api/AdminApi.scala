package api

import domain.models.*
import domain.models.input.{CreateUserFullIDTO, GetUserIDTO}
import services.{LinkServiceLive, UserServiceLive}
import zio.*
import zio.http.*

final case class AdminApi(
    linkService: LinkServiceLive,
    apiAspects: ApiHandlerAspects,
    userService: UserServiceLive
) {

  private val routesWithNoContent: Routes[Any, Response] = Routes(
    // GET /admin/links/all
    Method.GET / "admin" / "links" / "all" -> handler { (_: Request) =>
      (for {
        response <- linkService.getAllLinks
      } yield response).toJsonResponse.handleErrors
    },
    // GET /admin/users/all
    Method.GET / "admin" / "users" / "all" -> handler { (_: Request) =>
      (for {
        response <- userService.getAllUsers
      } yield response).toJsonResponse.handleErrors
    },
    // GET /admin/users/:email
    Method.GET / "admin" / "users" / string("email") -> handler {
      (email: String, _: Request) =>
        (for {
          response <- userService.getUserDetails(GetUserIDTO(email))
        } yield response).toJsonResponse.handleErrors
    }
  ) @@ apiAspects.requireAdmin

  private val routesWithContent: Routes[Any, Response] =
    Routes(
      // POST /admin/users
      Method.POST / "admin" / "users" -> handler { (request: Request) =>
        request
          .parseRequest[CreateUserFullIDTO]
          .flatMap(userService.createUserDetails)
          .toJsonResponse
          .handleErrors
      }
    ) @@ apiAspects.requireContentType @@ apiAspects.requireAdmin

  val routes: Routes[Any, Response] =
    routesWithNoContent ++ routesWithContent
}

object AdminApi {
  val layer: ZLayer[
    LinkServiceLive & ApiHandlerAspects & UserServiceLive,
    Nothing,
    AdminApi
  ] =
    ZLayer.fromFunction(AdminApi.apply)
}
