package ar.edu.unsam.phm.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.Id
import jakarta.persistence.ManyToOne
import java.time.LocalDate

@Entity
class Resenia (
    val rating: Double = 0.0,

    @Column(length = 1024)
    val texto: String = "",

    val fecha: LocalDate = LocalDate.now(),

    @ManyToOne(fetch = FetchType.LAZY)
    val autor: Usuario
) {
    @Id
    @GeneratedValue
    var id: Long? = null

    @Column
    lateinit var calculatedUsuarioNombre: String
}
