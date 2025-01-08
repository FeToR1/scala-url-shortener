package api

import configuration.{
  AdminConfig,
  AdminConfigItem,
  AdminInitialization,
  AuthConfig,
  DatabaseMigration
}
import domain.utils.{BCryptPasswordEncoder, ShortLinkGenerator}
import io.getquill.SnakeCase
import io.getquill.jdbczio.Quill
import repositories.{LinkRepositoryLive, UserRepositoryLive}
import repositories.TestContainerLayers.{containerLayer, dataSourceLayer}
import services.{
  AuthServiceLive,
  JwtServiceLive,
  LinkServiceLive,
  UserServiceLive
}
import zio.*
import zio.http.*
import zio.json.*
import zio.test.*

object AccessControlSpec extends ZIOSpecDefault {
  private final case class Token(token: String) derives JsonDecoder
  private final case class LinkDetails(shortUrl: String, clicksCount: Int)
      derives JsonDecoder

  private val administrator =
    AdminConfigItem("admin@example.com", "local-test-admin")

  private def post(
      routes: Routes[Any, Response],
      path: String,
      json: String,
      token: Option[String] = None
  ) =
    routes.run(
      method = Method.POST,
      path = Path.decode(path),
      headers = Headers(
        Header.ContentType(MediaType.application.json)
      ) ++ bearer(token),
      body = Body.fromString(json)
    )

  private def bearer(token: Option[String]): Headers =
    token.fold(Headers.empty)(value =>
      Headers("Authorization", s"Bearer $value")
    )

  private def json[A: JsonDecoder](response: Response): Task[A] =
    response.body.asString.flatMap(body =>
      ZIO
        .fromEither(body.fromJson[A])
        .mapError(message =>
          new IllegalStateException(
            s"Unexpected HTTP ${response.status.code} response: $message"
          )
        )
    )

  private def register(api: AuthApi, email: String): Task[String] =
    post(
      api.routes,
      "/auth/register",
      s"""{"email":"$email","password":"local-test-user"}"""
    )
      .flatMap(json[Token])
      .map(_.token)

  override def spec = suite("Access control")(
    test("only administrators can create users, and the new user can sign in") {
      val payload =
        """{"email":"new-user@example.com","password":"local-test-new","isAdmin":false}"""
      for {
        admin <- ZIO.service[AdminApi]
        auth <- ZIO.service[AuthApi]
        regular <- register(auth, "regular@example.com")
        adminToken <- post(
          auth.routes,
          "/auth/login",
          s"""{"email":"${administrator.email}","password":"${administrator.password}"}"""
        ).flatMap(json[Token])
        unauthenticated <- post(admin.routes, "/admin/users", payload)
        forbidden <- post(admin.routes, "/admin/users", payload, Some(regular))
        created <- post(
          admin.routes,
          "/admin/users",
          payload,
          Some(adminToken.token)
        )
        createdBody <- created.body.asString
        login <- post(
          auth.routes,
          "/auth/login",
          """{"email":"new-user@example.com","password":"local-test-new"}"""
        ).flatMap(json[Token])
      } yield assertTrue(
        unauthenticated.status == Status.Unauthorized,
        forbidden.status == Status.Forbidden,
        created.status == Status.Ok,
        !createdBody.contains("\"password\""),
        login.token.nonEmpty
      )
    },
    test(
      "link details are private and the public lookup increments the counter"
    ) {
      for {
        auth <- ZIO.service[AuthApi]
        links <- ZIO.service[LinkApi]
        short <- ZIO.service[ShortLinkApi]
        owner <- register(auth, "owner@example.com")
        visitor <- register(auth, "visitor@example.com")
        link <- post(
          links.routes,
          "/links",
          """{"originalUrl":"https://example.com/scala"}""",
          Some(owner)
        ).flatMap(json[LinkDetails])
        path = Path.decode(s"/links/${link.shortUrl}")
        visitorDetails <- links.routes.run(
          path = path,
          headers = bearer(Some(visitor))
        )
        lookup <- short.routes.run(path =
          Path.decode(s"/short/${link.shortUrl}")
        )
        ownerDetails <- links.routes
          .run(path = path, headers = bearer(Some(owner)))
          .flatMap(json[LinkDetails])
      } yield assertTrue(
        visitorDetails.status == Status.NotFound,
        lookup.status == Status.Ok,
        ownerDetails.clicksCount == 1
      )
    }
  ).@@(TestAspect.beforeAll(DatabaseMigration.run *> AdminInitialization.run))
    .provideShared(
      containerLayer,
      dataSourceLayer,
      DatabaseMigration.layer,
      Quill.Postgres.fromNamingStrategy(SnakeCase),
      ZLayer.succeed(AdminConfig(List(administrator))),
      ZLayer.succeed(AuthConfig("a" * 64, 86400)),
      BCryptPasswordEncoder.layer,
      ShortLinkGenerator.layer,
      UserRepositoryLive.layer,
      LinkRepositoryLive.layer,
      UserServiceLive.layer,
      LinkServiceLive.layer,
      AuthServiceLive.layer,
      JwtServiceLive.layer,
      ApiHandlerAspects.layer,
      AuthApi.layer,
      AdminApi.layer,
      LinkApi.layer,
      ShortLinkApi.layer
    )
}
