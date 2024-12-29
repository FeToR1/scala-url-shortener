package domain.models.input

import domain.traits.BaseDTO
import zio.json.{DeriveJsonDecoder, JsonDecoder}

final case class RegisterUserIDTO(
    email: String,
    password: String
) extends BaseDTO

final case class LoginUserIDTO(
    email: String,
    password: String
) extends BaseDTO

object RegisterUserIDTO {
  given JsonDecoder[RegisterUserIDTO] = DeriveJsonDecoder.gen[RegisterUserIDTO]
}

object LoginUserIDTO {
  given JsonDecoder[LoginUserIDTO] = DeriveJsonDecoder.gen[LoginUserIDTO]
}
