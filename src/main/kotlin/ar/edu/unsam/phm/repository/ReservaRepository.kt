package ar.edu.unsam.phm.repository
import ar.edu.unsam.phm.domain.Libro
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
import java.util.Optional

@Repository
interface ReservaRepository : JpaRepository<Reserva, Long> {
    fun findByLibroId(libroId: ObjectId): List<Reserva>

    @Query("""
        SELECT r
        FROM Reserva r
        WHERE :hoy BETWEEN r.fechaDesde AND r.fechaHasta
    """)
    fun findByFechaDesdeAndFechaHasta(
        @Param("hoy") hoy: LocalDate
    ): List<Reserva>

    @Query("""
        SELECT r FROM Reserva r 
        WHERE r.lector.id = :usuarioId 
        AND (:libroIds IS NULL OR r.libroId IN :libroIds)
    """)
    fun findPrestadosAMi(
        @Param("usuarioId") usuarioId: Long,
        @Param("libroIds") libroIds: List<ObjectId>?,
        pageable: Pageable
    ): Page<Reserva>

    @Query("""
        SELECT r FROM Reserva r 
        WHERE r.libroId IN :libroIds
    """)
    fun findPrestadosPorMi(
        @Param("libroIds") libroIds: List<ObjectId>,
        pageable: Pageable
    ): Page<Reserva>




/*
    @Query("""
        SELECT r.resenia
        FROM Reserva r
        WHERE r.libroId = :id
    """)
    fun findReseniaByLibroId(@Param("id") libroId: ObjectId, pageable: Pageable): Page<Resenia>

    @EntityGraph(attributePaths = ["libro", "libro.reservas"])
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

    @Query("""
    SELECT r.libroId, COUNT(r)
    FROM Reserva r
    WHERE r.libroId IN :ids
    GROUP BY r.libroId
""")
    fun countReservasTotales(ids: List<Long>): List<Array<Any>>

    @Query("""
    SELECT r FROM Reserva r
    JOIN FETCH r.lector
    JOIN FETCH r.libro l
    LEFT JOIN FETCH l.reservas
    LEFT JOIN FETCH r.resenia
    WHERE r.id = :reservaId
""")
    fun findByIdWithLibroAndReservas(reservaId: Long): Optional<Reserva>
 */
}