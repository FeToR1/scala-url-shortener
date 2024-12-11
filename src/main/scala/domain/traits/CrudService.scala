package domain.traits

import zio._
import java.util.UUID

trait CrudService[Entity <: BaseEntity, DTO <: BaseDTO] {
  def create(dto: DTO): Task[DTO]
  def delete(id: UUID): Task[Unit]
  def get(id: UUID): Task[Option[DTO]]
  def getAll: Task[List[DTO]]
  def update(dto: DTO): Task[DTO]
}
