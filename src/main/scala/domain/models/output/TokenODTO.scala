package domain.models.output

import domain.traits.OutputDTO
import zio.schema.{Schema, DeriveSchema}
import zio.json.{DeriveJsonEncoder, JsonEncoder}

final case class TokenODTO(
    token: String
) extends OutputDTO

object TokenODTO {
  given JsonEncoder[TokenODTO] = DeriveJsonEncoder.gen[TokenODTO]
  given Schema[TokenODTO] = DeriveSchema.gen[TokenODTO]
}
 