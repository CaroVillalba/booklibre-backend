package ar.edu.unsam.phm.graphql

import ar.edu.unsam.phm.dto.PromedioPorTipoDTO
import ar.edu.unsam.phm.repository.LibroRepository
import com.netflix.graphql.dgs.DgsComponent
import com.netflix.graphql.dgs.DgsQuery

@DgsComponent
class AnalisisCalificacionesDataFetcher(
    private val libroRepository: LibroRepository
) {

    @DgsQuery(field = "analisisCalificaciones")
    fun getAnalisisCalificaciones(): List<PromedioPorTipoDTO> {
        val resultadosRaw = libroRepository.obtenerPromedioCalificacionPorTipo()

        return resultadosRaw.map { dto ->
            dto.copy(tipoLibro = dto.tipoLibro.substringAfterLast("."))
        }
    }
}