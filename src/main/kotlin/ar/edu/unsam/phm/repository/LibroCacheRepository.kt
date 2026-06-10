package ar.edu.unsam.phm.repository

import ar.edu.unsam.phm.domain.LibroCache
import org.springframework.data.repository.CrudRepository

interface LibroCacheRepository : CrudRepository<LibroCache, String> {

}