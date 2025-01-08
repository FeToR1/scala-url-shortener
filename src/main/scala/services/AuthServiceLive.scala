package services

import domain.exceptions.ApiError.UnauthorizedError
import domain.exceptions.RepositoryError.*
import domain.models.input.*
import domain.models.output.TokenODTO
import domain.traits.UserRepository
import domain.utils.PasswordEncoder
import zio.{Task, ZIO, ZLayer}

final case class AuthServiceLive(
    jwtService: JwtServiceLive,
    userService: UserServiceLive,
    userRepository: UserRepository,
    passwordEncoder: PasswordEncoder
) {

  def login(
      loginDTO: LoginUserIDTO
  ): Task[TokenODTO] = {
    val invalidCredentials = UnauthorizedError("Invalid credentials")
    for {
      userOption <- userRepository.get(loginDTO.email)
      user <- ZIO
        .fromOption(userOption)
        .mapError(_ => invalidCredentials)

      matches <- ZIO.attempt(
        passwordEncoder.matches(loginDTO.password, user.password)
      )
      _ <- ZIO.fail(invalidCredentials) unless matches

      token <- jwtService.generateToken(user.email)
    } yield TokenODTO(token)
  }

  def register(
      registerDTO: RegisterUserIDTO
  ): Task[TokenODTO] = {
    for {
      userOption <- userService.getUserDetails(GetUserIDTO(registerDTO.email))
      _ <- ZIO.fail(
        DuplicateKeyError("User already exists")
      ) when userOption.isDefined

      hashedPassword <- ZIO.attempt(
        passwordEncoder.encode(registerDTO.password)
      )
      newUser = CreateUserIDTO(registerDTO.email, hashedPassword)

      createdUserOpt <- userService.createUser(newUser)
      createdUser <- ZIO
        .fromOption(createdUserOpt)
        .mapError(_ => DatabaseError("Failed to create user"))

      token <- jwtService.generateToken(
        createdUser.email
      )
    } yield TokenODTO(token)
  }
}

object AuthServiceLive {
  val layer: ZLayer[
    JwtServiceLive & UserServiceLive & UserRepository & PasswordEncoder,
    Nothing,
    AuthServiceLive
  ] =
    ZLayer.fromFunction(AuthServiceLive.apply)
}
