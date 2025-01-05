package domain.traits

trait BaseEntity
trait BaseDTO

trait OutputDTO extends BaseDTO
trait InputDTO extends BaseDTO

trait UserIDTO extends InputDTO

abstract class UserIDTOImpl(
    val email: String = "",
    val password: String = "",
    val isAdmin: Boolean = false
) extends UserIDTO

trait LinkIDTO extends InputDTO

abstract class LinkIDTOImpl(
    val originalUrl: String = "",
    val shortUrl: String = "",
    val userEmail: String = ""
) extends LinkIDTO
