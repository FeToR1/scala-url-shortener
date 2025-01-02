package domain.models.input

import domain.traits.{UserIDTO, UserIDTOImpl}
import zio.json.{DeriveJsonDecoder, JsonDecoder}

final case class RegisterUserIDTO(
    override val email: String,
    override val password: String
) extends UserIDTOImpl(email, password)

final case class LoginUserIDTO(
    override val email: String,
    override val password: String
) extends UserIDTOImpl(email, password)

object RegisterUserIDTO {
  given JsonDecoder[RegisterUserIDTO] = DeriveJsonDecoder.gen[RegisterUserIDTO]
}

object LoginUserIDTO {
  given JsonDecoder[LoginUserIDTO] = DeriveJsonDecoder.gen[LoginUserIDTO]
}
