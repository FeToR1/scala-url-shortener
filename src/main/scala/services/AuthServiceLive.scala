package services

import configuration.AuthConfig
import domain.utils.PasswordEncoder
import domain.exceptions.ApiError.UnauthorizedError
import domain.exceptions.RepositoryError.*
import domain.models.input.*
import domain.models.output.TokenODTO
import zio.{Task, ZIO, ZLayer}

final case class AuthServiceLive(
    jwtService: JwtServiceLive,
    userService: UserServiceLive,
    passwordEncoder: PasswordEncoder
) {

  def login(
      loginDTO: LoginUserIDTO
  ): Task[TokenODTO] = {
    for {
      userOption <- userService.getUserDetails(GetUserIDTO(loginDTO.email))
      user <- ZIO
        .fromOption(userOption)
        .mapError(_ => NotFoundError("User not found"))

      _ <- ZIO.fail(
        UnauthorizedError("Invalid password")
      ) unless passwordEncoder.matches(loginDTO.password, user.password)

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

      hashedPassword = passwordEncoder.encode(registerDTO.password)
      newUser = CreateUserIDTO(registerDTO.email, hashedPassword)

      createdUser <- userService.createUser(newUser)
      _ <- ZIO.fail(
        DatabaseError("Failed to create user")
      ) when createdUser.isEmpty

      token <- jwtService.generateToken(createdUser.get.email)
    } yield TokenODTO(token)
  }
}

object AuthServiceLive {
  def layer: ZLayer[
    JwtServiceLive & UserServiceLive & PasswordEncoder & AuthConfig,
    Nothing,
    AuthServiceLive
  ] =
    ZLayer.fromFunction {
      (
          jwtService: JwtServiceLive,
          userService: UserServiceLive,
          passwordEncoder: PasswordEncoder,
          authConfig: AuthConfig
      ) =>
        AuthServiceLive(jwtService, userService, passwordEncoder)
    }
}
