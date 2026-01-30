import cats.effect.{IO, IOApp}

import fs2.io.file.{Files, Path}
import fs2.data.csv.*
import fs2.data.csv.generic.semiauto.*
import models.futbol
import dao.futbolDao
import db.database
import doobie.implicits.*

object Main extends IOApp.Simple {

  private val path2DataFile = "src/main/resources/futbol.csv"

  given CsvRowDecoder[futbol, String] = deriveCsvRowDecoder

  private def calificacionStream: fs2.Stream[IO, futbol] =
    Files[IO]
      .readAll(Path(path2DataFile))
      .through(fs2.text.utf8.decode)
      .through(decodeUsingHeaders[futbol](','))

  override def run: IO[Unit] =
    database.mysqlTransactor(runtime).use { xa =>
        calificacionStream
          .evalMap { futbol =>
            futbolDao
              .insert(futbol)
              .transact(xa)
              .flatMap(_ =>
                IO.println(s"MySQL -> Insertado: ${futbol.ID}")
              )
          }
          .compile
          .drain
      }
      .flatMap(_ => IO.println("Proceso de streaming en MySQL completado."))
      .handleErrorWith(e =>
        IO.println(s"Error en MySQL: ${e.getMessage}")
      )
}