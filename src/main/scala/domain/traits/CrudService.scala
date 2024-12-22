package domain.traits

import zio._
import java.util.UUID

trait CrudService[Entity <: BaseEntity, DTO <: BaseDTO] {
  def create(dto: DTO): Task[Option[DTO]]
  def delete(id: UUID): Task[Option[Boolean]]
  def get(id: UUID): Task[Option[DTO]]
  def getAll: Task[List[DTO]]
  def update(dto: DTO): Task[ Option[DTO]]
}
