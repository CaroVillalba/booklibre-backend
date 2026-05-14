sh.addShard("rs-shard-01/shard01-a:27017")
sh.addShard("rs-shard-01/shard01-b:27017")
sh.addShard("rs-shard-01/shard01-c:27017")
sh.addShard("rs-shard-02/shard02-a:27017")
sh.addShard("rs-shard-02/shard02-b:27017")
sh.addShard("rs-shard-02/shard02-c:27017")

sh.enableSharding("booklibre")

db.getSiblingDB("booklibre").libros.createIndex({ "_id": "hashed" })
db.getSiblingDB("booklibre").analytics.createIndex({ "usuarioId": "hashed" })

sh.shardCollection("booklibre.libros", { "_id": "hashed" })
sh.shardCollection("booklibre.analytics", { "usuarioId": "hashed" })