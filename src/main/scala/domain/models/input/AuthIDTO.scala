package domain.models.input

import domain.traits.{UserIDTO, UserIDTOImpl}
import zio.json.{DeriveJsonDecoder, JsonDecoder}

final case class RegisterUserIDTO(
    email: String,
    password: String
) extends UserIDTOImpl(email, password)

final case class LoginUserIDTO(
    email: String,
    password: String
) extends UserIDTOImpl(email, password)

object RegisterUserIDTO {
  given JsonDecoder[RegisterUserIDTO] = DeriveJsonDecoder.gen[RegisterUserIDTO]
}

object LoginUserIDTO {
  given JsonDecoder[LoginUserIDTO] = DeriveJsonDecoder.gen[LoginUserIDTO]
}
