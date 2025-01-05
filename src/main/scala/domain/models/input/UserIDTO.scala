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

final case class CreateUserFullIDTO(
    override val email: String,
    override val password: String,
    override val isAdmin: Boolean
) extends UserIDTOImpl(email, password, isAdmin)

object CreateUserIDTO {
  given JsonDecoder[CreateUserIDTO] = DeriveJsonDecoder.gen[CreateUserIDTO]
}

object GetUserIDTO {
  given JsonDecoder[GetUserIDTO] = DeriveJsonDecoder.gen[GetUserIDTO]
}

object CreateUserFullIDTO {
  given JsonDecoder[CreateUserFullIDTO] =
    DeriveJsonDecoder.gen[CreateUserFullIDTO]
}
