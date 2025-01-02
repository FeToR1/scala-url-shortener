package domain.models.input

import domain.traits.{UserIDTO, UserIDTOImpl}
import zio.json.{DeriveJsonDecoder, JsonDecoder}

import java.time.Instant

final case class CreateUserIDTO(
    email: String,
    password: String
) extends UserIDTOImpl(email, password)

final case class GetUserIDTO(
    email: String
) extends UserIDTOImpl(email)

object CreateUserIDTO {
  given JsonDecoder[CreateUserIDTO] = DeriveJsonDecoder.gen[CreateUserIDTO]
}

object GetUserIDTO {
  given JsonDecoder[GetUserIDTO] = DeriveJsonDecoder.gen[GetUserIDTO]
}
