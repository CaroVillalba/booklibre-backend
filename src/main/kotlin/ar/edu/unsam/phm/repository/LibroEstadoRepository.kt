package ar.edu.unsam.phm.repository

import ar.edu.unsam.phm.domain.LibroEstado
import ar.edu.unsam.phm.dto.EstadoCatalogoKPI
import ar.edu.unsam.phm.dto.EstadoCatalogoProjection
import org.bson.types.ObjectId
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
interface LibroEstadoRepository : JpaRepository<LibroEstado, Long> {

    fun findByMongoId(mongoId: ObjectId): LibroEstado?

    @Query("""
    SELECT
        COUNT(DISTINCT le.id)                               AS total,
        COUNT(DISTINCT activa.id)                           AS prestados,
        (SELECT COUNT(le2.id) FROM LibroEstado le2
            WHERE le2.activo = true
            AND NOT EXISTS (SELECT r FROM Reserva r WHERE r.libroId = le2.mongoId))
                                                            AS disponiblesNuncaReservados,
        (SELECT COUNT(DISTINCT le3.id) FROM LibroEstado le3
            WHERE le3.activo = true
            AND NOT EXISTS (SELECT r FROM Reserva r WHERE r.libroId = le3.mongoId
                AND r.fechaDesde <= :hoy AND r.fechaHasta >= :hoy)
            AND EXISTS (SELECT r FROM Reserva r WHERE r.libroId = le3.mongoId
                AND r.fechaDesde > :hoy))
                                                            AS disponiblesReservadosAFuturo,
        (SELECT COUNT(DISTINCT le4.id) FROM LibroEstado le4
            WHERE le4.activo = true
            AND NOT EXISTS (SELECT r FROM Reserva r WHERE r.libroId = le4.mongoId
                AND r.fechaDesde <= :hoy AND r.fechaHasta >= :hoy)
            AND NOT EXISTS (SELECT r FROM Reserva r WHERE r.libroId = le4.mongoId
                AND r.fechaDesde > :hoy)
            AND EXISTS (SELECT r FROM Reserva r WHERE r.libroId = le4.mongoId
                AND r.fechaHasta < :hoy))
                                                            AS disponiblesDevueltos
    FROM LibroEstado le
    LEFT JOIN Reserva activa
        ON activa.libroId = le.mongoId
        AND activa.fechaDesde <= :hoy AND activa.fechaHasta >= :hoy
    WHERE le.activo = true
""")
    fun getEstadoCatalogo(@Param("hoy") hoy: LocalDate): EstadoCatalogoProjection
}