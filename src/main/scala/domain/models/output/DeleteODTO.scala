package domain.models.output

import domain.traits.BaseDTO
import zio.json.{DeriveJsonEncoder, JsonEncoder}

final case class DeleteODTO(
    success: Boolean
) extends BaseDTO

object DeleteODTO {
  given JsonEncoder[DeleteODTO] = DeriveJsonEncoder.gen[DeleteODTO]
}
