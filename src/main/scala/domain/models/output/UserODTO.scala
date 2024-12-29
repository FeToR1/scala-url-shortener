package domain.models.output

import domain.traits.OutputDTO
import zio.json.{DeriveJsonEncoder, JsonEncoder}

import java.time.Instant

final case class UserODTO(
    email: String,
    createdAt: Instant
) extends OutputDTO

final case class UsersListODTO(
    users: List[UserODTO]
) extends OutputDTO

final case class UserFullODTO(
    email: String,
    password: String,
    createdAt: Instant
) extends OutputDTO

object UserODTO {
  given JsonEncoder[UserODTO] = DeriveJsonEncoder.gen[UserODTO]
  def toDTO(email: String, createdAt: Instant): UserODTO =
    UserODTO(email, createdAt)
}
object UsersListODTO {
  given JsonEncoder[UsersListODTO] = DeriveJsonEncoder.gen[UsersListODTO]
  def toDTO(users: List[UserODTO]): UsersListODTO = UsersListODTO(users)
}

object UserFullODTO {
  def toDTO(email: String, password: String, createdAt: Instant): UserFullODTO =
    UserFullODTO(email, password, createdAt)
}
