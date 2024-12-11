package services

import domain.models.*
import domain.traits.CrudService
import zio._
import repositories._

type LinkService = CrudService[Link]

object LinkService {
  val layer: URLayer[LinkRepository, LinkService] =
    ZLayer.fromFunction(new GenericCrudService[Link](_))
}