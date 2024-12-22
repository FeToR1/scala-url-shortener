package domain.crypto

import org.mindrot.jbcrypt.BCrypt

trait PasswordEncoder {
  def encode(password: String): String
  def matches(rawPassword: String, encodedPassword: String): Boolean
}

class BCryptPasswordEncoder extends PasswordEncoder {
  def encode(password: String): String = {
    BCrypt.hashpw(password, BCrypt.gensalt())
  }

  def matches(rawPassword: String, encodedPassword: String): Boolean = {
    BCrypt.checkpw(rawPassword, encodedPassword)
  }
}