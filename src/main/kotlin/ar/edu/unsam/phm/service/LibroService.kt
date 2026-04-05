package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.domain.Genero
import ar.edu.unsam.phm.domain.Libro
import ar.edu.unsam.phm.domain.LibroRepository
import ar.edu.unsam.phm.domain.Usuario
import ar.edu.unsam.phm.dto.FiltroLibroDTO
import ar.edu.unsam.phm.dto.LibroDTO
import ar.edu.unsam.phm.dto.LibroUsuarioDTO
import ar.edu.unsam.phm.dto.PageDTO
import ar.edu.unsam.phm.exception.BusinessException
import ar.edu.unsam.phm.exception.ElementDoesNotExistException
import ar.edu.unsam.phm.mapper.LibroMapper
import jakarta.transaction.Transactional
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import java.time.LocalDate
import kotlin.jvm.optionals.getOrNull

@Service
class LibroService {

    @Autowired
    lateinit private var libroRepository: LibroRepository
    @Autowired
    lateinit private var reservaService: ReservaService
    @Autowired
    lateinit private var usuarioService: UsuarioService

    fun obtenerPorId(id: Int): Libro {
        val libro = libroRepository.findById(id.toLong()).getOrNull()
            ?: throw ElementDoesNotExistException("Libro $id no encontrado")
        return libro
    }

    fun getLectorActual(userId: Int): Usuario {
        return usuarioService.getUsuarioPorId(userId)
    }

    fun obtenerLibroParaEdicion(id: Int, userId: Int): Libro {
        val libro = obtenerPorId(id)
        val usuario = getLectorActual(userId)

        if (libro.duenio?.id != usuario.id) {
            throw BusinessException("No tenés permisos para editar este libro")
        }

        return libro
    }

    //Ver Json view
    fun buscarLibrosPaginados(filtros: FiltroLibroDTO, userId: Int): PageDTO<LibroDTO> {

        //las validaciones podrían ir dentro del Filtro (no filtroDTO)
        val generosEnum = filtros.generos?.map { Genero.valueOf(it.uppercase()) }//se puede mapear derecho con jackson
        val lector = getLectorActual(userId)


        val librosFiltrados = libroRepository.searchConFiltros(
            filtros.titulo,
            generosEnum,
            filtros.paginasMin,
            filtros.paginasMax,
            filtros.isbn,
            filtros.prestadoPorUsuario
        ) { libro -> reservaService.libroEstaDisponible(libro, filtros.desde, filtros.hasta) }


        val librosDTO = librosFiltrados.map {
            LibroMapper.toDTO(it, lector, filtros.desde, filtros.hasta)
        }


        val librosOrdenados = ordenarLibros(librosDTO, filtros.sortBy, filtros.direction)

        return paginarLibros(librosOrdenados, filtros.page, filtros.size)
    }

    //Mandar al repo (ver entrega que viene)

    private fun ordenarLibros(libros: List<LibroDTO>, sortBy: String, direction: String): List<LibroDTO> {
        val comparator: Comparator<LibroDTO> = when (sortBy.lowercase()) {
            "titulo" -> compareBy { it.titulo.lowercase() }
            "autor" -> compareBy { it.autor.lowercase() }
            "duenionombre" -> compareBy { it.duenioNombre.lowercase() }
            else -> compareBy { it.titulo.lowercase() }
        }

        return if (direction.equals("desc", ignoreCase = true)) {
            libros.sortedWith(comparator.reversed())
        } else {
            libros.sortedWith(comparator)
        }
    }

    private fun paginarLibros(libros: List<LibroDTO>, page: Int, size: Int): PageDTO<LibroDTO> {
        val totalElements = libros.size
        val totalPages = if (totalElements == 0) 0 else (totalElements + size - 1) / size
        val fromIndex = page * size

        val content = if (fromIndex >= totalElements) {
            emptyList()
        } else {
            val toIndex = minOf(fromIndex + size, totalElements)
            libros.subList(fromIndex, toIndex)
        }

        return PageDTO(
            content = content,
            page = page,
            size = size,
            totalElements = totalElements,
            totalPages = totalPages
        )
    }

    @Transactional
    fun crearLibro(libro: Libro) {
        validar(libro)
        libroRepository.save(libro)
    }

    @Transactional
    fun actualizarLibro(libro: Libro) {
        validar(libro)
        libroRepository.save(libro)
    }

    fun getLibrosDeDuenioPaginados(
        usuarioId: Int,
        page: Int,
        size: Int,
        sortBy: String,
        direction: String,
        estado: String,
    ): PageDTO<LibroUsuarioDTO> {
        val librosOrdenados = libroRepository.librosDeDuenioFiltradosYOrdenados(
            usuarioId = usuarioId,
            estado = estado,
            sortBy = sortBy,
            direction = direction
        )

        val totalElements = librosOrdenados.size
        val totalPages = if (totalElements == 0) 0 else (totalElements + size - 1) / size
        val fromIndex = page * size

        val content = if (fromIndex >= totalElements) {
            emptyList()
        } else {
            val toIndex = minOf(fromIndex + size, totalElements)
            librosOrdenados.subList(fromIndex, toIndex)
        }

        return PageDTO(
            content = content,
            page = page,
            size = size,
            totalElements = totalElements,
            totalPages = totalPages,
        )
    }

    private fun validar(libro: Libro) {
        if (libro.titulo.isNullOrBlank()) throw BusinessException("El título es obligatorio")
        if (libro.autor.isNullOrBlank()) throw BusinessException("El autor es obligatorio")
        if (libro.isbn13 == null || libro.isbn13?.length != 13 || !libro.isbn13!!.all { it.isDigit() }) {
            throw BusinessException("El ISBN13 debe tener exactamente 13 dígitos numéricos")
        }
        if (libro.cantidadPaginas == null || libro.cantidadPaginas!! <= 0) {
            throw BusinessException("La cantidad de páginas debe ser mayor a 0")
        }
        if (libro.imgUrl.isNullOrBlank()) throw BusinessException("La URL de la imagen es obligatoria")
        if (libro.editorial.isNullOrBlank()) throw BusinessException("La editorial es obligatoria")
        if (libro.fechaPublicacion.isAfter(LocalDate.now())) {
            throw BusinessException("La fecha de publicación no puede ser posterior a hoy")
        }
    }

    @Transactional
    fun eliminarLibro(idLibro : Int) {
        val libro = obtenerPorId(idLibro)

        if(!libro.estaDisponibleHoy()){
            throw BusinessException("No se puede eliminar el libro porque actualmente está prestado")
        }

        if(libro.tieneReservasFuturas()) {
            throw BusinessException("No se puede eliminar el libro porque tiene reservas futuras")
        }

        libroRepository.delete(libro)
    }
}