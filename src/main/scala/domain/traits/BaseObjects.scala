package domain.traits

trait BaseEntity
trait BaseDTO

trait OutputDTO extends BaseDTO
trait InputDTO extends BaseDTO

trait UserIDTO extends InputDTO {
  def email: String
  def password: String
}

trait LinkIDTO extends InputDTO {
  def userEmail: String
  def originalUrl: String
  def shortUrl: String
}
