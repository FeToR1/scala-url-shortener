package domain.models

import domain.traits.{BaseDTO, BaseEntity, DTOConverter}
import zio.*

import java.util.UUID
import java.time.Instant

final case class User(
    userId: UUID,
    fullName: String,
    email: String,
    password: String,
    createdAt: Long,
    updatedAt: Long
) extends BaseEntity

final case class UserDTO(
    fullName: String,
    email: String,
    password: String
) extends BaseDTO

object UserConverter extends DTOConverter[User, UserDTO] {
  val layer: ULayer[DTOConverter[User, UserDTO]] = ZLayer.succeed(UserConverter)
  override def fromDTO(dto: UserDTO): UIO[User] =
    for {
      now <- ZIO.succeed(Instant.now().toEpochMilli)
    } yield User(
      userId = UUID.randomUUID(),
      fullName = dto.fullName,
      email = dto.email,
      password = dto.password,
      createdAt = now,
      updatedAt = now
    )

  override def toDTO(entity: User): UserDTO =
    UserDTO(entity.fullName, entity.email, entity.password)
}
