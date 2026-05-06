package ar.edu.unsam.phm.domain

import org.springframework.data.annotation.Id
import java.time.LocalDate

class Resenia (
    val rating: Double = 0.0,
    val texto: String = "",
    val fecha: LocalDate = LocalDate.now(),

    val autorId: Long
) {
    @Id
    var id: String? = null
}
