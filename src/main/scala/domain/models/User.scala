package domain.models

import domain.traits.{BaseDTO, BaseEntity, DTOConverter}
import zio.*

import java.util.UUID
import java.time.Instant

final case class User(
    userId: UUID,
    email: String,
    password: String,
    createdAt: Instant,
    updatedAt: Instant
) extends BaseEntity

final case class UserDTO(
    email: String,
    password: String
) extends BaseDTO

object UserConverter extends DTOConverter[User, UserDTO] {
  val layer: ULayer[DTOConverter[User, UserDTO]] = ZLayer.succeed(UserConverter)

  override def fromDTO(dto: UserDTO): UIO[User] =
    for {
      now <- ZIO.succeed(Instant.now())
    } yield User(
      userId = UUID.randomUUID(),
      email = dto.email,
      password = dto.password,
      createdAt = now,
      updatedAt = now
    )

  override def toDTO(entity: User): UserDTO =
    UserDTO(entity.email, entity.password)
}
