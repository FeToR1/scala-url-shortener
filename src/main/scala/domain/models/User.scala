package domain.models

import domain.traits.{BaseDTO, BaseEntity, DTOConverter}
import zio.*
import zio.json.{DeriveJsonDecoder, DeriveJsonEncoder, JsonDecoder, JsonEncoder}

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
    userId: UUID,
    email: String,
    password: String
) extends BaseDTO

object UserDTO {
  implicit val UserDTODecoder: JsonDecoder[UserDTO] =
    DeriveJsonDecoder.gen[UserDTO]
  implicit val UserDTOEncoder: JsonEncoder[UserDTO] =
    DeriveJsonEncoder.gen[UserDTO]
  implicit val linkConverter: DTOConverter[User, UserDTO] = UserConverter
}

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
    UserDTO(entity.userId, entity.email, entity.password)
}
