package domain.traits

import domain.exceptions.RepositoryError
import zio.*

import java.util.UUID

trait CrudRepository[Entity <: BaseEntity] {
//  inline final def identity[A]: A => A = a => a я что-то поменял и теперь не ломается, потом перепроверю
  def create(entity: Entity): Task[Either[RepositoryError, Option[Entity]]]
  def update(entity: Entity): Task[Either[RepositoryError, Option[Entity]]]
  def delete(id: UUID): Task[Either[RepositoryError, Option[Unit]]]
  def get(id: UUID): Task[Either[RepositoryError, Option[Entity]]]
  def getAll: Task[Either[RepositoryError, List[Entity]]]
}
