package ar.edu.unsam.phm.graphql

import ar.edu.unsam.phm.service.kpi.EstadoCatalogoService
import com.netflix.graphql.dgs.DgsComponent
import com.netflix.graphql.dgs.DgsQuery
import org.springframework.beans.factory.annotation.Autowired

@DgsComponent
class EstadoCatalogoDataFetcher {

    @Autowired
    lateinit var estadoCatalogoService: EstadoCatalogoService

    @DgsQuery
    fun estadoCatalogo() = estadoCatalogoService.getEstadoCatalogo()
}