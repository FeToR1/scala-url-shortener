package services

import configuration.AuthConfig
import pdi.jwt.{JwtAlgorithm, JwtClaim, JwtZIOJson}
import zio.*

import java.time.Clock
import scala.util.Try

final case class JwtServiceLive(private val authConfig: AuthConfig) {

  implicit val clock: Clock = Clock.systemUTC

  private def jwtEncode(
      userEmail: String,
      secretKey: String,
      expirationTime: Long
  ): String = {
    val claim = JwtClaim().issuedNow
      .expiresIn(expirationTime)
      .about(userEmail)
    JwtZIOJson.encode(claim, secretKey, JwtAlgorithm.HS512)
  }

  private def jwtDecode(token: String, secretKey: String): Try[JwtClaim] = {
    JwtZIOJson.decode(token, secretKey, Seq(JwtAlgorithm.HS512))
  }

  def isTokenValid(token: String): Task[Boolean] = {
    // checks if the token is valid and expiration
    ZIO
      .fromTry(jwtDecode(token, authConfig.secretKey))
      .map(_.isValid)
      .catchAll(_ => ZIO.succeed(false))
  }

  def generateToken(userEmail: String): Task[String] = {
    ZIO.succeed(
      jwtEncode(userEmail, authConfig.secretKey, authConfig.expirationSeconds)
    )
  }

  def getSubjectClaim(token: String): Task[Option[String]] = {
    ZIO
      .fromTry(jwtDecode(token, authConfig.secretKey))
      .map(_.subject)
      .catchAll(_ => ZIO.succeed(None))
  }

}

object JwtServiceLive {
  val layer: URLayer[AuthConfig, JwtServiceLive] =
    ZLayer.fromFunction(JwtServiceLive.apply)
}
