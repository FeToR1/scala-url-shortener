package domain.models.input

import domain.models.UserDTO
import domain.traits.BaseDTO
import zio.json.{DeriveJsonDecoder, DeriveJsonEncoder, JsonDecoder, JsonEncoder}

import java.util.UUID

final case class RegisterDTO(
    email: String,
    password: String
) extends BaseDTO {
  def toUserDTO: UserDTO = UserDTO(UUID.randomUUID(), email, password)
}

object RegisterDTO {
  implicit val registerDTODecoder: JsonDecoder[RegisterDTO] =
    DeriveJsonDecoder.gen[RegisterDTO]
}

final case class LoginDTO(
    email: String,
    password: String
) extends BaseDTO

object LoginDTO {
  implicit val loginDTODecoder: JsonDecoder[LoginDTO] =
    DeriveJsonDecoder.gen[LoginDTO]
}
