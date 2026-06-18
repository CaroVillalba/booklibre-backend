package ar.edu.unsam.phm.service.kpi

import ar.edu.unsam.phm.dto.LeaderboardEntryDTO
import ar.edu.unsam.phm.repository.UsuarioRepository
import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.stereotype.Service
import java.util.concurrent.TimeUnit

@Service
class LeaderboardService(
    private val redisTemplate: StringRedisTemplate,
    private val usuarioRepository: UsuarioRepository,
    private val objectMapper: ObjectMapper
) {
    companion object {
        const val RANKING_KEY = "leaderboard:ranking"
        const val USUARIOS_KEY = "leaderboard:usuarios"
        const val TOP_N = 5L
        const val TTL_MINUTOS = 30L
    }

    fun obtenerLeaderboard(): List<LeaderboardEntryDTO> {
        // Intento leer desde Redis (Cache Hit)
        val topEntries = redisTemplate.opsForZSet()
            .reverseRangeWithScores(RANKING_KEY, 0, TOP_N - 1)

        if (!topEntries.isNullOrEmpty()) {
            return topEntries.mapNotNull { entry ->
                val userId = entry.value ?: return@mapNotNull null
                val json = redisTemplate.opsForHash<String, String>()
                    .get(USUARIOS_KEY, userId)
                    ?: return@mapNotNull null
                objectMapper.readValue(json, LeaderboardEntryDTO::class.java)
            }
        }

        // Cache Miss: consultar PostgreSQL y poblar Redis
        return calcularYCachear()
    }

    private fun calcularYCachear(): List<LeaderboardEntryDTO> {
       /* val topUsuarios = usuarioRepository
            .findAll()
            .sortedByDescending { it.biblioKarmas }
            .take(TOP_N.toInt())*/
        val topUsuarios = usuarioRepository.findTop5ByBiblioKarmasDesc()

        if (topUsuarios.isEmpty()) return emptyList()

        val entries = topUsuarios.map { usuario ->
            LeaderboardEntryDTO(
                usuarioId = usuario.id!!,
                nombre = usuario.nombre,
                biblioKarmas = usuario.biblioKarmas
            )
        }

        // Poblar ZSet y Hash atómicamente (pipeline)
        redisTemplate.executePipelined { connection ->
            // Limpiar datos viejos antes de re-poblar
            redisTemplate.delete(RANKING_KEY)
            redisTemplate.delete(USUARIOS_KEY)

            entries.forEach { entry ->
                val userId = entry.usuarioId.toString()

                // ZSet: score = biblioKarmas, member = userId
                redisTemplate.opsForZSet().add(
                    RANKING_KEY,
                    userId,
                    entry.biblioKarmas.toDouble()
                )

                // Hash: key = userId, value = JSON del DTO
                redisTemplate.opsForHash<String, String>().put(
                    USUARIOS_KEY,
                    userId,
                    objectMapper.writeValueAsString(entry)
                )
            }

            // TTL sobre ambas claves
            redisTemplate.expire(RANKING_KEY, TTL_MINUTOS, TimeUnit.MINUTES)
            redisTemplate.expire(USUARIOS_KEY, TTL_MINUTOS, TimeUnit.MINUTES)

            null // el lambda de executePipelined requiere retornar null
        }

        return entries
    }
}