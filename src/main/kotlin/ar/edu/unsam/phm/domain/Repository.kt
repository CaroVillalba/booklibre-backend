package ar.edu.unsam.phm.domain

import org.springframework.stereotype.Repository

//Repositorio para cada una de las entidades
//Deberia haber una entidad global de cada tipo de repositorio, y en este se deben
//guardar todas las entidades disponibles.
abstract class InMemoryRepository<T: Entity> {
    val elements = mutableMapOf<Int, T>()
    var nextId = 1

    fun create(item: T) {
        item.id = nextId
        elements[nextId] = item
        nextId += 1
    }

    fun delete(item: T) {
        elements.remove(item.id)
    }

    fun update(item: T) {
        elements[item.id as Int] = item
    }

    fun getById(id: Int?): T? = elements[id]

    fun getIds(): List<Int> = elements.keys.toList()

    fun getSize(): Int = elements.size

    fun getAll(): List<T> = elements.values.toList()

    abstract fun search(value: String): List<T>
}

abstract class Entity(
    open var id: Int? = 0
)

@Repository
class ComentarioRepository : InMemoryRepository<Comentario>() {
    override fun search(value: String): List<Comentario> {
        return elements.values.toList()
    }
}

@Repository
class LibroRepository : InMemoryRepository<Libro>() {
    override fun search(value: String): List<Libro> {
        return elements.values.filter { libro ->
            libro.titulo.contains(value, ignoreCase = true) ||
                    libro.autor.contains(value, ignoreCase = true)
        }
    }

}