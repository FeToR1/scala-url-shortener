package services

import configuration.AuthConfig
import pdi.jwt.{Jwt, JwtAlgorithm, JwtClaim}
import zio.*

import java.time.Clock
import java.util.UUID
import scala.util.Try

final case class JwtServiceLive(authConfig: AuthConfig) {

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

  def isTokenExpired(token: String): Task[Boolean] = {
    ZIO
      .fromTry(jwtDecode(token, authConfig.secretKey))
      .map { claim =>
        claim.expiration.exists(_ < clock.millis())
      }
      .catchAll(_ => ZIO.succeed(true))
  }

  def generateToken(userId: UUID): Task[String] = {
    ZIO.succeed(jwtEncode(userId, authConfig.secretKey, authConfig.expiration))
  }
}

object JwtServiceLive {
  def layer: URLayer[AuthConfig, JwtServiceLive] =
    ZLayer.fromFunction(JwtServiceLive(_))
}
