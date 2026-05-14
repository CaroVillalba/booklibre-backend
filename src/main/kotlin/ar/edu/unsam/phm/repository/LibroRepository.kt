package ar.edu.unsam.phm.repository

import ar.edu.unsam.phm.domain.Genero
import ar.edu.unsam.phm.domain.Libro
import ar.edu.unsam.phm.domain.Reserva
import ar.edu.unsam.phm.repository.projections.LibroUsuarioProjection
import org.bson.types.ObjectId
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.data.mongodb.repository.Query
import java.time.LocalDate
import java.util.Optional

interface LibroRepository : MongoRepository<Libro, ObjectId> {
    fun findByTituloOrAutorIgnoreCaseAndActivoTrue(titulo: String, autor: String): List<Libro> // Este se usa?
    fun existsByDuenioIdAndActivoTrue(duenioId: Long?): Boolean
    fun findLibroByIdAndActivo(id: ObjectId, activo: Boolean): Optional<Libro>

    fun findByIdAndActivoTrue(id: ObjectId): Optional<Libro>
    fun findByDuenioIdAndActivoTrue(duenioId: Long?, pageable: Pageable): Page<Libro>

    @Query("{ 'reservas.id' : ?0} ")
    fun findLibroByReservaId(reservaId : Long): Optional<Libro>

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////

    @Query("""
        {
            'activo': true,
            ${'$'}and: [
                {
                    ${'$'}or: [
                        { 'titulo': { ${'$'}regex: ?0, ${'$'}options: 'i' } },
                        { 'autor': { ${'$'}regex: ?0, ${'$'}options: 'i' } }
                    ]
                },
                { 'genero': { ${'$'}in: ?1 } },
                {
                    ${'$'}or: [
                        { 'cantidadPaginas': { ${'$'}gte: ?2 } },
                        { ${'$'}expr: { ${'$'}eq: [?2, null] } }
                    ]
                },
                {
                    ${'$'}or: [
                        { 'cantidadPaginas': { ${'$'}lte: ?3 } },
                        { ${'$'}expr: { ${'$'}eq: [?3, null] } }
                    ]
                },
                { 'isbn13': { ${'$'}regex: ?4, ${'$'}options: 'i' } },
                {
                    ${'$'}or: [
                        { 'duenioId': ?5 },
                        { ${'$'}expr: { ${'$'}eq: [?5, null] } }
                    ]
                }
            ],
            'reservas': {
                ${'$'}not: {
                    ${'$'}elemMatch: {
                        ${'$'}and: [
                            { 'fechaDesde': { ${'$'}lte: ?7 } },
                            { 'fechaHasta': { ${'$'}gte: ?6 } }
                        ]
                    }
                }
            }
        }
    """)
    fun searchPagedWithGeneros(
        titulo: String,
        generos: List<Genero>,
        paginasMin: Int?,
        paginasMax: Int?,
        isbn13: String,
        duenioId: Long?,
        desde: LocalDate,
        hasta: LocalDate,
        pageable: Pageable
    ): Page<Libro>


    @Query("""
        {
            'activo': true,
            ${'$'}and: [
                {
                    ${'$'}or: [
                        { 'titulo': { ${'$'}regex: ?0, ${'$'}options: 'i' } },
                        { 'autor': { ${'$'}regex: ?0, ${'$'}options: 'i' } }
                    ]
                },
                {
                    ${'$'}or: [
                        { 'cantidadPaginas': { ${'$'}gte: ?1 } },
                        { ${'$'}expr: { ${'$'}eq: [?1, null] } }
                    ]
                },
                {
                    ${'$'}or: [
                        { 'cantidadPaginas': { ${'$'}lte: ?2 } },
                        { ${'$'}expr: { ${'$'}eq: [?2, null] } }
                    ]
                },
                { 'isbn13': { ${'$'}regex: ?3, ${'$'}options: 'i' } },
                {
                    ${'$'}or: [
                        { 'duenioId': ?4 },
                        { ${'$'}expr: { ${'$'}eq: [?4, null] } }
                    ]
                }
            ],
            'reservas': {
                ${'$'}not: {
                    ${'$'}elemMatch: {
                        ${'$'}and: [
                            { 'fechaDesde': { ${'$'}lte: ?6 } },
                            { 'fechaHasta': { ${'$'}gte: ?5 } }
                        ]
                    }
                }
            }
        }
    """)
    fun searchPagedWithoutGeneros(
        titulo: String,
        paginasMin: Int?,
        paginasMax: Int?,
        isbn13: String,
        duenioId: Long?,
        desde: LocalDate,
        hasta: LocalDate,
        pageable: Pageable
    ): Page<Libro>

    /*
    @Query(
        $$"""{
        'activo': true,
        $and: [
            { $or: [
                { 'titulo': { $regex: ?0, $options: 'i' } },
                { 'autor': { $regex: ?0, $options: 'i' } }
            ]},
            { 'genero': { $in: ?1 } },
            { 'cantidadPaginas': { $gte: ?2, $lte: ?3 } }
        ]
    }"""
    )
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
    */
}
