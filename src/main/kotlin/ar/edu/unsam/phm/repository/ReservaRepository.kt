package ar.edu.unsam.phm.repository

import ar.edu.unsam.phm.domain.Resenia
import ar.edu.unsam.phm.domain.Reserva
import org.bson.types.ObjectId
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
    /*
    @EntityGraph(attributePaths = ["libro", "lector"])
    fun findByLibroTituloContainingIgnoreCase(titulo: String): List<Reserva>
     */

    fun findByLibroId(libroId: ObjectId): List<Reserva>

    fun existsByLectorIdAndFechaHastaGreaterThanEqual(lectorId: Long, fecha: LocalDate): Boolean

    fun existsByLibroIdAndFechaDesdeLessThanEqualAndFechaHastaGreaterThanEqual(
        libroId: ObjectId,
        hasta: LocalDate,
        desde: LocalDate
    ): Boolean

    fun countByLectorId(lectorId: Long): Long
    fun countByLibroIdIn(librosIds: List<ObjectId?>): Long

    @Query(
        """
        SELECT r
        FROM Reserva r
        WHERE :hoy BETWEEN r.fechaDesde AND r.fechaHasta
    """
    )
    fun findByFechaDesdeAndFechaHasta(
        @Param("hoy") hoy: LocalDate
    ): List<Reserva>

    @Query("""
        SELECT r FROM Reserva r 
        WHERE r.lector.id = :usuarioId 
        AND (:busqueda IS NULL OR :busqueda = '' 
            OR LOWER(r.tituloLibro) LIKE LOWER(CONCAT('%', :busqueda, '%')) 
            OR LOWER(r.autorLibro) LIKE LOWER(CONCAT('%', :busqueda, '%')))
    """)
    fun findPrestadosAMi(
        @Param("usuarioId") usuarioId: Long,
        @Param("busqueda") busqueda: String?,
        pageable: Pageable
    ): Page<Reserva>

    @Query("""
        SELECT r FROM Reserva r 
        WHERE r.duenioId = :usuarioId 
        AND (:busqueda IS NULL OR :busqueda = '' 
            OR LOWER(r.tituloLibro) LIKE LOWER(CONCAT('%', :busqueda, '%')) 
            OR LOWER(r.autorLibro) LIKE LOWER(CONCAT('%', :busqueda, '%')))
    """)
    fun findPrestadosPorMi(
        @Param("usuarioId") usuarioId: Long,
        @Param("busqueda") busqueda: String?,
        pageable: Pageable
    ): Page<Reserva>

    @Query(
        """
        SELECT r.resenia
        FROM Reserva r
        WHERE r.libroId = :id
    """
    )
    fun findReseniaByLibroId(@Param("id") libroId: ObjectId, pageable: Pageable): Page<Resenia>

    fun existsByLibroIdAndFechaDesdeAfter(libroId: ObjectId, hoy: LocalDate): Boolean

    fun findByLibroIdAndFechaDesdeLessThanEqualAndFechaHastaGreaterThanEqual(
        libroId: ObjectId,
        hasta: LocalDate,
        desde: LocalDate
    ): List<Reserva>
}