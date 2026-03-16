package ar.edu.unsam.phm.domain

import io.kotest.core.spec.style.DescribeSpec

class RepositorySpec : DescribeSpec({
    lateinit var libroRepository: LibroRepository
    lateinit var usuarioRepository: UsuarioRepository
    lateinit var reservaRepository: ReservaRepository
    lateinit var comentarioRepository: ComentarioRepository

    beforeEach {
        libroRepository = LibroRepository()
        reservaRepository = ReservaRepository()
        usuarioRepository = UsuarioRepository()
    }


})