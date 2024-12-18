package domain.traits

import zio.json.JsonEncoder

trait BaseEntity
trait BaseDTO

extension [A <: BaseDTO](dto: A)
  def toJson(implicit encoder: JsonEncoder[A]): String =
    encoder.encodeJson(dto, None).toString