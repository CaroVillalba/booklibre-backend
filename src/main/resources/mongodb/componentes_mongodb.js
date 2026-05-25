// Punto 1 (Ulises) - Saber qué libro es el más cliqueado
db["libros"].aggregate([
    { // Se trae los clics
        $lookup: {
            "from": "analytics/clicksLibro",
            "localField": "_id",
            "remoteId": "libroId",
            "as": "clicks"
        }
    },
    { // Agrega la cuenta de los clics
        $addFields: {
            clickCount: {$size: "$clicks"}
        }
    },
    { // Ordena los resultados en orden descendente, quedando primero el libro con más clics
        $sort: { "clickCount":-1 }
    },
    { // Limita a 1 y se queda con el primero
        $limit:1
    }
])

// Punto 2 (Lucía) - Saber cuántos libros son del tipo coleccionables
db["libros"].aggregate([
    {
        $match: {
            _class: "ar.edu.unsam.phm.domain.LibroColeccionable"
        }
    },
    {
        $count: "cantidad_coleccionables"
    }
])

//Punto 3 (Carolina) - Saber que libros mas de 4 puntos de calificacion
db["libros"].aggregate([
        {
            $match: {
                ratingPromedio: { $gt: 4 }
            }
        }
])


// Punto 4 (Valentino) - Saber qué libros tienen al menos 3 reservas activas
db["libros"].aggregate([
    {
        $addFields: {
            totalActivas: {
                $size: {
                    $filter: {
                        input: "$reservas",
                        as: "reserva",
                        cond: {
                            $and: [
                                {$lte: ["$$reserva.fechaDesde", new Date()]},
                                {$gte: ["$$reserva.fechaHasta", new Date()]}
                            ]
                        }
                    }
                }
            }
        }
    },
    {
        $match: {
            totalActivas: {$gte: 3}
        }
    }
])

// Punto 5 (Matias) - Saber qué libros tienen todas las reservas cumplidas
db["libros"].aggregate([
    {
        $match: {
            $and: [
                {"reservas": { $exists: true, $ne: []}},
                {"reservas": {$not: {$elemMatch: {"fechaHasta": {$gte: new Date()}}}}}
            ]
        }
    }
])