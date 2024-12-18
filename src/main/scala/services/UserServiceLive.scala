package services

import domain.exceptions.RepositoryError
import domain.models.*
import domain.traits.*
import zio.*

import java.util.UUID

final case class UserServiceLive(
    repository: CrudRepository[User],
    converter: DTOConverter[User, UserDTO]
) extends GenericCrudService[User, UserDTO](repository, converter) {

  def changePassword(
      id: UUID,
      newPassword: String
  ): Task[Either[RepositoryError, Option[UserDTO]]] = {
    for {
      maybeUserOrError <- repository.get(id)
      updated <- maybeUserOrError match {
        case Right(Some(user)) =>
          val updatedUser = user.copy(password = newPassword)
          repository.update(updatedUser).map(_.map(_.map(converter.toDTO)))
        case Right(None) =>
          ZIO.succeed(Right(None))
        case Left(error) =>
          ZIO.succeed(Left(error))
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
