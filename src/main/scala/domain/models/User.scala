package domain.models

import zio._
import zio.json._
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

  def fromDTO(dto: UserDTO): UIO[User] =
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

  def toDTO(user: User): UserDTO =
    UserDTO(
      fullName = user.fullName,
      email = user.email,
      password = user.password
    )

  implicit val codec: JsonCodec[User] = DeriveJsonCodec.gen[User]
  implicit val dtoCodec: JsonCodec[UserDTO] = DeriveJsonCodec.gen[UserDTO]

}
