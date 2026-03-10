package ar.edu.unsam.phm.bootstrap

import ar.edu.unsam.phm.domain.EstadoLibro
import ar.edu.unsam.phm.domain.Genero
import ar.edu.unsam.phm.domain.Idioma
import ar.edu.unsam.phm.domain.Libro
import ar.edu.unsam.phm.domain.LibroColeccionable
import ar.edu.unsam.phm.domain.LibroComun
import ar.edu.unsam.phm.domain.LibroConDedicatoria
import ar.edu.unsam.phm.domain.LibroRepository
import jakarta.annotation.PostConstruct
import org.springframework.stereotype.Component
import java.time.LocalDate

@Component
class DataInitializer(
    private val libroRepository: LibroRepository,
) {
    @PostConstruct
    fun init() {
        // ----------------------- LIBROS COMUNES-----------------------------
        libroRepository.create(
            Libro("Dune",
                LibroComun, "Épica de ciencia ficción en Arrakis", Genero.CIENCIA_FICCION, "Frank Herbert", 688, "9780441172719", Idioma.INGLES, "Ace Books", LocalDate.of(1965,8,1), EstadoLibro.EXCELENTE)
        )

        libroRepository.create(
            Libro("1984", LibroComun, "Distopía sobre vigilancia total", Genero.DRAMA, "George Orwell", 328, "9780451524935", Idioma.INGLES, "Signet Classics", LocalDate.of(1949,6,8), EstadoLibro.MUY_BUENO)
        )

        libroRepository.create(
            Libro("Fahrenheit 451", LibroComun, "Sociedad donde queman libros", Genero.CIENCIA_FICCION, "Ray Bradbury", 249, "9781451673319", Idioma.INGLES, "Simon & Schuster", LocalDate.of(1953,10,19), EstadoLibro.BUENO)
        )

        libroRepository.create(
            Libro("El Hobbit", LibroComun, "Aventura en la Tierra Media", Genero.CIENCIA_FICCION, "J.R.R. Tolkien", 310, "9780345339683", Idioma.INGLES, "Allen & Unwin", LocalDate.of(1937,9,21), EstadoLibro.EXCELENTE)
        )

        libroRepository.create(
            Libro("Rebelión en la granja", LibroComun, "Sátira política donde los animales de una granja se rebelan contra los humanos", Genero.DRAMA, "George Orwell", 112, "9780451526342", Idioma.INGLES, "Secker & Warburg", LocalDate.of(1945, 8, 17), EstadoLibro.EXCELENTE)
        )

        libroRepository.create(
            Libro("El diseño de las cosas cotidianas", LibroComun, "Clásico sobre diseño centrado en el usuario", Genero.DISENO, "Don Norman", 368, "9780465050659", Idioma.INGLES, "Basic Books", LocalDate.of(2013,11,5), EstadoLibro.MUY_BUENO)
        )

        libroRepository.create(
            Libro("El señor de las moscas", LibroComun, "Un grupo de niños queda varado en una isla desierta y su sociedad comienza a desmoronarse", Genero.DRAMA, "William Golding", 224, "9780399501487", Idioma.INGLES, "Faber and Faber", LocalDate.of(1954, 9, 17), EstadoLibro.MUY_BUENO)
        )

        libroRepository.create(
            Libro("Los 7 hábitos de la gente altamente efectiva", LibroComun, "Libro de desarrollo personal sobre hábitos y liderazgo", Genero.AUTOAYUDA, "Stephen R. Covey", 381, "9781451639612", Idioma.ESPANOL, "Free Press", LocalDate.of(1989,8,15), EstadoLibro.BUENO)
        )

        // ----------------------- LIBROS CON DEDICATORIA-----------------------------
        libroRepository.create(
            Libro("Orgullo y Prejuicio",
                LibroConDedicatoria, "Clásico romance inglés", Genero.ROMANCE, "Jane Austen", 432, "9780141439518", Idioma.INGLES, "Penguin Classics", LocalDate.of(1813,1,28), EstadoLibro.BUENO)
        )

        libroRepository.create(
            Libro("Cien años de soledad", LibroConDedicatoria, "Historia de la familia Buendía", Genero.DRAMA, "Gabriel García Márquez", 417, "9780307474728", Idioma.ESPANOL, "Sudamericana", LocalDate.of(1967,5,30), EstadoLibro.MUY_BUENO)
        )

        libroRepository.create(
            Libro("El extranjero", LibroConDedicatoria, "Novela existencialista sobre el absurdo de la vida", Genero.DRAMA, "Albert Camus", 184, "9782070360024", Idioma.FRANCES, "Gallimard", LocalDate.of(1942,5,1), EstadoLibro.MALO)
        )

        libroRepository.create(
            Libro("La tregua", LibroConDedicatoria, "Historia íntima en Montevideo", Genero.ROMANCE, "Mario Benedetti", 240, "9788420422145", Idioma.ESPANOL, "Alianza", LocalDate.of(1960,1,1), EstadoLibro.BUENO)
        )

        libroRepository.create(
            Libro("Eso", LibroConDedicatoria, "Novela de terror sobre un ente que aterroriza a un grupo de niños en el pueblo de Derry", Genero.DRAMA, "Stephen King", 1138, "9781501142970", Idioma.INGLES, "Viking Press", LocalDate.of(1986, 9, 15), EstadoLibro.MUY_BUENO)
        )

        libroRepository.create(
            Libro("Todos los mañanas", LibroConDedicatoria, "Relato de evolución especulativa sobre el futuro lejano de la humanidad", Genero.CIENCIA_FICCION, "C. M. Kosemen", 111, "9789750013904", Idioma.INGLES, "Self-published", LocalDate.of(2006, 1, 1), EstadoLibro.BUENO)
        )

        libroRepository.create(
            Libro("El alquimista", LibroConDedicatoria, "Novela espiritual sobre seguir los sueños personales", Genero.AUTOAYUDA, "Paulo Coelho", 208, "9780061122415", Idioma.PORTUGUES, "HarperCollins", LocalDate.of(1988,1,1), EstadoLibro.BUENO)
        )
        libroRepository.create(
            Libro("Meridiano de sangre", LibroConDedicatoria, "Violenta novela ambientada en la frontera entre México y Estados Unidos en el siglo XIX", Genero.DRAMA, "Cormac McCarthy", 337, "9780679728757", Idioma.INGLES, "Random House", LocalDate.of(1985, 4, 28), EstadoLibro.BUENO
            )
        )

        // ----------------------- LIBROS COLECCIONABLES-----------------------------
        libroRepository.create(
            Libro("Herbert West–Reanimador",
                LibroColeccionable, "Relato de terror sobre un científico obsesionado con devolver la vida a los muertos", Genero.CIENCIA_FICCION, "H. P. Lovecraft", 120, "9788498009231", Idioma.INGLES, "Home Brew Press", LocalDate.of(1922, 2, 1), EstadoLibro.EXCELENTE)
        )

        libroRepository.create(
            Libro("Don Quijote de la Mancha", LibroColeccionable, "Aventuras del caballero de la triste figura", Genero.LITERATURA, "Miguel de Cervantes", 863, "9780060934347", Idioma.ESPANOL, "Harper", LocalDate.of(1605,1,16), EstadoLibro.REGULAR)
        )

        libroRepository.create(
            Libro("La Odisea", LibroColeccionable, "Viaje de regreso de Ulises", Genero.LITERATURA, "Homero", 500, "9780140268867", Idioma.INGLES, "Penguin Classics", LocalDate.of(-800,1,1), EstadoLibro.BUENO)
        )

        libroRepository.create(
            Libro("La Ilíada", LibroColeccionable, "Historia de la guerra de Troya", Genero.LITERATURA, "Homero", 540, "9780140275360", Idioma.INGLES, "Penguin Classics", LocalDate.of(-750,1,1), EstadoLibro.BUENO)
        )

        libroRepository.create(
            Libro("No me hagas pensar", LibroColeccionable, "Libro clásico de usabilidad web", Genero.DISENO, "Steve Krug", 216, "9780321965516", Idioma.INGLES, "New Riders", LocalDate.of(2013,1,1), EstadoLibro.MALO
            )
        )

        libroRepository.create(
            Libro("Pensar con tipos", LibroColeccionable, "Guía esencial de tipografía para diseñadores", Genero.DISENO, "Ellen Lupton", 224, "9781568989693", Idioma.INGLES, "Princeton Architectural Press", LocalDate.of(2010,6,1), EstadoLibro.BUENO)
        )

        libroRepository.create(
            Libro("No tengo boca y debo gritar", LibroColeccionable, "Relato de ciencia ficción donde una supercomputadora tortura a los últimos humanos", Genero.CIENCIA_FICCION, "Harlan Ellison", 11, "9781491515846", Idioma.INGLES, "Open Road Media", LocalDate.of(1967, 3, 1), EstadoLibro.MUY_BUENO)
        )

        libroRepository.create(
            Libro("Los Miserables", LibroColeccionable, "Historia social de la Francia del siglo XIX", Genero.DRAMA, "Victor Hugo", 1232, "9780451419439", Idioma.FRANCES, "A. Lacroix", LocalDate.of(1862,1,1), EstadoLibro.REGULAR)
        )
    }
}