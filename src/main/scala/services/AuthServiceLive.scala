package services

import domain.exceptions.ApiError.UnauthorizedError
import domain.exceptions.RepositoryError.*
import domain.models.input.*
import domain.models.output.TokenODTO
import domain.utils.PasswordEncoder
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

      token <- jwtService.generateToken(user.email, user.isAdmin)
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

      createdUserOpt <- userService.createUser(newUser)
      createdUser <- ZIO
        .fromOption(createdUserOpt)
        .mapError(_ => DatabaseError("Failed to create user"))

      token <- jwtService.generateToken(
        createdUser.email,
        false // new users are not admins
      )
    } yield TokenODTO(token)
  }
}

object AuthServiceLive {
  val layer: ZLayer[
    JwtServiceLive & UserServiceLive & PasswordEncoder,
    Nothing,
    AuthServiceLive
  ] =
    ZLayer.fromFunction(AuthServiceLive.apply)
}
