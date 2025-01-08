package services

import domain.models.*
import domain.models.input.{CreateUserFullIDTO, CreateUserIDTO, GetUserIDTO}
import domain.models.output.{DeleteODTO, UserFullODTO, UserODTO, UsersListODTO}
import domain.traits.*
import domain.utils.PasswordEncoder
import zio.*

final case class UserServiceLive(
    repository: UserRepository,
    passwordEncoder: PasswordEncoder
) extends UserService {

  override def createUser(dto: CreateUserIDTO): Task[Option[UserODTO]] =
    for {
      userOpt <- repository.create(User.fromDTO(dto))
    } yield userOpt.map(UserODTO.fromEntity)

  override def deleteUserByEmail(email: String): Task[Option[DeleteODTO]] =
    repository.delete(email).map {
      case Some(boolean) => Some(DeleteODTO(boolean))
      case _             => None
    }

  override def getUserByEmail(email: String): Task[Option[UserODTO]] =
    for {
      userOpt <- repository.get(email)
    } yield userOpt.map(UserODTO.fromEntity)

  override def getUserDetails(dto: GetUserIDTO): Task[Option[UserFullODTO]] =
    for {
      userOpt <- repository.get(dto.email)
    } yield userOpt.map(UserFullODTO.fromEntity)

  override def getAllUsers: Task[UsersListODTO] =
    repository.getAll.map(users =>
      UsersListODTO(users.map(UserFullODTO.fromEntity))
    )

  override def createUserDetails(
      dto: CreateUserFullIDTO
  ): Task[Option[UserFullODTO]] =
    for {
      hashedPassword <- ZIO.attempt(passwordEncoder.encode(dto.password))
      userOpt <- repository.create(
        User.fromDTO(dto.copy(password = hashedPassword))
      )
    } yield userOpt.map(UserFullODTO.fromEntity)
}

object UserServiceLive {
  val layer
      : ZLayer[UserRepository & PasswordEncoder, Nothing, UserServiceLive] =
    ZLayer.fromFunction(UserServiceLive.apply)
}
