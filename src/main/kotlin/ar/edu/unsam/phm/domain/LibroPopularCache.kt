package ar.edu.unsam.phm.domain

import ar.edu.unsam.phm.dto.LibroDTO
import org.springframework.data.redis.core.RedisHash
import jakarta.persistence.Id

@RedisHash("home")
class HomeCache (
    @Id
    val key: String,

    val libros: List<LibroDTO>
)