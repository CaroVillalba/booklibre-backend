package ar.edu.unsam.phm.dto

data class PageDTO<T> (
    val content: List<T>,
    val page: Int,
    val size: Int,
    val totalElements: Int,
    val totalPages: Int,
){}