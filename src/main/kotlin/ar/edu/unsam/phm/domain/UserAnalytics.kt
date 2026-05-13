package ar.edu.unsam.phm.domain

import jakarta.persistence.Entity
import jakarta.persistence.ManyToOne
import jakarta.persistence.OneToMany
import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.index.Indexed
import org.springframework.data.mongodb.core.mapping.Document

/*
@Document("analytics")
class UserAnalytics (
    @Indexed(unique = true)
    val usuarioId: Long
){
    @Id
    var id: String? = null

    @OneToMany
    var clickLogs: MutableList<LogLibro> = mutableListOf()

    fun addClickLog(log: LogLibro) {
        clickLogs.add(log)
    }
}
*/