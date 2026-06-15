package ar.edu.unsam.phm.graphql

import ar.edu.unsam.phm.service.LibroService
import com.netflix.graphql.dgs.DgsComponent
import com.netflix.graphql.dgs.DgsQuery
import org.springframework.beans.factory.annotation.Autowired

@DgsComponent
class EstadoCatalogoDataFetcher {

    @Autowired
    lateinit var libroService: LibroService

    @DgsQuery
    fun estadoCatalogo() = libroService.getEstadoCatalogo()
}