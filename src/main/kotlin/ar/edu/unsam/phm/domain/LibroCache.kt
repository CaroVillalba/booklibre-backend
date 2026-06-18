package ar.edu.unsam.phm.domain

import ar.edu.unsam.phm.dto.LibroDTO
import org.springframework.data.redis.core.RedisHash
import jakarta.persistence.Id
import org.springframework.data.redis.core.TimeToLive

@RedisHash("libro")
class LibroCache (
    @Id
    val id: String,

    val libro: LibroDTO,

    @TimeToLive
    val ttl: Long = 600 // 10 minutos
)