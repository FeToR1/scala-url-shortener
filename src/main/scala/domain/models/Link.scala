package domain.models

import domain.traits.{BaseDTO, BaseEntity, LinkIDTO}
import zio.*
import zio.json.{DeriveJsonDecoder, DeriveJsonEncoder, JsonDecoder, JsonEncoder}

import java.time.Instant

final case class Link(
    userEmail: String,
    originalUrl: String,
    shortUrl: String,
    clicksCount: Int = 0,
    createdAt: Instant = Instant.now
) extends BaseEntity {
  def fromDTO(dto: LinkIDTO): Link =
    Link(dto.userEmail, dto.originalUrl, dto.shortUrl)
}
