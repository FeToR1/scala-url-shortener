package services

import configuration.AuthConfig
import pdi.jwt.{Jwt, JwtAlgorithm, JwtClaim}
import zio.*
import zio.http.Header.Date
import zio.http.Response

import java.time.Clock
import java.util.UUID
import scala.util.Try

case class JwtService() {

  implicit val clock: Clock = Clock.systemUTC

  private def jwtEncode(
      userId: UUID,
      secretKey: String,
      expirationTime: Long
  ): String = {
    val claim = JwtClaim(subject = Some(userId.toString)).issuedNow
      .expiresIn(expirationTime)

    Jwt.encode(claim, secretKey, JwtAlgorithm.HS512)
  }

  private def jwtDecode(token: String, secretKey: String): Try[JwtClaim] =
    Jwt.decode(token, secretKey, Seq(JwtAlgorithm.HS512))

  def isTokenExpired(token: String): ZIO[AuthConfig, Throwable, Boolean] = {
    for {
      authConfig <- ZIO.service[AuthConfig]
      isExpired = jwtDecode(token, authConfig.secretKey).toOption
        .flatMap { claim =>
          claim.expiration
            .map(expirationTime => expirationTime < clock.millis())
            .orElse(Some(true))
        }
        .getOrElse(true)
    } yield isExpired
  }

  def generateToken(userId: UUID): ZIO[AuthConfig, Throwable, String] = {
    for {
      authConfig <- ZIO.service[AuthConfig]
      token = jwtEncode(userId, authConfig.secretKey, authConfig.expiration)
    } yield token
  }
}
