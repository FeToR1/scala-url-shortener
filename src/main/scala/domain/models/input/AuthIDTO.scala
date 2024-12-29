package domain.models.input

import domain.traits.UserIDTO
import zio.json.{DeriveJsonDecoder, JsonDecoder}

final case class RegisterUserIDTO(
    email: String,
    password: String
) extends UserIDTO

final case class LoginUserIDTO(
    email: String,
    password: String
) extends UserIDTO

object RegisterUserIDTO {
  given JsonDecoder[RegisterUserIDTO] = DeriveJsonDecoder.gen[RegisterUserIDTO]
}

object LoginUserIDTO {
  given JsonDecoder[LoginUserIDTO] = DeriveJsonDecoder.gen[LoginUserIDTO]
}
