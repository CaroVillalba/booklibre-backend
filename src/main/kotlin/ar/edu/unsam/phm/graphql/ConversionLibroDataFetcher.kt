package ar.edu.unsam.phm.graphql

import ar.edu.unsam.phm.service.RankingService
import com.netflix.graphql.dgs.DgsComponent
import com.netflix.graphql.dgs.DgsQuery
import org.springframework.beans.factory.annotation.Autowired

@DgsComponent
class ConversionLibroDataFetcher {
    @Autowired
    lateinit var rankingService: RankingService

    @DgsQuery
    fun tasaConversion() = rankingService.obtenerConversion()
}