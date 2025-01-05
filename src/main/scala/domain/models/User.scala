package domain.models

import domain.traits.*

import java.time.Instant

final case class User(
    email: String,
    password: String,
    createdAt: Instant = Instant.now,
    isAdmin: Boolean
) extends BaseEntity

object User {
  def fromDTO(dto: UserIDTOImpl): User =
    User(email = dto.email, password = dto.password, isAdmin = dto.isAdmin)
}
