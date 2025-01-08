package domain.utils

import org.mindrot.jbcrypt.BCrypt
import zio.RLayer

import scala.util.Try

trait PasswordEncoder {
  def encode(password: String): String
  def matches(rawPassword: String, encodedPassword: String): Boolean

}

private final case class BCryptPasswordEncoder() extends PasswordEncoder {
  def encode(password: String): String = {
    BCrypt.hashpw(password, BCrypt.gensalt())
  }

  def matches(rawPassword: String, encodedPassword: String): Boolean = {
    Try(BCrypt.checkpw(rawPassword, encodedPassword)).getOrElse(false)
  }
}

object BCryptPasswordEncoder {
  val layer: RLayer[Any, PasswordEncoder] =
    zio.ZLayer.succeed(BCryptPasswordEncoder())
}
