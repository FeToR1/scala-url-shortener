package domain.models.output

import domain.traits.BaseDTO
import zio.json.{DeriveJsonDecoder, DeriveJsonEncoder, JsonDecoder, JsonEncoder}

import java.util.UUID

final case class TokenDTO(
    token: String
) extends BaseDTO

object TokenDTO {
  implicit val tokenDTODecoder: JsonDecoder[TokenDTO] =
    DeriveJsonDecoder.gen[TokenDTO]
}
