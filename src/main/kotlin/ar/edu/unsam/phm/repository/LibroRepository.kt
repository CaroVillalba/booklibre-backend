package ar.edu.unsam.phm.repository

import ar.edu.unsam.phm.domain.Genero
import ar.edu.unsam.phm.domain.Libro
import ar.edu.unsam.phm.domain.Usuario
import ar.edu.unsam.phm.dto.LibroUsuarioDTO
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

    fun findByTituloOrAutorIgnoreCase(titulo: String, autor: String): List<Libro>
    fun findByDuenio(duenio: Usuario): List<Libro>

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////

    @EntityGraph(attributePaths = ["reservas", "reservas.lector", "reservas.resenia", "reservas.resenia.autor", "duenio"])
    override fun findById(id: Long): Optional<Libro>

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////


    @Query("""
        SELECT AVG(r.resenia.rating)
        FROM Reserva r
        WHERE r.libro.id = :libroId
          AND r.resenia IS NOT NULL
    """)
    fun findRatingPromedioByLibroId(
        @Param("libroId") libroId: Long
    ): Double?



    @Query("""
    SELECT DISTINCT l FROM Libro l
    LEFT JOIN FETCH l.duenio
    LEFT JOIN FETCH l.reservas r
    LEFT JOIN FETCH r.lector
    LEFT JOIN FETCH r.resenia res
    LEFT JOIN FETCH res.autor
    WHERE (:titulo IS NULL OR :titulo = '' OR LOWER(l.titulo) LIKE LOWER(CONCAT('%', :titulo, '%')) OR LOWER(l.autor) LIKE LOWER(CONCAT('%', :titulo, '%')))
    AND (COALESCE(:generos, NULL) IS NULL OR l.genero IN :generos)
    AND (:paginasMin IS NULL OR l.cantidadPaginas >= :paginasMin)
    AND (:paginasMax IS NULL OR l.cantidadPaginas <= :paginasMax)
    AND (:isbn13 IS NULL OR :isbn13 = '' OR l.isbn13 LIKE CONCAT('%', :isbn13, '%'))
    AND (:prestadoPorUsuario IS NULL OR :prestadoPorUsuario = '' OR LOWER(l.duenio.nombre) LIKE LOWER(CONCAT('%', :prestadoPorUsuario, '%')))
    AND NOT EXISTS (
        SELECT 1 FROM l.reservas res 
        WHERE NOT (res.fechaHasta < :desde OR res.fechaDesde > :hasta)
    )
""")
    fun searchPagedAndOrdered(
        @Param("titulo") titulo: String?,
        @Param("generos") generos: List<Genero>?,
        @Param("paginasMin") paginasMin: Int?,
        @Param("paginasMax") paginasMax: Int?,
        @Param("isbn13") isbn13: String?,
        @Param("prestadoPorUsuario") prestadoPorUsuario: String?,
        @Param("desde") desde: LocalDate,
        @Param("hasta") hasta: LocalDate,
        pageable: Pageable
    ): Page<Libro>


    @Query("""
        SELECT l
        FROM Libro l
        WHERE l.duenio.id = :duenioId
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
    """)
    @EntityGraph(attributePaths = ["reservas"])
    fun findTodosConDisponibilidadByDuenioId(
        @Param("duenioId") duenioId: Long,
        @Param("hoy") hoy: LocalDate,
        pageable: Pageable
    ): Page<LibroUsuarioProjection>

    fun tieneLibrosDeDuenio(duenio: Usuario): Boolean{
        return findByDuenio(duenio).isNotEmpty()
    }
}
