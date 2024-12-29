package domain.models.input

import domain.traits.InputDTO
import zio.json.{DeriveJsonDecoder, JsonDecoder}

import java.time.Instant

final case class CreateUserIDTO(
    email: String,
    password: String
) extends InputDTO

final case class GetUserIDTO(
    email: String
) extends InputDTO

final case class DeleteUserIDTO(
    email: String
) extends InputDTO

object CreateUserIDTO {
  given JsonDecoder[CreateUserIDTO] = DeriveJsonDecoder.gen[CreateUserIDTO]
}

object GetUserIDTO {
  given JsonDecoder[GetUserIDTO] = DeriveJsonDecoder.gen[GetUserIDTO]
}

object DeleteUserIDTO {
  given JsonDecoder[DeleteUserIDTO] = DeriveJsonDecoder.gen[DeleteUserIDTO]
}
