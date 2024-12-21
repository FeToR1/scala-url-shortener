package domain.models

import domain.traits.{BaseDTO, BaseEntity, DTOConverter}
import zio.*
import zio.json.{DeriveJsonDecoder, DeriveJsonEncoder, JsonDecoder, JsonEncoder}

import java.util.UUID
import java.time.Instant

final case class Link(
    linkId: UUID,
    userId: UUID,
    originalUrl: String,
    shortUrl: String,
    createdAt: Instant,
    updatedAt: Instant,
    clicksCount: Int
) extends BaseEntity

final case class LinkDTO(
    linkId: UUID,
    userId: UUID,
    originalUrl: String,
    shortUrl: String
) extends BaseDTO

object LinkDTO {
  implicit val linkDTODecoder: JsonDecoder[LinkDTO] =
    DeriveJsonDecoder.gen[LinkDTO]
  implicit val linkDTOEncoder: JsonEncoder[LinkDTO] =
    DeriveJsonEncoder.gen[LinkDTO]
  implicit val linkConverter: DTOConverter[Link, LinkDTO] = LinkConverter
}

object LinkConverter extends DTOConverter[Link, LinkDTO] {
  val layer: ULayer[DTOConverter[Link, LinkDTO]] = ZLayer.succeed(LinkConverter)

  override def fromDTO(dto: LinkDTO): UIO[Link] =
    for {
      now <- ZIO.succeed(Instant.now())
    } yield Link(
      linkId = UUID.randomUUID(),
      userId = dto.userId,
      originalUrl = dto.originalUrl,
      shortUrl = dto.shortUrl,
      createdAt = now,
      updatedAt = now,
      clicksCount = 0
    )

  override def toDTO(entity: Link): LinkDTO =
    LinkDTO(entity.linkId, entity.userId, entity.originalUrl, entity.shortUrl)
}
