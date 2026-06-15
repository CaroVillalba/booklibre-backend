package ar.edu.unsam.phm.graphql

import ar.edu.unsam.phm.dto.PromedioPorTipoDTO
import ar.edu.unsam.phm.repository.LibroRepository
import ar.edu.unsam.phm.service.LibroService
import ar.edu.unsam.phm.service.ReservaService
import com.netflix.graphql.dgs.DgsComponent
import com.netflix.graphql.dgs.DgsQuery

@DgsComponent
class AnalisisCalificacionesDataFetcher(
    private val reservaService: ReservaService,
) {

    @DgsQuery(field = "analisisCalificaciones")
    fun getAnalisisCalificaciones(): List<PromedioPorTipoDTO> {
        return  reservaService.getAnalisisCalificaciones()
    }
}