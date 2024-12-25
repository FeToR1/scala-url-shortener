package domain.traits

import domain.models.*
import zio.*

import java.util.UUID

trait CrudService[Entity <: BaseEntity, DTO <: BaseDTO] {
  def create(dto: DTO): Task[Option[DTO]]
  def delete(key: String): Task[Option[Boolean]]
  def get(key: String): Task[Option[DTO]]
  def getAll: Task[List[DTO]]
  def update(dto: DTO): Task[Option[DTO]]
}

trait LinkService extends CrudService[Link, LinkDTO]

trait UserService extends CrudService[User, UserDTO]
