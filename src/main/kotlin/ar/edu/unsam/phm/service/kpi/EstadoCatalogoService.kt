package ar.edu.unsam.phm.service.kpi

import ar.edu.unsam.phm.dto.EstadoCatalogoKPI
import org.bson.Document
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.data.mongodb.core.aggregation.Aggregation
import org.springframework.data.mongodb.core.aggregation.FacetOperation
import org.springframework.data.mongodb.core.query.Criteria
import org.springframework.data.mongodb.core.query.Query
import org.springframework.stereotype.Service
import java.time.LocalDate

@Service
class EstadoCatalogoService {

    @Autowired
    lateinit var mongoTemplate: MongoTemplate

    fun getEstadoCatalogo(): EstadoCatalogoKPI {
        val hoy = LocalDate.now()

        val soloActivos = Aggregation.match(Criteria.where("activo").`is`(true))

        val facet = FacetOperation()
            .and(
                Aggregation.match(
                    Criteria.where("reservas").elemMatch(
                        Criteria.where("fechaDesde").lte(hoy).and("fechaHasta").gte(hoy)
                    )
                ),
                Aggregation.count().`as`("cantidad")
            ).`as`("prestados")
            .and(
                Aggregation.match(Criteria.where("reservas").size(0)),
                Aggregation.count().`as`("cantidad")
            ).`as`("nuncaReservados")
            .and(
                Aggregation.match(
                    Criteria().andOperator(
                        Criteria.where("reservas").not().elemMatch(
                            Criteria.where("fechaDesde").lte(hoy).and("fechaHasta").gte(hoy)
                        ),
                        Criteria.where("reservas").elemMatch(
                            Criteria.where("fechaDesde").gt(hoy)
                        )
                    )
                ),
                Aggregation.count().`as`("cantidad")
            ).`as`("reservadosAFuturo")
            .and(
                Aggregation.match(
                    Criteria().andOperator(
                        Criteria.where("reservas").not().elemMatch(
                            Criteria.where("fechaDesde").lte(hoy).and("fechaHasta").gte(hoy)
                        ),
                        Criteria.where("reservas").elemMatch(
                            Criteria.where("fechaHasta").lt(hoy)
                        )
                    )
                ),
                Aggregation.count().`as`("cantidad")
            ).`as`("devueltos")

        val aggregation = Aggregation.newAggregation(soloActivos, facet)

        val resultado = mongoTemplate.aggregate(aggregation, "libros", Document::class.java).uniqueMappedResult!!

        val total = mongoTemplate.count(Query(Criteria.where("activo").`is`(true)), "libros").toInt()

        fun extraerConteo(campo: String): Int {
            val lista = resultado[campo] as? List<*> ?: return 0
            if (lista.isEmpty()) return 0
            return (lista[0] as Document).getInteger("cantidad", 0)
        }

        return EstadoCatalogoKPI(
            total = total,
            prestados = extraerConteo("prestados"),
            disponiblesNuncaReservados = extraerConteo("nuncaReservados"),
            disponiblesReservadosAFuturo = extraerConteo("reservadosAFuturo"),
            disponiblesDevueltos = extraerConteo("devueltos")
        )
    }
}