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
  
}

object UserServiceLive {
  def layer: ZLayer[
    CrudRepository[User] & DTOConverter[User, UserDTO],
    Throwable,
    CrudService[User, UserDTO]
  ] =
    ZLayer.fromFunction(UserServiceLive.apply)
}
