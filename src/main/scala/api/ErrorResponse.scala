package api

import zio.http.*
import zio.json.*

@jsonDiscriminator("$type")
sealed trait ErrorResponse derives JsonEncoder

object ErrorResponse:
  private final case class DetailedErrorResponse(
      message: String,
      details: Option[String]
  ) extends ErrorResponse
      derives JsonEncoder

  lazy val unauthorized: Response =
    Response
      .json(
        DetailedErrorResponse(
          "Unauthorized",
          Some("Please verify your credentials")
        ).toJson
      )
      .copy(status = Status.Unauthorized)

  lazy val badRequest: Response =
    Response
      .json(
        DetailedErrorResponse(
          "Bad request",
          Some("Please review and correct the inputs.")
        ).toJson
      )
      .copy(status = Status.BadRequest)

  lazy val notFound: Response =
    Response
      .json(
        DetailedErrorResponse(
          "Not found",
          Some("Please check the resource identifier.")
        ).toJson
      )
      .copy(status = Status.NotFound)

  lazy val conflict: Response =
    Response
      .json(
        DetailedErrorResponse(
          "Conflict",
          Some(
            "The resource already exists. Please check the data you are submitting."
          )
        ).toJson
      )
      .copy(status = Status.Conflict)

  lazy val internalServerError: Response =
    Response
      .json(
        DetailedErrorResponse(
          "Internal server error",
          Some("An unexpected error occurred. Please try again later.")
        ).toJson
      )
      .copy(status = Status.InternalServerError)

  lazy val tokenExpired: Response =
    Response
      .json(
        DetailedErrorResponse(
          "Token expired",
          Some("Please login again.")
        ).toJson
      )
      .copy(status = Status.Unauthorized)

  lazy val claimNotFound: Response =
    Response
      .json(
        DetailedErrorResponse(
          "Claim not found",
          Some("Please check the claim identifier.")
        ).toJson
      )
      .copy(status = Status.NotFound)

  lazy val forbidden: Response =
    Response
      .json(
        DetailedErrorResponse(
          "Forbidden",
          Some("You do not have permission to access this resource.")
        ).toJson
      )
      .copy(status = Status.Forbidden)

  def validationError(details: Option[String] = None): Response =
    Response
      .json(
        DetailedErrorResponse(
          "Incorrect input",
          details
        ).toJson
      )
      .copy(status = Status.BadRequest)
