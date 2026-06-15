package ar.edu.unsam.phm.mapper

import ar.edu.unsam.phm.dto.PageDTO
import org.springframework.data.domain.Page

object PageMapper {
    fun <T> toDTO(page: Page<*>, content: List<T>): PageDTO<T> {
        return PageDTO(
            content,
            page.number,
            page.size,
            page.totalElements.toInt(),
            page.totalPages
        )
    }

    fun <T> toDTO(content: List<T>, page: Int, size: Int, totalElements: Long): PageDTO<T> {
        val totalPages = if (totalElements == 0L) 0 else ((totalElements + size - 1) / size).toInt()

        return PageDTO(
            content = content,
            page = page,
            size = size,
            totalElements = totalElements.toInt(),
            totalPages = totalPages
        )
    }
}