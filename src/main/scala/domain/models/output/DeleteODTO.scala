package domain.models.output

import zio.schema.{DeriveSchema, Schema}
import zio.json.{DeriveJsonEncoder, JsonEncoder}
import domain.traits.OutputDTO

final case class DeleteODTO(
    success: Boolean
) extends OutputDTO

object DeleteODTO {
  given JsonEncoder[DeleteODTO] = DeriveJsonEncoder.gen[DeleteODTO]
  given Schema[DeleteODTO] = DeriveSchema.gen[DeleteODTO]
}
