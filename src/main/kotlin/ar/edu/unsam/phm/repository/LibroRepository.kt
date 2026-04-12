package ar.edu.unsam.phm.repository

import ar.edu.unsam.phm.domain.Genero
import ar.edu.unsam.phm.domain.Libro
import ar.edu.unsam.phm.domain.Usuario
import ar.edu.unsam.phm.dto.LibroUsuarioDTO
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.LocalDate

interface LibroRepository : JpaRepository<Libro, Long> {
    fun findByTituloOrAutorIgnoreCase(titulo: String, autor: String): List<Libro>
    fun findByDuenio(duenio: Usuario): List<Libro>

    @Query("""SELECT l
                    FROM Libro l
                    WHERE l.titulo LIKE :titulo AND
                          l.genero IN (:generos) AND
                          l.cantidadPaginas >= :paginasMin AND
                          l.cantidadPaginas <= :paginasMax AND
                          l.isbn13 LIKE :isbn13""")
    fun searchFiltered(@Param("titulo") titulo: String?,
                       @Param("generos") generos: List<Genero>?,
                       @Param("paginasMin") paginasMin: Int?,
                       @Param("paginasMax") paginasMax: Int?,
                       @Param("isbn13") isbn13: String?): MutableList<Libro>

    /*
    fun searchConFiltros(
        titulo: String?,
        generos: List<Genero>?,
        paginasMin: Int?,
        paginasMax: Int?,
        isbn: String?,
        prestadoPorUsuario: String?,
        estaDisponible: (Libro) -> Boolean
    ): List<Libro> {
        return findAll().filter { libro ->
            (titulo.isNullOrBlank() || libro.titulo.contains(titulo, ignoreCase = true) || libro.autor.contains(titulo, ignoreCase = true)) &&
                    (generos.isNullOrEmpty() || libro.genero in generos) &&
                    (paginasMin == null || libro.cantidadPaginas  >= paginasMin) &&
                    (paginasMax == null || libro.cantidadPaginas <= paginasMax) &&
                    (isbn.isNullOrBlank() || libro.isbn13.contains(isbn, ignoreCase = true)) &&
                    (prestadoPorUsuario.isNullOrBlank() || libro.duenio?.nombre?.contains(prestadoPorUsuario, ignoreCase = true) ?: false) &&
                    estaDisponible(libro)
        }
    }
    */


    @Query("""
    SELECT DISTINCT l FROM Libro l
    LEFT JOIN FETCH l.duenio
    LEFT JOIN FETCH l.reservas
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
    //Pageable tambien maneja el ordenamiento aparte de la paginacion

    /*
    fun searchLibrosPaginadosYOrdenados(
        titulo: String?,
        generos: List<Genero>?,
        paginasMin: Int?,
        paginasMax: Int?,
        isbn: String?,
        prestadoPorUsuario: String?,
        estaDisponible: (Libro) -> Boolean,
        sortBy: String,
        direction: String
    ): List<Libro> {

        val librosFiltrados = searchFiltered(
            titulo,
            generos,
            paginasMin,
            paginasMax,
            isbn
            //TODO terminar estas dos
            //prestadoPorUsuario,
            //estaDisponible
        )

        val comparator: Comparator<Libro> = when (sortBy.lowercase()) {
            "titulo" -> compareBy { it.titulo?.lowercase() }
            "autor" -> compareBy { it.autor?.lowercase() }
            "duenionombre" -> compareBy { it.duenio?.nombre?.lowercase() ?: "" }
            else -> compareBy { it.titulo?.lowercase() }
        }

        return if (direction.equals("desc", ignoreCase = true)) {
            librosFiltrados.sortedWith(comparator.reversed())
        } else {
            librosFiltrados.sortedWith(comparator)
        }
    }
    */

    fun librosDeDuenioFiltradosYOrdenados(
        duenio: Usuario,
        estado: String,
        sortBy: String,
        direction: String
    ): List<LibroUsuarioDTO> {
        val librosDelDuenio = findByDuenio(duenio)
            .map { libro ->
                LibroUsuarioDTO(
                    id = libro.id,
                    titulo = libro.titulo,
                    imgUrl = libro.imgUrl,
                    autor = libro.autor,
                    genero = libro.genero!!,
                    disponible = libro.estaDisponibleHoy(),
                    fechaAgregado = libro.fechaAgregado,
                )
            }

        val librosFiltrados = when (estado.uppercase()) {
            "DISPONIBLE" -> librosDelDuenio.filter { it.disponible }
            "PRESTADO" -> librosDelDuenio.filter { !it.disponible }
            else -> librosDelDuenio
        }

        return when (sortBy.lowercase()) {
            "titulo" -> {
                if (direction.equals("desc", ignoreCase = true)) {
                    librosFiltrados.sortedByDescending { it.titulo.lowercase() }
                } else {
                    librosFiltrados.sortedBy { it.titulo.lowercase() }
                }
            }
            "disponibilidad" -> {
                if (direction.equals("desc", ignoreCase = true)) {
                    librosFiltrados.sortedByDescending { it.disponible }
                } else {
                    librosFiltrados.sortedBy { it.disponible }
                }
            }
            "fechaagregado" -> {
                if (direction.equals("desc", ignoreCase = true)) {
                    librosFiltrados.sortedByDescending { it.fechaAgregado }
                } else {
                    librosFiltrados.sortedBy { it.fechaAgregado }
                }
            }
            else -> {
                if (direction.equals("desc", ignoreCase = true)) {
                    librosFiltrados.sortedByDescending { it.fechaAgregado }
                } else {
                    librosFiltrados.sortedBy { it.fechaAgregado }
                }
            }
        }.toList()
    }

    fun tieneLibrosDeDuenio(duenio: Usuario): Boolean{
        return findByDuenio(duenio).isNotEmpty()
    }
}
