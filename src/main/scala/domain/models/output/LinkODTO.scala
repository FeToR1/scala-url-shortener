package domain.models.output

import domain.models.Link
import domain.traits.OutputDTO
import zio.json.{DeriveJsonEncoder, JsonEncoder}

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
  def toDTO(link: Link): LinkODTO = LinkODTO(
    link.userEmail,
    link.originalUrl,
    link.shortUrl,
    link.createdAt,
    link.clicksCount
  )
}
object LinksListODTO {
  given JsonEncoder[LinksListODTO] = DeriveJsonEncoder.gen[LinksListODTO]
  def toDTO(links: List[Link]): LinksListODTO = LinksListODTO(
    links.map(LinkODTO.toDTO)
  )
}

object OriginalUrlODTO {
  given JsonEncoder[OriginalUrlODTO] = DeriveJsonEncoder.gen[OriginalUrlODTO]
  def toDTO(link: Link): OriginalUrlODTO = OriginalUrlODTO(link.originalUrl)
}
