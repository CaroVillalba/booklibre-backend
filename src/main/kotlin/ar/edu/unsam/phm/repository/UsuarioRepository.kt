/*
package ar.edu.unsam.phm.repository

import ar.edu.unsam.phm.domain.Usuario
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface UsuarioRepository : JpaRepository<Usuario, Long> {

    fun findByNombre(nombre: String): Usuario?
    fun findByEmail(email: String): Usuario?
    fun existsByEmail(email: String): Boolean
    fun findByNombreContaining(value: String): List<Usuario>
}*/
