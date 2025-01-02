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
      isAdmin: Boolean
  ): String = {
    val claim = JwtClaim().issuedNow
      .expiresIn(expirationTime)
      .about(userEmail)
      .+("isAdmin", isAdmin)
    JwtZIOJson.encode(claim, secretKey, JwtAlgorithm.HS512)
  }

  private def jwtDecode(token: String, secretKey: String): Try[JwtClaim] = {
    JwtZIOJson.decode(token, secretKey, Seq(JwtAlgorithm.HS512))
  }

  def isTokenExpired(token: String): Task[Boolean] = { // todo: is expired?
    ZIO.succeed(JwtZIOJson.isValid(token))
  }

  def generateToken(userEmail: String, isAdmin:Boolean): Task[String] = {
    ZIO.succeed(
      jwtEncode(userEmail, authConfig.secretKey, authConfig.expiration, isAdmin)
    )
  }

  def getSubjectClaim(token: String): Task[Option[String]] = {
    ZIO
      .fromTry(jwtDecode(token, authConfig.secretKey))
      .map(_.subject)
      .catchAll(_ => ZIO.succeed(None))
  }

  def isAdmin(token: String): Task[Boolean] = {
    ZIO
      .fromTry(jwtDecode(token, authConfig.secretKey))
      .flatMap(claim =>
        ZIO
          .fromEither(claim.content.fromJson[Map[String, Boolean]])
          .map(_.getOrElse("isAdmin", false))
      )
      .catchAll(_ => ZIO.succeed(false))
  }
}

object JwtServiceLive {
  val layer: URLayer[AuthConfig, JwtServiceLive] =
    ZLayer.fromFunction(JwtServiceLive.apply)
}
