package ar.edu.unsam.phm.bootstrap

import ar.edu.unsam.phm.domain.EstadoLibro
import ar.edu.unsam.phm.domain.Genero
import ar.edu.unsam.phm.domain.Idioma
import ar.edu.unsam.phm.domain.Libro
import ar.edu.unsam.phm.domain.LibroColeccionable
import ar.edu.unsam.phm.domain.LibroComun
import ar.edu.unsam.phm.domain.LibroConDedicatoria
import ar.edu.unsam.phm.domain.LibroRepository
import ar.edu.unsam.phm.domain.Reserva
import ar.edu.unsam.phm.domain.ReservaRepository
import ar.edu.unsam.phm.domain.TipoUsuario
import ar.edu.unsam.phm.domain.Usuario
import ar.edu.unsam.phm.domain.UsuarioRepository
import jakarta.annotation.PostConstruct
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.time.temporal.TemporalQueries.localDate

@Component
class DataInitializer(
    private val libroRepository: LibroRepository,
    private val usuarioRepository: UsuarioRepository,
    private val reservaRepository: ReservaRepository,
) {
    @PostConstruct
    fun init() {

        //Agregar las reservas Y comentarios

        // ----------------------- USUARIOS ------------------------------------
        val ana = Usuario("Ana García", "Lectora ávida y coleccionista", "ana@example.com", 1123456789, "Buenos Aires", TipoUsuario.LECTOR_PUBLICADOR, 2345)
        val carlos = Usuario("Carlos Méndez", "Fanático de la ciencia ficción", "carlos@example.com", 1134567890, "Rosario", TipoUsuario.LECTOR_PUBLICADOR, 870)
        val laura = Usuario("Laura Romero", "Apasionada por los clásicos", "laura@example.com", 1145678901, "Córdoba", TipoUsuario.LECTOR_PUBLICADOR, 1200)
        val marcos = Usuario("Marcos Díaz", "Le gustan los libros de diseño", "marcos@example.com", 1156789012, "Mendoza", TipoUsuario.LECTOR_PUBLICADOR, 430)
        val sofia = Usuario("Sofía Torres", "Lectora de romance y drama", "sofia@example.com", 1167890123, "La Plata", TipoUsuario.LECTOR, 650)
        val pablo = Usuario("Pablo Fernández", "Coleccionista de literatura clásica", "pablo@example.com", 1178901234, "San Martín", TipoUsuario.LECTOR_PUBLICADOR, 3100)

        usuarioRepository.create(ana)
        usuarioRepository.create(carlos)
        usuarioRepository.create(laura)
        usuarioRepository.create(marcos)
        usuarioRepository.create(sofia)
        usuarioRepository.create(pablo)

        // ----------------------- LIBROS COMUNES -----------------------------
        // Ana tiene varios libros de géneros variados
        libroRepository.create(LibroComun("Dune", "Épica de ciencia ficción en Arrakis", Genero.CIENCIA_FICCION, "Frank Herbert", 688, "9780441172719", Idioma.INGLES, "Ace Books", LocalDate.of(1965, 8, 1), EstadoLibro.EXCELENTE, ana))
        libroRepository.create(LibroComun("1984", "Distopía sobre vigilancia total", Genero.DRAMA, "George Orwell", 328, "9780451524935", Idioma.INGLES, "Signet Classics", LocalDate.of(1949, 6, 8), EstadoLibro.MUY_BUENO, ana))
        libroRepository.create(LibroComun("Fahrenheit 451", "Sociedad donde queman libros", Genero.CIENCIA_FICCION, "Ray Bradbury", 249, "9781451673319", Idioma.INGLES, "Simon & Schuster", LocalDate.of(1953, 10, 19), EstadoLibro.BUENO, ana))
        libroRepository.create(LibroComun("El Hobbit", "Aventura en la Tierra Media", Genero.CIENCIA_FICCION, "J.R.R. Tolkien", 310, "9780345339683", Idioma.INGLES, "Allen & Unwin", LocalDate.of(1937, 9, 21), EstadoLibro.EXCELENTE, ana))
        // Carlos
        libroRepository.create(LibroComun("Rebelión en la granja", "Sátira política donde los animales de una granja se rebelan contra los humanos", Genero.DRAMA, "George Orwell", 112, "9780451526342", Idioma.INGLES, "Secker & Warburg", LocalDate.of(1945, 8, 17), EstadoLibro.EXCELENTE, carlos))
        // Marcos tiene los de diseño
        libroRepository.create(LibroComun("El diseño de las cosas cotidianas", "Clásico sobre diseño centrado en el usuario", Genero.DISENO, "Don Norman", 368, "9780465050659", Idioma.INGLES, "Basic Books", LocalDate.of(2013, 11, 5), EstadoLibro.MUY_BUENO, marcos))
        // Laura
        libroRepository.create(LibroComun("El señor de las moscas", "Un grupo de niños queda varado en una isla desierta y su sociedad comienza a desmoronarse", Genero.DRAMA, "William Golding", 224, "9780399501487", Idioma.INGLES, "Faber and Faber", LocalDate.of(1954, 9, 17), EstadoLibro.MUY_BUENO, laura))
        libroRepository.create(LibroComun("Los 7 hábitos de la gente altamente efectiva", "Libro de desarrollo personal sobre hábitos y liderazgo", Genero.AUTOAYUDA, "Stephen R. Covey", 381, "9781451639612", Idioma.ESPANOL, "Free Press", LocalDate.of(1989, 8, 15), EstadoLibro.BUENO, laura))
        libroRepository.create(LibroComun("Noches Blancas y Nietochka Nezvanova", "Dos novelas tempranas de Dostoievski: un romántico solitario en San Petersburgo y la historia de una huérfana en busca de identidad", Genero.DRAMA, "Fiódor Dostoievski", 320, "9788420674321", Idioma.ESPANOL, "Alianza", LocalDate.of(1848, 1, 1), EstadoLibro.MUY_BUENO, laura))

        // ----------------------- LIBROS CON DEDICATORIA ----------------------
        // Sofía tiene los de romance y drama
        libroRepository.create(LibroConDedicatoria("Orgullo y Prejuicio", "Clásico romance inglés", Genero.ROMANCE, "Jane Austen", 432, "9780141439518", Idioma.INGLES, "Penguin Classics", LocalDate.of(1813, 1, 28), EstadoLibro.BUENO, sofia))
        libroRepository.create(LibroConDedicatoria("La tregua", "Historia íntima en Montevideo", Genero.ROMANCE, "Mario Benedetti", 240, "9788420422145", Idioma.ESPANOL, "Alianza", LocalDate.of(1960, 1, 1), EstadoLibro.BUENO, sofia))
        libroRepository.create(LibroConDedicatoria("Eso", "Novela de terror sobre un ente que aterroriza a un grupo de niños en el pueblo de Derry", Genero.DRAMA, "Stephen King", 1138, "9781501142970", Idioma.INGLES, "Viking Press", LocalDate.of(1986, 9, 15), EstadoLibro.MUY_BUENO, sofia))
        // Carlos
        libroRepository.create(LibroConDedicatoria("Cien años de soledad", "Historia de la familia Buendía", Genero.DRAMA, "Gabriel García Márquez", 417, "9780307474728", Idioma.ESPANOL, "Sudamericana", LocalDate.of(1967, 5, 30), EstadoLibro.MUY_BUENO, carlos))
        libroRepository.create(LibroConDedicatoria("El extranjero", "Novela existencialista sobre el absurdo de la vida", Genero.DRAMA, "Albert Camus", 184, "9782070360024", Idioma.FRANCES, "Gallimard", LocalDate.of(1942, 5, 1), EstadoLibro.MALO, carlos))
        libroRepository.create(LibroConDedicatoria("Todos los mañanas", "Relato de evolución especulativa sobre el futuro lejano de la humanidad", Genero.CIENCIA_FICCION, "C. M. Kosemen", 111, "9789750013904", Idioma.INGLES, "Self-published", LocalDate.of(2006, 1, 1), EstadoLibro.BUENO, carlos))
        libroRepository.create(LibroConDedicatoria("El alquimista", "Novela espiritual sobre seguir los sueños personales", Genero.AUTOAYUDA, "Paulo Coelho", 208, "9780061122415", Idioma.PORTUGUES, "HarperCollins", LocalDate.of(1988, 1, 1), EstadoLibro.BUENO, carlos))
        // Ana
        libroRepository.create(LibroConDedicatoria("Meridiano de sangre", "Violenta novela ambientada en la frontera entre México y Estados Unidos en el siglo XIX", Genero.DRAMA, "Cormac McCarthy", 337, "9780679728757", Idioma.INGLES, "Random House", LocalDate.of(1985, 4, 28), EstadoLibro.BUENO, ana))
        libroRepository.create(LibroConDedicatoria("Ficciones", "Colección de cuentos fantásticos y filosóficos que exploran laberintos, espejos y realidades paralelas", Genero.LITERATURA, "Jorge Luis Borges", 174, "9788420633138", Idioma.ESPANOL, "Sur", LocalDate.of(1944, 1, 1), EstadoLibro.EXCELENTE, ana))

        // ----------------------- LIBROS COLECCIONABLES -----------------------
        // Pablo tiene la mayoría de los coleccionables (es coleccionista)
        libroRepository.create(LibroColeccionable("Herbert West–Reanimador", "Relato de terror sobre un científico obsesionado con devolver la vida a los muertos", Genero.CIENCIA_FICCION, "H. P. Lovecraft", 120, "9788498009231", Idioma.INGLES, "Home Brew Press", LocalDate.of(1922, 2, 1), EstadoLibro.EXCELENTE, pablo))
        libroRepository.create(LibroColeccionable("Don Quijote de la Mancha", "Aventuras del caballero de la triste figura", Genero.LITERATURA, "Miguel de Cervantes", 863, "9780060934347", Idioma.ESPANOL, "Harper", LocalDate.of(1605, 1, 16), EstadoLibro.REGULAR, pablo))
        libroRepository.create(LibroColeccionable("La Odisea", "Viaje de regreso de Ulises", Genero.LITERATURA, "Homero", 500, "9780140268867", Idioma.INGLES, "Blackie Books", LocalDate.of(-800, 1, 1), EstadoLibro.BUENO, pablo))
        libroRepository.create(LibroColeccionable("La Ilíada", "Historia de la guerra de Troya", Genero.LITERATURA, "Homero", 540, "9780140275360", Idioma.INGLES, "Penguin Classics", LocalDate.of(-750, 1, 1), EstadoLibro.BUENO, pablo))
        libroRepository.create(LibroColeccionable("Los Miserables", "Historia social de la Francia del siglo XIX", Genero.DRAMA, "Victor Hugo", 1232, "9780451419439", Idioma.FRANCES, "A. Lacroix", LocalDate.of(1862, 1, 1), EstadoLibro.REGULAR, pablo))
        libroRepository.create(LibroColeccionable("Cuando las Gaviotas Lloran", "Novela de misterio y fantasía donde una familia queda atrapada en una isla y comienza a morir en rituales imposibles", Genero.DRAMA, "Ryukishi07", 1200, "9784861821912", Idioma.PORTUGUES, "Alchemist", LocalDate.of(2007, 8, 17), EstadoLibro.EXCELENTE, pablo))
        // Marcos tiene los coleccionables de diseño
        libroRepository.create(LibroColeccionable("No me hagas pensar", "Libro clásico de usabilidad web", Genero.DISENO, "Steve Krug", 216, "9780321965516", Idioma.INGLES, "New Riders", LocalDate.of(2013, 1, 1), EstadoLibro.MALO, marcos))
        libroRepository.create(LibroColeccionable("Pensar con tipos", "Guía esencial de tipografía para diseñadores", Genero.DISENO, "Ellen Lupton", 224, "9781568989693", Idioma.INGLES, "Princeton Architectural Press", LocalDate.of(2010, 6, 1), EstadoLibro.BUENO, marcos))
        // Ana
        libroRepository.create(LibroColeccionable("No tengo boca y debo gritar", "Relato de ciencia ficción donde una supercomputadora tortura a los últimos humanos", Genero.CIENCIA_FICCION, "Harlan Ellison", 11, "9781491515846", Idioma.INGLES, "Open Road Media", LocalDate.of(1967, 3, 1), EstadoLibro.MUY_BUENO, ana))

        val libro1 = LibroConDedicatoria("Herbert West–Reanimador BR", "Relato de terror sobre un científico obsesionado con devolver la vida a los muertos", Genero.CIENCIA_FICCION, "H. P. Lovecraft", 120, "9788498009231", Idioma.PORTUGUES, "Home Brew Press", LocalDate.of(1922, 2, 1), EstadoLibro.EXCELENTE, pablo)
        libroRepository.create(libro1)

        val reserva1 = Reserva(ana, libro1, LocalDate.now(), LocalDate.now().plusDays(1))
        reservaRepository.create(reserva1)

    }
}