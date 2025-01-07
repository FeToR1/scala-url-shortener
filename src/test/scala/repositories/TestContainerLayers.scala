package repositories

import com.dimafeng.testcontainers.PostgreSQLContainer
import org.postgresql.ds.PGSimpleDataSource
import org.testcontainers.utility.DockerImageName
import zio.*

object TestContainerLayers {

  val containerLayer: TaskLayer[PostgreSQLContainer] = ZLayer.scoped(
    ZIO.acquireRelease {
      ZIO.attempt {
        val imageName = "postgres:16-alpine"
        val c = new PostgreSQLContainer(
          dockerImageNameOverride = Option(imageName).map(DockerImageName.parse)
        )
        c.start()
        c
      }
    }(container => ZIO.attempt(container.stop()).orDie)
  )

  val dataSourceLayer: URLayer[PostgreSQLContainer, PGSimpleDataSource] =
    ZLayer(
      ZIO.service[PostgreSQLContainer].map { container =>
        val ds = new PGSimpleDataSource()
        ds.setUrl(container.jdbcUrl)
        ds.setUser(container.username)
        ds.setPassword(container.password)
        ds
      }
    )

}
