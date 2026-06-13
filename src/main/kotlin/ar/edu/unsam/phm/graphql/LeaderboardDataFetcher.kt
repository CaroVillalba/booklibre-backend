package ar.edu.unsam.phm.graphql

import ar.edu.unsam.phm.dto.LeaderboardEntryDTO
import ar.edu.unsam.phm.service.kpi.LeaderboardService
import com.netflix.graphql.dgs.DgsComponent
import com.netflix.graphql.dgs.DgsQuery

@DgsComponent
class LeaderboardDataFetcher(
    private val leaderboardService: LeaderboardService
) {
    @DgsQuery
    fun leaderboardBibliokarmas(): List<LeaderboardEntryDTO> =
        leaderboardService.obtenerLeaderboard()
}