package ar.edu.unsam.phm.repository

import ar.edu.unsam.phm.domain.HomeCache
import org.springframework.data.repository.CrudRepository

interface HomeCacheRepository : CrudRepository<HomeCache, String> {

}