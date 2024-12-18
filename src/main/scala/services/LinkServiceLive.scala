package services

import domain.exceptions.RepositoryError
import domain.models.*
import domain.traits.*
import zio.*

import java.util.UUID

final case class LinkServiceLive(
    repository: CrudRepository[Link],
    converter: DTOConverter[Link, LinkDTO]
) extends GenericCrudService[Link, LinkDTO](repository, converter) {

  def incrementClicks(
      id: UUID
  ): Task[Either[RepositoryError, Option[LinkDTO]]] = {
    for {
      maybeLinkOrError <- repository.get(id)
      updated <- maybeLinkOrError match {
        case Right(Some(link)) =>
          val updatedLink = link.copy(clicksCount = link.clicksCount + 1)
          repository.update(updatedLink).map(_.map(_.map(converter.toDTO)))
        case Right(None) =>
          ZIO.succeed(Right(None)) 
        case Left(error) =>
          ZIO.succeed(Left(error))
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
