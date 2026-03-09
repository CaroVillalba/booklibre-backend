package ar.edu.unsam.phm.controller

import ar.edu.unsam.phm.domain.Comentario
import ar.edu.unsam.phm.service.ComentarioService
import org.springframework.stereotype.Controller

@Controller
class ComentarioController (val comentarioService: ComentarioService) {

}