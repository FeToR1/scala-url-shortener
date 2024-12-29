package domain.models.output

import domain.traits.BaseDTO
import zio.json.{DeriveJsonEncoder, JsonEncoder}

import java.time.Instant

final case class LinkODTO(
    userEmail: String,
    originalUrl: String,
    shortUrl: String,
    createdAt: Instant,
    updatedAt: Instant,
    clicksCount: Int
) extends BaseDTO

final case class LinksListODTO(
    links: List[LinkODTO]
) extends BaseDTO


object LinkODTO {
  given JsonEncoder[LinkODTO] = DeriveJsonEncoder.gen[LinkODTO]
}
object LinksListODTO {
  given JsonEncoder[LinksListODTO] = DeriveJsonEncoder.gen[LinksListODTO]
}