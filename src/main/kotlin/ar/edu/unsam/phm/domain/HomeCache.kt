package ar.edu.unsam.phm.domain

import ar.edu.unsam.phm.dto.LibroDTO
import ar.edu.unsam.phm.dto.PageDTO
import org.springframework.data.redis.core.RedisHash
import jakarta.persistence.Id

@RedisHash("home")
class HomeCache (
    @Id
    val id: String,

    val libros: PageDTO<LibroDTO>
)