package ar.edu.unsam.phm.domain

import ar.edu.unsam.phm.exception.InvalidCredentialsException
import jakarta.persistence.Column
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.Entity
import jakarta.validation.constraints.NotNull
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import java.time.LocalDate
import org.springframework.security.core.userdetails.User

/////////////////////////////////ENUMS¿/////////////////////////////////

enum class TipoUsuario {
    LECTOR,
    PUBLICADOR,
    LECTOR_PUBLICADOR
}

/////////////////////////////////CLASE USUARIO/////////////////////////////////

@Entity
@Table(name="usuarios")
class Usuario(
    @Column(nullable=false)
    var nombre: String,

    @Column(nullable=false)
    var descripcion: String,

    @Column(nullable=false, unique=true)
    var email: String,

    @Column(nullable=false)
    var celular: String,

    @Column(nullable=false)
    var ciudad: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable=false)
    var tipoUsuario: TipoUsuario,

    @field:NotNull
    @Column(nullable=false)
    var biblioKarmas: Int = 0, // Valor inicial para evitar nulos al crear el objeto

    @Column
    var fotoPerfil: String?,

    @Column(nullable=false)
    val fechaRegistro: LocalDate = LocalDate.now(),

    @Transient var _password: String
){
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null

    @Column(nullable=false)
    lateinit var password: String

    init {
        changePassword(this._password)
    }

    fun changePassword(_password: String) {
        this.password = getDefaultEncoder().encode(_password)
    }

    private fun getDefaultEncoder(): PasswordEncoder {
        return BCryptPasswordEncoder()
    }

    fun validarCredenciales(_newPass: String) {
        val contraseniaIngresada = getDefaultEncoder().encode(_newPass)

        if (!getDefaultEncoder().matches(_newPass, this.password))
            throw InvalidCredentialsException("Credenciales Invalidas")
    }

    fun realizarReserva(libro: Libro, desde: LocalDate, hasta: LocalDate): Reserva {
        val nuevaReserva = Reserva(this, libro, desde, hasta)

        val puntos = nuevaReserva.calcularBibliokarmas()

        nuevaReserva.bibliokarmasCalculados = puntos
        libro.agregarReserva(nuevaReserva)

        this.sumarBibliokarmas(puntos)

        return nuevaReserva
    }

    fun sumarBibliokarmas(puntos: Int) {
        biblioKarmas += puntos
    }

    //!! ATENCION User NO ES EL USUARIO !! ES UNA CLASE DE SPRING SECURITY !!
    fun buildUser(): User = User(email, password, mutableListOf(SimpleGrantedAuthority(tipoUsuario.toString())))
}

