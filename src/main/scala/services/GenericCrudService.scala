package services

import domain.traits._
import zio._

import java.util.UUID

final case class GenericCrudService[Entity <: BaseEntity, DTO <: BaseDTO](
    repository: CrudRepository[Entity],
    converter: DTOConverter[Entity, DTO]
) extends CrudService[Entity, DTO] {

  override def create(dto: DTO): Task[DTO] =
    for {
      entity <- converter.fromDTO(dto)
      createdEntity <- repository.create(entity)
    } yield converter.toDTO(createdEntity)

  override def delete(id: UUID): Task[Unit] =
    repository.delete(id)

  override def get(id: UUID): Task[Option[DTO]] =
    repository.get(id).map(_.map(converter.toDTO))

  override def getAll: Task[List[DTO]] =
    repository.getAll.map(_.map(converter.toDTO))

  override def update(dto: DTO): Task[DTO] =
    for {
      entity <- converter.fromDTO(dto)
      updatedEntity <- repository.update(entity)
    } yield converter.toDTO(updatedEntity)
}

object GenericCrudService {
  def layer[Entity <: BaseEntity, DTO <: BaseDTO](
      repository: CrudRepository[Entity],
      converter: DTOConverter[Entity, DTO]
  ): ULayer[CrudService[Entity, DTO]] =
    ZLayer.succeed(GenericCrudService(repository, converter))
}
