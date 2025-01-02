package domain.traits

import domain.models.*
import domain.models.input.{CreateLinkIDTO, CreateUserIDTO, DeleteLinkIDTO, GetLinkIDTO, GetUserIDTO}
import domain.models.output.{DeleteODTO, LinkODTO, LinksListODTO, OriginalUrlODTO, UserFullODTO, UserODTO, UsersListODTO}
import zio.*

import java.util.UUID

trait LinkService {
  def createLinkForUser(dto: CreateLinkIDTO, email: String): Task[Option[LinkODTO]] // authorized
  def deleteLinkForUser(dto: DeleteLinkIDTO, email: String): Task[Option[DeleteODTO]] // authorized
  def getAllLinksForUser(email: String): Task[LinksListODTO] // authorized
  def getLinkForUser(dto: GetLinkIDTO, email: String): Task[Option[LinkODTO]] // authorized
  
  def getOriginalUrl(dto: GetLinkIDTO): Task[Option[OriginalUrlODTO]] // any
  
  def getAllLinks: Task[LinksListODTO] // admin
}

trait UserService {
  def deleteUserByEmail(email: String): Task[Option[DeleteODTO]] // authorized
  def getUserByEmail(email: String): Task[Option[UserODTO]] // authorized
  
  def createUser(dto: CreateUserIDTO): Task[Option[UserODTO]] // any (not in controllers)
  
  def getUserDetails(dto: GetUserIDTO): Task[Option[UserFullODTO]] // admin
  def getAllUsers: Task[UsersListODTO] // admin
}
