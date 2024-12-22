package services

import domain.models.*
import domain.traits.*
import zio.*

import java.util.UUID

final case class LinkServiceLive(
    repository: LinkRepository,
    converter: DTOConverter[Link, LinkDTO]
) extends LinkService {
  def create(dto: LinkDTO): Task[Option[LinkDTO]] =
    for {
      entity <- converter.fromDTO(dto)
      result <- repository.create(entity)
    } yield result.map(converter.toDTO)

  def delete(id: UUID): Task[Option[Boolean]] =
    repository.delete(id)

  def get(id: UUID): Task[Option[LinkDTO]] =
    repository.get(id).map(_.map(converter.toDTO))

  def getAll: Task[List[LinkDTO]] =
    repository.getAll.map(_.map(converter.toDTO))

  def update(dto: LinkDTO): Task[Option[LinkDTO]] =
    for {
      entity <- converter.fromDTO(dto)
      result <- repository.update(entity)
    } yield result.map(converter.toDTO)
}

object LinkServiceLive {
  val layer: ZLayer[LinkRepository, Nothing, LinkServiceLive] = ZLayer.fromFunction((repository: LinkRepository) =>
    LinkServiceLive(repository, LinkConverter)
  )
}
