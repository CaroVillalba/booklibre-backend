package ar.edu.unsam.phm.repository

import ar.edu.unsam.phm.domain.Genero
import ar.edu.unsam.phm.domain.Libro
import ar.edu.unsam.phm.domain.Usuario
import ar.edu.unsam.phm.repository.projections.LibroUsuarioProjection
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.EntityGraph
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.LocalDate
import java.util.Optional

interface LibroRepository : JpaRepository<Libro, Long> {


    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////

    fun findByTituloOrAutorIgnoreCaseAndActivoTrue(titulo: String, autor: String): List<Libro> // Este se usa?
    fun existsByDuenioAndActivoTrue(duenioId: Long): Boolean
    fun findLibroByIdAndActivo(id: String, activo: Boolean): Optional<Libro>

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////

    @EntityGraph(attributePaths = ["reservas", "reservas.lector", "reservas.resenia", "reservas.resenia.autor", "duenio"])
    fun findByIdAndActivoTrue(id: String): Optional<Libro>

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////

    @Query("""{
        'activo': true,
        'titulo': { ${'$'}regex: ?0, ${'$'}options: 'i' },
        'genero': { ${'$'}in: ?1 },
        'cantidadPaginas': { ${'$'}gte: ?2, ${'$'}lte: ?3 }
    }""")
    fun searchPagedAndOrdered(
        titulo: String?,
        generos: List<Genero>?,
        paginasMin: Int?,
        paginasMax: Int?,
        isbn13: String?,
        prestadoPorUsuario: String?,
        desde: LocalDate,
        hasta: LocalDate,
        pageable: Pageable
    ): Page<Libro>

    @Query("""
        SELECT l
        FROM Libro l
        WHERE l.duenio.id = :duenioId
          AND l.activo = true 
          AND NOT EXISTS (
              SELECT r
              FROM Reserva r
              WHERE r.libro = l
                AND :hoy BETWEEN r.fechaDesde AND r.fechaHasta
          )
    """)
    @EntityGraph(attributePaths = ["reservas"])
    fun findDisponiblesByDuenioId(
        @Param("duenioId") duenioId: Long,
        @Param("hoy") hoy: LocalDate,
        pageable: Pageable
    ): Page<Libro>

    @Query("""
        SELECT l
        FROM Libro l
        WHERE l.duenio.id = :duenioId
          AND l.activo = true
          AND EXISTS (
              SELECT r
              FROM Reserva r
              WHERE r.libro = l
                AND :hoy BETWEEN r.fechaDesde AND r.fechaHasta
          )
    """)
    @EntityGraph(attributePaths = ["reservas"])
    fun findPrestadosByDuenioId(
        @Param("duenioId") duenioId: Long,
        @Param("hoy") hoy: LocalDate,
        pageable: Pageable
    ): Page<Libro>

    @Query("""
        SELECT
            l.id as id,
            l.titulo as titulo,
            l.imgUrl as imgUrl,
            l.autor as autor,
            l.genero as genero,
            CASE
                WHEN EXISTS (
                    SELECT r
                    FROM Reserva r
                    WHERE r.libro = l
                      AND :hoy BETWEEN r.fechaDesde AND r.fechaHasta
                )
                THEN false
                ELSE true
            END as disponible,
            l.fechaAgregado as fechaAgregado
        FROM Libro l
        WHERE l.duenio.id = :duenioId
          AND l.activo = true
    """)
    @EntityGraph(attributePaths = ["reservas"])
    fun findTodosConDisponibilidadByDuenioId(
        @Param("duenioId") duenioId: Long,
        @Param("hoy") hoy: LocalDate,
        pageable: Pageable
    ): Page<LibroUsuarioProjection>
}
