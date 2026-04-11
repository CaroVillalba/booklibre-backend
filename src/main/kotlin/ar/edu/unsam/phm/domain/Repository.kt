package ar.edu.unsam.phm.domain

import ar.edu.unsam.phm.dto.LibroUsuarioDTO

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.domain.Page
import org.springframework.data.domain.Sort
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import org.springframework.data.domain.Pageable
import java.time.LocalDate

/////////////////////////////////////////////USUARIO REPOSITORY/////////////////////////////////////////////

//interface UsuarioRepository : CrudRepository<Usuario, Long> {
//
//    fun findByNombre(nombre: String): Usuario?
//    fun findByEmail(email: String): Usuario?
//
//    fun searchByExactUsername(nombre: String): Usuario? = findByNombre(nombre)
//
//    fun searchByExactEmail(email: String): Usuario? = findByEmail(email)
//
//    fun findByNombreContainsIgnoreCase(nombre: String): List<Usuario>
//
//    fun search(value: String): List<Usuario> = findByNombreContainsIgnoreCase(value)
//
//    fun existsByEmail(email: String): Boolean = findByEmail(email) != null
//
//}


//interface LibroRepository : CrudRepository<Libro, Long> {
//    fun findByTituloOrAutorIgnoreCase(titulo: String, autor: String): List<Libro>
//    fun findByDuenio(duenio: Usuario): List<Libro>
//
//    @Query("""SELECT l
//                    FROM Libro l
//                    WHERE l.titulo LIKE :titulo AND
//                          l.genero IN (:generos) AND
//                          l.cantidadPaginas >= :paginasMin AND
//                          l.cantidadPaginas <= :paginasMax AND
//                          l.isbn13 LIKE :isbn13""")
//    fun searchFiltered(@Param("titulo") titulo: String?,
//                       @Param("generos") generos: List<Genero>?,
//                       @Param("paginasMin") paginasMin: Int?,
//                       @Param("paginasMax") paginasMax: Int?,
//                       @Param("isbn13") isbn13: String?): MutableList<Libro>
//
//    /*
//    fun searchConFiltros(
//        titulo: String?,
//        generos: List<Genero>?,
//        paginasMin: Int?,
//        paginasMax: Int?,
//        isbn: String?,
//        prestadoPorUsuario: String?,
//        estaDisponible: (Libro) -> Boolean
//    ): List<Libro> {
//        return findAll().filter { libro ->
//            (titulo.isNullOrBlank() || libro.titulo.contains(titulo, ignoreCase = true) || libro.autor.contains(titulo, ignoreCase = true)) &&
//                    (generos.isNullOrEmpty() || libro.genero in generos) &&
//                    (paginasMin == null || libro.cantidadPaginas  >= paginasMin) &&
//                    (paginasMax == null || libro.cantidadPaginas <= paginasMax) &&
//                    (isbn.isNullOrBlank() || libro.isbn13.contains(isbn, ignoreCase = true)) &&
//                    (prestadoPorUsuario.isNullOrBlank() || libro.duenio?.nombre?.contains(prestadoPorUsuario, ignoreCase = true) ?: false) &&
//                    estaDisponible(libro)
//        }
//    }
//    */
//
//
//    @Query("""SELECT l
//                    FROM Libro l
//                    WHERE l.titulo LIKE :titulo AND
//                          l.genero IN (:generos) AND
//                          l.cantidadPaginas >= :paginasMin AND
//                          l.cantidadPaginas <= :paginasMax AND
//                          l.isbn13 LIKE :isbn13""")
//    fun searchPagedAndOrdered(
//        @Param("titulo") titulo: String?,
//        @Param("generos") generos: List<Genero>?,
//        @Param("paginasMin") paginasMin: Int?,
//        @Param("paginasMax") paginasMax: Int?,
//        @Param("isbn13") isbn13: String?,
//        //prestadoPorUsuario: String?,
//        //estaDisponible: (Libro) -> Boolean,
//        PageRequest: Pageable
//    ): Page<Libro>
//    //Pageable tambien maneja el ordenamiento aparte de la paginacion
//
//    /*
//    fun searchLibrosPaginadosYOrdenados(
//        titulo: String?,
//        generos: List<Genero>?,
//        paginasMin: Int?,
//        paginasMax: Int?,
//        isbn: String?,
//        prestadoPorUsuario: String?,
//        estaDisponible: (Libro) -> Boolean,
//        sortBy: String,
//        direction: String
//    ): List<Libro> {
//
//        val librosFiltrados = searchFiltered(
//            titulo,
//            generos,
//            paginasMin,
//            paginasMax,
//            isbn
//            //TODO terminar estas dos
//            //prestadoPorUsuario,
//            //estaDisponible
//        )
//
//        val comparator: Comparator<Libro> = when (sortBy.lowercase()) {
//            "titulo" -> compareBy { it.titulo?.lowercase() }
//            "autor" -> compareBy { it.autor?.lowercase() }
//            "duenionombre" -> compareBy { it.duenio?.nombre?.lowercase() ?: "" }
//            else -> compareBy { it.titulo?.lowercase() }
//        }
//
//        return if (direction.equals("desc", ignoreCase = true)) {
//            librosFiltrados.sortedWith(comparator.reversed())
//        } else {
//            librosFiltrados.sortedWith(comparator)
//        }
//    }
//    */
//
//    fun librosDeDuenioFiltradosYOrdenados(
//        duenio: Usuario,
//        estado: String,
//        sortBy: String,
//        direction: String
//    ): List<LibroUsuarioDTO> {
//        val librosDelDuenio = findByDuenio(duenio)
//            .map { libro ->
//                LibroUsuarioDTO(
//                    id = libro.id,
//                    titulo = libro.titulo,
//                    imgUrl = libro.imgUrl,
//                    autor = libro.autor,
//                    genero = libro.genero!!,
//                    disponible = libro.estaDisponibleHoy(),
//                    fechaAgregado = libro.fechaAgregado,
//                )
//            }
//
//        val librosFiltrados = when (estado.uppercase()) {
//            "DISPONIBLE" -> librosDelDuenio.filter { it.disponible }
//            "PRESTADO" -> librosDelDuenio.filter { !it.disponible }
//            else -> librosDelDuenio
//        }
//
//        return when (sortBy.lowercase()) {
//            "titulo" -> {
//                if (direction.equals("desc", ignoreCase = true)) {
//                    librosFiltrados.sortedByDescending { it.titulo.lowercase() }
//                } else {
//                    librosFiltrados.sortedBy { it.titulo.lowercase() }
//                }
//            }
//            "disponibilidad" -> {
//                if (direction.equals("desc", ignoreCase = true)) {
//                    librosFiltrados.sortedByDescending { it.disponible }
//                } else {
//                    librosFiltrados.sortedBy { it.disponible }
//                }
//            }
//            "fechaagregado" -> {
//                if (direction.equals("desc", ignoreCase = true)) {
//                    librosFiltrados.sortedByDescending { it.fechaAgregado }
//                } else {
//                    librosFiltrados.sortedBy { it.fechaAgregado }
//                }
//            }
//            else -> {
//                if (direction.equals("desc", ignoreCase = true)) {
//                    librosFiltrados.sortedByDescending { it.fechaAgregado }
//                } else {
//                    librosFiltrados.sortedBy { it.fechaAgregado }
//                }
//            }
//        }.toList()
//    }
//
//    fun tieneLibrosDeDuenio(duenio: Usuario): Boolean{
//        return findByDuenio(duenio).isNotEmpty()
//    }
//}



/////////////////////////////////////////////RESERVA REPOSITORY/////////////////////////////////////////////

/*@Repository
interface ReservaRepository : CrudRepository<Reserva, Long> {

    fun findByLibroTituloContainingIgnoreCase(
        titulo: String,
    ): List<Reserva>
//
//    fun search(value: String): List<Reserva> {
//        return elements.values.filter { reserva ->
//            reserva.libro.titulo.contains(value, ignoreCase = true) ||
//                    reserva.lector.nombre.contains(value, ignoreCase = true)
//        }
//    }

    fun findByLibroId(libroId: Long): List<Reserva>

//    fun reservasDelLibro(libro: Libro): List<Reserva> {
//        return libro.reservas
//    }

    fun findByLectorId(lectorId: Long): List<Reserva>


//    fun reservasDelUsuario(usuario: Usuario): List<Reserva> {
//        return elements.values.filter { it.lector.id == usuario.id }
//    }

    fun findByLibroDuenioId(duenioId: Long): List<Reserva>
//
//    fun reservasRecibidas(usuario: Usuario): List<Reserva> {
//        return elements.values.filter { it.libro.duenio?.id == usuario.id }
//    }
//
//    fun existeReservaSuperpuesta(libro: Libro, desde: LocalDate, hasta: LocalDate): Boolean {
//        return reservasDelLibro(libro).any { it.seSuperponeConRango(desde, hasta) }
//    }
//
//    fun libroEstaDisponible(libro: Libro, desde: LocalDate, hasta: LocalDate): Boolean {
//        return !existeReservaSuperpuesta(libro, desde, hasta)
//    }

    fun countByLectorId(lectorId: Long): Int

//    fun cantidadReservasDuenio(duenioId: Long): Int {
//        return elements.values.count { it.libro.duenio?.id == duenioId }
//    }

    fun countByLibroDuenioId(duenioId: Long): Int

//    fun cantidadReservasDelUsuario(lectorId: Long): Int {
//        return elements.values.count { it.lector.id == lectorId }
//    }

    fun existsByLibroIdAndFechaDesdeLessThanEqualAndFechaHastaGreaterThanEqual(
        libroId: Long,
        hasta: LocalDate,
        desde: LocalDate
    ): Boolean


//    fun tieneReservasActivasOFuturas(idUsuario: Int): Boolean {
//        val hoy = LocalDate.now()
//        return elements.values.any { it ->
//            it.lector.id == idUsuario &&
//                    !it.fechaHasta.isBefore(hoy)
//        }
//    }

    fun existsByLectorIdAndFechaHastaGreaterThanEqual(lectorId: Long, fecha: LocalDate): Boolean

    fun prestamosPaginadosYOrdenados(
        usuarioId: Long,
        tipo: String,
        busqueda: String?,
        sortBy: String,
        direction: String
    ): List<Reserva> {

        // Filtrar por tipo (prestados A mí vs prestados POR mí)
        val reservasFiltradas = when (tipo.uppercase()) {
            "PRESTADOS_A_MI" -> findByLectorId(usuarioId)
            "PRESTADOS_POR_MI" -> findByLibroDuenioId(usuarioId)
            else -> emptyList()
        }

        // Filtrar por búsqueda (título o autor)
        val reservasConBusqueda = if (busqueda.isNullOrBlank()) {
            reservasFiltradas
        } else {
            reservasFiltradas.filter { reserva ->
                reserva.libro.titulo.contains(busqueda, ignoreCase = true) ||
                        reserva.libro.autor.contains(busqueda, ignoreCase = true)
            }
        }

        // Ordenar
        val comparator: Comparator<Reserva> = when (sortBy.lowercase()) {
            "fechadesde" -> compareBy { it.fechaDesde }
            "fechahasta" -> compareBy { it.fechaHasta }
            "titulolibro" -> compareBy { it.libro.titulo.lowercase() }
            else -> compareBy { it.fechaDesde }
        }

        return if (direction.equals("desc", ignoreCase = true)) {
            reservasConBusqueda.sortedWith(comparator.reversed())
        } else {
            reservasConBusqueda.sortedWith(comparator)
        }
    }

}*/
//////////////////////////////////////////////////////////////////////////////////////


