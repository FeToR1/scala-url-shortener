package domain.models.output

import domain.traits.OutputDTO
import zio.json.{DeriveJsonEncoder, JsonEncoder}

final case class DeleteODTO(
    success: Boolean
) extends OutputDTO

object DeleteODTO {
  given JsonEncoder[DeleteODTO] = DeriveJsonEncoder.gen[DeleteODTO]
}
