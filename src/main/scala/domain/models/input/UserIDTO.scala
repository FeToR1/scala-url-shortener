package domain.models.input

import domain.traits.UserIDTOImpl
import zio.json.{DeriveJsonDecoder, JsonDecoder}

final case class CreateUserIDTO(
    override val email: String,
    override val password: String
) extends UserIDTOImpl(email, password)

final case class GetUserIDTO(
    override val email: String
) extends UserIDTOImpl(email)

object CreateUserIDTO {
  given JsonDecoder[CreateUserIDTO] = DeriveJsonDecoder.gen[CreateUserIDTO]
}

object GetUserIDTO {
  given JsonDecoder[GetUserIDTO] = DeriveJsonDecoder.gen[GetUserIDTO]
}
