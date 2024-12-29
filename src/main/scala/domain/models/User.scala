package domain.models

import domain.traits.*
import zio.*

import java.time.Instant

final case class User(
    email: String,
    password: String,
    createdAt: Instant = Instant.now
) extends BaseEntity {
  def fromDTO(dto: UserIDTO): User =
    User(dto.email, dto.password)
}
