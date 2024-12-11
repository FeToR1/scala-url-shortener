package services

import domain.traits.*
import zio.*

import java.util.UUID
import scala.language.reflectiveCalls

final case class GenericCrudService[Entity](
    repository: CrudRepository[Entity]
) extends CrudService[Entity] {

  override def create(entity: Entity): Task[UUID] =
    for {
      _ <- repository.create(entity)
    } yield entity match {
      case e: { def id: UUID } => e.id
      case _                   => throw new RuntimeException("Entity must have an id field")
    }

  override def delete(id: UUID): Task[Unit] =
    repository.delete(id)

  override def get(id: UUID): Task[Option[Entity]] =
    repository.get(id)

  override def getAll: Task[List[Entity]] =
    repository.getAll()

  override def update(entity: Entity): Task[Entity] =
    for {
      _ <- repository.update(entity)
    } yield entity
}

object GenericCrudService {
  def layer[Entity: Tag](
      repository: CrudRepository[Entity]
  ): ULayer[GenericCrudService[Entity]] =
    ZLayer.succeed(GenericCrudService(repository))
}
