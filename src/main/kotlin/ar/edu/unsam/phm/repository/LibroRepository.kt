package ar.edu.unsam.phm.repository

import ar.edu.unsam.phm.domain.Genero
import ar.edu.unsam.phm.domain.Libro
import ar.edu.unsam.phm.dto.PromedioPorTipoDTO
import ar.edu.unsam.phm.repository.projections.ClickCountProjection
import ar.edu.unsam.phm.repository.projections.LibroHomePageProjection
import ar.edu.unsam.phm.repository.projections.LibroUsuarioPageProjection
import org.bson.types.ObjectId
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.data.mongodb.repository.Aggregation
import java.time.LocalDate
import java.util.Optional

//Custom Repositroy  - inyecto mongo template - y le paso una query condicional (resuelve el asunto de las dos consultas)

interface LibroRepository : MongoRepository<Libro, ObjectId> {
    fun existsByDuenioIdAndActivoTrue(duenioId: Long?): Boolean

    fun findByIdAndActivoTrue(id: ObjectId): Optional<Libro>

    fun findByDuenioId(duenioId: Long): List<Libro>

    ///////////////////////////////////////////////////////////////////////////////////////////////////////////////

    @Aggregation(pipeline = [
        // 1. Filtrado
        $$"""
            {
            $match: {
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
                            { 'duenioNombre': { $regex: ?5, $options: 'i' } },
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
        }
    """,
        $$$"""
        {
          "$lookup": {
            "from": "clicksLibro",
            "let": {
              "libroId": "$_id"
            },
            "pipeline": [
              {
                "$match": {"$expr": {"$eq": ["$libroId","$$libroId"]}}
              },
              {
                "$count": "total"
              }
            ],
            "as": "clickInfo"
          }
        }
        """,
        // 3. Calcula clickCount
        $$$"""
            {
              "$addFields": {
                "clickCount": { 
                    "$ifNull": [{"$arrayElemAt": ["$clickInfo.total",0]},0]
                 }
              }
            }
        """,
        // 4. Filtro dinámico para filtar por generos
        // 2. Filtro dinámico para filtar por géneros
        $$"""
        {
          $match: {
            $expr: {
              $or: [
                    {
                      $and: [
                        { $eq: [?8, true] },
                        { $in: ["$genero", ?1] }
                        ]           
                    },
                    {
                      $eq: [?8, false] 
                    }
                ]           
            }
          }
        }
        """,
        // Sort por clicks
        $$"""
        {
        $sort: { ?11: ?12 }
        }
        """,
        // La foquin paginacion
        // Paginación
        $$$"""
            {
            "$facet": {
              "metadata": [{ $count: "total"}],
              "data": [
                {"$skip": ?9},
                {"$limit": ?10},
                {
                  "$replaceRoot": {
                    "newRoot": "$$ROOT"
                  }
                }
              ]
            }
          }
        """
    ])
    fun searchPaged(
        titulo: String,
        generos: List<Genero>,
        paginasMin: Int?,
        paginasMax: Int?,
        isbn13: String,
        duenioNombre: String?,
        desde: LocalDate,
        hasta: LocalDate,
        conGeneros: Boolean,
        skip: Long,
        limit: Int,
        sortBy: String,
        sortOrder: Int
    ): LibroHomePageProjection

    @Aggregation(pipeline = [
        $$"""
            {
              $match: {
                _id: { $in: ?0 }
              }
            }
        """,
        $$$"""
            {
                $lookup: {
                    "from": "clicksLibro",
                    "let": {
                        libroId: "$_id"
                    },
                    "pipeline": [
                        {
                            $match: {
                                $expr: {
                                    $eq: ["$libroId", "$$libroId"]
                                }
                            }
                        },
                        {
                            $count: "cantidadClicks"
                        }
                    ],
                    "as": "clicks"
                }
            }
        """,
        $$"""
            {
                $addFields: {
                  cantidadClicks: {
                    $ifNull: [
                      {
                        $arrayElemAt: [
                          "$clicks.cantidadClicks",
                          0
                        ]
                      },
                      0
                    ]
                  }
                }
            }
        """,
        $$"""
            {
                $project: {
                    cantidadClicks: 1
                }
            }
        """
    ])
    fun obtenerClicks(librosIds: List<ObjectId>): List<ClickCountProjection>

    ////////////////////////////////////////

    @Aggregation(pipeline = [
        // 1. Filtro base por dueño y libros activos
        $$"{$match: { 'duenioId': ?0, 'activo': true }}",

        // 2. Trae los clics de la colección externa
        $$$"""
            {
              "$lookup": {
                "from": "clicksLibro",
                "let": {
                  "libroId": "$_id"
                },
                "pipeline": [
                  {
                    "$match": {"$expr": {"$eq": ["$libroId", "$$libroId"]}}
                  },
                  {
                    "$count": "total"
                  }
                ],
                "as": "clickInfo"
              }
            }
            """,

        // 3. Calcula clickCount y reservado
        $$$"""
            {
              "$addFields": {
                "clickCount": { 
                    "$ifNull": [{"$arrayElemAt": ["$clickInfo.total", 0]}, 0]
                 },
                "reservado": {
                  "$anyElementTrue": {
                    "$map": {
                      "input": "$reservas",
                      "as": "reserva",
                      "in": {
                        "$and": [
                          { "$lte": ["$$reserva.fechaDesde", "$$NOW"] },
                          { "$gte": ["$$reserva.fechaHasta", "$$NOW"] }
                        ]
                      }
                    }
                  }
                }
              }
            }
            """,

        // 4. Filtro dinámico adaptado a la lógica de 'reservado'
        $$"""
        {
          $match: {
            $expr: {
              $or: [
                { $eq: [?1, null] },
                {
                  $and: [
                    { $eq: [?1, true] },
                    { $eq: ['$reservado', false] }
                    ]           
                },
                {
                  $and: [
                    { $eq: [?1, false] },
                    { $eq: ['$reservado', true] }
                    ]           
                }
              ]
            }
          }
        }
        """,
        $$"""
        {
          "$project": {
            "_id": 1,
            "titulo": 1,
            "autor": 1,
            "imgUrl": 1,
            "genero": 1,
            "activo": 1,
            "fechaAgregado": 1,
            "clickCount": 1,
            "estaDisponible": { "$not": ["$reservado"] }
          }
        }
        """,
        $$"""{"$sort":{?4:?5}}""",
        $$$"""
            {
            "$facet": {
              "metadata": [{ $count: "total"}],
              "data": [
                {"$skip": ?2},
                {"$limit": ?3},
                {
                  "$replaceRoot": {
                    "newRoot": "$$ROOT"
                  }
                }
              ]
            }
          }
        """
    ])
    fun findLibrosDeDuenioPaginados(
        duenioId: Long,
        soloDisponible: Boolean?, // Parámetro ?2 (true: DISPONIBLE, false: PRESTADO, null: TODOS)
        skip: Long,
        limit: Int,
        sortField: String,
        sortDirection: Int
    ): LibroUsuarioPageProjection
}

