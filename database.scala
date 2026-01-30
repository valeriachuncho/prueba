package db

import cats.effect._
import doobie.hikari.HikariTransactor
import doobie.util.ExecutionContexts
import scala.concurrent.ExecutionContext

object database {

  // Definimos un pool de hilos para las operaciones bloqueantes de JDBC
  private val connectionContext: Resource[IO, ExecutionContext] =
    ExecutionContexts.fixedThreadPool[IO](64)


  def mysqlTransactor(implicit runtime: unsafe.IORuntime): Resource[IO, HikariTransactor[IO]] = for {
    ce <- connectionContext
    xa <- HikariTransactor.newHikariTransactor[IO](
      "com.mysql.cj.jdbc.Driver",
      "jdbc:mysql://localhost:3306/futbol",
      "root",
      "1150331161",
      ce
    )
    _ <- Resource.eval(xa.configure { ds =>
      IO.delay {
        ds.setMaximumPoolSize(50)
        ds.setConnectionTimeout(30000)
      }
    })
  } yield xa
}