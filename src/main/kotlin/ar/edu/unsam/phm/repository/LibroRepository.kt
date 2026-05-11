package ar.edu.unsam.phm.repository

import ar.edu.unsam.phm.domain.Genero
import ar.edu.unsam.phm.domain.Libro
import ar.edu.unsam.phm.domain.Reserva
import org.bson.types.ObjectId
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.data.mongodb.repository.Query
import com.mongodb.client.model.Filters.nin
import java.time.LocalDate
import java.util.Optional

interface LibroRepository : MongoRepository<Libro, ObjectId> {
    fun existsByDuenioIdAndActivoTrue(duenioId: Long?): Boolean
    fun findLibroByIdAndActivo(id: ObjectId, activo: Boolean): Optional<Libro>

    fun findByIdAndActivoTrue(id: ObjectId): Optional<Libro>
    fun findByDuenioIdAndActivoTrue(duenioId: Long?, pageable: Pageable): Page<Libro>

    @Query("{ 'reservas.id' : ?0} ")
    fun findLibroByReservaId(reservaId : Long): Optional<Libro>

    fun countByDuenioIdAndActivoTrueAndIdNotIn(duenioId: Long, idsReservados: List<ObjectId>): Long

    fun countByDuenioIdAndActivoTrueAndIdIn(duenioId: Long, idsReservados: List<ObjectId>): Long

    @Query("{ '\$or': [ { 'titulo': { \$regex: ?0, \$options: 'i' } }, { 'autor': { \$regex: ?0, \$options: 'i' } } ] }", fields = "{ '_id': 1 }")
    fun findIdsByBusqueda(busqueda: String): List<Libro>

    fun findByDuenioId(duenioId: Long): List<Libro>

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////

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
*/

    @Query($$"{ 'duenioId': ?0, 'activo': true, '_id': { '$nin': ?1 } }")
    fun findDisponiblesByDuenioId(
        duenioId: Long,
        idsReservados: List<ObjectId>,
        pageable: Pageable
    ): Page<Libro>

    @Query($$"{ 'duenioId': ?0, 'activo': true, '_id': { '$in': ?1 } }")
    fun findPrestadosByDuenioId(
        duenioId: Long,
        idsReservados: List<ObjectId>,
        pageable: Pageable
    ): Page<Libro>

    @Query("{ 'duenioId': ?0, 'activo': true }")
    fun findTodosByDuenioId(
        duenioId: Long,
        pageable: Pageable
    ): Page<Libro>
}
