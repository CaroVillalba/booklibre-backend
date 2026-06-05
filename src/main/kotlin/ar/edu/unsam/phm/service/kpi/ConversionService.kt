package ar.edu.unsam.phm.service.kpi

import ar.edu.unsam.phm.dto.ConversionLibroKPI
import ar.edu.unsam.phm.repository.ReservaRepository
import org.bson.types.ObjectId
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.stereotype.Service

@Service
class ConversionService {
    @Autowired
    lateinit var redisTemplate: StringRedisTemplate
    @Autowired
    lateinit var reservaRepository: ReservaRepository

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
                if (reservas > 0) reservas.toDouble() / clicks else 0.0
            )
        }
    }
}