package services

import domain.exceptions.RepositoryError
import domain.traits.*
import zio.*

import java.util.UUID

class GenericCrudService[Entity <: BaseEntity, DTO <: BaseDTO](
    repository: CrudRepository[Entity],
    converter: DTOConverter[Entity, DTO]
) extends CrudService[Entity, DTO] {

  override def create(dto: DTO): Task[ Option[DTO]] =
    for {
      entity <- converter.fromDTO(dto)
      result <- repository.create(entity)
    } yield result.map(converter.toDTO)

  override def delete(id: UUID): Task[ Option[Unit] ]=
    repository.delete(id)

  override def get(id: UUID): Task[ Option[DTO]] =
    repository.get(id).map(_.map(converter.toDTO))

  override def getAll: Task[ List[DTO]] =
    repository.getAll.map(_.map(converter.toDTO))

  override def update(dto: DTO): Task[ Option[DTO]] =
    for {
      entity <- converter.fromDTO(dto)
      result <- repository.update(entity)
    } yield result.map(converter.toDTO)
}
