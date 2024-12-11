package domain.models

import domain.traits.DTOConverter
import zio.*

import java.util.UUID
import java.time.Instant

final case class User(
    userId: UUID,
    fullName: String,
    email: String,
    password: String,
    createdAt: Instant,
    updatedAt: Instant
)

final case class UserDTO(
    fullName: String,
    email: String,
    password: String
)

object User {
  implicit val userConverter: DTOConverter[User, UserDTO] =
    new DTOConverter[User, UserDTO] {
      override def fromDTO(dto: UserDTO): UIO[User] =
        for {
          now <- ZIO.succeed(Instant.now())
        } yield User(
          UUID.randomUUID(),
          dto.fullName,
          dto.email,
          dto.password,
          now,
          now
        )

      override def toDTO(entity: User): UserDTO =
        UserDTO(
          fullName = entity.fullName,
          email = entity.email,
          password = entity.password
        )
    }
}
