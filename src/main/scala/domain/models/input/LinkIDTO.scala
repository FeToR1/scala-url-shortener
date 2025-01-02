package domain.models.input

import domain.traits.{InputDTO, LinkIDTO, LinkIDTOImpl}
import zio.json.{DeriveJsonDecoder, JsonDecoder}

import java.time.Instant

final case class CreateLinkIDTO(
    override val originalUrl: String
) extends LinkIDTOImpl(originalUrl)

final case class GetLinkIDTO(
    override val shortUrl: String
) extends LinkIDTOImpl(shortUrl)

final case class DeleteLinkIDTO(
    override val shortUrl: String
) extends LinkIDTOImpl(shortUrl)

object CreateLinkIDTO {
  given JsonDecoder[CreateLinkIDTO] = DeriveJsonDecoder.gen[CreateLinkIDTO]
}
object GetLinkIDTO {
  given JsonDecoder[GetLinkIDTO] = DeriveJsonDecoder.gen[GetLinkIDTO]
}

object DeleteLinkIDTO {
  given JsonDecoder[DeleteLinkIDTO] = DeriveJsonDecoder.gen[DeleteLinkIDTO]
}
