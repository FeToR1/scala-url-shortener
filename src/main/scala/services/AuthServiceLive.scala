package services

import configuration.AuthConfig
import domain.crypto.PasswordEncoder
import domain.exceptions.ApiError.UnauthorizedError
import domain.exceptions.RepositoryError.*
import domain.models.input.*
import domain.models.output.TokenDTO
import services.UserServiceLive
import zio.{Task, ZIO, ZLayer}

final case class AuthServiceLive(
    jwtService: JwtServiceLive,
    userService: UserServiceLive,
    passwordEncoder: PasswordEncoder
) {

  def login(
      loginDTO: LoginDTO
  ): Task[TokenDTO] = {
    for {
      userOption <- userService.getByEmail(loginDTO.email)
      _ <- ZIO.fail(NotFoundError("User not found")) when userOption.isEmpty
      user = userOption.get

      _ <- ZIO.fail(
        UnauthorizedError("Invalid password")
      ) unless passwordEncoder.matches(loginDTO.password, user.password)

      token <- jwtService.generateToken(user.userId)
    } yield TokenDTO(token)
  }

  def register(
      registerDTO: RegisterDTO
  ): Task[TokenDTO] = {
    for {
      userOption <- userService.getByEmail(registerDTO.email)
      _ <- ZIO.fail(
        DuplicateKeyError("User already exists")
      ) when userOption.isDefined

      hashedPassword = passwordEncoder.encode(registerDTO.password)
      newUser = registerDTO.toUserDTO.copy(password = hashedPassword)

      createdUser <- userService.create(newUser)
      _ <- ZIO.fail(
        DatabaseError("Failed to create user")
      ) when createdUser.isEmpty

      token <- jwtService.generateToken(createdUser.get.userId)
    } yield TokenDTO(token)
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
