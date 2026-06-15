package ar.edu.unsam.phm.service

import ar.edu.unsam.phm.dto.ConversionLibroKPI
import ar.edu.unsam.phm.repository.ReservaRepository
import org.bson.types.ObjectId
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.stereotype.Service

@Service
class RankingService (
    val redisTemplate: StringRedisTemplate,
    val reservaRepository: ReservaRepository
) {
    fun registrarClick(libroId: String) {
        redisTemplate
            .opsForZSet()
            .incrementScore(
                "ranking",
                libroId,
                1.0
            )
    }

    fun top10(): List<String> {
        return redisTemplate
            .opsForZSet()
            .reverseRange(
                "ranking",
                0,
                9
            )
            ?.toList()
            ?: emptyList()
    }

    fun actualizarScore(libroId: String, nuevoScore: Double) {
        redisTemplate
            .opsForZSet()
            .add(
                "ranking",
                libroId,
                nuevoScore
            )
    }

    fun obtenerConversion(): List<ConversionLibroKPI> {
        val top =
            redisTemplate
                .opsForZSet()
                .reverseRangeWithScores(
                    "ranking",
                    0,
                    4
                )
                ?: emptySet()

        return top.map {
            val libroId = it.value!!

            val clicks = it.score!!.toInt()

            val reservas = reservaRepository.countByLibroId(ObjectId(libroId)).toInt()

            ConversionLibroKPI(
                libroId,
                clicks,
                reservas,
                if (clicks > 0) reservas.toDouble() / clicks else 0.0
            )
        }
    }
}
