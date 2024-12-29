package domain.models.input

import domain.traits.{InputDTO, LinkIDTO}
import zio.json.{DeriveJsonDecoder, JsonDecoder}

import java.time.Instant

final case class CreateLinkIDTO(
    originalUrl: String
) extends LinkIDTO {
  def shortUrl: String = ""
  def userEmail: String = ""
}

final case class GetLinkIDTO(
    shortUrl: String
) extends LinkIDTO {
  def originalUrl: String = ""
  def userEmail: String = ""
}

final case class DeleteLinkIDTO(
    shortUrl: String
) extends LinkIDTO {
  def originalUrl: String = ""
  def userEmail: String = ""
}

object CreateLinkIDTO {
  given JsonDecoder[CreateLinkIDTO] = DeriveJsonDecoder.gen[CreateLinkIDTO]
}
object GetLinkIDTO {
  given JsonDecoder[GetLinkIDTO] = DeriveJsonDecoder.gen[GetLinkIDTO]
}

object DeleteLinkIDTO {
  given JsonDecoder[DeleteLinkIDTO] = DeriveJsonDecoder.gen[DeleteLinkIDTO]
}
