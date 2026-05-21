sh.addShard("rs-shard-01/shard01-a:27017,shard01-b:27017,shard01-c:27017")
sh.addShard("rs-shard-02/shard02-a:27017,shard02-b:27017,shard02-c:27017")

sh.enableSharding("booklibre")

// libros -> hashed por id -> para la busqueda lo mejor es que los libros esten
// distribuidos equitativamente entre los shards ya que no existe un campo esencial por el cual
// se van a filtrar los mismos
db.getSiblingDB("booklibre").libros.createIndex({ "_id": "hashed" })
sh.shardCollection("booklibre.libros", { "_id": "hashed" })

// clicksLibro -> hashed por libroId -> para poder hacer el $group dentro de un mismo shard
// y no tener que cruzar datos
db.getSiblingDB("booklibre").clicksLibro.createIndex({ "libroId": "hashed" })
sh.shardCollection("booklibre.clicksLibro", { "libroId": "hashed" })