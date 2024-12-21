package domain.traits

import domain.exceptions.RepositoryError
import zio.*

import java.util.UUID

trait CrudRepository[Entity <: BaseEntity] {
  inline final def identity[A]: A => A = a => a
  def create(entity: Entity): Task[Option[Entity]]
  def update(entity: Entity): Task[Option[Entity]]
  def delete(id: UUID): Task[Option[Boolean]]
  def get(id: UUID): Task[Option[Entity]]
  def getAll: Task[List[Entity]]
}