package services

import domain.models.*
import domain.models.input.{CreateUserIDTO, GetUserIDTO}
import domain.models.output.{DeleteODTO, UserFullODTO, UserODTO, UsersListODTO}
import domain.traits.*
import zio.*

final case class UserServiceLive(
    repository: UserRepository
) extends UserService {

  // Создание нового пользователя
  override def create(dto: CreateUserIDTO): Task[Option[UserODTO]] =
    for {
      user = User.fromDTO(dto)
      createdUserOpt <- repository.create(user)
    } yield createdUserOpt.map(UserODTO.toDTO)

  override def deleteWithEmail(email: String): Task[Option[DeleteODTO]] =
    for {
      deletedOpt <- repository.delete(email)
    } yield deletedOpt.map(DeleteODTO.apply)

  override def getWithEmail(email: String): Task[Option[UserODTO]] =
    for {
      userOpt <- repository.get(email)
    } yield userOpt.map(UserODTO.toDTO)

  override def get(dto: GetUserIDTO): Task[Option[UserFullODTO]] =
    for {
      userOpt <- repository.get(dto.email)
    } yield userOpt.map(UserFullODTO.toDTO)

  override def getAll: Task[UsersListODTO] =
    for {
      users <- repository.getAll
    } yield UsersListODTO.toDTO(users)
}

object UserServiceLive {
  val layer: ZLayer[UserRepository, Nothing, UserService] =
    ZLayer.fromFunction(UserServiceLive.apply)
}
