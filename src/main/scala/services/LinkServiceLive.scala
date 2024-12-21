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
 // todo short link 
}

object LinkServiceLive {
  val layer: ZLayer[
    CrudRepository[Link] & DTOConverter[Link, LinkDTO],
    Nothing,
    LinkServiceLive
  ] =
    ZLayer.fromFunction(LinkServiceLive.apply)
}
