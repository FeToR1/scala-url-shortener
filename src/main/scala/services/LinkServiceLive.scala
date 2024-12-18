package services

import domain.models.*
import domain.traits.*
import zio.*

import java.util.UUID

final case class LinkServiceLive(
    repository: CrudRepository[Link],
    converter: DTOConverter[Link, LinkDTO]
) extends GenericCrudService[Link, LinkDTO](repository, converter) {

  def incrementClicks(id: UUID): Task[Option[LinkDTO]] = {
    for {
      maybeLink <- repository.get(id) // Task[Option[Link]]
      updated <- maybeLink match {
        case Some(link) =>
          val updatedLink = link.copy(clicksCount = link.clicksCount + 1)
          repository.update(updatedLink).map(_.map(converter.toDTO))
        case None => ZIO.succeed(None)
      }
    } yield updated
  }
}

object LinkServiceLive {
  val layer: ZLayer[
    CrudRepository[Link] & DTOConverter[Link, LinkDTO],
    Nothing,
    LinkServiceLive
  ] =
    ZLayer.fromFunction(LinkServiceLive.apply)
}
