package services

import domain.models.*
import domain.traits.*
import zio.*

import java.util.UUID

final case class UserServiceLive(
    repository: CrudRepository[User],
    converter: DTOConverter[User, UserDTO]
) extends GenericCrudService[User, UserDTO](repository, converter) {

  def changePassword(id: UUID, newPassword: String): Task[Option[UserDTO]] = {
    for {
      maybeUser <- repository.get(id)
      updated <- maybeUser match {
        case Some(user) =>
          val updatedUser = user.copy(password = newPassword)
          repository.update(updatedUser).map(_.map(converter.toDTO))
        case None => ZIO.succeed(None)
      }
    } yield updated
  }
}

object UserServiceLive {
  def layer: ZLayer[
    CrudRepository[User] & DTOConverter[User, UserDTO],
    Throwable,
    CrudService[User, UserDTO]
  ] =
    ZLayer.fromFunction(UserServiceLive.apply)
}
