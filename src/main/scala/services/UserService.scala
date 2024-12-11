package services

import domain.models._
import domain.traits._
import repositories._
import zio._

object UserService {
  val layer: URLayer[CrudRepository[User], CrudService[User, UserDTO]] =
    ZLayer.fromFunction { repository =>
      GenericCrudService(repository, UserConverter)
    }
}
