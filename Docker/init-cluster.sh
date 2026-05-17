#!/bin/bash
# init-cluster.sh
# Ejecutar UNA SOLA VEZ después de: docker compose up -d

echo "Esperando que los contenedores inicien (15s)..."
sleep 15

echo ""
echo "[ 1/4 ] Inicializando Config Server..."
docker compose exec configsvr01 sh -c "mongosh < /scripts/init-configserver.js"

echo ""
echo "[ 2/4 ] Inicializando Shard 1..."
docker compose exec shard01-a sh -c "mongosh < /scripts/init-shard01.js"

echo ""
echo "[ 3/4 ] Inicializando Shard 2..."
docker compose exec shard02-a sh -c "mongosh < /scripts/init-shard02.js"

echo ""
echo "Esperando elección de primarios (45s)..."
sleep 45

echo ""
echo "[ 4/4 ] Configurando router..."
docker compose exec router01 sh -c "mongosh < /scripts/init-router.js"

echo ""
echo "Cluster listo. Verificá con:"
echo "   docker compose exec router01 mongosh --eval \"sh.status()\""