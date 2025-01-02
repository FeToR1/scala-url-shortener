package services

import domain.models.*
import domain.models.input.{CreateUserIDTO, GetUserIDTO}
import domain.models.output.{DeleteODTO, UserFullODTO, UserODTO, UsersListODTO}
import domain.traits.*
import zio.*

final case class UserServiceLive(
    repository: UserRepository
) extends UserService {

  override def createUser(dto: CreateUserIDTO): Task[Option[UserODTO]] =
    for {
      userOpt <- repository.create(User.fromDTO(dto))
    } yield userOpt.map(UserODTO.toDTO)

  override def deleteUserByEmail(email: String): Task[Option[DeleteODTO]] =
    repository.delete(email).map {
      case Some(boolean) => Some(DeleteODTO(boolean))
      case _             => None
    }

  override def getUserByEmail(email: String): Task[Option[UserODTO]] =
    for {
      userOpt <- repository.get(email)
    } yield userOpt.map(UserODTO.toDTO)

  override def getUserDetails(dto: GetUserIDTO): Task[Option[UserFullODTO]] =
    for {
      userOpt <- repository.get(dto.email)
    } yield userOpt.map(UserFullODTO.toDTO)

  override def getAllUsers: Task[UsersListODTO] =
    repository.getAll.map(users => UsersListODTO(users.map(UserODTO.toDTO)))
}

object UserServiceLive {
  val layer: ZLayer[UserRepository, Nothing, UserServiceLive] =
    ZLayer.fromFunction(UserServiceLive.apply)
}

