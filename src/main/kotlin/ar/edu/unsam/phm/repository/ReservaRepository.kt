package ar.edu.unsam.phm.repository

import ar.edu.unsam.phm.domain.Resenia
import ar.edu.unsam.phm.domain.Reserva
import ar.edu.unsam.phm.dto.PromedioPorTipoDTO
import org.bson.types.ObjectId
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
interface ReservaRepository : JpaRepository<Reserva, Long> {
    fun findByLibroId(libroId: ObjectId): List<Reserva>

    fun existsByLectorIdAndFechaHastaGreaterThanEqual(lectorId: Long, fecha: LocalDate): Boolean

    fun existsByLibroIdAndFechaDesdeLessThanEqualAndFechaHastaGreaterThanEqual(
        libroId: ObjectId,
        hasta: LocalDate,
        desde: LocalDate
    ): Boolean

    fun countByLectorId(lectorId: Long): Long
    fun countByLibroIdIn(librosIds: List<ObjectId?>): Long

    fun existsByLibroIdAndFechaDesdeAfter(libroId: ObjectId, hoy: LocalDate): Boolean

    fun findByLibroIdAndFechaDesdeLessThanEqualAndFechaHastaGreaterThanEqual(
        libroId: ObjectId,
        hasta: LocalDate,
        desde: LocalDate
    ): List<Reserva>

    fun countByLibroId(idLibro: ObjectId): Long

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

    @Query("""
        SELECT new ar.edu.unsam.phm.dto.PromedioPorTipoDTO(r.tipoLibro, AVG(re.rating))
        FROM Reserva r
        JOIN r.resenia re
        WHERE re IS NOT NULL
        GROUP BY r.tipoLibro
    """)
    fun obtenerPromedioCalificacionPorTipo(): List<PromedioPorTipoDTO>
}