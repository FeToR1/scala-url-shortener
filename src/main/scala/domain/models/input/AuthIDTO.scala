package domain.models.input

import domain.traits.UserIDTOImpl
import domain.utils.Validator
import domain.utils.Validators._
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

  given Validator[RegisterUserIDTO] with
    def validate(dto: RegisterUserIDTO): List[String] =
      validEmail(dto.email) ++ validPassword(dto.password)

}

object LoginUserIDTO {
  given JsonDecoder[LoginUserIDTO] = DeriveJsonDecoder.gen[LoginUserIDTO]

  given Validator[LoginUserIDTO] with
    def validate(dto: LoginUserIDTO): List[String] =
      validEmail(dto.email) ++ validPassword(dto.password)

}


