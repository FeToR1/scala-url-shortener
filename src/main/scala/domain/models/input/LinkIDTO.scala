package domain.models.input

import domain.traits.InputDTO
import zio.json.{DeriveJsonDecoder, JsonDecoder}

import java.time.Instant

final case class CreateLinkIDTO(
    originalUrl: String
) extends InputDTO

final case class GetLinkIDTO(
    shortUrl: String
) extends InputDTO

final case class GetAllLinksIDTO(
    userEmail: String
) extends InputDTO

final case class DeleteLinkIDTO(
    shortUrl: String
) extends InputDTO

object CreateLinkIDTO {
  given JsonDecoder[CreateLinkIDTO] = DeriveJsonDecoder.gen[CreateLinkIDTO]
}
object GetLinkIDTO {
  given JsonDecoder[GetLinkIDTO] = DeriveJsonDecoder.gen[GetLinkIDTO]
}
object GetAllLinksIDTO {
  given JsonDecoder[GetAllLinksIDTO] = DeriveJsonDecoder.gen[GetAllLinksIDTO]
}
object DeleteLinkIDTO {
  given JsonDecoder[DeleteLinkIDTO] = DeriveJsonDecoder.gen[DeleteLinkIDTO]
}
