package ar.edu.unsam.phm.dto.kpi

import com.fasterxml.jackson.annotation.JsonSubTypes
import com.fasterxml.jackson.annotation.JsonTypeInfo
import jakarta.persistence.Column

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "__typename"
)
@JsonSubTypes(
    JsonSubTypes.Type(value = FeedLibroAgregado::class, name = "FeedLibroAgregado"),
    JsonSubTypes.Type(value = FeedReservaConfirmada::class, name = "FeedReservaConfirmada")
)
abstract class FeedActividadReciente (
    @Column val tipoEvento: String,
    @Column val fecha: String,
    @Column val usuario: String
)

class FeedLibroAgregado (
    tipoEvento: String,
    fecha: String,
    usuario: String,
    @Column val titulo: String,
    @Column val autor: String,
    @Column val imgUrl: String
): FeedActividadReciente (tipoEvento, fecha, usuario)

class FeedReservaConfirmada (
    tipoEvento: String,
    fecha: String,
    usuario: String,
    @Column val fechaDesde: String,
    @Column val fechaHasta: String,
): FeedActividadReciente (tipoEvento, fecha, usuario)