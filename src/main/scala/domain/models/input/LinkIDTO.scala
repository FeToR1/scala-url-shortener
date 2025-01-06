package domain.models.input

import domain.traits.LinkIDTOImpl
import domain.utils.Validator
import domain.utils.Validators._
import zio.json.{DeriveJsonDecoder, JsonDecoder}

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

  given Validator[CreateLinkIDTO] with
    def validate(dto: CreateLinkIDTO): List[String] =
      validUrl(dto.originalUrl)
}
object GetLinkIDTO {
  given JsonDecoder[GetLinkIDTO] = DeriveJsonDecoder.gen[GetLinkIDTO]

  given Validator[GetLinkIDTO] with
    def validate(dto: GetLinkIDTO): List[String] =
      validShortUrl(dto.shortUrl)
}

object DeleteLinkIDTO {
  given JsonDecoder[DeleteLinkIDTO] = DeriveJsonDecoder.gen[DeleteLinkIDTO]

  given Validator[DeleteLinkIDTO] with
    def validate(dto: DeleteLinkIDTO): List[String] =
      validShortUrl(dto.shortUrl)
}

