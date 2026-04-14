package ar.edu.unsam.phm.repository
import ar.edu.unsam.phm.domain.Reserva
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.EntityGraph
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.time.LocalDate
@Repository
interface ReservaRepository : JpaRepository<Reserva, Long> {
    @EntityGraph(attributePaths = ["libro", "lector"])
    fun findByLibroTituloContainingIgnoreCase(titulo: String): List<Reserva>
    fun findByLibroId(libroId: Long): List<Reserva>
    fun findByLectorId(lectorId: Long): List<Reserva>
    fun findByLibroDuenioId(duenioId: Long): List<Reserva>
    fun countByLectorId(lectorId: Long): Long
    fun countByLibroDuenioId(duenioId: Long): Long

    fun existsByLibroIdAndFechaDesdeLessThanEqualAndFechaHastaGreaterThanEqual(
        libroId: Long,
        hasta: LocalDate,
        desde: LocalDate
    ): Boolean
    fun existsByLectorIdAndFechaHastaGreaterThanEqual(lectorId: Long, fecha: LocalDate): Boolean
    @EntityGraph(attributePaths = ["libro", "libro.duenio", "lector", "resenia"])
    @Query("""
        SELECT r FROM Reserva r 
        WHERE r.lector.id = :usuarioId 
        AND (:busqueda IS NULL OR :busqueda = '' 
            OR LOWER(r.libro.titulo) LIKE LOWER(CONCAT('%', :busqueda, '%')) 
            OR LOWER(r.libro.autor) LIKE LOWER(CONCAT('%', :busqueda, '%')))
    """)
    fun findPrestadosAMi(
        @Param("usuarioId") usuarioId: Long,
        @Param("busqueda") busqueda: String?,
        pageable: Pageable
    ): Page<Reserva>
    @EntityGraph(attributePaths = ["libro", "libro.duenio", "lector", "resenia"])
    @Query("""
        SELECT r FROM Reserva r 
        WHERE r.libro.duenio.id = :usuarioId 
        AND (:busqueda IS NULL OR :busqueda = '' 
            OR LOWER(r.libro.titulo) LIKE LOWER(CONCAT('%', :busqueda, '%')) 
            OR LOWER(r.libro.autor) LIKE LOWER(CONCAT('%', :busqueda, '%')))
    """)
    fun findPrestadosPorMi(
        @Param("usuarioId") usuarioId: Long,
        @Param("busqueda") busqueda: String?,
        pageable: Pageable
    ): Page<Reserva>
}
