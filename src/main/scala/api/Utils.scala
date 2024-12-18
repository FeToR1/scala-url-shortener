package api

import domain.exceptions.RepositoryError
import zio.http.codec.PathCodec
import zio.{IO, NonEmptyChunk, URIO, ZIO}
import zio.http.{HandlerAspect, Request, Response}
import zio.json.{JsonDecoder, JsonEncoder}

import java.util.UUID

//extension [R, E, A: JsonEncoder](effect: ZIO[R, E, A])
//  def toJsonResponse: ZIO[R, E, Response] = effect.map(x => Response.json(x.toJson))

extension [R](
               effect: ZIO[
                 R,
                 RepositoryError.DatabaseError |
                     RepositoryError.ValidationError | RepositoryError.NotFoundError |
                     RepositoryError.DuplicateKeyError ,
                 Response
               ]
             )
  def handleErrors: URIO[R, Response] = effect
    .tapError {
      case err: RepositoryError.NotFoundError => ZIO.logDebug(s"RepositoryError.NotFoundError: ${err.message}")
      case err: RepositoryError.DuplicateKeyError => ZIO.logDebug(s"RepositoryError.DuplicateKeyError: ${err.message}")
      case err: RepositoryError.DatabaseError => ZIO.logError(s"RepositoryError.DatabaseError: ${err.message}")
      case err: RepositoryError.ValidationError => ZIO.logError(s"RepositoryError.ValidationError: ${err.message}")
      case err                                => ZIO.logError(s"$err")
    }
    .catchAll {
      case err: RepositoryError.DuplicateKeyError     => ZIO.succeed(ErrorResponse.conflict)
      case err: RepositoryError.NotFoundError         => ZIO.succeed(ErrorResponse.notFound)
      case err: RepositoryError.DatabaseError         => ZIO.succeed(ErrorResponse.internalServerError) 
      case err: RepositoryError.ValidationError       => ZIO.succeed(ErrorResponse.badRequest) 
      case err                                        => ZIO.succeed(ErrorResponse.internalServerError)
    }

