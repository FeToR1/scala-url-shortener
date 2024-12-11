package services

import domain.models.*
import domain.traits.*
import zio.*

import java.util.UUID

final case class LinkService(
    repository: CrudRepository[Link],
    converter: DTOConverter[Link, LinkDTO]
) extends GenericCrudService[Link, LinkDTO](repository, converter) {

  def incrementClicks(id: UUID): Task[LinkDTO] = {
    for {
      maybeLink <- repository.get(id)
      link <- ZIO
        .fromOption(maybeLink)
        .orElseFail(new Exception("Link not found"))
      updatedLink = link.copy(clicksCount = link.clicksCount + 1)
      _ <- repository.update(updatedLink)
    } yield converter.toDTO(updatedLink)
  }
}

object LinkService {
  def layer(
      repository: CrudRepository[Link],
      converter: DTOConverter[Link, LinkDTO]
  ): ULayer[CrudService[Link, LinkDTO]] =
    ZLayer.succeed(LinkService(repository, converter))
}
