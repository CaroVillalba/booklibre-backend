package ar.edu.unsam.phm.graphql

import ar.edu.unsam.phm.service.kpi.ConversionService
import com.netflix.graphql.dgs.DgsComponent
import com.netflix.graphql.dgs.DgsQuery
import org.springframework.beans.factory.annotation.Autowired

@DgsComponent
class ConversionLibroDataFetcher {
    @Autowired
    lateinit var conversionService: ConversionService

    @DgsQuery
    fun tasaConversion() = conversionService.obtenerConversion()
}