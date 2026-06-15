package ar.edu.unsam.phm.repository

import ar.edu.unsam.phm.domain.Usuario
import org.springframework.data.jpa.repository.EntityGraph
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

@Repository
interface UsuarioRepository : JpaRepository<Usuario, Long> {
    override fun findAll(): List<Usuario>

    fun findByNombre(nombre: String): Usuario?
    fun findByEmail(email: String): Usuario?
    fun existsByEmail(email: String): Boolean //= findByEmail(email) != null
    fun findByNombreContainsIgnoreCase(nombre: String): List<Usuario>

    fun search(value: String): List<Usuario> = findByNombreContainsIgnoreCase(value)

    fun searchByExactUsername(nombre: String): Usuario? = findByNombre(nombre)

    fun searchByExactEmail(email: String): Usuario? = findByEmail(email)


    fun findByNombreContainingIgnoreCase(nombre: String): Usuario?

    @Query(value = "SELECT * FROM usuariosConMuchasReservas(:n)",nativeQuery = true)
    fun buscarLectoresConMuchasReservas(n: Int): List<Usuario>

    @Query("SELECT u FROM Usuario u ORDER BY u.biblioKarmas DESC LIMIT 5")
    fun findTop5ByBiblioKarmasDesc(): List<Usuario>

}
