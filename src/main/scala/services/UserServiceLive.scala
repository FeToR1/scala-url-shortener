package services

import domain.models.*
import domain.traits.*
import repositories.UserRepositoryLive
import zio.*

final case class UserServiceLive(
    repository: UserRepositoryLive,
    converter: DTOConverter[User, UserDTO]
) extends GenericCrudService[User, UserDTO](repository, converter) {
  def getByEmail(email: String): Task[Option[User]] =
    repository.getByEmail(email)
}

object UserServiceLive {
  def layer: ZLayer[
    UserRepositoryLive & DTOConverter[User, UserDTO],
    Throwable,
    CrudService[User, UserDTO]
  ] =
    ZLayer.fromFunction(UserServiceLive.apply)
}
