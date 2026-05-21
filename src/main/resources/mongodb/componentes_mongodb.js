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

//Punto 2 (lucia)  - Saber cuántos libros son del tipo coleccionables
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