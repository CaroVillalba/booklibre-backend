package ar.edu.unsam.phm.repository

import ar.edu.unsam.phm.domain.Genero
import ar.edu.unsam.phm.domain.Libro
import ar.edu.unsam.phm.domain.Reserva
import ar.edu.unsam.phm.repository.projections.LibroConClicks
import ar.edu.unsam.phm.repository.projections.LibrosPaginadosClicks
import org.bson.types.ObjectId
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.data.mongodb.repository.Query
import com.mongodb.client.model.Filters.nin
import org.springframework.data.mongodb.repository.Aggregation
import java.time.LocalDate
import java.util.Optional
import  com.mongodb.client.model.Aggregates.match
import org.springframework.data.domain.Slice

interface LibroRepository : MongoRepository<Libro, ObjectId> {
    fun existsByDuenioIdAndActivoTrue(duenioId: Long?): Boolean
    fun findLibroByIdAndActivo(id: ObjectId, activo: Boolean): Optional<Libro>

    fun findByIdAndActivoTrue(id: ObjectId): Optional<Libro>
    fun findByDuenioIdAndActivoTrue(duenioId: Long?, pageable: Pageable): Page<Libro>

    @Query($$"{ 'duenioId': ?0, 'activo': true, 'reservas': { '$not': { '$elemMatch': { 'fechaDesde': { '$lte': ?1 },'fechaHasta': { '$gte': ?1 } } } } }", count = true)
    fun countDisponiblesByDuenioId(duenioId: Long, hoy: LocalDate): Long

    @Query($$"{ 'duenioId': ?0, 'activo': true, 'reservas': { '$elemMatch': { 'fechaDesde': { '$lte': ?1 },'fechaHasta': { '$gte': ?1 } } } }", count = true)
    fun countPrestadosByDuenioId(duenioId: Long, hoy: LocalDate): Long

    @Query($$"{ '$or': [ { 'titulo': { $regex: ?0, $options: 'i' } }, { 'autor': { $regex: ?0, $options: 'i' } } ] }", fields = "{ '_id': 1 }")
    fun findIdsByBusqueda(busqueda: String): List<Libro>

    fun findByDuenioId(duenioId: Long): List<Libro>

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////

    @Query(
        $$"""
        {
            'activo': true,
            $and: [
                {
                    $or: [
                        { 'titulo': { $regex: ?0, $options: 'i' } },
                        { 'autor': { $regex: ?0, $options: 'i' } }
                    ]
                },
                { 'genero': { $in: ?1 } },
                {
                    $or: [
                        { 'cantidadPaginas': { $gte: ?2 } },
                        { $expr: { $eq: [?2, null] } }
                    ]
                },
                {
                    $or: [
                        { 'cantidadPaginas': { $lte: ?3 } },
                        { $expr: { $eq: [?3, null] } }
                    ]
                },
                { 'isbn13': { $regex: ?4, $options: 'i' } },
                {
                    $or: [
                        { 'duenioId': ?5 },
                        { $expr: { $eq: [?5, null] } }
                    ]
                }
            ],
            'reservas': {
                $not: {
                    $elemMatch: {
                        $and: [
                            { 'fechaDesde': { $lte: ?7 } },
                            { 'fechaHasta': { $gte: ?6 } }
                        ]
                    }
                }
            }
        }
    """
    )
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

    @Query(
        $$"""
        {
            'activo': true,
            $and: [
                {
                    $or: [
                        { 'titulo': { $regex: ?0, $options: 'i' } },
                        { 'autor': { $regex: ?0, $options: 'i' } }
                    ]
                },
                {
                    $or: [
                        { 'cantidadPaginas': { $gte: ?1 } },
                        { $expr: { $eq: [?1, null] } }
                    ]
                },
                {
                    $or: [
                        { 'cantidadPaginas': { $lte: ?2 } },
                        { $expr: { $eq: [?2, null] } }
                    ]
                },
                { 'isbn13': { $regex: ?3, $options: 'i' } },
                {
                    $or: [
                        { 'duenioId': ?4 },
                        { $expr: { $eq: [?4, null] } }
                    ]
                }
            ],
            'reservas': {
                $not: {
                    $elemMatch: {
                        $and: [
                            { 'fechaDesde': { $lte: ?6 } },
                            { 'fechaHasta': { $gte: ?5 } }
                        ]
                    }
                }
            }
        }
    """
    )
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
*/


    @Aggregation(pipeline = [
        $$"{\$match: { 'duenioId': ?0, 'activo': true, 'reservas': { '$not': { '$elemMatch': { 'fechaDesde': { '$lte': ?1 },'fechaHasta': { '$gte': ?1 } } } } }}",
        "{\$lookup: { from: \"analytics/clicksLibro\", localField: \"_id\", foreignField: \"libroId\", as: \"clicks\"}}",
        "{\$sort: { ?4: ?5 }}",
        "{\$addFields: {clickCount: { \$size: '\$clicks' }}}",
        "{\$project: { clicks: 0 }}",
        $$$"""{
            $facet: {
                metadata: [{ $count: "total"}],
                data: [
                    {$skip: ?2},
                    {$limit: ?3},
                    {
                        $replaceRoot: {
                            newRoot: {
                                libro: $$ROOT,
                                clickCount: "$clickCount"
                            }
                        }
                    }
                ]   
            } 
        }
        """
    ])
    fun findDisponiblesByDuenioId(
        duenioId: Long,
        hoy: LocalDate,
        skip: Long,
        limit: Long,
        sortField: String,
        sortDirection: Int
    ): LibrosPaginadosClicks

    @Aggregation(pipeline = [
        $$"{\$match: {'duenioId': ?0, 'activo': true, 'reservas': { '$not': { '$elemMatch': { 'fechaDesde': { '$lte': ?1 },'fechaHasta': { '$gte': ?1 } } } } }}",
        "{\$lookup: { from: \"analytics/clicksLibro\", localField: \"_id\", foreignField: \"libroId\", as: \"clicks\"}}",
        "{\$sort: { ?4: ?5 }}",
        "{\$addFields: {clickCount: { \$size: '\$clicks' }}}",
        "{\$project: { clicks: 0 }}",
        $$$"""{
            $facet: {
                metadata: [{ $count: "total"}],
                data: [
                    {$skip: ?2},
                    {$limit: ?3},
                    {
                        $replaceRoot: {
                            newRoot: {
                                libro: $$ROOT,
                                clickCount: "$clickCount"
                            }
                        }
                    }
                ]   
            } 
        }
        """
    ])
    fun findPrestadosByDuenioId(
        duenioId: Long,
        hoy: LocalDate,
        skip: Long,
        limit: Long,
        sortField: String,
        sortDirection: Int
    ): LibrosPaginadosClicks

    @Aggregation(pipeline = [
        $$"{\$match: { 'duenioId': ?0, 'activo': true }}",
        "{\$lookup: { from: \"analytics/clicksLibro\", localField: \"_id\", foreignField: \"libroId\", as: \"clicks\"}}",
        "{\$sort: { ?3: ?4 }}",
        "{\$addFields: {clickCount: { \$size: '\$clicks' }}}",
        "{\$project: { clicks: 0 }}",
        $$$"""{
            $facet: {
                metadata: [{ $count: "total"}],
                data: [
                    {$skip: ?1},
                    {$limit: ?2},
                    {
                        $replaceRoot: {
                            newRoot: {
                                libro: $$ROOT,
                                clickCount: "$clickCount"
                            }
                        }
                    }
                ]   
            } 
        }
        """
    ])
    fun findTodosByDuenioId(
        duenioId: Long,
        skip: Long,
        limit: Long,
        sortField: String,
        sortDirection: Int
    ): LibrosPaginadosClicks

    fun countByDuenioId(duenioId: Long): Long
}
