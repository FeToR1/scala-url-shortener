package domain.traits

import zio._
import java.util.UUID
import domain.exceptions.RepositoryError

trait CrudService[Entity <: BaseEntity, DTO <: BaseDTO] {
  def create(dto: DTO): Task[Either[RepositoryError, Option[DTO]]]
  def delete(id: UUID): Task[Either[RepositoryError, Option[Unit]]]
  def get(id: UUID): Task[Either[RepositoryError, Option[DTO]]]
  def getAll: Task[Either[RepositoryError, List[DTO]]]
  def update(dto: DTO): Task[Either[RepositoryError, Option[DTO]]]
}
