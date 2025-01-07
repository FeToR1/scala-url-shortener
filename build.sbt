ThisBuild / version := "0.1.0-SNAPSHOT"
ThisBuild / scalaVersion := "3.3.3"

lazy val root = (project in file("."))
  .settings(
    name := "link-shortener",
    libraryDependencies ++= Seq(
      // ZIO Libraries
      "dev.zio" %% "zio" % "2.1.13",
      "dev.zio" %% "zio-config-magnolia" % "4.0.2",
      "dev.zio" %% "zio-config" % "4.0.2",
      "dev.zio" %% "zio-json" % "0.7.3",
      "dev.zio" %% "zio-http" % "3.0.1",
      "dev.zio" %% "zio-config-typesafe" % "4.0.2",
      "dev.zio" %% "zio-logging" % "2.3.0",
      "dev.zio" %% "zio-logging-slf4j" % "2.2.4",
      // Test
      "dev.zio" %% "zio-test" % "2.1.6" % Test,
      "dev.zio" %% "zio-test-sbt" % "2.1.6" % Test,
      "dev.zio" %% "zio-test-junit" % "2.1.6" % Test,
      "io.github.scottweaver" %% "zio-2-0-testcontainers-postgresql" % "0.10.0" % Test,
      "io.github.scottweaver" %% "zio-2-0-db-migration-aspect" % "0.10.0" % Test,
      "dev.zio" %% "zio-test-magnolia" % "2.1.6" % Test,

      // Logging Libraries
      "ch.qos.logback" % "logback-classic" % "1.5.6",
      // Database Libraries
      "io.getquill" %% "quill-jdbc-zio" % "4.8.5",
      "org.postgresql" % "postgresql" % "42.7.3",
      "org.flywaydb" % "flyway-core" % "10.17.2",
      "org.flywaydb" % "flyway-database-postgresql" % "10.17.2",
      // jwt
      "com.github.jwt-scala" %% "jwt-zio-json" % "10.0.1",
      // crypto
      "org.mindrot" % "jbcrypt" % "0.4"
    )
  )
