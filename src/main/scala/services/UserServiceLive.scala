package services

import domain.models.*
import domain.traits.*
import repositories.UserRepositoryLive
import zio.*

import java.util.UUID

final case class UserServiceLive(
    repository: UserRepository,
    converter: DTOConverter[User, UserDTO]
) extends UserService {
  def create(dto: UserDTO): Task[Option[UserDTO]] =
    for {
      entity <- converter.fromDTO(dto)
      result <- repository.create(entity)
    } yield result.map(converter.toDTO)

  def delete(id: UUID): Task[Option[Boolean]] =
    repository.delete(id)

  def get(id: UUID): Task[Option[UserDTO]] =
    repository.get(id).map(_.map(converter.toDTO))

  def getAll: Task[List[UserDTO]] =
    repository.getAll.map(_.map(converter.toDTO))

  def update(dto: UserDTO): Task[Option[UserDTO]] =
    for {
      entity <- converter.fromDTO(dto)
      result <- repository.update(entity)
    } yield result.map(converter.toDTO)
    
  def getByEmail(email: String): Task[Option[UserDTO]] =
    repository.getByEmail(email).map(_.map(converter.toDTO))
}

object UserServiceLive {
  val layer: ZLayer[UserRepository, Nothing, UserServiceLive] = ZLayer.fromFunction((repository: UserRepository) =>
    UserServiceLive(repository, UserConverter)
  )
}
