package dao



import doobie.*
import doobie.implicits.*
import models.futbol

object futbolDao {

  def insert(futbol: futbol): ConnectionIO[Int] = {
    sql"""
       INSERT INTO futbol(ID, Equipo_Local, Equipo_Visitante, Fecha_Partido,Estadio,Goles_Local,Goles_Visitante,Partido_Jugado)
       VALUES(
          ${futbol.ID},
          ${futbol.Equipo_Local},
          ${futbol.Equipo_Visitante},
          ${futbol.Fecha_Partido},
          ${futbol.Estadio},
          ${futbol.Goles_Local},
          ${futbol.Goles_Visitante},
          ${futbol.Partido_Jugado}
          
          
       )
    """.update.run
  }

  def insertAll(futbol: List[futbol]): ConnectionIO[List[Int]] = {
    import cats.implicits.*
    futbol.traverse(insert)
  }

}



