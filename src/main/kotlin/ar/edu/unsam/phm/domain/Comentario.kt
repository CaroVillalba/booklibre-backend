package ar.edu.unsam.phm.domain
//import org.example.ar.edu.unsam.phm.Libro
import java.time.LocalDate

class Comentario (
    //id: Int?,
    val puntaje: Int,
    val texto: String,
    val fecha: LocalDate,
    val autor: Any,
    val libro: Libro
    ) : Entity (){

}