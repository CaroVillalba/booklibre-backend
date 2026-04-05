package ar.edu.unsam.phm.dto

data class FiltroPrestamosDTO(
    val busqueda: String? = null,
    val tipo: String = "PRESTADOS_A_MI", // PRESTADOS_A_MI | PRESTADOS_POR_MI
    val page: Int = 0,
    val size: Int = 4,
    val sortBy: String = "fechaDesde", // fechaDesde, fechaHasta, tituloLibro
    val direction: String = "desc" // asc o desc
)