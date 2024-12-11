package services

import domain.models.*
import domain.traits.*
import zio.*

import java.util.UUID
import io.getquill.autoQuote

final case class LinkServiceLive(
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

object LinkServiceLive {
  val layer: ZLayer[
    CrudRepository[Link] & DTOConverter[Link, LinkDTO],
    Nothing,
    LinkServiceLive
  ] =
    ZLayer.fromFunction(LinkServiceLive.apply)
}
