package domain.models.output

import domain.traits.OutputDTO
import zio.json.{DeriveJsonDecoder, DeriveJsonEncoder, JsonDecoder, JsonEncoder}

import java.util.UUID

final case class TokenODTO(
    token: String
) extends OutputDTO

object TokenODTO {
  given JsonEncoder[TokenODTO] = DeriveJsonEncoder.gen[TokenODTO]
}
  