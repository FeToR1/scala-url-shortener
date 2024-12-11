package domain.models

import zio._
import zio.json._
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

  def fromDTO(dto: LinkDTO): UIO[Link] =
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

  def toDTO(link: Link): LinkDTO =
    LinkDTO(
      userId = link.userId,
      originalUrl = link.originalUrl,
      shortUrl = link.shortUrl
    )

  implicit val codec: JsonCodec[Link] = DeriveJsonCodec.gen[Link]
  implicit val dtoCodec: JsonCodec[LinkDTO] = DeriveJsonCodec.gen[LinkDTO]
}
