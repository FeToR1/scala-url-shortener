package domain.utils

import org.mindrot.jbcrypt.BCrypt
import zio.RLayer

trait PasswordEncoder {
  def encode(password: String): String
  def matches(rawPassword: String, encodedPassword: String): Boolean

}

private final case class BCryptPasswordEncoder() extends PasswordEncoder {
  def encode(password: String): String = {
    BCrypt.hashpw(password, BCrypt.gensalt())
  }

  def matches(rawPassword: String, encodedPassword: String): Boolean = {
    BCrypt.checkpw(rawPassword, encodedPassword)
  }
}

object BCryptPasswordEncoder {
  val layer: RLayer[Any, PasswordEncoder] =
    zio.ZLayer.succeed(BCryptPasswordEncoder())
}
