package ar.edu.unsam.phm.graphql

import ar.edu.unsam.phm.service.kpi.FeedActividadService
import com.netflix.graphql.dgs.DgsComponent
import com.netflix.graphql.dgs.DgsQuery
import org.springframework.beans.factory.annotation.Autowired

@DgsComponent
class FeedActividadRecienteDataFetcher {
    @Autowired
    lateinit var feedActividadService: FeedActividadService

    @DgsQuery
    fun feedActividadReciente() = feedActividadService.obtenerActividadReciente()
}