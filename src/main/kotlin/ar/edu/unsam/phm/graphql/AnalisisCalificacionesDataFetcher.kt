package ar.edu.unsam.phm.graphql

import ar.edu.unsam.phm.dto.PromedioPorTipoDTO
import ar.edu.unsam.phm.repository.LibroRepository
import ar.edu.unsam.phm.service.LibroService
import com.netflix.graphql.dgs.DgsComponent
import com.netflix.graphql.dgs.DgsQuery

@DgsComponent
class AnalisisCalificacionesDataFetcher(
    private val libroService: LibroService
) {

    @DgsQuery(field = "analisisCalificaciones")
    fun getAnalisisCalificaciones(): List<PromedioPorTipoDTO> {
        return  libroService.obtenerPromedioCalificacionPorTipo()
    }
}