package services

import domain.crypto.PasswordEncoder
import domain.exceptions.ApiError.UnauthorizedError
import services.UserServiceLive
import zio.{Task, ZIO, ZLayer}

final case class AuthService(
    jwtService: JwtService,
    userService: UserServiceLive,
    passwordEncoder: PasswordEncoder
) {

  def login(loginDTO: LoginDTO): Task[TokenDTO] = {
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

  def register(registerDTO: RegisterDTO): Task[TokenDTO] = {
    for {
      userOption <- userService.getByEmail(registerDTO.email)
      _ <- ZIO.fail(
        UnauthorizedError("User already exists")
      ) when userOption.isDefined

      hashedPassword = passwordEncoder.encode(registerDTO.password)
      newUser = registerDTO.toUser.copy(password = hashedPassword)

      createdUser <- userService.create(newUser)
      _ <- ZIO.fail(
        UnauthorizedError("Failed to create user")
      ) when createdUser.isEmpty

      token <- jwtService.generateToken(createdUser.get.userId)
    } yield TokenDTO(token)
  }
}

object AuthService {
  def layer: ZLayer[
    JwtService & UserServiceLive & PasswordEncoder,
    Nothing,
    AuthService
  ] =
    ZLayer.fromFunction {
      (
          jwtService: JwtService,
          userService: UserServiceLive,
          passwordEncoder: PasswordEncoder
      ) =>
        AuthService(jwtService, userService, passwordEncoder)
    }
}
