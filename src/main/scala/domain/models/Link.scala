package domain.models

import domain.traits.DTOConverter
import zio.*

import java.util.UUID
import java.time.Instant

final case class Link(
    id: UUID,
    userId: UUID,
    originalUrl: String,
    shortUrl: String,
    createdAt: Instant,
    updatedAt: Instant,
    clicksCount: Int
)

final case class LinkDTO(
    userId: UUID,
    originalUrl: String,
    shortUrl: String
)

object Link {
  implicit val linkConverter: DTOConverter[Link, LinkDTO] =
    new DTOConverter[Link, LinkDTO] {
      override def fromDTO(dto: LinkDTO): UIO[Link] =
        for {
          now <- ZIO.succeed(Instant.now())
        } yield Link(
          UUID.randomUUID(),
          dto.userId,
          dto.originalUrl,
          dto.shortUrl,
          now,
          now,
          0
        )

      override def toDTO(entity: Link): LinkDTO =
        LinkDTO(
          userId = entity.userId,
          originalUrl = entity.originalUrl,
          shortUrl = entity.shortUrl
        )
    }
}
