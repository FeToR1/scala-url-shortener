package services

import configuration.AuthConfig
import domain.crypto.PasswordEncoder
import domain.exceptions.ApiError.UnauthorizedError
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
  ): ZIO[AuthConfig, Throwable, TokenDTO] = {
    for {
      userOption <- userService.getByEmail(loginDTO.email)
      _ <- ZIO.fail(UnauthorizedError("User not found")) when userOption.isEmpty
      user = userOption.get

      _ <- ZIO.fail(
        UnauthorizedError("Invalid password")
      ) unless passwordEncoder.matches(loginDTO.password, user.password)

      token <- jwtService.generateToken(user.userId)
    } yield TokenDTO(token)
  }

  def register(
      registerDTO: RegisterDTO
  ): ZIO[AuthConfig, Throwable, TokenDTO] = {
    for {
      userOption <- userService.getByEmail(registerDTO.email)
      _ <- ZIO.fail(
        UnauthorizedError("User already exists")
      ) when userOption.isDefined

      hashedPassword = passwordEncoder.encode(registerDTO.password)
      newUser = registerDTO.toUserDTO.copy(password = hashedPassword)

      createdUser <- userService.create(newUser)
      _ <- ZIO.fail(
        UnauthorizedError("Failed to create user")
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
