package api

import domain.models.*
import services.LinkServiceLive
import zio.*
import zio.http.*
import zio.json.*

import java.util.UUID

final case class LinkApi(linkService: LinkServiceLive) {

  val routes: Routes[Any, Response] =
    Routes(
      // POST /links
      Method.POST / "links" -> handler { (req: Request) =>
        for {
          body <- req.body.asString.orElseFail(
            Response.status(Status.BadRequest)
          )
          inputLinkDTO <- ZIO
            .fromEither(body.fromJson[LinkDTO])
            .mapError(_ => Response.status(Status.BadRequest))
          createdLink <- linkService
            .create(inputLinkDTO)
            .flatMap {
              case Some(linkDTO) => ZIO.succeed(Response.json(linkDTO.toJson))
              case None =>
                ZIO.succeed(Response.status(Status.InternalServerError))
            }
            .mapError(_ => Response.status(Status.InternalServerError))
        } yield createdLink
      },
      // DELETE /links/:id
      Method.DELETE / "links" / string("id") -> handler {
        (id: String, req: Request) =>
          linkService
            .delete(UUID.fromString(id))
            .flatMap {
              case Some(_) => ZIO.succeed(Response.text(s"Deleted: $id"))
              case None =>
                ZIO.succeed(
                  Response.status(Status.NotFound)
                ) // if the link wasn't found
            }
            .catchAll { ex =>
              ZIO.succeed(Response.status(Status.InternalServerError))
            }
      },
      // GET /links/:id
      Method.GET / "links" / string("short_link") -> handler {
        (id: String, req: Request) =>
          linkService
            .get(UUID.fromString(id))
            .flatMap {
              case Some(linkDTO) => ZIO.succeed(Response.json(linkDTO.toJson))
              case None =>
                ZIO.succeed(
                  Response.status(Status.NotFound)
                ) // if the link wasn't found
            }
            .catchAll { ex =>
              ZIO.succeed(Response.status(Status.InternalServerError))
            }
      },
      // GET /links
      Method.GET / "links" -> handler { (req: Request) =>
        linkService.getAll
          .flatMap(links => ZIO.succeed(Response.json(links.toJson)))
          .catchAll { ex =>
            ZIO.succeed(Response.status(Status.InternalServerError))
          }
      },
      // PUT /links/:id
      Method.PUT / "links" / string("id") -> handler {
        (id: String, req: Request) =>
          for {
            body <- req.body.asString.orElseFail(
              Response.status(Status.BadRequest)
            )
            linkDTO <- ZIO
              .fromEither(body.fromJson[LinkDTO])
              .mapError(_ => Response.status(Status.BadRequest))
            updatedLink <- linkService
              .update(linkDTO)
              .flatMap {
                case Some(updatedDTO) =>
                  ZIO.succeed(Response.json(updatedDTO.toJson))
                case None => ZIO.succeed(Response.status(Status.NotFound))
              }
              .mapError(_ => Response.status(Status.InternalServerError))
          } yield updatedLink
      },
      // POST /links/:id/increment-clicks
      Method.POST / "links" / string("id") / "increment-clicks" -> handler {
        (id: String, req: Request) =>
          linkService
            .incrementClicks(UUID.fromString(id))
            .flatMap {
              case Some(linkDTO) => ZIO.succeed(Response.json(linkDTO.toJson))
              case None =>
                ZIO.succeed(
                  Response.status(Status.NotFound)
                ) // if the link wasn't found
            }
            .catchAll { ex =>
              ZIO.succeed(Response.status(Status.InternalServerError))
            }
      },
      // POST /links/:id/regenerate
      Method.POST / "links" / string("id") / "regenerate" -> handler {
        (id: String, req: Request) =>
          linkService
            .get(UUID.fromString(id))
            .flatMap {
              case Some(linkDTO) =>
                val newLinkDTO = linkDTO.copy(shortUrl = "new-short-url")
                linkService
                  .update(newLinkDTO)
                  .flatMap {
                    case Some(updatedLink) =>
                      ZIO.succeed(Response.json(updatedLink.toJson))
                    case None =>
                      ZIO.succeed(Response.status(Status.InternalServerError))
                  }
              case None =>
                ZIO.succeed(
                  Response.status(Status.NotFound)
                ) // if the link wasn't found
            }
            .catchAll { ex =>
              ZIO.succeed(Response.status(Status.InternalServerError))
            }
      }
    )
}

object LinkApi {

  val layer: URLayer[LinkServiceLive, LinkApi] =
    ZLayer.fromFunction(LinkApi.apply)
}
