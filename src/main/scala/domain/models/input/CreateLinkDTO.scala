package domain.models.input

import domain.models.LinkDTO
import domain.traits.BaseDTO
import domain.utils.ShortLinkGenerator
import zio.json.{DeriveJsonDecoder, JsonDecoder}

import java.util.UUID

final case class CreateLinkDTO(
    originalUrl: String
) extends BaseDTO {
  def toLinkDTO(userId: UUID): LinkDTO =
    LinkDTO(
      userId = userId,
      linkId = UUID.randomUUID(),
      originalUrl = originalUrl,
      shortUrl = ShortLinkGenerator.generateShortUrl(originalUrl)
    )
}

object CreateLinkDTO {
  implicit val registerDTODecoder: JsonDecoder[CreateLinkDTO] =
    DeriveJsonDecoder.gen[CreateLinkDTO]
}
