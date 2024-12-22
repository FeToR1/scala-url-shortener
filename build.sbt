val zioVersion = "2.1.13"
val quillVersion = "4.8.5"
val zioConfigVersion = "4.0.2"
val zioJsonVersion = "0.7.3"
val zioHttpVersion = "3.0.1"
val flywayVersion = "10.17.2"
val postgresqlVersion = "42.7.3"

ThisBuild / version := "0.1.0-SNAPSHOT"
ThisBuild / scalaVersion := "3.5.0"

lazy val root = (project in file("."))
  .settings(
    name := "link-shortener",
    libraryDependencies ++= Seq(
      // ZIO Libraries
      "dev.zio" %% "zio" % zioVersion,
      "dev.zio" %% "zio-config-magnolia" % zioConfigVersion,
      "dev.zio" %% "zio-config" % zioConfigVersion,
      "dev.zio" %% "zio-json" % zioJsonVersion,
      "dev.zio" %% "zio-http" % zioHttpVersion,
      "dev.zio" %% "zio-config-typesafe" % zioConfigVersion,
      "dev.zio" %% "zio-logging" % "2.3.0",
      "dev.zio" %% "zio-logging-slf4j" % "2.2.4",
      // Logging Libraries
      "ch.qos.logback" % "logback-classic" % "1.5.6",
      // Database Libraries
      "io.getquill" %% "quill-jdbc-zio" % quillVersion,
      "org.postgresql" % "postgresql" % postgresqlVersion,
      "org.flywaydb" % "flyway-core" % flywayVersion,
      "org.flywaydb" % "flyway-database-postgresql" % flywayVersion,

      // jwt
      "com.github.jwt-scala" %% "jwt-core" % "10.0.1",
      // crypto
      "org.mindrot" % "jbcrypt" % "0.4"
    )
  )
