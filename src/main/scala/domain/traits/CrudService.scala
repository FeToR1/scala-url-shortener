package domain.traits

import domain.models.*
import domain.models.input.{CreateLinkIDTO, CreateUserIDTO, DeleteLinkIDTO, GetLinkIDTO, GetUserIDTO}
import domain.models.output.{DeleteODTO, LinkODTO, LinksListODTO, OriginalUrlODTO, UserFullODTO, UserODTO, UsersListODTO}
import zio.*

import java.util.UUID

trait LinkService {
  def createWithEmail(dto: CreateLinkIDTO, email: String): Task[Option[LinkODTO]] // authorized
  def deleteWithEmail(dto: DeleteLinkIDTO, email: String): Task[Option[DeleteODTO]] // authorized
  def getAllWithEmail(email: String): Task[LinksListODTO] // authorized
  def getWithEmail(dto: GetLinkIDTO, email: String): Task[Option[LinkODTO]] // authorized
  
  def getOriginalUrl(dto: GetLinkIDTO): Task[Option[OriginalUrlODTO]] // any
  
  def getAll: Task[LinksListODTO] // admin
}

trait UserService {
  def deleteWithEmail(email: String): Task[Option[DeleteODTO]] // authorized
  def getWithEmail(email: String): Task[Option[UserODTO]] // authorized
  
  def create(dto: CreateUserIDTO): Task[Option[UserODTO]] // any (not in controllers)
  
  def get(dto: GetUserIDTO): Task[Option[UserFullODTO]] // admin
  def getAll: Task[UsersListODTO] // admin
}
