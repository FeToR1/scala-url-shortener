package domain.traits

import domain.models.*
import zio.*

import java.util.UUID

trait CrudRepository[Entity <: BaseEntity] {
  def create(entity: Entity): Task[Entity]
  def delete(id: UUID): Task[Unit]
  def get(id: UUID): Task[Option[Entity]]
  def getAll: Task[List[Entity]]
  def update(entity: Entity): Task[Entity]
}

