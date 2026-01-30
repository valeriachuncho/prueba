package models

case class futbol(
                   ID: Int,
                   Equipo_Local: String,
                   Equipo_Visitante: String,
                   Fecha_Partido: String,
                   Estadio: String,
                   Goles_Local: Int,
                   Goles_Visitante: Int,
                   Partido_Jugado: Boolean
                 )


