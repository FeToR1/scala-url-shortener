package services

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

import java.util.UUID

final case class LinkServiceLive(
    repository: LinkRepository,
    shortener: ShortLinkGenerator
) extends LinkService {
  
  override def createWithEmail(
      dto: CreateLinkIDTO,
      email: String
  ): Task[Option[LinkODTO]] =
    for {
      shortUrl <- ZIO.succeed(shortener.generateShortUrl())
      link = Link.fromDTO(dto).copy(shortUrl = shortUrl, userEmail = email)
      createdLinkOpt <- repository.create(link)
    } yield createdLinkOpt.map(LinkODTO.toDTO)

  override def deleteWithEmail(
      dto: DeleteLinkIDTO,
      email: String
  ): Task[Option[DeleteODTO]] =
    for {
      linkOpt <- repository.get(dto.shortUrl)
      result <- linkOpt match {
        case Some(link) if link.userEmail == email =>
          repository.delete(dto.shortUrl).map {
            case Some(boolean) => Some(DeleteODTO(boolean))
            case None          => None
          }
        case _ => ZIO.succeed(None)
      }
    } yield result

  override def getAllWithEmail(email: String): Task[LinksListODTO] =
    for {
      allLinks <- repository.getAll
      userLinks = allLinks.filter(_.userEmail == email)
    } yield LinksListODTO.toDTO(userLinks)

  override def getWithEmail(
      dto: GetLinkIDTO,
      email: String
  ): Task[Option[LinkODTO]] =
    for {
      linkOpt <- repository.get(dto.shortUrl)
    } yield linkOpt.filter(_.userEmail == email).map(LinkODTO.toDTO)

  override def getOriginalUrl(
      dto: GetLinkIDTO
  ): Task[Option[OriginalUrlODTO]] =
    for {
      linkOpt <- repository.getAndIncrementClickCount(dto.shortUrl)
    } yield linkOpt.map(OriginalUrlODTO.toDTO)

  override def getAll: Task[LinksListODTO] =
    for {
      allLinks <- repository.getAll
    } yield LinksListODTO.toDTO(allLinks)

}

object LinkServiceLive {
  val layer
      : ZLayer[LinkRepository & ShortLinkGenerator, Nothing, LinkServiceLive] =
    ZLayer.fromFunction(
      (repository: LinkRepository, shortener: ShortLinkGenerator) =>
        LinkServiceLive(repository, shortener)
    )
}
