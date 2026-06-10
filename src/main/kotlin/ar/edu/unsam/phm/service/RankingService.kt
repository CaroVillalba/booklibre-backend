package ar.edu.unsam.phm.service

import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.stereotype.Service

@Service
class RankingService (
    val redisTemplate: StringRedisTemplate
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
}
