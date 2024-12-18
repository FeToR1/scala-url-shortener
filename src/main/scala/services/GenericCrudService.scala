package services

import domain.traits._
import zio._

import java.util.UUID

class GenericCrudService[Entity <: BaseEntity, DTO <: BaseDTO](
    repository: CrudRepository[Entity],
    converter: DTOConverter[Entity, DTO]
) extends CrudService[Entity, DTO] {

  override def create(dto: DTO): Task[Option[DTO]] =
    for {
      entity <- converter.fromDTO(dto)
      createdEntity <- repository.create(entity) 
    } yield createdEntity.map(converter.toDTO)

  override def delete(id: UUID): Task[Option[Unit]] =
    repository.delete(id) 

  override def get(id: UUID): Task[Option[DTO]] =
    repository.get(id).map(_.map(converter.toDTO)) 

  override def getAll: Task[List[DTO]] =
    repository.getAll.map(_.map(converter.toDTO)) 

  override def update(dto: DTO): Task[Option[DTO]] =
    for {
      entity <- converter.fromDTO(dto)
      updatedEntity <- repository.update(entity) 
    } yield updatedEntity.map(converter.toDTO)
}
