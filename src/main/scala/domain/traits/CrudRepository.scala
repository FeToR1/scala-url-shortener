package domain.traits

import domain.models.{Link, User}
import zio.*

trait CrudRepository[Entity <: BaseEntity] {
  inline final def identity[A]: A => A = a => a
  def create(entity: Entity): Task[Option[Entity]]
  def delete(id: String): Task[Option[Boolean]]
  def get(id: String): Task[Option[Entity]]
  def getAll: Task[List[Entity]]
}

trait UserRepository extends CrudRepository[User]

trait LinkRepository extends CrudRepository[Link] {
  def getAndIncrementClickCount(shortUrl: String): Task[Option[Link]]
  def getAllByUserEmail(email: String): Task[List[Link]]
  def getByShortUrlAndUserEmail(
      shortUrl: String,
      email: String
  ): Task[Option[Link]]
  def deleteByShortUrlAndUserEmail(
      shortUrl: String,
      email: String
  ): Task[Option[Boolean]]
}
