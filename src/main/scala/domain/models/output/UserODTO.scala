package domain.models.output

import domain.traits.OutputDTO
import zio.json.{DeriveJsonEncoder, JsonEncoder}

import java.time.Instant

final case class UserODTO(
    email: String,
    createdAt: Instant,
    updatedAt: Instant
) extends OutputDTO


final case class UsersListODTO(
    users: List[UserODTO]
) extends OutputDTO


object UserODTO {
  given JsonEncoder[UserODTO] = DeriveJsonEncoder.gen[UserODTO]
}
object UsersListODTO {
  given JsonEncoder[UsersListODTO] = DeriveJsonEncoder.gen[UsersListODTO]
}