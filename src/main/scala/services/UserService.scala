package services

import domain.models.*
import domain.traits.CrudService
import zio._
import repositories._


type UserService = CrudService[User]
object UserService {
  val layer: URLayer[UserRepository, UserService] =
    ZLayer.fromFunction(new GenericCrudService[User](_))
}
