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

        val noPrestadoHoy = Criteria.where("reservas").not().elemMatch(
            Criteria.where("fechaDesde").lte(hoy).and("fechaHasta").gte(hoy)
        )

        val contarCantidad = Aggregation.count().`as`("cantidad")

        val soloActivos = Aggregation.match(Criteria.where("activo").`is`(true))

        val facet = FacetOperation()
            // Prestados
            .and(
                Aggregation.match(
                    Criteria.where("reservas").elemMatch(
                        Criteria.where("fechaDesde").lte(hoy).and("fechaHasta").gte(hoy)
                    )
                ),
                contarCantidad
            ).`as`("prestados")
            // Nunca reservados
            .and(
                Aggregation.match(Criteria.where("reservas").size(0)),
                contarCantidad
            ).`as`("nuncaReservados")
            // Reservados en el futuro
            .and(
                Aggregation.match(
                    Criteria().andOperator(
                        noPrestadoHoy,
                        Criteria.where("reservas").elemMatch(
                            Criteria.where("fechaDesde").gt(hoy)
                        )
                    )
                ),
                contarCantidad
            ).`as`("reservadosAFuturo")
            // Libros devueltos
            .and(
                Aggregation.match(
                    Criteria().andOperator(
                        noPrestadoHoy,
                        Criteria.where("reservas").elemMatch(
                            Criteria.where("fechaHasta").lt(hoy)
                        )
                    )
                ),
                contarCantidad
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