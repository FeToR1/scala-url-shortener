package domain.models.output

import zio.schema.{DeriveSchema, Schema}
import zio.json.{DeriveJsonEncoder, JsonEncoder}
import domain.models.Link
import domain.traits.OutputDTO
import java.time.Instant

final case class LinkODTO(
    userEmail: String,
    originalUrl: String,
    shortUrl: String,
    createdAt: Instant,
    clicksCount: Int
) extends OutputDTO

final case class OriginalUrlODTO(
    originalUrl: String
) extends OutputDTO

final case class LinksListODTO(
    links: List[LinkODTO]
) extends OutputDTO

object LinkODTO {
  given JsonEncoder[LinkODTO] = DeriveJsonEncoder.gen[LinkODTO]
  given Schema[LinkODTO] = DeriveSchema.gen[LinkODTO]

  def fromEntity(link: Link): LinkODTO = LinkODTO(
    link.userEmail,
    link.originalUrl,
    link.shortUrl,
    link.createdAt,
    link.clicksCount
  )
}

object LinksListODTO {
  given JsonEncoder[LinksListODTO] = DeriveJsonEncoder.gen[LinksListODTO]
  given Schema[LinksListODTO] = DeriveSchema.gen[LinksListODTO]

  def fromEntity(links: List[Link]): LinksListODTO = LinksListODTO(
    links.map(LinkODTO.fromEntity)
  )
}

object OriginalUrlODTO {
  given JsonEncoder[OriginalUrlODTO] = DeriveJsonEncoder.gen[OriginalUrlODTO]
  given Schema[OriginalUrlODTO] = DeriveSchema.gen[OriginalUrlODTO]

  def fromEntity(link: Link): OriginalUrlODTO = OriginalUrlODTO(
    link.originalUrl
  )
}
