package api

import domain.models.*
import domain.traits.*
import services.LinkService
import zio.{http, *}
import zio.http.*
import zio.json.*

import java.util.UUID

final case class LinkApi(linkService: LinkService) {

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
            .mapError(_ => Response.status(Status.InternalServerError))
        } yield Response.json(createdLink.toJson)
      },
      // DELETE /links/:id
      Method.DELETE / "links" / string("id") -> handler {
        (id: String, req: Request) =>
          linkService
            .delete(UUID.fromString(id))
            .as(Response.text(s"Deleted: $id"))
            .catchAll { ex =>
              ZIO.succeed(Response.status(Status.InternalServerError))
            }
      },
      // GET /links/:id
      Method.GET / "links" / string("id") -> handler {
        (id: String, req: Request) =>
          linkService
            .get(UUID.fromString(id))
            .flatMap {
              case Some(linkDTO) => ZIO.succeed(Response.json(linkDTO.toJson))
              case None          => ZIO.succeed(Response.status(Status.BadRequest))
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
              .mapError(_ => Response.status(Status.InternalServerError))
          } yield Response.json(updatedLink.toJson)
      },
      // POST /links/:id/increment-clicks
      Method.POST / "links" / string("id") / "increment-clicks" -> handler {
        (id: String, req: Request) =>
          linkService
            .incrementClicks(UUID.fromString(id))
            .map(linkDTO => Response.json(linkDTO.toJson))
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
                // Regenerate the short URL (implementation not shown here)
                val newLinkDTO = linkDTO.copy(shortUrl = "new-short-url")
                linkService
                  .update(newLinkDTO)
                  .map(updatedLink => Response.json(updatedLink.toJson))
              case None => ZIO.succeed(Response.status(Status.BadRequest))
            }
            .catchAll { ex =>
              ZIO.succeed(Response.status(Status.InternalServerError))
            }
      }
    )
}

object LinkApi {

  val layer: URLayer[LinkService, LinkApi] =
    ZLayer.fromFunction(LinkApi.apply)

}
