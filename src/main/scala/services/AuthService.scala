package services

import domain.crypto.PasswordEncoder
import domain.exceptions.ApiError.UnauthorizedError
import services.UserServiceLive
import zio.{Task, ZIO}

final case class AuthService(
    jwtService: JwtService,
    userService: UserServiceLive,
    passwordEncoder: PasswordEncoder
) {
  def login(loginDTO: LoginDTO): Task[TokenDTO] = {
    for {
      user <- userService.getByEmail(loginDTO.email)
      _ <- ZIO.fail(UnauthorizedError("User not found")) unless user.isDefined
      _ <- ZIO.fail(UnauthorizedError("Invalid password")) unless passwordEncoder.matches(loginDTO.password, user.get.password)
      token <- jwtService.generateToken(user.get.userId) 
    } yield TokenDTO(token) 
  }

  def register(registerDTO: RegisterDTO): Task[TokenDTO] = {
    for {
      user <- userService.getByEmail(registerDTO.email)
      _ <- ZIO.fail(UnauthorizedError("User already exists")) if user.isDefined
      hashedPassword = passwordEncoder.encode(registerDTO.password)
      newUser = registerDTO.toUser.copy(password = hashedPassword)
      createdUser <- userService.create(newUser)
      token <- jwtService.generateToken(createdUser.id) 
    } yield TokenDTO(token)
  }
}
