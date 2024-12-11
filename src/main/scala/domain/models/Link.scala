package domain.models

import domain.models._
import domain.traits.{BaseDTO, BaseEntity, DTOConverter}
import zio.*

import java.util.UUID
import java.time.Instant

final case class Link(
    id: UUID,
    userId: UUID,
    originalUrl: String,
    shortUrl: String,
    createdAt: Long,
    updatedAt: Long,
    clicksCount: Int
) extends BaseEntity

final case class LinkDTO(
    userId: UUID,
    originalUrl: String,
    shortUrl: String
) extends BaseDTO

object LinkConverter extends DTOConverter[Link, LinkDTO] {
  override def fromDTO(dto: LinkDTO): UIO[Link] =
    for {
      now <- ZIO.succeed(Instant.now().toEpochMilli)
    } yield Link(
      id = UUID.randomUUID(),
      userId = dto.userId,
      originalUrl = dto.originalUrl,
      shortUrl = dto.shortUrl,
      createdAt = now,
      updatedAt = now,
      clicksCount = 0
    )

  override def toDTO(entity: Link): LinkDTO =
    LinkDTO(entity.userId, entity.originalUrl, entity.shortUrl)
}
