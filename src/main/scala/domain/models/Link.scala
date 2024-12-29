package domain.models

import domain.traits.{BaseDTO, BaseEntity, DTOConverter}
import zio.*
import zio.json.{DeriveJsonDecoder, DeriveJsonEncoder, JsonDecoder, JsonEncoder}

import java.time.Instant

final case class Link(
    userEmail: String,
    originalUrl: String,
    shortUrl: String,
    createdAt: Instant,
    updatedAt: Instant,
    clicksCount: Int
) extends BaseEntity 
