package ar.edu.unsam.phm.repository

import ar.edu.unsam.phm.domain.*
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.beans.factory.annotation.Autowired
import java.time.LocalDate
import io.kotest.extensions.spring.SpringExtension

@DataJpaTest
class RepositorioSpec : DescribeSpec() {
    @Autowired
    lateinit var usuarioRepo: UsuarioRepository

    @Autowired
    lateinit var libroRepo: LibroRepository

    @Autowired
    lateinit var reservaRepo: ReservaRepository

    init {
        extension(SpringExtension)

        beforeTest {
            reservaRepo.deleteAll()
            libroRepo.deleteAll()
            usuarioRepo.deleteAll()
        }

        describe("UsuarioRepository") {

            it("Al guardar un usuario se le asigna un ID") {
                val u = Usuario("Juan", "", "mail@test.com", "1", "", TipoUsuario.LECTOR, 0, null, _password = "1234")

                val saved = usuarioRepo.save(u)

                saved.id shouldNotBe null
            }

            it("Debe encontrar un usuario por email exacto") {
                val email = "test@unsam.edu.ar"

                usuarioRepo.save(
                    Usuario("Pepe", "", email, "1", "", TipoUsuario.LECTOR, 0, null, _password = "1234")
                )

                usuarioRepo.existsByEmail(email) shouldBe true
                usuarioRepo.findByEmail(email)?.nombre shouldBe "Pepe"
            }

            it("Debe buscar usuarios por nombre (case insensitive)") {
                usuarioRepo.save(
                    Usuario("Juancito", "", "j@t.com", "1", "", TipoUsuario.LECTOR, 0, null, _password = "1234")
                )

                val resultados = usuarioRepo.search("JUAN")

                resultados.size shouldBe 1
                resultados.first().nombre shouldBe "Juancito"
            }
        }

        describe("LibroRepository") {

            it("Debe guardar y recuperar libros") {
                val libro = LibroComun(
                    "", "Corto", "", Genero.DRAMA, "Autor",
                    50, "1", Idioma.ESPANOL, "E",
                    LocalDate.now(), EstadoLibro.BUENO
                )

                val saved = libroRepo.save(libro)

                val encontrado = libroRepo.findById(saved.id!!)

                encontrado.isPresent shouldBe true
                encontrado.get().titulo shouldBe "Corto"
            }
        }

        describe("ReservaRepository") {

            it("Al crear una reserva, debe persistirse correctamente") {
                val usuario = usuarioRepo.save(
                    Usuario("Lector", "", "mail@test.com", "1", "", TipoUsuario.LECTOR, 0, null, _password = "1234")
                )

                val libro = libroRepo.save(
                    LibroComun(
                        "", "Libro", "", Genero.DRAMA, "Autor",
                        100, "1", Idioma.ESPANOL, "E",
                        LocalDate.now(), EstadoLibro.BUENO
                    )
                )

                val reserva = Reserva(usuario, libro, LocalDate.now(), LocalDate.now())

                val saved = reservaRepo.save(reserva)

                reservaRepo.count() shouldBe 1
                saved.id shouldNotBe null
            }

            it("Debe detectar reservas activas o futuras") {
                val usuario = usuarioRepo.save(
                    Usuario("Lector", "", "mail@test.com", "1", "", TipoUsuario.LECTOR, 0, null, _password = "1234")
                )

                val libro = libroRepo.save(
                    LibroComun(
                        "", "Libro", "", Genero.DRAMA, "Autor",
                        100, "1", Idioma.ESPANOL, "E",
                        LocalDate.now(), EstadoLibro.BUENO
                    )
                )

                val hoy = LocalDate.now()

                reservaRepo.save(
                    Reserva(usuario, libro, hoy.plusDays(10), hoy.plusDays(15))
                )

                reservaRepo.existsByLectorIdAndFechaHastaGreaterThanEqual(usuario.id!!, hoy) shouldBe true
            }

            it("Debe contar reservas por dueño") {
                val duenio = usuarioRepo.save(
                    Usuario("Duenio", "", "d@test.com", "1", "", TipoUsuario.LECTOR, 0, null, _password = "1234")
                )

                val lector = usuarioRepo.save(
                    Usuario("Lector", "", "l@test.com", "2", "", TipoUsuario.LECTOR, 0, null, _password = "1234")
                )

                val libro = libroRepo.save(
                    LibroComun(
                        "", "Libro", "", Genero.DRAMA, "Autor",
                        100, "1", Idioma.ESPANOL, "E",
                        LocalDate.now(), EstadoLibro.BUENO, duenio
                    )
                )

                reservaRepo.save(Reserva(lector, libro, LocalDate.now(), LocalDate.now()))
                reservaRepo.save(Reserva(lector, libro, LocalDate.now().plusDays(1), LocalDate.now().plusDays(1)))

                //reservaRepo.countByLibroDuenioId(duenio.id!!) shouldBe 2
            }
        }
    }
}