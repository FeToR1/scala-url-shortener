package domain.models.input

import domain.traits.InputDTO
import zio.json.{DeriveJsonDecoder, JsonDecoder}

final case class RegisterUserIDTO(
    email: String,
    password: String
) extends InputDTO

final case class LoginUserIDTO(
    email: String,
    password: String
) extends InputDTO

object RegisterUserIDTO {
  given JsonDecoder[RegisterUserIDTO] = DeriveJsonDecoder.gen[RegisterUserIDTO]
}

object LoginUserIDTO {
  given JsonDecoder[LoginUserIDTO] = DeriveJsonDecoder.gen[LoginUserIDTO]
}
