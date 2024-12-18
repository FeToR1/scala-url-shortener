package services

import domain.exceptions.RepositoryError
import domain.traits.*
import zio.*

import java.util.UUID

class GenericCrudService[Entity <: BaseEntity, DTO <: BaseDTO](
    repository: CrudRepository[Entity],
    converter: DTOConverter[Entity, DTO]
) extends CrudService[Entity, DTO] {

  override def create(dto: DTO): Task[Either[RepositoryError, Option[DTO]]] =
    for {
      entity <- converter.fromDTO(dto)
      result <- repository.create(entity)
    } yield result.map(_.map(converter.toDTO))

  override def delete(id: UUID): Task[Either[RepositoryError, Option[Unit]]] =
    repository.delete(id)

  override def get(id: UUID): Task[Either[RepositoryError, Option[DTO]]] =
    repository.get(id).map(_.map(_.map(converter.toDTO)))

  override def getAll: Task[Either[RepositoryError, List[DTO]]] =
    repository.getAll.map(_.map(_.map(converter.toDTO)))

  override def update(dto: DTO): Task[Either[RepositoryError, Option[DTO]]] =
    for {
      entity <- converter.fromDTO(dto)
      result <- repository.update(entity)
    } yield result.map(_.map(converter.toDTO))
}
