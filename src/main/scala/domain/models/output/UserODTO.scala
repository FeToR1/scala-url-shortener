package domain.models.output

import zio.schema.{DeriveSchema, Schema}
import zio.json.{DeriveJsonEncoder, JsonEncoder}
import domain.models.User
import domain.traits.OutputDTO
import java.time.Instant

final case class UserODTO(
    email: String,
    createdAt: Instant
) extends OutputDTO

final case class UsersListODTO(
    users: List[UserFullODTO]
) extends OutputDTO

final case class UserFullODTO(
    email: String,
    password: String,
    createdAt: Instant,
    isAdmin: Boolean
) extends OutputDTO

object UserODTO {
  given JsonEncoder[UserODTO] = DeriveJsonEncoder.gen[UserODTO]
  given Schema[UserODTO] = DeriveSchema.gen[UserODTO]

  def fromEntity(user: User): UserODTO = UserODTO(user.email, user.createdAt)
}

object UsersListODTO {
  given JsonEncoder[UsersListODTO] = DeriveJsonEncoder.gen[UsersListODTO]
  given Schema[UsersListODTO] = DeriveSchema.gen[UsersListODTO]

  def fromEntity(users: List[User]): UsersListODTO = UsersListODTO(
    users.map(UserFullODTO.fromEntity)
  )
}

object UserFullODTO {
  given JsonEncoder[UserFullODTO] = DeriveJsonEncoder.gen[UserFullODTO]
  given Schema[UserFullODTO] = DeriveSchema.gen[UserFullODTO]

  def fromEntity(user: User): UserFullODTO =
    UserFullODTO(user.email, user.password, user.createdAt, user.isAdmin)
}
