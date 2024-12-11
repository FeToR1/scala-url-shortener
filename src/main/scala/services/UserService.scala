package services

import domain.models.*
import domain.traits.*
import zio.*

import java.util.UUID

final case class UserService(
    repository: CrudRepository[User],
    converter: DTOConverter[User, UserDTO]
) extends GenericCrudService[User, UserDTO](repository, converter) {

  def changePassword(id: UUID, newPassword: String): Task[UserDTO] = {
    for {
      maybeUser <- repository.get(id)
      user <- ZIO
        .fromOption(maybeUser)
        .orElseFail(new Exception("User not found"))
      updatedUser = user.copy(password = newPassword)
      _ <- repository.update(updatedUser)
    } yield converter.toDTO(updatedUser)
  }
}

object UserService {
  def layer(
      repository: CrudRepository[User],
      converter: DTOConverter[User, UserDTO]
  ): ULayer[CrudService[User, UserDTO]] =
    ZLayer.succeed(UserService(repository, converter))
}
