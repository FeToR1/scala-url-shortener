package domain.utils

trait Validator[A] {
  def validate(input: A): List[String]
}

object Validators {
  private def validateField(
      condition: Boolean,
      errorMessage: String
  ): List[String] =
    if (condition) Nil else List(errorMessage)

  val validEmail: String => List[String] = email =>
    validateField(
      email.matches("^[\\w.%+-]+@[\\w.-]+\\.[a-zA-Z]{2,}$"),
      "Invalid email format"
    )

  val validPassword: String => List[String] = password =>
    validateField(
      password.length >= 4,
      "Too short password"
    )

  val validUrl: String => List[String] = url =>
    validateField(
      url.matches("^(http|https)://.*$"),
      "Invalid url format"
    )

  val validShortUrl: String => List[String] = shortUrl =>
    validateField(
      shortUrl.nonEmpty,
      "Invalid url format"
    )
}
