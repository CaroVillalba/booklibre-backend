package ar.edu.unsam.phm.bootstrap

import ar.edu.unsam.phm.domain.*
import ar.edu.unsam.phm.repository.LibroRepository
import ar.edu.unsam.phm.repository.ReservaRepository
import ar.edu.unsam.phm.repository.UsuarioRepository
import jakarta.annotation.PostConstruct
import org.springframework.stereotype.Component
import java.time.LocalDate

@Component
class DataInitializer(
    private val libroRepository: LibroRepository,
    private val usuarioRepository: UsuarioRepository,
    private val reservaRepository: ReservaRepository
) {
    @PostConstruct
    fun init() {

        if (usuarioRepository.count() > 0) {
            println("Base de datos ya tiene datos, saltando inicialización")
            return
        }

        println("Inicializando base de datos con datos de prueba...")

        // ----------------------- USUARIOS ------------------------------------
        val ana = usuarioRepository.save(Usuario("Ana García", "Lectora ávida y coleccionista", "ana@example.com", "1123456789", "Buenos Aires", TipoUsuario.LECTOR_PUBLICADOR, 0, fotoPerfil = "https://i.pravatar.cc/150?img=32", fechaRegistro = LocalDate.of(2021, 3, 15), password = "password123"))
        val carlos = usuarioRepository.save(Usuario("Carlos Méndez", "Fanático de la ciencia ficción", "carlos@example.com", "1134567890", "Rosario", TipoUsuario.LECTOR_PUBLICADOR, 0, fotoPerfil = "https://i.pravatar.cc/150?img=17", fechaRegistro = LocalDate.of(2022, 7, 29), password = "password123"))
        val laura = usuarioRepository.save(Usuario("Laura Romero", "Apasionada por los clásicos", "laura@example.com", "1145678901", "Córdoba", TipoUsuario.PUBLICADOR, 0, fotoPerfil = "https://i.pravatar.cc/150?img=21", fechaRegistro = LocalDate.of(2019, 11, 9), password = "password123"))
        val marcos = usuarioRepository.save(Usuario("Marcos Díaz", "Le gustan los libros de diseño", "marcos@example.com", "1156789012", "Mendoza", TipoUsuario.LECTOR_PUBLICADOR, 0, fotoPerfil = "https://i.pravatar.cc/150?img=12", fechaRegistro = LocalDate.of(2024, 2, 21), password = "password123"))
        val sofia = usuarioRepository.save(Usuario("Sofía Torres", "Lectora de romance y drama", "sofia@example.com", "1167890123", "La Plata", TipoUsuario.LECTOR, 0, fotoPerfil = "https://i.pravatar.cc/150?img=24", password = "password123"))
        val pablo = usuarioRepository.save(Usuario("Pablo Fernández", "Coleccionista de literatura clásica", "pablo@example.com", "1178901234", "San Martín", TipoUsuario.LECTOR_PUBLICADOR, 0, fotoPerfil = null, password = "password123"))

        // ----------------------- LIBROS COMUNES -----------------------------
        val libro1 = libroRepository.save(LibroBuilder().libroComun().propiedades("https://images.cdn2.buscalibre.com/fit-in/360x360/50/a6/50a6be83ca56322a70e2d07c4bcfed3e.jpg", "Dune", "Épica de ciencia ficción en Arrakis", Genero.CIENCIA_FICCION, "Frank Herbert", 688, "9780441172719", Idioma.INGLES, "Ace Books", LocalDate.of(1965, 8, 1), EstadoLibro.EXCELENTE, ana).build())
        val libro2 = libroRepository.save(LibroBuilder().libroComun().propiedades("https://pdlibrosarg.cdnstatics2.com/usuaris/libros/thumbs/3eac7c5e-ee55-40cb-8112-00300c2c8fe7/d_1200_1200/portada_1984_george-orwell_202404091306.webp", "1984", "Distopía sobre vigilancia total", Genero.DRAMA, "George Orwell", 328, "9780451524935", Idioma.INGLES, "Signet Classics", LocalDate.of(1949, 6, 8), EstadoLibro.MUY_BUENO, ana).build())
        val libro3 = libroRepository.save(LibroBuilder().libroComun().propiedades("https://lahistoriadeldiablog.wordpress.com/wp-content/uploads/2015/08/fahrenheit-451.jpg", "Fahrenheit 451", "Sociedad donde queman libros", Genero.CIENCIA_FICCION, "Ray Bradbury", 249, "9781451673319", Idioma.INGLES, "Simon & Schuster", LocalDate.of(1953, 10, 19), EstadoLibro.BUENO, ana).build())
        val libro4 = libroRepository.save(LibroBuilder().libroComun().propiedades("https://images.cdn3.buscalibre.com/fit-in/360x360/82/a7/82a7badc78d25426ba3d419ef8685253.jpg", "El Hobbit", "Aventura en la Tierra Media", Genero.CIENCIA_FICCION, "J.R.R. Tolkien", 310, "9780345339683", Idioma.INGLES, "Allen & Unwin", LocalDate.of(1937, 9, 21), EstadoLibro.EXCELENTE, ana).build())
        val libro5 = libroRepository.save(LibroBuilder().libroComun().propiedades("https://www.animal.farm/wp-content/uploads/2018/04/Animal-Farm-Book-Cover-New-1.jpg", "Rebelión en la granja", "Sátira política donde los animales de una granja se rebelan contra los humanos", Genero.DRAMA, "George Orwell", 112, "9780451526342", Idioma.INGLES, "Secker & Warburg", LocalDate.of(1945, 8, 17), EstadoLibro.EXCELENTE, carlos).build())
        val libro6 = libroRepository.save(LibroBuilder().libroComun().propiedades("https://images.cdn2.buscalibre.com/fit-in/360x360/d2/87/d28753516bb9819d77a77a19431251fb.jpg", "El diseño de las cosas cotidianas", "Clásico sobre diseño centrado en el usuario", Genero.DISENO, "Don Norman", 368, "9780465050659", Idioma.INGLES, "Basic Books", LocalDate.of(2013, 11, 5), EstadoLibro.MUY_BUENO, marcos).build())
        val libro7 = libroRepository.save(LibroBuilder().libroComun().propiedades("https://upload.wikimedia.org/wikipedia/en/9/9b/LordOfTheFliesBookCover.jpg", "El señor de las moscas", "Un grupo de niños queda varado en una isla desierta y su sociedad comienza a desmoronarse", Genero.DRAMA, "William Golding", 224, "9780399501487", Idioma.INGLES, "Faber and Faber", LocalDate.of(1954, 9, 17), EstadoLibro.MUY_BUENO, laura).build())
        val libro8 = libroRepository.save(LibroBuilder().libroComun().propiedades("https://imagenes.leadersummaries.com/lsm/Entity/884338C8D3549F65ABF0302612AFF74E/DFE3BAFD4DB6DDFFB253EE8E9E00EDB7/88f2cec9-6181-4e17-90b9-09d755d5cf3f.jpg@300@490@75", "Los 7 hábitos de la gente altamente efectiva", "Libro de desarrollo personal sobre hábitos y liderazgo", Genero.AUTOAYUDA, "Stephen R. Covey", 381, "9781451639612", Idioma.ESPANOL, "Free Press", LocalDate.of(1989, 8, 15), EstadoLibro.BUENO, laura).build())
        val libro9 = libroRepository.save(LibroBuilder().libroComun().propiedades("https://m.media-amazon.com/images/S/compressed.photo.goodreads.com/books/1454413447i/18214329.jpg", "Noches Blancas y Nietochka Nezvanova", "Dos novelas tempranas de Dostoievski", Genero.DRAMA, "Fiódor Dostoievski", 320, "9788420674321", Idioma.ESPANOL, "Alianza", LocalDate.of(1848, 1, 1), EstadoLibro.MUY_BUENO, laura).build())

        // ----------------------- LIBROS CON DEDICATORIA ----------------------
        val libro10 = libroRepository.save(LibroBuilder().libroConDedicatoria().propiedades("https://acdn-us.mitiendanube.com/stores/004/088/117/products/577666-1905950e1b6372b15917273704306206-1024-1024.webp", "Orgullo y Prejuicio", "Clásico romance inglés", Genero.ROMANCE, "Jane Austen", 432, "9780141439518", Idioma.INGLES, "Penguin Classics", LocalDate.of(1813, 1, 28), EstadoLibro.BUENO, sofia).build())
        val libro11 = libroRepository.save(LibroBuilder().libroConDedicatoria().propiedades("https://images.cdn1.buscalibre.com/fit-in/360x360/0b/3b/0b3b5778165bc3dad053eac37ee0ebb7.jpg", "La tregua", "Historia íntima en Montevideo", Genero.ROMANCE, "Mario Benedetti", 240, "9788420422145", Idioma.ESPANOL, "Alianza", LocalDate.of(1960, 1, 1), EstadoLibro.BUENO, sofia).build())
        val libro12 = libroRepository.save(LibroBuilder().libroConDedicatoria().propiedades("https://images.cdn1.buscalibre.com/fit-in/360x360/75/1a/751a104ecc4eb34bf44886a31af7fa9d.jpg", "Eso", "Novela de terror sobre un ente", Genero.DRAMA, "Stephen King", 1138, "9781501142970", Idioma.INGLES, "Viking Press", LocalDate.of(1986, 9, 15), EstadoLibro.MUY_BUENO, sofia).build())
        val libro13 = libroRepository.save(LibroBuilder().libroConDedicatoria().propiedades("https://images.cdn3.buscalibre.com/fit-in/360x360/61/8d/618d227e8967274cd9589a549adff52d.jpg", "Cien años de soledad", "Historia de la familia Buendía", Genero.DRAMA, "Gabriel García Márquez", 417, "9780307474728", Idioma.ESPANOL, "Sudamericana", LocalDate.of(1967, 5, 30), EstadoLibro.MUY_BUENO, carlos).build())
        val libro14 = libroRepository.save(LibroBuilder().libroConDedicatoria().propiedades("https://acdn-us.mitiendanube.com/stores/003/425/766/products/fuci-31719789500443159-df5c878a569652862817708557450572-1024-1024.webp", "El extranjero", "Novela existencialista", Genero.DRAMA, "Albert Camus", 184, "9782070360024", Idioma.FRANCES, "Gallimard", LocalDate.of(1942, 5, 1), EstadoLibro.MALO, carlos).build())
        val libro15 = libroRepository.save(LibroBuilder().libroConDedicatoria().propiedades("https://images.cdn2.buscalibre.com/fit-in/360x360/cc/1c/cc1c0a5d441173fbeeb188e41f7af9f8.jpg", "Todos los mañanas", "Relato de evolución especulativa", Genero.CIENCIA_FICCION, "C. M. Kosemen", 111, "9789750013904", Idioma.INGLES, "Self-published", LocalDate.of(2006, 1, 1), EstadoLibro.BUENO, carlos).build())
        val libro16 = libroRepository.save(LibroBuilder().libroConDedicatoria().propiedades("https://pdlibrosarg.cdnstatics2.com/usuaris/libros/thumbs/ded31e21-aa2a-40e2-b35b-cd9c85b793da/d_1200_1200/383561_portada_el-alquimista_paulo-coelho_201612191218.webp", "El alquimista", "Novela espiritual", Genero.AUTOAYUDA, "Paulo Coelho", 208, "9780061122415", Idioma.PORTUGUES, "HarperCollins", LocalDate.of(1988, 1, 1), EstadoLibro.BUENO, carlos).build())
        val libro17 = libroRepository.save(LibroBuilder().libroConDedicatoria().propiedades("https://www.penguinlibros.com/ar/2666682-thickbox_default/meridiano-de-sangre.jpg", "Meridiano de sangre", "Violenta novela del oeste", Genero.DRAMA, "Cormac McCarthy", 337, "9780679728757", Idioma.INGLES, "Random House", LocalDate.of(1985, 4, 28), EstadoLibro.BUENO, ana).build())
        val libro18 = libroRepository.save(LibroBuilder().libroConDedicatoria().propiedades("https://images.cdn3.buscalibre.com/fit-in/360x360/46/85/4685286dbc1ec2013245afe1d537acfb.jpg", "Ficciones", "Colección de cuentos fantásticos", Genero.LITERATURA, "Jorge Luis Borges", 174, "9788420633138", Idioma.ESPANOL, "Sur", LocalDate.of(1944, 1, 1), EstadoLibro.EXCELENTE, ana).build())

        // ----------------------- LIBROS COLECCIONABLES -----------------------
        val libro19 = libroRepository.save(LibroBuilder().libroColeccionable().propiedades("https://images.cdn2.buscalibre.com/fit-in/360x360/3f/5f/3f5ff08715043ce997f5791db8b30e95.jpg", "Herbert West–Reanimador", "Relato de terror", Genero.CIENCIA_FICCION, "H. P. Lovecraft", 120, "9788498009231", Idioma.INGLES, "Home Brew Press", LocalDate.of(1922, 2, 1), EstadoLibro.EXCELENTE, pablo).build())
        val libro20 = libroRepository.save(LibroBuilder().libroColeccionable().propiedades("https://www.elejandria.com/covers/Don_Quijote_de_la_Mancha-Cervantes_Miguel-md.png", "Don Quijote de la Mancha", "Aventuras del caballero", Genero.LITERATURA, "Miguel de Cervantes", 863, "9780060934347", Idioma.ESPANOL, "Harper", LocalDate.of(1605, 1, 16), EstadoLibro.REGULAR, pablo).build())
        val libro21 = libroRepository.save(LibroBuilder().libroColeccionable().propiedades("https://www.loqueleo.com/do/uploads/2021/08/resized/800_portada-la-odisea.jpg", "La Odisea", "Viaje de Ulises", Genero.LITERATURA, "Homero", 500, "9780140268867", Idioma.INGLES, "Blackie Books", LocalDate.of(-800, 1, 1), EstadoLibro.BUENO, pablo).build())
        val libro22 = libroRepository.save(LibroBuilder().libroColeccionable().propiedades("https://www.elejandria.com/covers/La_Iliada-Homero-md.png", "La Ilíada", "Guerra de Troya", Genero.LITERATURA, "Homero", 540, "9780140275360", Idioma.INGLES, "Penguin Classics", LocalDate.of(-750, 1, 1), EstadoLibro.BUENO, pablo).build())
        val libro23 = libroRepository.save(LibroBuilder().libroColeccionable().propiedades("https://www.elejandria.com/covers/Los_Miserables-Hugo_Victor-md.png", "Los Miserables", "Historia social francesa", Genero.DRAMA, "Victor Hugo", 1232, "9780451419439", Idioma.FRANCES, "A. Lacroix", LocalDate.of(1862, 1, 1), EstadoLibro.REGULAR, pablo).build())
        val libro24 = libroRepository.save(LibroBuilder().libroColeccionable().propiedades("https://m.media-amazon.com/images/I/41R6ZuZOvDL._SY445_SX342_QL70_FMwebp_.jpg", "Cuando las Gaviotas Lloran", "Novela de misterio", Genero.DRAMA, "Ryukishi07", 1200, "9784861821912", Idioma.PORTUGUES, "Alchemist", LocalDate.of(2007, 8, 17), EstadoLibro.EXCELENTE, pablo).build())
        val libro25 = libroRepository.save(LibroBuilder().libroColeccionable().propiedades("https://images.cdn2.buscalibre.com/fit-in/360x360/f8/24/f824e7c4b1f395640405b337467ce138.jpg", "No me hagas pensar", "Libro de usabilidad", Genero.DISENO, "Steve Krug", 216, "9780321965516", Idioma.INGLES, "New Riders", LocalDate.of(2013, 1, 1), EstadoLibro.MALO, marcos).build())
        val libro26 = libroRepository.save(LibroBuilder().libroColeccionable().propiedades("https://images.cdn2.buscalibre.com/fit-in/360x360/da/1b/da1b2246341aab20f0eb22c52cba3a29.jpg", "Pensar con tipos", "Guía de tipografía", Genero.DISENO, "Ellen Lupton", 224, "9781568989693", Idioma.INGLES, "Princeton Architectural Press", LocalDate.of(2010, 6, 1), EstadoLibro.BUENO, marcos).build())
        val libro27 = libroRepository.save(LibroBuilder().libroColeccionable().propiedades("https://blogger.googleusercontent.com/img/b/R29vZ2xl/AVvXsEh7ZHPtvzGtZWcHFR3Ub9bWVfgSAuBdFQ0dOY_R6vCvB99IB0KXxwseXRQk5vXu7S4lTR75mMfZlibmosQlsMZ5uxSeew8bEfZfNy1-5i_Yy4l3K1ACsQwFzTMCX9vFyGugk44h4oqct2A/s1600/Cover.jpg", "No tengo boca y debo gritar", "Relato de sci-fi oscuro", Genero.CIENCIA_FICCION, "Harlan Ellison", 11, "9781491515846", Idioma.INGLES, "Open Road Media", LocalDate.of(1967, 3, 1), EstadoLibro.MUY_BUENO, ana).build())

        // ----------------------- RESERVAS -----------------------
        val reserva1 = reservaRepository.save(Reserva(pablo, libro1, LocalDate.now(), LocalDate.now().plusDays(1)))
        val reserva2 = reservaRepository.save(Reserva(ana, libro5, LocalDate.now().minusDays(20), LocalDate.now().minusDays(15)))
        val reserva3 = reservaRepository.save(Reserva(carlos, libro2, LocalDate.now().minusDays(8), LocalDate.now().minusDays(5)))
        val reserva4 = reservaRepository.save(Reserva(carlos, libro7, LocalDate.now().minusDays(30), LocalDate.now().minusDays(25)))
        val reserva5 = reservaRepository.save(Reserva(laura, libro3, LocalDate.now().minusDays(12), LocalDate.now().minusDays(9)))
        val reserva6 = reservaRepository.save(Reserva(laura, libro10, LocalDate.now().minusDays(18), LocalDate.now().minusDays(14)))
        val reserva7 = reservaRepository.save(Reserva(marcos, libro6, LocalDate.now().minusDays(6), LocalDate.now().minusDays(3)))
        val reserva8 = reservaRepository.save(Reserva(marcos, libro25, LocalDate.now().minusDays(16), LocalDate.now().minusDays(11)))
        val reserva9 = reservaRepository.save(Reserva(sofia, libro4, LocalDate.now().minusDays(13), LocalDate.now().minusDays(10)))
        val reserva10 = reservaRepository.save(Reserva(sofia, libro17, LocalDate.now().minusDays(22), LocalDate.now().minusDays(19)))
        val reserva11 = reservaRepository.save(Reserva(pablo, libro8, LocalDate.now().minusDays(9), LocalDate.now().minusDays(6)))
        val reserva12 = reservaRepository.save(Reserva(pablo, libro19, LocalDate.now().minusDays(40), LocalDate.now().minusDays(35)))
        val reserva13 = reservaRepository.save(Reserva(carlos, libro1, LocalDate.now().minusDays(50), LocalDate.now().minusDays(45)))
        val reserva14 = reservaRepository.save(Reserva(ana, libro14, LocalDate.now().minusDays(35), LocalDate.now().minusDays(30)))
        val reserva15 = reservaRepository.save(Reserva(carlos, libro27, LocalDate.now().minusDays(25), LocalDate.now().minusDays(20)))
        val reserva16 = reservaRepository.save(Reserva(pablo, libro20, LocalDate.now().minusDays(60), LocalDate.now().minusDays(55)))
        val reserva17 = reservaRepository.save(Reserva(ana, libro13, LocalDate.now().minusDays(5), LocalDate.now().plusDays(1)))
        val reserva18 = reservaRepository.save(Reserva(carlos, libro9, LocalDate.now().minusDays(3), LocalDate.now().plusDays(2)))
        val reserva19 = reservaRepository.save(Reserva(laura, libro16, LocalDate.now().minusDays(7), LocalDate.now()))
        val reserva20 = reservaRepository.save(Reserva(marcos, libro21, LocalDate.now().minusDays(4), LocalDate.now().plusDays(1)))
        val reserva21 = reservaRepository.save(Reserva(sofia, libro23, LocalDate.now().minusDays(6), LocalDate.now().plusDays(2)))
        val reserva22 = reservaRepository.save(Reserva(pablo, libro15, LocalDate.now().minusDays(2), LocalDate.now().plusDays(1)))
        val reserva23 = reservaRepository.save(Reserva(ana, libro6, LocalDate.now().minusDays(14), LocalDate.now().minusDays(10)))


        val reserva24 = reservaRepository.save(Reserva(pablo, libro2, LocalDate.now().minusYears(2), LocalDate.now().minusYears(2).plusDays(1)))
        val reserva25 = reservaRepository.save(Reserva(carlos, libro2, LocalDate.now().minusYears(2).plusDays(2), LocalDate.now().minusYears(2).plusDays(3)))
        val reserva26 = reservaRepository.save(Reserva(pablo, libro2, LocalDate.now().minusYears(2), LocalDate.now().minusYears(2).plusDays(1)))
        val reserva27 = reservaRepository.save(Reserva(carlos, libro2, LocalDate.now().minusYears(2).plusDays(2), LocalDate.now().minusYears(2).plusDays(3)))
        val reserva28 = reservaRepository.save(Reserva(pablo, libro2, LocalDate.now().minusYears(2), LocalDate.now().minusYears(2).plusDays(1)))
        val reserva29 = reservaRepository.save(Reserva(carlos, libro2, LocalDate.now().minusYears(2).plusDays(2), LocalDate.now().minusYears(2).plusDays(3)))


        // ----------------------- RESEÑAS -----------------------
        println("Agregando reseñas y recalculando ratings...")

        reserva13.agregarResenia(Resenia(5.0, "Una construcción de mundo inigualable. La mezcla de política, religión y ecología en Arrakis es fascinante. Un poco denso al principio, pero vale la pena cada página.", LocalDate.now().minusDays(10), carlos))
        reserva3.agregarResenia(Resenia(5.0, "Es aterrador cómo Orwell predijo tantas dinámicas de vigilancia actuales. La sensación de asfixia y desesperanza está increíblemente lograda. Imprescindible.", LocalDate.now().minusMonths(1), laura))
        reserva7.agregarResenia(Resenia(5.0, "Este libro me cambió la forma de ver hasta un picaporte. Don Norman explica por qué la culpa no es del usuario, sino de un mal diseño. Es la biblia de la usabilidad.", LocalDate.of(2025, 12, 20), marcos))
        reserva14.agregarResenia(Resenia(4.0, "Meursault es un personaje que genera un rechazo fascinante. La prosa de Camus es directa y fría, perfecta para transmitir el sentimiento de absurdo ante la vida.", LocalDate.now().minusWeeks(2), ana))
        reserva6.agregarResenia(Resenia(5.0, "La tensión entre Elizabeth y Darcy es magistral. Austen no solo escribe romance, hace una crítica social agudísima con un humor muy fino para su época.", LocalDate.now().minusDays(3), sofia))
        reserva16.agregarResenia(Resenia(5.0, "Lo leo y releo. Es la base de la novela moderna. Esta edición en particular tiene un valor histórico que como coleccionista aprecio muchísimo.", LocalDate.now().minusYears(1), pablo))
        reserva15.agregarResenia(Resenia(4.0, "Es uno de los relatos más perturbadores que leí. AM es la inteligencia artificial más cruel de la literatura. Corto, pero te deja pensando días.", LocalDate.now().minusDays(5), carlos))

        reserva24.agregarResenia(Resenia(1.0, "Booooo propaganda comunista", LocalDate.now().minusYears(2).plusDays(1), pablo))
        reserva25.agregarResenia(Resenia(5.0, "El libro mas caro, 25k + $1500k en sesiones de terapia para recuperarme lol", LocalDate.now().minusYears(2).plusDays(1), carlos))
        reserva26.agregarResenia(Resenia(1.0, "Booooo propaganda comunista", LocalDate.now().minusYears(2).plusDays(1), pablo))
        reserva27.agregarResenia(Resenia(5.0, "El libro mas caro, 25k + $1500k en sesiones de terapia para recuperarme lol", LocalDate.now().minusYears(2).plusDays(1), carlos))
        reserva28.agregarResenia(Resenia(1.0, "Booooo propaganda comunista", LocalDate.now().minusYears(2).plusDays(1), pablo))
        reserva29.agregarResenia(Resenia(5.0, "El libro mas caro, 25k + $1500k en sesiones de terapia para recuperarme lol", LocalDate.now().minusYears(2).plusDays(1), carlos))

        // Guardar las reservas con reseñas
        reservaRepository.saveAll(listOf(reserva13, reserva3, reserva7, reserva14, reserva6, reserva16, reserva15, reserva24, reserva25, reserva26, reserva27, reserva28, reserva29))

        // IMPORTANTE: Recalcular ratings DESPUÉS de que las reservas están persistidas
        // Para cada libro, necesitamos cargar sus reservas desde la BD y luego calcular
        println("Recalculando ratings de libros con reseñas...")
        val librosConResenia = setOf(libro1, libro2, libro6, libro10, libro14, libro20, libro27)
        librosConResenia.forEach { libro ->
            // Recargar el libro con sus reservas desde la BD
            val libroConReservas = libroRepository.findById(libro.id!!).orElseThrow()
            libroConReservas.recalcularRatingPromedio()
            libroRepository.save(libroConReservas)
        }

        println("Sincronizando bibliokarmas de usuarios...")
        usuarioRepository.findAll().forEach { usuario ->
            usuario.biblioKarmas = 0

            val reservasOrdenadas = reservaRepository
                .findByLectorId(usuario.id!!)
                .sortedBy { it.fechaDesde }

            reservasOrdenadas.forEach { reserva ->
                val puntos = reserva.calcularBibliokarmas()

                reserva.bibliokarmasCalculados = puntos
                usuario.sumarBibliokarmas(puntos)
            }
            reservaRepository.saveAll(reservasOrdenadas)
            usuarioRepository.save(usuario)
        }

        println("Base de datos inicializada correctamente")
    }
}