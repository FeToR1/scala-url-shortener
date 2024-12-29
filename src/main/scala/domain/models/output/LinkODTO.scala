package domain.models.output

import domain.traits.OutputDTO
import zio.json.{DeriveJsonEncoder, JsonEncoder}

import java.time.Instant

final case class LinkODTO(
    userEmail: String,
    originalUrl: String,
    shortUrl: String,
    createdAt: Instant,
    updatedAt: Instant,
    clicksCount: Int
) extends OutputDTO

final case class LinksListODTO(
    links: List[LinkODTO]
) extends OutputDTO


object LinkODTO {
  given JsonEncoder[LinkODTO] = DeriveJsonEncoder.gen[LinkODTO]
}
object LinksListODTO {
  given JsonEncoder[LinksListODTO] = DeriveJsonEncoder.gen[LinksListODTO]
}