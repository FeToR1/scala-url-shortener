package domain.models

import domain.traits.*
import zio.*

import java.time.Instant

final case class User(
    email: String,
    password: String,
    createdAt: Instant = Instant.now,
    isAdmin: Boolean = false
) extends BaseEntity

object User {
  def fromDTO(dto: UserIDTOImpl): User =
    User(dto.email, dto.password)
}
