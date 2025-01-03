package services

import configuration.AuthConfig
import pdi.jwt.{JwtAlgorithm, JwtClaim, JwtZIOJson}
import zio._

import zio.json._

import java.time.Clock
import scala.util.Try

final case class JwtServiceLive(private val authConfig: AuthConfig) {

  implicit val clock: Clock = Clock.systemUTC

  private def jwtEncode(
      userEmail: String,
      secretKey: String,
      expirationTime: Long,
  ): String = {
    val claim = JwtClaim().issuedNow
      .expiresIn(expirationTime)
      .about(userEmail)
    JwtZIOJson.encode(claim, secretKey, JwtAlgorithm.HS512)
  }

  private def jwtDecode(token: String, secretKey: String): Try[JwtClaim] = {
    JwtZIOJson.decode(token, secretKey, Seq(JwtAlgorithm.HS512))
  }

  def isTokenExpired(token: String): Task[Boolean] = { // todo: is expired?
    ZIO.succeed(JwtZIOJson.isValid(token))
  }

  def generateToken(userEmail: String): Task[String] = {
    ZIO.succeed(
      jwtEncode(userEmail, authConfig.secretKey, authConfig.expiration)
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
