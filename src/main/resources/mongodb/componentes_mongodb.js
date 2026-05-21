//Punto 1 (ulises)
db["libros"].aggregate([
    { // Se trae los clicks
        $lookup: {
            "from":"analytics/clicksLibro",
            "localField":"_id",
            "remoteId":"libroId",
            "as":"clicks"
        }
    },
    { // Agrega la cuenta de los clicks
        $addFields: {
            clickCount: {$size: "$clicks"}
        }
    },
    { // Ordena los resultados en orden descendente, quedando primero el libro con mas clicks
        $sort: { "clickCount":-1 }
    },
    { // Limita a 1 y se queda con el primero
        $limit:1
    }
])