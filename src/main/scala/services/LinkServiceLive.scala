package services

import domain.exceptions.RepositoryError
import domain.exceptions.RepositoryError.DuplicateKeyError
import domain.models.*
import domain.models.input.{CreateLinkIDTO, DeleteLinkIDTO, GetLinkIDTO}
import domain.models.output.{
  DeleteODTO,
  LinkODTO,
  LinksListODTO,
  OriginalUrlODTO
}
import domain.traits.*
import domain.utils.ShortLinkGenerator
import zio.*

final case class LinkServiceLive(
    repository: LinkRepository,
    shortener: ShortLinkGenerator
) extends LinkService {

  override def createLinkForUser(
      dto: CreateLinkIDTO,
      email: String
  ): Task[Option[LinkODTO]] =
    def tryCreateLink: Task[Option[LinkODTO]] =
      for {
        shortUrl <- shortener.generateShortUrl
        newLink <- repository.create(
          Link.fromDTO(dto).copy(userEmail = email, shortUrl = shortUrl)
        )

      } yield newLink.map(LinkODTO.fromEntity)

    tryCreateLink.retry(
      Schedule
        .recurs(4)
        .whileInput[Throwable](_.isInstanceOf[DuplicateKeyError])
    )

  override def deleteLinkForUser(
      dto: DeleteLinkIDTO,
      email: String
  ): Task[Option[DeleteODTO]] =
    repository.deleteByShortUrlAndUserEmail(dto.shortUrl, email).map {
      case Some(boolean) => Some(DeleteODTO(boolean))
      case _             => None
    }

  override def getAllLinksForUser(email: String): Task[LinksListODTO] =
    repository
      .getAllByUserEmail(email)
      .map(links => LinksListODTO(links.map(LinkODTO.fromEntity)))

  override def getLinkForUser(
      dto: GetLinkIDTO,
      email: String
  ): Task[Option[LinkODTO]] =
    repository
      .getByShortUrlAndUserEmail(dto.shortUrl, email)
      .map(_.map(LinkODTO.fromEntity))

  override def getOriginalUrl(
      dto: GetLinkIDTO
  ): Task[Option[OriginalUrlODTO]] =
    repository
      .getAndIncrementClickCount(dto.shortUrl)
      .map(_.map(link => OriginalUrlODTO(link.originalUrl)))

  override def getAllLinks: Task[LinksListODTO] =
    repository.getAll.map(links =>
      LinksListODTO(links.map(LinkODTO.fromEntity))
    )

}

object LinkServiceLive {
  val layer
      : ZLayer[LinkRepository & ShortLinkGenerator, Nothing, LinkServiceLive] =
    ZLayer.fromFunction(
      (repository: LinkRepository, shortener: ShortLinkGenerator) =>
        LinkServiceLive(repository, shortener)
    )
}
