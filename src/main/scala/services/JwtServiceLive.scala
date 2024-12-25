package services

import api.ErrorResponse
import configuration.AuthConfig
import domain.exceptions.ApiError.TokenError
import pdi.jwt.{Jwt, JwtAlgorithm, JwtClaim}
import zio.*
import zio.http.{Handler, HandlerAspect, Header, Headers, Request, Response}

import java.time.Clock
import java.util.UUID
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
    println(s"Claim encoded: $claim")
    val jwtToken = Jwt.encode(claim, secretKey, JwtAlgorithm.HS512)
    val claim2 = Jwt.decode(jwtToken, secretKey, Seq(JwtAlgorithm.HS512)).get
    println(s"Claim decoded: $claim2")
    jwtToken
  }

  private def jwtDecode(token: String, secretKey: String): Try[JwtClaim] = {
    Jwt.decode(token, secretKey, Seq(JwtAlgorithm.HS512))
  }

  def isTokenExpired(token: String): Task[Boolean] = {
    ZIO.succeed(Jwt.isValid(token))
  }

  def generateToken(userEmail: String): Task[String] = {
    ZIO.succeed(
      jwtEncode(userEmail, authConfig.secretKey, authConfig.expiration)
    )
  }

  def getSubjectClaim(token: String): Task[Option[String]] = {
    ZIO
      .fromTry(jwtDecode(token, authConfig.secretKey))
      .map { claim =>
        println(s"Decoded claim: $claim")  // Логируем весь claim
        println(s"Decoded claim subject: ${claim.subject}")  // Логируем только subject
        claim.subject
      }
      .catchAll(_ => ZIO.succeed(None))
  }
}

object JwtServiceLive {
  def layer: URLayer[AuthConfig, JwtServiceLive] =
    ZLayer.fromFunction(JwtServiceLive(_))
}
