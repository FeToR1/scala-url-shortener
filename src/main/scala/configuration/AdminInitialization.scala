package configuration

import domain.exceptions.RepositoryError
import domain.models.input.CreateUserFullIDTO
import services.UserServiceLive
import zio.*

object AdminInitialization {

  def run: ZIO[AdminConfig & UserServiceLive, Throwable, Unit] =
    for {
      adminConfig <- ZIO.service[AdminConfig]
      service <- ZIO.service[UserServiceLive]
      _ <- ZIO.foreachDiscard(adminConfig.admins) { admin =>
        createAdmin(admin.email, admin.password, service)
      }
    } yield ()

  private def createAdmin(
      email: String,
      password: String,
      service: UserServiceLive
  ): ZIO[Any, Throwable, Unit] = {
    val userCreateDTO = CreateUserFullIDTO(
      email = email,
      password = password,
      isAdmin = true
    )

    service.createUserDetails(userCreateDTO).unit.catchAll {
      case RepositoryError.DuplicateKeyError(message) =>
        ZIO.logInfo(s"Admin with email $email already exists: $message").unit
      case RepositoryError.DatabaseError(message, _) =>
        ZIO.logWarning(
          s"Database error while creating admin $email: $message"
        ) *> ZIO.fail(new Exception(message))
      case error: Throwable =>
        ZIO.logWarning(
          s"Unexpected error while creating admin $email: $error"
        ) *> ZIO.fail(error)
    }
  }
}
