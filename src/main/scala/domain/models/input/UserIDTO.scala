package domain.models.input
import domain.traits.UserIDTOImpl
import zio.schema.{DeriveSchema, Schema}
import zio.json.{DeriveJsonDecoder, JsonDecoder}
import domain.utils.Validator
import domain.utils.Validators.*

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
  given Schema[CreateUserIDTO] = DeriveSchema.gen[CreateUserIDTO]

  given Validator[CreateUserIDTO] with
    def validate(dto: CreateUserIDTO): List[String] =
      validEmail(dto.email) ++ validPassword(dto.password)
}

object GetUserIDTO {
  given JsonDecoder[GetUserIDTO] = DeriveJsonDecoder.gen[GetUserIDTO]
  given Schema[GetUserIDTO] = DeriveSchema.gen[GetUserIDTO]

  given Validator[GetUserIDTO] with
    def validate(dto: GetUserIDTO): List[String] =
      validEmail(dto.email)
}

object CreateUserFullIDTO {
  given JsonDecoder[CreateUserFullIDTO] =
    DeriveJsonDecoder.gen[CreateUserFullIDTO]
  given Schema[CreateUserFullIDTO] = DeriveSchema.gen[CreateUserFullIDTO]

  given Validator[CreateUserFullIDTO] with
    def validate(dto: CreateUserFullIDTO): List[String] =
      validEmail(dto.email) ++ validPassword(dto.password)
}
