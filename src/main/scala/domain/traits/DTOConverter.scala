package domain.traits

import zio.UIO

trait DTOConverter[Entity <: BaseEntity, DTO <: BaseDTO] {
  def fromDTO(dto: DTO): UIO[Entity]
  def toDTO(entity: Entity): DTO
}

object DTOConverter {
  def apply[Entity <: BaseEntity, DTO <: BaseDTO](implicit
      ev: DTOConverter[Entity, DTO]
  ): DTOConverter[Entity, DTO] = ev
}
