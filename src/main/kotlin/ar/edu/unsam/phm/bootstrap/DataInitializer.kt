package ar.edu.unsam.phm.bootstrap

import ar.edu.unsam.phm.domain.*
import ar.edu.unsam.phm.repository.AnalyticsRepository
import ar.edu.unsam.phm.repository.LibroRepository
import ar.edu.unsam.phm.repository.UsuarioRepository
import jakarta.annotation.PostConstruct
import org.springframework.stereotype.Component
import java.time.LocalDate

@Component
class DataInitializer(
    private val libroRepository: LibroRepository,
    private val usuarioRepository: UsuarioRepository,
    private val analyticsRepository: AnalyticsRepository
) {
    //Cambiar esto si se corren los test de integracion
    val TESTING: Boolean = false

    //para crear un user + un useranalytics
    fun crearUsuario(usuario: Usuario): Usuario {
        var u = usuarioRepository.save(usuario)
        analyticsRepository.save(UserAnalytics(usuario.id!!))
        return u
    }

    @PostConstruct
    fun init() {
        if (usuarioRepository.count() > 0 || TESTING) {
            println("Base de datos ya tiene datos, saltando inicialización")
            return
        }

        println("Inicializando base de datos con datos de prueba...")

        // ----------------------- USUARIOS ------------------------------------
        val ana = crearUsuario(Usuario("Ana García", "Lectora ávida y coleccionista", "ana@example.com", "1123456789", "Buenos Aires", TipoUsuario.LECTOR_PUBLICADOR, 0, fotoPerfil = "https://i.pravatar.cc/150?img=32", fechaRegistro = LocalDate.of(2021, 3, 15), _password = "password123"))
        val carlos = crearUsuario(Usuario("Carlos Méndez", "Fanático de la ciencia ficción", "carlos@example.com", "1134567890", "Rosario", TipoUsuario.LECTOR_PUBLICADOR, 0, fotoPerfil = "https://i.pravatar.cc/150?img=17", fechaRegistro = LocalDate.of(2022, 7, 29), _password = "contraseñasegura"))
        val laura = crearUsuario(Usuario("Laura Romero", "Apasionada por los clásicos", "laura@example.com", "1145678901", "Córdoba", TipoUsuario.PUBLICADOR, 0, fotoPerfil = "https://i.pravatar.cc/150?img=21", fechaRegistro = LocalDate.of(2019, 11, 9), _password = "perritoslindos1"))
        val marcos = crearUsuario(Usuario("Marcos Díaz", "Le gustan los libros de diseño", "marcos@example.com", "1156789012", "Mendoza", TipoUsuario.LECTOR_PUBLICADOR, 0, fotoPerfil = "https://i.pravatar.cc/150?img=12", fechaRegistro = LocalDate.of(2024, 2, 21), _password = "muchalucha"))
        val sofia = crearUsuario(Usuario("Sofía Torres", "Lectora de romance y drama", "sofia@example.com", "1167890123", "La Plata", TipoUsuario.LECTOR, 0, fotoPerfil = "https://i.pravatar.cc/150?img=24", _password = "123456789"))
        val pablo = crearUsuario(Usuario("Pablo Fernández", "Coleccionista de literatura clásica", "pablo@example.com", "1178901234", "San Martín", TipoUsuario.LECTOR_PUBLICADOR, 0, fotoPerfil = null, _password = "hacker123"))
        val yuki = crearUsuario(Usuario("PepitaAA", "Otaku empedernida, fan de light novels y anime", "yuki@example.com", "1189012345", "Buenos Aires", TipoUsuario.LECTOR_PUBLICADOR, 0, fotoPerfil = "https://i.pravatar.cc/150?img=45", fechaRegistro = LocalDate.of(2020, 5, 12), _password = "kawaii123"))
        val diego = crearUsuario(Usuario("Diego Morales", "Lector de fantasía épica y saga de hielo y fuego", "diego@example.com", "1190123456", "Tucumán", TipoUsuario.LECTOR_PUBLICADOR, 0, fotoPerfil = "https://i.pravatar.cc/150?img=14", fechaRegistro = LocalDate.of(2018, 9, 3), _password = "winter123"))
        val marina = crearUsuario(Usuario("Marina Sánchez", "Filósofa aficionada, lectora de existencialismo", "marina@example.com", "1101234567", "Salta", TipoUsuario.LECTOR_PUBLICADOR, 0, fotoPerfil = "https://i.pravatar.cc/150?img=26", fechaRegistro = LocalDate.of(2023, 1, 18), _password = "filosofia"))
        val ricardo = crearUsuario(Usuario("Ricardo Blanco", "Profesor de literatura, especialista en Kafka y Dostoievski", "ricardo@example.com", "1112345678", "Neuquén", TipoUsuario.PUBLICADOR, 0, fotoPerfil = "https://i.pravatar.cc/150?img=51", fechaRegistro = LocalDate.of(2017, 4, 7), _password = "literatura"))
        val lucia = crearUsuario(Usuario("Lucía Vega", "Amante de los clásicos universales", "lucia@example.com", "1123456780", "Mar del Plata", TipoUsuario.LECTOR_PUBLICADOR, 0, fotoPerfil = "https://i.pravatar.cc/150?img=29", fechaRegistro = LocalDate.of(2021, 11, 22), _password = "clasicos"))
        val mateo = crearUsuario(Usuario("Mateo Ruiz", "Fan del terror japonés y novelas visuales", "mateo@example.com", "1134567891", "Santa Fe", TipoUsuario.LECTOR, 0, fotoPerfil = "https://i.pravatar.cc/150?img=15", fechaRegistro = LocalDate.of(2022, 3, 30), _password = "horror123"))
        val valentina = crearUsuario(Usuario("Valentina Ortiz", "Lectora de filosofía moderna y contemporánea", "valentina@example.com", "1145678902", "Corrientes", TipoUsuario.LECTOR_PUBLICADOR, 0, fotoPerfil = "https://i.pravatar.cc/150?img=47", fechaRegistro = LocalDate.of(2020, 8, 14), _password = "nietzsche"))
        val jorge = crearUsuario(Usuario("Jorge Paz", "Coleccionista de primeras ediciones de Borges", "jorge@example.com", "1156789023", "Buenos Aires", TipoUsuario.LECTOR_PUBLICADOR, 0, fotoPerfil = "https://i.pravatar.cc/150?img=33", fechaRegistro = LocalDate.of(2016, 2, 9), _password = "aleph123"))

        // ----------------------- LIBROS ------------------------------------
        val libro1 = LibroComun("https://images.cdn2.buscalibre.com/fit-in/360x360/50/a6/50a6be83ca56322a70e2d07c4bcfed3e.jpg", "Dune", "Épica de ciencia ficción en Arrakis", Genero.CIENCIA_FICCION, "Frank Herbert", 688, "9780441172719", Idioma.INGLES, "Ace Books", LocalDate.of(1965, 8, 1), EstadoLibro.EXCELENTE, ana.id)
        val libro2 = LibroComun("https://th.bing.com/th/id/R.f1b4e91832c4615a43955f2d0f5d1795?rik=MW2%2bzNXYZBR9hw&riu=http%3a%2f%2fwww.bookerworm.com%2fimages%2f1984.jpg&ehk=l8MIFhiWt69hsoMix5qeAYOzlObLECDEUWhhsiywKk4%3d&risl=&pid=ImgRaw&r=0", "1984", "Distopía sobre vigilancia total", Genero.DRAMA, "George Orwell", 328, "9780451524935", Idioma.INGLES, "Signet Classics", LocalDate.of(1949, 6, 8), EstadoLibro.MUY_BUENO, ana.id)
        val libro3 = LibroComun("https://lahistoriadeldiablog.wordpress.com/wp-content/uploads/2015/08/fahrenheit-451.jpg", "Fahrenheit 451", "Sociedad donde queman libros", Genero.CIENCIA_FICCION, "Ray Bradbury", 249, "9781451673319", Idioma.INGLES, "Simon & Schuster", LocalDate.of(1953, 10, 19), EstadoLibro.BUENO, ana.id)
        val libro4 = LibroComun("https://images.cdn3.buscalibre.com/fit-in/360x360/82/a7/82a7badc78d25426ba3d419ef8685253.jpg", "El Hobbit", "Aventura en la Tierra Media", Genero.CIENCIA_FICCION, "J.R.R. Tolkien", 310, "9780345339683", Idioma.INGLES, "Allen & Unwin", LocalDate.of(1937, 9, 21), EstadoLibro.EXCELENTE, ana.id)
        val libro5 = LibroComun("https://www.animal.farm/wp-content/uploads/2018/04/Animal-Farm-Book-Cover-New-1.jpg", "Rebelión en la granja", "Sátira política donde los animales de una granja se rebelan contra los humanos", Genero.DRAMA, "George Orwell", 112, "9780451526342", Idioma.INGLES, "Secker & Warburg", LocalDate.of(1945, 8, 17), EstadoLibro.EXCELENTE, carlos.id)
        val libro6 = LibroComun("https://images.cdn2.buscalibre.com/fit-in/360x360/d2/87/d28753516bb9819d77a77a19431251fb.jpg", "El diseño de las cosas cotidianas", "Clásico sobre diseño centrado en el usuario", Genero.DISENO, "Don Norman", 368, "9780465050659", Idioma.INGLES, "Basic Books", LocalDate.of(2013, 11, 5), EstadoLibro.MUY_BUENO, marcos.id)
        val libro7 = LibroComun("https://upload.wikimedia.org/wikipedia/en/9/9b/LordOfTheFliesBookCover.jpg", "El señor de las moscas", "Un grupo de niños queda varado en una isla desierta y su sociedad comienza a desmoronarse", Genero.DRAMA, "William Golding", 224, "9780399501487", Idioma.INGLES, "Faber and Faber", LocalDate.of(1954, 9, 17), EstadoLibro.MUY_BUENO, laura.id)
        val libro8 = LibroComun("https://imagenes.leadersummaries.com/lsm/Entity/884338C8D3549F65ABF0302612AFF74E/DFE3BAFD4DB6DDFFB253EE8E9E00EDB7/88f2cec9-6181-4e17-90b9-09d755d5cf3f.jpg@300@490@75", "Los 7 hábitos de la gente altamente efectiva", "Libro de desarrollo personal sobre hábitos y liderazgo", Genero.AUTOAYUDA, "Stephen R. Covey", 381, "9781451639612", Idioma.ESPANOL, "Free Press", LocalDate.of(1989, 8, 15), EstadoLibro.BUENO, laura.id)
        val libro9 = LibroComun("https://m.media-amazon.com/images/S/compressed.photo.goodreads.com/books/1454413447i/18214329.jpg", "Noches Blancas y Nietochka Nezvanova", "Dos novelas tempranas de Dostoievski", Genero.DRAMA, "Fiódor Dostoievski", 320, "9788420674321", Idioma.ESPANOL, "Alianza", LocalDate.of(1848, 1, 1), EstadoLibro.MUY_BUENO, laura.id)
        val libro10 = LibroConDedicatoria("https://acdn-us.mitiendanube.com/stores/004/088/117/products/577666-1905950e1b6372b15917273704306206-1024-1024.webp", "Orgullo y Prejuicio", "Clásico romance inglés", Genero.ROMANCE, "Jane Austen", 432, "9780141439518", Idioma.INGLES, "Penguin Classics", LocalDate.of(1813, 1, 28), EstadoLibro.BUENO, laura.id)
        val libro11 = LibroConDedicatoria("https://images.cdn1.buscalibre.com/fit-in/360x360/0b/3b/0b3b5778165bc3dad053eac37ee0ebb7.jpg", "La tregua", "Historia íntima en Montevideo", Genero.ROMANCE, "Mario Benedetti", 240, "9788420422145", Idioma.ESPANOL, "Alianza", LocalDate.of(1960, 1, 1), EstadoLibro.BUENO, pablo.id)
        val libro12 = LibroConDedicatoria("https://images.cdn1.buscalibre.com/fit-in/360x360/75/1a/751a104ecc4eb34bf44886a31af7fa9d.jpg", "Eso", "Novela de terror sobre un ente", Genero.DRAMA, "Stephen King", 1138, "9781501142970", Idioma.INGLES, "Viking Press", LocalDate.of(1986, 9, 15), EstadoLibro.MUY_BUENO, marcos.id)
        val libro13 = LibroConDedicatoria("https://images.cdn3.buscalibre.com/fit-in/360x360/61/8d/618d227e8967274cd9589a549adff52d.jpg", "Cien años de soledad", "Historia de la familia Buendía", Genero.DRAMA, "Gabriel García Márquez", 417, "9780307474728", Idioma.ESPANOL, "Sudamericana", LocalDate.of(1967, 5, 30), EstadoLibro.MUY_BUENO, carlos.id)
        val libro14 = LibroConDedicatoria("https://acdn-us.mitiendanube.com/stores/003/425/766/products/fuci-31719789500443159-df5c878a569652862817708557450572-1024-1024.webp", "El extranjero", "Novela existencialista", Genero.DRAMA, "Albert Camus", 184, "9782070360024", Idioma.FRANCES, "Gallimard", LocalDate.of(1942, 5, 1), EstadoLibro.MALO, carlos.id)
        val libro15 = LibroConDedicatoria("https://images.cdn2.buscalibre.com/fit-in/360x360/cc/1c/cc1c0a5d441173fbeeb188e41f7af9f8.jpg", "Todos los mañanas", "Relato de evolución especulativa", Genero.CIENCIA_FICCION, "C. M. Kosemen", 111, "9789750013904", Idioma.INGLES, "Self-published", LocalDate.of(2006, 1, 1), EstadoLibro.BUENO, carlos.id)
        val libro16 = LibroConDedicatoria("https://pdlibrosarg.cdnstatics2.com/usuaris/libros/thumbs/ded31e21-aa2a-40e2-b35b-cd9c85b793da/d_1200_1200/383561_portada_el-alquimista_paulo-coelho_201612191218.webp", "El alquimista", "Novela espiritual", Genero.AUTOAYUDA, "Paulo Coelho", 208, "9780061122415", Idioma.PORTUGUES, "HarperCollins", LocalDate.of(1988, 1, 1), EstadoLibro.BUENO, carlos.id)
        val libro17 = LibroConDedicatoria("https://www.penguinlibros.com/ar/2666682-thickbox_default/meridiano-de-sangre.jpg", "Meridiano de sangre", "Violenta novela del oeste", Genero.DRAMA, "Cormac McCarthy", 337, "9780679728757", Idioma.INGLES, "Random House", LocalDate.of(1985, 4, 28), EstadoLibro.BUENO, ana.id)
        val libro18 = LibroConDedicatoria("https://images.cdn3.buscalibre.com/fit-in/360x360/46/85/4685286dbc1ec2013245afe1d537acfb.jpg", "Ficciones", "Colección de cuentos fantásticos", Genero.LITERATURA, "Jorge Luis Borges", 174, "9788420633138", Idioma.ESPANOL, "Sur", LocalDate.of(1944, 1, 1), EstadoLibro.EXCELENTE, ana.id)
        val libro19 = LibroColeccionable("https://images.cdn2.buscalibre.com/fit-in/360x360/3f/5f/3f5ff08715043ce997f5791db8b30e95.jpg", "Herbert West–Reanimador", "Relato de terror", Genero.CIENCIA_FICCION, "H. P. Lovecraft", 120, "9788498009231", Idioma.INGLES, "Home Brew Press", LocalDate.of(1922, 2, 1), EstadoLibro.EXCELENTE, pablo.id)
        val libro20 = LibroColeccionable("https://www.elejandria.com/covers/Don_Quijote_de_la_Mancha-Cervantes_Miguel-md.png", "Don Quijote de la Mancha", "Aventuras del caballero", Genero.LITERATURA, "Miguel de Cervantes", 863, "9780060934347", Idioma.ESPANOL, "Harper", LocalDate.of(1605, 1, 16), EstadoLibro.REGULAR, pablo.id)
        val libro21 = LibroColeccionable("https://www.loqueleo.com/do/uploads/2021/08/resized/800_portada-la-odisea.jpg", "La Odisea", "Viaje de Ulises", Genero.LITERATURA, "Homero", 500, "9780140268867", Idioma.INGLES, "Blackie Books", LocalDate.of(-800, 1, 1), EstadoLibro.BUENO, pablo.id)
        val libro22 = LibroColeccionable("https://www.elejandria.com/covers/La_Iliada-Homero-md.png", "La Ilíada", "Guerra de Troya", Genero.LITERATURA, "Homero", 540, "9780140275360", Idioma.INGLES, "Penguin Classics", LocalDate.of(-750, 1, 1), EstadoLibro.BUENO, pablo.id)
        val libro23 = LibroColeccionable("https://www.elejandria.com/covers/Los_Miserables-Hugo_Victor-md.png", "Los Miserables", "Historia social francesa", Genero.DRAMA, "Victor Hugo", 1232, "9780451419439", Idioma.FRANCES, "A. Lacroix", LocalDate.of(1862, 1, 1), EstadoLibro.REGULAR, pablo.id)
        val libro24 = LibroColeccionable("https://m.media-amazon.com/images/I/41R6ZuZOvDL._SY445_SX342_QL70_FMwebp_.jpg", "Cuando las Gaviotas Lloran", "Novela de misterio", Genero.DRAMA, "Ryukishi07", 1200, "9784861821912", Idioma.PORTUGUES, "Alchemist", LocalDate.of(2007, 8, 17), EstadoLibro.EXCELENTE, pablo.id)
        val libro25 = LibroColeccionable("https://images.cdn2.buscalibre.com/fit-in/360x360/f8/24/f824e7c4b1f395640405b337467ce138.jpg", "No me hagas pensar", "Libro de usabilidad", Genero.DISENO, "Steve Krug", 216, "9780321965516", Idioma.INGLES, "New Riders", LocalDate.of(2013, 1, 1), EstadoLibro.MALO, marcos.id)
        val libro26 = LibroColeccionable("https://images.cdn2.buscalibre.com/fit-in/360x360/da/1b/da1b2246341aab20f0eb22c52cba3a29.jpg", "Pensar con tipos", "Guía de tipografía", Genero.DISENO, "Ellen Lupton", 224, "9781568989693", Idioma.INGLES, "Princeton Architectural Press", LocalDate.of(2010, 6, 1), EstadoLibro.BUENO, marcos.id)
        val libro27 = LibroColeccionable("https://blogger.googleusercontent.com/img/b/R29vZ2xl/AVvXsEh7ZHPtvzGtZWcHFR3Ub9bWVfgSAuBdFQ0dOY_R6vCvB99IB0KXxwseXRQk5vXu7S4lTR75mMfZlibmosQlsMZ5uxSeew8bEfZfNy1-5i_Yy4l3K1ACsQwFzTMCX9vFyGugk44h4oqct2A/s1600/Cover.jpg", "No tengo boca y debo gritar", "Relato de sci-fi oscuro", Genero.CIENCIA_FICCION, "Harlan Ellison", 11, "9781491515846", Idioma.INGLES, "Open Road Media", LocalDate.of(1967, 3, 1), EstadoLibro.MUY_BUENO, ana.id)
        val libro28 = LibroComun("https://i.imgur.com/6VzMAop.jpeg", "Bakemonogatari Parte 1", "Primera parte de Bakemonogatari, inicio de la serie", Genero.DRAMA, "Nisio Isin", 236, "9781941220986", Idioma.INGLES, "Kodansha", LocalDate.of(2006, 11, 1), EstadoLibro.EXCELENTE, yuki.id)
        val libro29 = LibroComun("https://i.imgur.com/QLWwcQ3.jpeg", "Bakemonogatari Parte 2", "Segunda parte de Bakemonogatari", Genero.DRAMA, "Nisio Isin", 228, "9781941220993", Idioma.INGLES, "Kodansha", LocalDate.of(2006, 12, 1), EstadoLibro.EXCELENTE, yuki.id)
        val libro30 = LibroComun("https://i.imgur.com/yPWai2e.jpeg", "Bakemonogatari Parte 3", "Tercera y última parte de Bakemonogatari", Genero.DRAMA, "Nisio Isin", 240, "9781941221006", Idioma.INGLES, "Kodansha", LocalDate.of(2007, 5, 1), EstadoLibro.EXCELENTE, yuki.id)
        val libro31 = LibroComun("https://i.imgur.com/4ijGFB1.jpeg", "Kizumonogatari", "Precuela de la serie, la historia de Araragi y Shinobu", Genero.DRAMA, "Nisio Isin", 320, "9781941220658", Idioma.INGLES, "Kodansha", LocalDate.of(2008, 5, 1), EstadoLibro.MUY_BUENO, yuki.id)
        val libro32 = LibroComun("https://i.imgur.com/1pVj0uV.jpeg", "Nisemonogatari Parte 1", "Primera parte con las hermanas Araragi", Genero.DRAMA, "Nisio Isin", 256, "9781941220825", Idioma.INGLES, "Kodansha", LocalDate.of(2008, 9, 1), EstadoLibro.MUY_BUENO, yuki.id)
        val libro33 = LibroComun("https://i.imgur.com/cIeLdaJ.jpeg", "Nisemonogatari Parte 2", "Segunda parte con Karen y Tsukihi", Genero.DRAMA, "Nisio Isin", 272, "9781941220832", Idioma.INGLES, "Kodansha", LocalDate.of(2008, 10, 1), EstadoLibro.MUY_BUENO, yuki.id)
        val libro34 = LibroComun("https://i.imgur.com/OhIKv8E.jpeg", "Nekomonogatari Black", "La historia del gato negro de Hanekawa", Genero.DRAMA, "Nisio Isin", 224, "9781941220849", Idioma.INGLES, "Kodansha", LocalDate.of(2010, 7, 1), EstadoLibro.BUENO, yuki.id)
        val libro35 = LibroComun("https://i.imgur.com/d4MrCrf.jpeg", "Nekomonogatari White", "La continuación de la historia de Hanekawa", Genero.DRAMA, "Nisio Isin", 240, "9781941220856", Idioma.INGLES, "Kodansha", LocalDate.of(2010, 8, 1), EstadoLibro.BUENO, yuki.id)
        val libro36 = LibroComun("https://i.imgur.com/MJgcGK9.jpeg", "Kabukimonogatari", "La historia de Mayoi Hachikuji", Genero.DRAMA, "Nisio Isin", 208, "9781941220863", Idioma.INGLES, "Kodansha", LocalDate.of(2010, 9, 1), EstadoLibro.BUENO, yuki.id)
        val libro37 = LibroComun("https://i.imgur.com/RdICZ56.jpeg", "Hanamonogatari", "La historia de Kanbaru Suruga", Genero.DRAMA, "Nisio Isin", 256, "9781941220870", Idioma.INGLES, "Kodansha", LocalDate.of(2010, 11, 1), EstadoLibro.EXCELENTE, yuki.id)
        val libro38 = LibroComun("https://i.imgur.com/ys8hVFa.jpeg", "Otorimonogatari", "La historia de Nadeko Sengoku", Genero.DRAMA, "Nisio Isin", 240, "9781941220887", Idioma.INGLES, "Kodansha", LocalDate.of(2010, 12, 1), EstadoLibro.EXCELENTE, yuki.id)
        val libro39 = LibroComun("https://i.imgur.com/IDgjN31.jpeg", "Onimonogatari", "La historia de Shinobu", Genero.DRAMA, "Nisio Isin", 224, "9781941220894", Idioma.INGLES, "Kodansha", LocalDate.of(2011, 1, 1), EstadoLibro.MUY_BUENO, yuki.id)
        val libro40 = LibroComun("https://i.imgur.com/t6XFwT1.jpeg", "Koimonogatari", "La historia de Kaiki y Nadeko", Genero.DRAMA, "Nisio Isin", 272, "9781941220900", Idioma.INGLES, "Kodansha", LocalDate.of(2011, 2, 1), EstadoLibro.MUY_BUENO, yuki.id)
        val libro41 = LibroComun("https://i.imgur.com/qVsFBl0.jpeg", "Juego de Tronos", "Primera entrega de Canción de Hielo y Fuego", Genero.CIENCIA_FICCION, "George R.R. Martin", 694, "9780553103540", Idioma.INGLES, "Bantam Books", LocalDate.of(1996, 8, 1), EstadoLibro.MUY_BUENO, diego.id)
        val libro42 = LibroComun("https://i.imgur.com/eRnCgrR.jpeg", "Choque de Reyes", "Segunda entrega de Canción de Hielo y Fuego", Genero.CIENCIA_FICCION, "George R.R. Martin", 768, "9780553108033", Idioma.INGLES, "Bantam Books", LocalDate.of(1998, 11, 16), EstadoLibro.MUY_BUENO, diego.id)
        val libro43 = LibroComun("https://i.imgur.com/6CAtTac.jpeg", "Tormenta de Espadas", "Tercera entrega de Canción de Hielo y Fuego", Genero.CIENCIA_FICCION, "George R.R. Martin", 973, "9780553106633", Idioma.INGLES, "Bantam Books", LocalDate.of(2000, 8, 8), EstadoLibro.BUENO, diego.id)
        val libro44 = LibroComun("https://i.imgur.com/0LoStNa.jpeg", "Festín de Cuervos", "Cuarta entrega de Canción de Hielo y Fuego", Genero.CIENCIA_FICCION, "George R.R. Martin", 753, "9780553801507", Idioma.INGLES, "Bantam Books", LocalDate.of(2005, 10, 17), EstadoLibro.BUENO, diego.id)
        val libro45 = LibroComun("https://i.pinimg.com/originals/38/1d/3c/381d3c8aac78c62f5a43b76a8e3490d5.jpg", "Danza de Dragones", "Quinta entrega de Canción de Hielo y Fuego", Genero.CIENCIA_FICCION, "George R.R. Martin", 1016, "9780553801477", Idioma.INGLES, "Bantam Books", LocalDate.of(2011, 7, 12), EstadoLibro.EXCELENTE, diego.id)
        val libro46 = LibroComun("https://emptyboundaries.wordpress.com/wp-content/uploads/2011/07/vol1-cover.jpg", "Kara no Kyoukai Vol.1", "Primera novela de la serie Garden of Sinners", Genero.DRAMA, "Kinoko Nasu", 280, "9784063721119", Idioma.INGLES, "Kodansha", LocalDate.of(1998, 12, 1), EstadoLibro.MUY_BUENO, mateo.id)
        val libro47 = LibroComun("https://emptyboundaries.wordpress.com/wp-content/uploads/2011/07/vol2-cover.jpg", "Kara no Kyoukai Vol.2", "Segunda novela de Garden of Sinners", Genero.DRAMA, "Kinoko Nasu", 256, "9784063721126", Idioma.INGLES, "Kodansha", LocalDate.of(1998, 12, 1), EstadoLibro.MUY_BUENO, mateo.id)
        val libro48 = LibroComun("https://emptyboundaries.wordpress.com/wp-content/uploads/2011/07/vol3-cover.jpg", "Kara no Kyoukai Vol.3", "Tercera novela de Garden of Sinners", Genero.DRAMA, "Kinoko Nasu", 240, "9784063721133", Idioma.INGLES, "Kodansha", LocalDate.of(1999, 2, 1), EstadoLibro.BUENO, mateo.id)
        val libro49 = LibroConDedicatoria("https://www.adrianahidalgo.com/wp-content/uploads/2020/05/9789873793011.png", "Zama", "La obra maestra del existencialismo americano. La espera agónica de un funcionario de la corona española en el Paraguay del siglo XVIII.", Genero.LITERATURA,"Antonio Di Benedetto", 250, "9789873793011", Idioma.ESPANOL, "Ediciones Doble P", LocalDate.now().minusMonths(4), EstadoLibro.MALO,ricardo.id!!)
        val libro50 = LibroConDedicatoria("https://upload.wikimedia.org/wikipedia/commons/2/2a/Los_siete_locos_portada_1929.jpg", "Los Siete Locos", "Una radiografía cruda de la marginalidad porteña y la angustia metafísica a través de una logia conspirativa.", Genero.LITERATURA, "Roberto Arlt", 320, "9789500300010", Idioma.ESPANOL, "Losada", LocalDate.now().minusYears(1), EstadoLibro.BUENO, valentina.id!!)
        val libro51 = LibroConDedicatoria("https://hablemos-escritoras-as.s3.us-west-1.amazonaws.com/variants/c3amekaxy1pkttaygkboxuuj1536/836ba6b7667eb9d5cbcf09d906649eecfddabb3e79f19d0398832407f50dee4f", "Eisejuaz", "Una novela fascinante sobre un indio mataco que busca la santidad a través de una lengua inventada y mística.", Genero.LITERATURA, "Sara Gallardo", 210, "9789874159052", Idioma.ESPANOL, "Cuenco de Plata", LocalDate.now().minusMonths(8), EstadoLibro.REGULAR, marina.id!!)
        val libro52 = LibroConDedicatoria("https://tienda.planetadelibros.com.ar/cdn/shop/products/346212_portada_el-entenado_juan-jose-saer_202111232320_720x.jpg?v=1684353098", "El entenado", "Un grumete sobrevive a una tribu caníbal en el Río de la Plata. Una meditación sobre la memoria y el lenguaje.", Genero.LITERATURA, "Juan José Saer", 180, "9788432214530", Idioma.ESPANOL, "Seix Barral", LocalDate.now().minusDays(45), EstadoLibro.BUENO, jorge.id!!)
        val libro53 = LibroColeccionable("https://tse4.mm.bing.net/th/id/OIP.UGcNN1IFH9wd_lPhN4LVugHaLP?rs=1&pid=ImgDetMain&o=7&rm=3", "Ficciones", "Colección de cuentos fantásticos", Genero.LITERATURA, "Jorge Luis Borges", 174, "9788420633138", Idioma.ESPANOL, "Sur", LocalDate.of(1944, 1, 1), EstadoLibro.EXCELENTE, jorge.id)
        val libro54 = LibroColeccionable("https://th.bing.com/th/id/R.3ab446223aee4676665b80d678a746d1?rik=r62hEAJWtuOzow&pid=ImgRaw&r=0", "El Aleph", "Colección de cuentos incluyendo El Aleph", Genero.LITERATURA, "Jorge Luis Borges", 203, "9788420633121", Idioma.ESPANOL, "Losada", LocalDate.of(1949, 6, 1), EstadoLibro.EXCELENTE, jorge.id)
        val libro55 = LibroComun("https://ideasylibros.com/libros_covers/el-libro-de-arena.jpg", "El libro de arena", "Relatos fantásticos tardíos de Borges", Genero.LITERATURA, "Jorge Luis Borges", 180, "9788420633145", Idioma.ESPANOL, "Emecé", LocalDate.of(1975, 8, 1), EstadoLibro.MUY_BUENO, jorge.id)
        val libro56 = LibroComun("https://www.librosdemario.com/covers/01/07/84/cover.jpg", "Historia universal de la infamia", "Primeros relatos de Borges", Genero.LITERATURA, "Jorge Luis Borges", 156, "9788420633152", Idioma.ESPANOL, "Tor", LocalDate.of(1935, 1, 1), EstadoLibro.BUENO, jorge.id)
        val libro57 = LibroComun("https://tse4.mm.bing.net/th/id/OIP.fJHNLT_jpGdDEAgWtLw0qgHaLQ?rs=1&pid=ImgDetMain&o=7&rm=3", "El informe de Brodie", "Cuentos realistas de Borges", Genero.LITERATURA, "Jorge Luis Borges", 160, "9788420633169", Idioma.ESPANOL, "Emecé", LocalDate.of(1970, 8, 1), EstadoLibro.MUY_BUENO, jorge.id)
        val libro58 = LibroColeccionable("https://tse1.mm.bing.net/th/id/OIP.VIUOZeswxBjCt-0nEa2-vQAAAA?rs=1&pid=ImgDetMain&o=7&rm=3", "Borges oral", "Conferencias y textos orales", Genero.LITERATURA, "Jorge Luis Borges", 112, "9788420633176", Idioma.ESPANOL, "Emecé", LocalDate.of(1979, 1, 1), EstadoLibro.BUENO, jorge.id)
        val libro59 = LibroColeccionable("https://m.media-amazon.com/images/I/81ycYc9h+gL._SL1500_.jpg", "Crimen y Castigo", "Novela psicológica sobre un asesinato", Genero.DRAMA, "Fiódor Dostoievski", 671, "9780140449136", Idioma.ESPANOL, "The Russian Messenger", LocalDate.of(1866, 1, 1), EstadoLibro.MUY_BUENO, ricardo.id)
        val libro60 = LibroColeccionable("https://tse3.mm.bing.net/th/id/OIP.GG3B1vOtoiZLI8E4B1IG2QHaKQ?rs=1&pid=ImgDetMain&o=7&rm=3", "Los Hermanos Karamazov", "Obra maestra sobre familia, fe y moralidad", Genero.DRAMA, "Fiódor Dostoievski", 796, "9780140449242", Idioma.ESPANOL, "The Russian Messenger", LocalDate.of(1880, 1, 1), EstadoLibro.EXCELENTE, ricardo.id)
        val libro61 = LibroComun("https://images-na.ssl-images-amazon.com/images/I/51iAS76yk-L.jpg", "El Idiota", "Historia de un hombre genuinamente bueno", Genero.DRAMA, "Fiódor Dostoievski", 656, "9780140449013", Idioma.ESPANOL, "The Russian Messenger", LocalDate.of(1869, 1, 1), EstadoLibro.MUY_BUENO, ricardo.id)
        val libro62 = LibroComun("https://3.bp.blogspot.com/-M9eBkLzmoJs/WUUBfeyHSNI/AAAAAAABmzo/eHZk_C5xxbkYfPLN6F6KoFFwvlnESuIZgCLcBGAs/s1600/LOS%2BDEMONIOS%252C%2Bpor%2BFedor%2BDostoievski%2B%25281%2529.jpg", "Demonios", "Novela política sobre el nihilismo", Genero.DRAMA, "Fiódor Dostoievski", 768, "9780140449150", Idioma.ESPANOL, "The Russian Messenger", LocalDate.of(1872, 1, 1), EstadoLibro.BUENO, ricardo.id)
        val libro63 = LibroComun("https://imagessl9.casadellibro.com/a/l/t0/29/9788437620329.jpg", "Memorias del subsuelo", "Novela existencialista temprana", Genero.DRAMA, "Fiódor Dostoievski", 136, "9780679734529", Idioma.ESPANOL, "Epoch", LocalDate.of(1864, 1, 1), EstadoLibro.MUY_BUENO, ricardo.id)
        val libro64 = LibroComun("https://tse2.mm.bing.net/th/id/OIP.IqJNoE8a5EBof7qWESvISwHaLR?rs=1&pid=ImgDetMain&o=7&rm=3", "El Jugador", "Novela sobre la adicción al juego", Genero.DRAMA, "Fiódor Dostoievski", 212, "9780140449273", Idioma.ESPANOL, "The Russian Messenger", LocalDate.of(1867, 1, 1), EstadoLibro.BUENO, ricardo.id)
        val libro65 = LibroComun("https://www.tiposinfames.com/media/img/portadas/9791387833138.jpg", "La Metamorfosis", "Relato sobre un hombre convertido en insecto", Genero.DRAMA, "Franz Kafka", 88, "9780805209990", Idioma.ESPANOL, "Kurt Wolff Verlag", LocalDate.of(1915, 10, 1), EstadoLibro.EXCELENTE, ricardo.id)
        val libro66 = LibroComun("https://tse2.mm.bing.net/th/id/OIP.qVGIHk36Gm4j7LioQJygVwHaLt?rs=1&pid=ImgDetMain&o=7&rm=3", "El Proceso", "Novela sobre un arresto sin motivo", Genero.DRAMA, "Franz Kafka", 255, "9780805209990", Idioma.ESPANOL, "Verlag Die Schmiede", LocalDate.of(1925, 1, 1), EstadoLibro.MUY_BUENO, ricardo.id)
        val libro67 = LibroComun("https://tse4.mm.bing.net/th/id/OIP.QytlpRluhGjyg-9qCYSLlAHaLy?rs=1&pid=ImgDetMain&o=7&rm=3", "El Castillo", "Novela inconclusa sobre un agrimensor", Genero.DRAMA, "Franz Kafka", 352, "9780805211061", Idioma.ESPANOL, "Kurt Wolff Verlag", LocalDate.of(1926, 1, 1), EstadoLibro.MUY_BUENO, ricardo.id)
        val libro68 = LibroComun("https://tse2.mm.bing.net/th/id/OIP.2OPMDzGP-9q5FJBfRl2PUwHaLi?rs=1&pid=ImgDetMain&o=7&rm=3", "América", "Primera novela de Kafka", Genero.DRAMA, "Franz Kafka", 298, "9780805210644", Idioma.ESPANOL, "Kurt Wolff Verlag", LocalDate.of(1927, 1, 1), EstadoLibro.BUENO, ricardo.id)
        val libro69 = LibroComun("https://1.bp.blogspot.com/-9I3X2jBiEEA/WB3-8hG9vUI/AAAAAAAAAMw/27JBGpfsqiAP1_9gfN_e9ygJ1kfZBiKngCEw/s1600/9788420633527.jpg", "La Condena y otros relatos", "Colección de relatos breves", Genero.DRAMA, "Franz Kafka", 192, "9788420633183", Idioma.ESPANOL, "Varios", LocalDate.of(1913, 1, 1), EstadoLibro.BUENO, ricardo.id)
        val libro70 = LibroComun("https://www.gonvill.com.mx/imagenes/9788413/978841337020.JPG", "Así habló Zaratustra", "Obra filosófica sobre el superhombre", Genero.LITERATURA, "Friedrich Nietzsche", 352, "9780140441185", Idioma.ESPANOL, "Ernst Schmeitzner", LocalDate.of(1883, 1, 1), EstadoLibro.MUY_BUENO, valentina.id)
        val libro71 = LibroComun("https://1.bp.blogspot.com/-X9HYGr7Tyro/V8jfyE09pDI/AAAAAAAAAvs/iYvqZeTfwMYXN5IMVRK9giLcgUaXqyOTACLcB/s1600/mas-alla-del-bien-y-del-mal-friedrich-nietzsche-4095-MLA125399587_7610-F.jpg", "Más allá del bien y del mal", "Crítica a la moral tradicional", Genero.LITERATURA, "Friedrich Nietzsche", 272, "9780679724650", Idioma.ESPANOL, "C. G. Naumann", LocalDate.of(1886, 1, 1), EstadoLibro.MUY_BUENO, valentina.id)
        val libro72 = LibroComun("https://pendulo.com/imagenes_grandes/9786071/978607143241.GIF", "El nacimiento de la tragedia", "Análisis de la cultura griega", Genero.LITERATURA, "Friedrich Nietzsche", 160, "9780679724629", Idioma.ESPANOL, "E. W. Fritzsch", LocalDate.of(1872, 1, 1), EstadoLibro.BUENO, valentina.id)
        val libro73 = LibroComun("https://mestasediciones.com/wp-content/uploads/2021/04/9788417782726-C130-genealogia-de-la-moral-friedrich-nietzsche.jpg", "La genealogía de la moral", "Ensayo sobre el origen de los valores", Genero.LITERATURA, "Friedrich Nietzsche", 208, "9780679724629", Idioma.ESPANOL, "C. G. Naumann", LocalDate.of(1887, 1, 1), EstadoLibro.MUY_BUENO, valentina.id)
        val libro74 = LibroComun("https://images.cdn2.buscalibre.com/fit-in/360x360/60/12/6012b414ad2c2f65426dc60edc76b9d5.jpg", "El Anticristo", "Crítica al cristianismo", Genero.LITERATURA, "Friedrich Nietzsche", 96, "9780140449136", Idioma.ESPANOL, "Póstumo", LocalDate.of(1895, 1, 1), EstadoLibro.BUENO, valentina.id)
        val libro75 = LibroComun("https://m.media-amazon.com/images/I/91VVOg3eq6L._SL1500_.jpg", "El mundo como voluntad y representación", "Obra principal de Schopenhauer", Genero.LITERATURA, "Arthur Schopenhauer", 534, "9780486217611", Idioma.ESPANOL, "F. A. Brockhaus", LocalDate.of(1818, 12, 1), EstadoLibro.MUY_BUENO, marina.id)
        val libro76 = LibroComun("https://global-uploads.webflow.com/6034d7d1f3e0f52c50b2adee/625452c80e2a9fdcc10c4953_615ff701b559ce3deb937887_9788418395215_alta-p-800.jpeg", "El arte de tener razón", "Dialéctica erística en 38 estratagemas", Genero.LITERATURA, "Arthur Schopenhauer", 128, "9788420633190", Idioma.ESPANOL, "Póstumo", LocalDate.of(1864, 1, 1), EstadoLibro.BUENO, marina.id)
        val libro77 = LibroComun("https://tse2.mm.bing.net/th/id/OIP.7OR46pThVevDrNac2UFXbwAAAA?rs=1&pid=ImgDetMain&o=7&rm=3", "Parerga y Paralipómena", "Ensayos filosóficos diversos", Genero.LITERATURA, "Arthur Schopenhauer", 672, "9788420633206", Idioma.ESPANOL, "A. W. Hayn", LocalDate.of(1851, 1, 1), EstadoLibro.MUY_BUENO, marina.id)
        val libro78 = LibroComun("https://prodimage.images-bn.com/pimages/9781614278030_p0_v2_s600x595.jpg", "Tractatus Logico-Philosophicus", "Obra temprana sobre lógica y lenguaje", Genero.LITERATURA, "Ludwig Wittgenstein", 108, "9780415254083", Idioma.ESPANOL, "Routledge & Kegan Paul", LocalDate.of(1921, 1, 1), EstadoLibro.EXCELENTE, marina.id)
        val libro79 = LibroComun("https://tse1.mm.bing.net/th/id/OIP.Uj8Aml6yZktDdD_MaP-yfwHaKe?w=595&h=842&rs=1&pid=ImgDetMain&o=7&rm=3", "Investigaciones filosóficas", "Obra tardía sobre filosofía del lenguaje", Genero.LITERATURA, "Ludwig Wittgenstein", 464, "9780631231271", Idioma.ESPANOL, "Blackwell", LocalDate.of(1953, 1, 1), EstadoLibro.MUY_BUENO, marina.id)
        val libro80 = LibroColeccionable("https://mestasediciones.com/storage/2020/06/C1-Alicia-en-el-pais-de-las-maravillas.jpg", "Alicia en el País de las Maravillas", "Fantasía infantil clásica", Genero.LITERATURA, "Lewis Carroll", 192, "9780141439761", Idioma.INGLES, "Macmillan", LocalDate.of(1865, 11, 26), EstadoLibro.EXCELENTE, lucia.id)
        val libro81 = LibroColeccionable("https://images-na.ssl-images-amazon.com/images/S/compressed.photo.goodreads.com/books/1674320960i/82888222.jpg", "Ulises", "Obra maestra del modernismo", Genero.LITERATURA, "James Joyce", 732, "9780679722762", Idioma.INGLES, "Sylvia Beach", LocalDate.of(1922, 2, 2), EstadoLibro.MUY_BUENO, lucia.id)
        val libro82 = LibroComun("https://tse4.mm.bing.net/th/id/OIP.8IZWTtQ4JDVAOS-law87JAAAAA?rs=1&pid=ImgDetMain&o=7&rm=3", "Moby Dick", "Épica sobre la caza de la ballena blanca", Genero.LITERATURA, "Herman Melville", 624, "9780142437247", Idioma.INGLES, "Harper & Brothers", LocalDate.of(1851, 10, 18), EstadoLibro.BUENO, lucia.id)
        val libro83 = LibroComun("https://tse4.mm.bing.net/th/id/OIP.zdEzJ8NJ5HECciKcoVy3WAHaLQ?w=1316&h=2000&rs=1&pid=ImgDetMain&o=7&rm=3", "Orgullo y Prejuicio", "Clásico romance inglés", Genero.ROMANCE, "Jane Austen", 432, "9780141439518", Idioma.INGLES, "Penguin Classics", LocalDate.of(1813, 1, 28), EstadoLibro.BUENO, lucia.id)
        val libro84 = LibroColeccionable("https://th.bing.com/th/id/R.654c79a0d1c7bae49bd7677beff65f88?rik=Iqw%2fVte%2bwhb5Ow&pid=ImgRaw&r=0", "El retrato de Dorian Gray", "Novela gótica sobre belleza y corrupción", Genero.DRAMA, "Oscar Wilde", 254, "9780141439570", Idioma.INGLES, "Lippincott's Monthly Magazine", LocalDate.of(1890, 7, 1), EstadoLibro.EXCELENTE, lucia.id)
        val libro85 = LibroComun("https://www.otroangulo.info/fabricaweb/wp-content/uploads/Frankenstein-6.jpg", "Frankenstein", "Historia del moderno Prometeo", Genero.CIENCIA_FICCION, "Mary Shelley", 280, "9780141439471", Idioma.INGLES, "Lackington, Hughes", LocalDate.of(1818, 1, 1), EstadoLibro.MUY_BUENO, lucia.id)
        val libro86 = LibroComun("https://m.media-amazon.com/images/I/617OArwKDAL._AC_UF1000,1000_QL80_.jpg", "Drácula", "Novela gótica de vampiros", Genero.DRAMA, "Bram Stoker", 418, "9780141439846", Idioma.INGLES, "Archibald Constable", LocalDate.of(1897, 5, 26), EstadoLibro.BUENO, lucia.id)
        val libro87 = LibroColeccionable("https://tse4.mm.bing.net/th/id/OIP.EWGpKoMyRMNxasikxpQK-wHaLn?rs=1&pid=ImgDetMain&o=7&rm=3", "Cumbres Borrascosas", "Romance trágico en los páramos", Genero.ROMANCE, "Emily Brontë", 416, "9780141439556", Idioma.INGLES, "Thomas Cautley Newby", LocalDate.of(1847, 12, 1), EstadoLibro.MUY_BUENO, lucia.id)
        val libro88 = LibroComun("https://cdn2.penguin.com.au/covers/original/9780141441146.jpg", "Jane Eyre", "Historia de una institutriz independiente", Genero.ROMANCE, "Charlotte Brontë", 532, "9780141441146", Idioma.INGLES, "Smith, Elder & Co.", LocalDate.of(1847, 10, 16), EstadoLibro.BUENO, lucia.id)
        val libro89 = LibroComun("https://tse3.mm.bing.net/th/id/OIP.NZXyiMwBJWxirsiJxXFinwHaLy?rs=1&pid=ImgDetMain&o=7&rm=3", "El Gran Gatsby", "Crítica al sueño americano en los años 20", Genero.DRAMA, "F. Scott Fitzgerald", 180, "9780141182636", Idioma.INGLES, "Charles Scribner's Sons", LocalDate.of(1925, 4, 10), EstadoLibro.EXCELENTE, lucia.id)
        val libro90 = LibroComun("https://4.bp.blogspot.com/-HHhM6QQ135I/V0NJyac7eMI/AAAAAAAABd8/_EWyt9zag7A1xuVmPu3MbEtrh2D_10fdQCLcB/s1600/9780718076375_6cb73-853x1280.jpg", "Matar un ruiseñor", "Novela sobre racismo en el sur de EE.UU.", Genero.DRAMA, "Harper Lee", 324, "9780061120084", Idioma.INGLES, "J. B. Lippincott & Co.", LocalDate.of(1960, 7, 11), EstadoLibro.MUY_BUENO, lucia.id)
        val libro91 = LibroComun("https://tse2.mm.bing.net/th/id/OIP.-TSAC2x7cxZIQXTfNfla3wHaLQ?w=987&h=1500&rs=1&pid=ImgDetMain&o=7&rm=3", "Un Mundo Feliz", "Una sociedad perfecta basada en control, placer y conformismo, donde la libertad y la individualidad han sido sacrificadas.", Genero.DRAMA, "Aldous Huxley", 328, "9780060850524", Idioma.INGLES, "Signet Classics", LocalDate.of(1932, 6, 8), EstadoLibro.MUY_BUENO, ana.id)
        val libro92 = LibroColeccionable("https://static.wikia.nocookie.net/umineko/images/d/d2/Novel-1A.jpg/revision/latest?cb=20190709164749", "Umineko no Naku Koro ni Episode 1: Legend of the Golden Witch VOL.1", "a", Genero.DRAMA, "Ryukishi07", 500, "9784062837194", Idioma.INGLES, "Kodansha BOX", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro93 = LibroColeccionable("https://static.wikia.nocookie.net/umineko/images/4/46/Novel-1B.jpg/revision/latest?cb=20190709164750", "Umineko no Naku Koro ni Episode 1: Legend of the Golden Witch VOL.2", "a", Genero.DRAMA, "Ryukishi07", 500, "9784062837194", Idioma.INGLES, "Kodansha BOX", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro94 = LibroColeccionable("https://static.wikia.nocookie.net/umineko/images/0/08/Novel-2A.jpg/revision/latest?cb=20190709164751", "Umineko no Naku Koro ni Episode 2: Turn of the Golden Witch VOL.1", "a", Genero.DRAMA, "Ryukishi07", 500, "9784062837194", Idioma.INGLES, "Kodansha BOX", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro95 = LibroColeccionable("https://static.wikia.nocookie.net/umineko/images/b/bb/Novel-2B.jpg/revision/latest?cb=20190709164751", "Umineko no Naku Koro ni Episode 2: Turn of the Golden Witch VOL.2", "a", Genero.DRAMA, "Ryukishi07", 500, "9784062837194", Idioma.INGLES, "Kodansha BOX", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro96 = LibroColeccionable("https://static.wikia.nocookie.net/umineko/images/4/4a/Novel-3A.jpg/revision/latest?cb=20190709164752", "Umineko no Naku Koro ni Episode 3: Banquet of the Golden Witch VOL.1", "a", Genero.DRAMA, "Ryukishi07", 500, "9784062837194", Idioma.INGLES, "Kodansha BOX", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro97 = LibroColeccionable("https://static.wikia.nocookie.net/umineko/images/5/57/Novel-3B.jpg/revision/latest?cb=20190709164752", "Umineko no Naku Koro ni Episode 3: Banquet of the Golden Witch VOL.2", "a", Genero.DRAMA, "Ryukishi07", 500, "9784062837194", Idioma.INGLES, "Kodansha BOX", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro98 = LibroColeccionable("https://static.wikia.nocookie.net/umineko/images/1/17/Novel-4A.jpg/revision/latest?cb=20190709164753", "Umineko no Naku Koro ni Episode 4: Alliance of the Golden Witch VOL.1", "a", Genero.DRAMA, "Ryukishi07", 500, "9784062837194", Idioma.INGLES, "Kodansha BOX", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro99 = LibroColeccionable("https://static.wikia.nocookie.net/umineko/images/e/e2/Novel-4B.jpg/revision/latest?cb=20190709164753", "Umineko no Naku Koro ni Episode 4: Alliance of the Golden Witch VOL.2", "a", Genero.DRAMA, "Ryukishi07", 500, "9784062837194", Idioma.INGLES, "Kodansha BOX", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro100 = LibroColeccionable("https://static.wikia.nocookie.net/umineko/images/6/69/Novel-5A.jpg/revision/latest?cb=20190709164845", "Umineko no Naku Koro ni Chiru Episode 5: End of the Golden Witch VOL.1", "a", Genero.DRAMA, "Ryukishi07", 500, "9784062837194", Idioma.INGLES, "Kodansha BOX", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro101 = LibroColeccionable("https://static.wikia.nocookie.net/umineko/images/d/db/Novel-5B.jpg/revision/latest?cb=20190709164846", "Umineko no Naku Koro ni Chiru Episode 5: End of the Golden Witch VOL.2", "a", Genero.DRAMA, "Ryukishi07", 500, "9784062837194", Idioma.INGLES, "Kodansha BOX", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro102 = LibroColeccionable("https://static.wikia.nocookie.net/umineko/images/1/1d/Novel-6A.jpg/revision/latest?cb=20190709164846", "Umineko no Naku Koro ni Chiru Episode 6: Dawn of the Golden Witch VOL.1", "a", Genero.DRAMA, "Ryukishi07", 500, "9784062837194", Idioma.INGLES, "Kodansha BOX", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro103 = LibroColeccionable("https://static.wikia.nocookie.net/umineko/images/d/d7/Novel-6B.jpg/revision/latest?cb=20190709164847", "Umineko no Naku Koro ni Chiru Episode 6: Dawn of the Golden Witch VOL.2", "a", Genero.DRAMA, "Ryukishi07", 500, "9784062837194", Idioma.INGLES, "Kodansha BOX", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro104 = LibroColeccionable("https://static.wikia.nocookie.net/umineko/images/2/2f/Novel-7A.jpg/revision/latest?cb=20190709164847", "Umineko no Naku Koro ni Chiru Episode 7: Requiem of the Golden Witch VOL.1", "a", Genero.DRAMA, "Ryukishi07", 500, "9784062837194", Idioma.INGLES, "Kodansha BOX", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro105 = LibroColeccionable("https://static.wikia.nocookie.net/umineko/images/2/2c/Novel-7B.jpg/revision/latest?cb=20190709164847", "Umineko no Naku Koro ni Chiru Episode 7: Requiem of the Golden Witch VOL.2", "a", Genero.DRAMA, "Ryukishi07", 500, "9784062837194", Idioma.INGLES, "Kodansha BOX", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro106 = LibroColeccionable("https://static.wikia.nocookie.net/umineko/images/7/77/Novel-8.jpg/revision/latest?cb=20190709164848", "Umineko no Naku Koro ni Chiru Episode 8: Twilight of the Golden Witch", "a", Genero.DRAMA, "Ryukishi07", 500, "9784062837194", Idioma.INGLES, "Kodansha BOX", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)

        val libro107 = LibroColeccionable("https://static.wikia.nocookie.net/umineko/images/4/4d/HiguNovelS1A.jpg/revision/latest?cb=20200725201640", "Higurashi no Naku Koro ni Chapter One: Onikakushi-hen VOL.1", "a", Genero.DRAMA, "Ryukishi07", 328, "9780060850524", Idioma.INGLES, "Seikaisha", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, ana.id)
        val libro108 = LibroColeccionable("https://static.wikia.nocookie.net/umineko/images/9/99/HiguNovelS1B.jpg/revision/latest?cb=20200725203007", "Higurashi no Naku Koro ni Chapter One: Onikakushi-hen VOL.2", "a", Genero.DRAMA, "Ryukishi07", 500, "9784062837194", Idioma.INGLES, "Seikaisha", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro109 = LibroColeccionable("https://static.wikia.nocookie.net/umineko/images/b/b6/HiguNovelS2A.jpg/revision/latest?cb=20200725203409", "Higurashi no Naku Koro ni Chapter Two: Watanagashi-hen VOL.1", "a", Genero.DRAMA, "Ryukishi07", 500, "9784062837194", Idioma.INGLES, "Seikaisha", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro110 = LibroColeccionable("https://static.wikia.nocookie.net/umineko/images/d/df/HiguNovelS2B.jpg/revision/latest/scale-to-width-down/1000?cb=20200725203720", "Higurashi no Naku Koro ni Chapter Two: Watanagashi-hen VOL.2", "a", Genero.DRAMA, "Ryukishi07", 500, "9784062837194", Idioma.INGLES, "Seikaisha", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro111 = LibroColeccionable("https://static.wikia.nocookie.net/umineko/images/7/7f/HiguNovelS3A.jpg/revision/latest?cb=20200803203102", "Higurashi no Naku Koro ni Chapter Three: Tatarigoroshi-hen VOL.1", "a", Genero.DRAMA, "Ryukishi07", 500, "9784062837194", Idioma.INGLES, "Seikaisha", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro112 = LibroColeccionable("https://static.wikia.nocookie.net/umineko/images/9/9c/HiguNovelS3B.jpg/revision/latest?cb=20200803203108", "Higurashi no Naku Koro ni Chapter Three: Tatarigoroshi-hen VOL.2", "a", Genero.DRAMA, "Ryukishi07", 500, "9784062837194", Idioma.INGLES, "Seikaisha", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro113 = LibroColeccionable("https://static.wikia.nocookie.net/umineko/images/7/79/HiguNovelS4.jpg/revision/latest?cb=20200803213635", "Higurashi no Naku Koro ni Chapter Four: Himatsubushi-hen", "a", Genero.DRAMA, "Ryukishi07", 500, "9784062837194", Idioma.INGLES, "Seikaisha", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro114 = LibroColeccionable("https://static.wikia.nocookie.net/umineko/images/0/00/HiguNovelS5A.jpg/revision/latest?cb=20200803214222", "Higurashi no Naku Koro ni Kai Chapter One: Meakashi-hen VOL.1", "a", Genero.DRAMA, "Ryukishi07", 500, "9784062837194", Idioma.INGLES, "Seikaisha", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro115 = LibroColeccionable("https://static.wikia.nocookie.net/umineko/images/7/75/HiguNovelS5B.jpg/revision/latest?cb=20200803214226", "Higurashi no Naku Koro ni Kai Chapter One: Meakashi-hen VOL.2", "a", Genero.DRAMA, "Ryukishi07", 500, "9784062837194", Idioma.INGLES, "Seikaisha", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro116 = LibroColeccionable("https://static.wikia.nocookie.net/umineko/images/7/7a/HiguNovelS6A.jpg/revision/latest?cb=20200803215758", "Higurashi no Naku Koro ni Kai Chapter Two: Tsumihoroboshi-hen VOL.1", "a", Genero.DRAMA, "Ryukishi07", 500, "9784062837194", Idioma.INGLES, "Seikaisha", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro117 = LibroColeccionable("https://static.wikia.nocookie.net/umineko/images/b/b4/HiguNovelS6B.jpg/revision/latest?cb=20200803215805", "Higurashi no Naku Koro ni Kai Chapter Two: Tsumihoroboshi-hen VOL.2", "a", Genero.DRAMA, "Ryukishi07", 500, "9784062837194", Idioma.INGLES, "Seikaisha", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro118 = LibroColeccionable("https://static.wikia.nocookie.net/umineko/images/7/74/HiguNovelS7A.jpg/revision/latest?cb=20200803220610", "Higurashi no Naku Koro ni Kai Chapter Three: Minagoroshi-hen VOL.1", "a", Genero.DRAMA, "Ryukishi07", 500, "9784062837194", Idioma.INGLES, "Seikaisha", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro119 = LibroColeccionable("https://static.wikia.nocookie.net/umineko/images/4/4a/HiguNovelS7B.jpg/revision/latest?cb=20200803220615", "Higurashi no Naku Koro ni Kai Chapter Three: Minagoroshi-hen VOL.2", "a", Genero.DRAMA, "Ryukishi07", 500, "9784062837194", Idioma.INGLES, "Seikaisha", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro120 = LibroColeccionable("https://static.wikia.nocookie.net/umineko/images/f/ff/HiguNovelS8A.jpg/revision/latest?cb=20200803220911", "Higurashi no Naku Koro ni Kai Chapter Four: Matsuribayashi-hen VOL.1", "a", Genero.DRAMA, "Ryukishi07", 500, "9784062837194", Idioma.INGLES, "Seikaisha", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro121 = LibroColeccionable("https://static.wikia.nocookie.net/umineko/images/3/3c/HiguNovelS8B.jpg/revision/latest?cb=20200803220915", "Higurashi no Naku Koro ni Kai Chapter Four: Matsuribayashi-hen VOL.2", "a", Genero.DRAMA, "Ryukishi07", 500, "9784062837194", Idioma.INGLES, "Seikaisha", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro122 = LibroColeccionable("https://static.wikia.nocookie.net/umineko/images/8/84/HiguNovelS8C.jpg/revision/latest?cb=20200803220920", "Higurashi no Naku Koro ni Kai Chapter Four: Matsuribayashi-hen VOL.3", "a", Genero.DRAMA, "Ryukishi07", 500, "9784062837194", Idioma.INGLES, "Seikaisha", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro123 = LibroColeccionable("https://static.wikia.nocookie.net/umineko/images/0/01/HiguNovelS9.jpg/revision/latest?cb=20200804163911", "Higurashi no Naku Koro ni Rei: Saikoroshi-hen", "a", Genero.DRAMA, "Ryukishi07", 500, "9784062837194", Idioma.INGLES, "Seikaisha", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)

        val libro124 = LibroColeccionable("https://myanimelist.net/images/manga/1/298135l.jpg", "Fate/stay night: Garden of Avalon", "a", Genero.DRAMA, "Kinoko Nasu", 500, "9784062837194", Idioma.INGLES, "TYPE-MOON", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro125 = LibroColeccionable("https://static.wikia.nocookie.net/typemoon/images/d/d4/Return_to_AVALON_cover.jpg/revision/latest?cb=20230512185030", "Return To Avalon", "a", Genero.DISENO, "Takashi Takeuchi", 500, "9784062837194", Idioma.INGLES, "TYPE-MOON", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro126 = LibroColeccionable("https://static.wikia.nocookie.net/typemoon/images/4/45/ALFS.png/revision/latest?cb=20240816234847", "Avalon le Fae Synopsys", "a", Genero.DISENO, "Takashi Takeuchi", 500, "9784062837194", Idioma.INGLES, "TYPE-MOON", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro127 = LibroColeccionable("https://static.wikia.nocookie.net/typemoon/images/3/31/Catalogue.jpg/revision/latest?cb=20121117020101", "catalogue", "a", Genero.DISENO, "Takashi Takeuchi", 500, "9784062837194", Idioma.INGLES, "TYPE-MOON", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro128 = LibroColeccionable("https://static.wikia.nocookie.net/typemoon/images/5/5a/CM1.jpg/revision/latest?cb=20120209172644", "Fate/complete material I", "a", Genero.DISENO, "Takashi Takeuchi", 500, "9784062837194", Idioma.INGLES, "TYPE-MOON", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro129 = LibroColeccionable("https://static.wikia.nocookie.net/typemoon/images/d/d5/CM2.jpg/revision/latest?cb=20120209172644", "Fate/complete material II", "a", Genero.DISENO, "Takashi Takeuchi", 500, "9784062837194", Idioma.INGLES, "TYPE-MOON", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro130 = LibroColeccionable("https://static.wikia.nocookie.net/typemoon/images/8/87/CM3.jpg/revision/latest?cb=20120209172644", "Fate/complete material III", "a", Genero.DISENO, "Takashi Takeuchi", 500, "9784062837194", Idioma.INGLES, "TYPE-MOON", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro131 = LibroColeccionable("https://static.wikia.nocookie.net/typemoon/images/0/00/CM4.jpg/revision/latest?cb=20120209172645", "Fate/complete material IV", "a", Genero.DISENO, "Takashi Takeuchi", 500, "9784062837194", Idioma.INGLES, "TYPE-MOON", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro132 = LibroColeccionable("https://static.wikia.nocookie.net/typemoon/images/2/28/CM5.jpg/revision/latest?cb=20120308201531", "Fate/complete material V", "a", Genero.DISENO, "Takashi Takeuchi", 500, "9784062837194", Idioma.INGLES, "TYPE-MOON", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro133 = LibroColeccionable("https://static.wikia.nocookie.net/typemoon/images/1/16/Fate_Extra_Last_Encore_Your_Score.jpg/revision/latest?cb=20190110191153", "Fate/EXTRA Last Encore Original Scenario「Last Encore Your Score」", "a", Genero.DISENO, "Wada Arco", 500, "9784062837194", Idioma.INGLES, "TYPE-MOON", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro134 = LibroColeccionable("https://static.wikia.nocookie.net/typemoon/images/f/f6/Extravisual.jpg/revision/latest?cb=20120216211532", "Fate/EXTRA Visual Fanbook", "a", Genero.DISENO, "Wada Arco", 500, "9784062837194", Idioma.INGLES, "TYPE-MOON", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro135 = LibroColeccionable("https://static.wikia.nocookie.net/typemoon/images/2/24/FGO2ndAlbum.png/revision/latest?cb=20220324012320", "Fate/Grand Order 2nd Anniversary ALBUM", "a", Genero.DISENO, "Takashi Takeuchi", 500, "9784062837194", Idioma.INGLES, "TYPE-MOON", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro136 = LibroColeccionable("https://static.wikia.nocookie.net/typemoon/images/d/d6/FGO3rdAlbum.png/revision/latest?cb=20220325213902", "Fate/Grand Order 3rd Anniversary ALBUM", "a", Genero.DISENO, "Takashi Takeuchi", 500, "9784062837194", Idioma.INGLES, "TYPE-MOON", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro137 = LibroColeccionable("https://static.wikia.nocookie.net/typemoon/images/2/29/4th_Anniversary_ALBUM_cover.jpg/revision/latest?cb=20230226165312", "Fate/Grand Order 4th Anniversary ALBUM", "a", Genero.DISENO, "Takashi Takeuchi", 500, "9784062837194", Idioma.INGLES, "TYPE-MOON", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro138 = LibroColeccionable("https://static.wikia.nocookie.net/typemoon/images/8/87/Fate_Grand_Order_6th_Anniversary_Key_Visual.jpg/revision/latest?cb=20230829115113", "Fate/Grand Order 6th Anniversary ALBUM", "a", Genero.DISENO, "Takashi Takeuchi", 500, "9784062837194", Idioma.INGLES, "TYPE-MOON", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro139 = LibroColeccionable("https://static.wikia.nocookie.net/typemoon/images/0/0b/7th_Anniversary_ALBUM_cover.jpeg/revision/latest/scale-to-width-down/1000?cb=20230221222148", "Fate/Grand Order 7th Anniversary ALBUM", "a", Genero.DISENO, "Takashi Takeuchi", 500, "9784062837194", Idioma.INGLES, "TYPE-MOON", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro140 = LibroColeccionable("https://static.wikia.nocookie.net/typemoon/images/f/f7/8th_Anniversary_ALBUM_cover.png/revision/latest?cb=20230829112857", "Fate/Grand Order 8th Anniversary ALBUM", "a", Genero.DISENO, "Takashi Takeuchi", 500, "9784062837194", Idioma.INGLES, "TYPE-MOON", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro141 = LibroColeccionable("https://static.wikia.nocookie.net/typemoon/images/1/1d/9th_Anniversary_ALBUM_cover.jpg/revision/latest?cb=20240816020843", "Fate/Grand Order 9th Anniversary ALBUM", "a", Genero.DISENO, "Takashi Takeuchi", 500, "9784062837194", Idioma.INGLES, "TYPE-MOON", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro142 = LibroColeccionable("https://static.wikia.nocookie.net/typemoon/images/2/24/FGO_memories_1.jpg/revision/latest?cb=20190822095440", "Fate/Grand Order Memories I", "a", Genero.DISENO, "Takashi Takeuchi", 500, "9784062837194", Idioma.INGLES, "TYPE-MOON", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro143 = LibroColeccionable("https://static.wikia.nocookie.net/typemoon/images/3/37/FGO_memories_2.jpg/revision/latest?cb=20190822095512", "Fate/Grand Order Memories II", "a", Genero.DISENO, "Takashi Takeuchi", 500, "9784062837194", Idioma.INGLES, "TYPE-MOON", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro144 = LibroColeccionable("https://static.wikia.nocookie.net/typemoon/images/1/17/FGO_memories_3.png/revision/latest?cb=202202272116452", "Fate/Grand Order Memories III", "a", Genero.DISENO, "Takashi Takeuchi", 500, "9784062837194", Idioma.INGLES, "TYPE-MOON", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro145 = LibroColeccionable("https://static.wikia.nocookie.net/typemoon/images/9/9d/FsnVisualStory.jpg/revision/latest?cb=20120301180249", "Fate/stay night Visual Story", "a", Genero.DISENO, "Takashi Takeuchi", 500, "9784062837194", Idioma.INGLES, "TYPE-MOON", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro146 = LibroColeccionable("https://static.wikia.nocookie.net/typemoon/images/1/18/Love_wada_arco_fate_art_works_cover.jpeg/revision/latest?cb=20220926195126", "LOVE - Wada Arco Fate Art Works", "a", Genero.DISENO, "Wada Arco", 500, "9784062837194", Idioma.INGLES, "TYPE-MOON", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro147 = LibroColeccionable("https://static.wikia.nocookie.net/typemoon/images/4/41/Origin.jpg/revision/latest?cb=20120216213514", "Origin of TYPE-MOON", "a", Genero.DISENO, "Takashi Takeuchi", 500, "9784062837194", Idioma.INGLES, "TYPE-MOON", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro148 = LibroColeccionable("https://static.wikia.nocookie.net/typemoon/images/b/b1/Heaven%27s_Feel_-_Anime_Visual_Guide_cover.jpg/revision/latest?cb=20230131104345", "Theatrical Edition Fate/stay night Heaven's Feel - Anime Visual Guide", "a", Genero.DISENO, "Takashi Takeuchi", 500, "9784062837194", Idioma.INGLES, "TYPE-MOON", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro149 = LibroColeccionable("https://static.wikia.nocookie.net/typemoon/images/a/af/TM10AP.jpg/revision/latest?cb=20121215115621", "TYPE-MOON 10th Anniversary Phantasm", "a", Genero.DISENO, "Takashi Takeuchi", 500, "9784062837194", Idioma.INGLES, "TYPE-MOON", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)
        val libro150 = LibroColeccionable("https://static.wikia.nocookie.net/typemoon/images/4/4f/TYPE-MOON_Manuscript.jpg/revision/latest?cb=20220814204858", "TYPE-MOON Manuscript", "a", Genero.DISENO, "Takashi Takeuchi", 500, "9784062837194", Idioma.INGLES, "TYPE-MOON", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)

        val libro151 = LibroColeccionable("https://preview.redd.it/light-novel-saya-no-uta-is-there-a-difference-from-the-v0-k6iattsa7mga1.jpg?width=1120&format=pjpg&auto=webp&s=556ab7d30d42e2ddb7e5cce9814bd5302c62413b", "Saya no Uta", "a", Genero.DISENO, "Gen Urobuchi", 500, "9784062837194", Idioma.INGLES, "Nitroplus", LocalDate.of(2010, 6, 8), EstadoLibro.MUY_BUENO, yuki.id)

        val libro152 = LibroComun("https://images-na.ssl-images-amazon.com/images/S/compressed.photo.goodreads.com/books/1643471464i/60237002.jpg", "Asesinato en el Orient Express", "Misterio en un tren detenido por la nieve", Genero.DRAMA, "Agatha Christie", 256, "9780062693662", Idioma.INGLES, "Collins Crime Club", LocalDate.of(1934, 1, 1), EstadoLibro.MUY_BUENO, sofia.id)
        val libro153 = LibroComun("https://images-na.ssl-images-amazon.com/images/S/compressed.photo.goodreads.com/books/1670611343i/60286835.jpg", "Muerte en el Nilo", "Crimen durante un crucero por Egipto", Genero.DRAMA, "Agatha Christie", 288, "9780062073563", Idioma.INGLES, "Collins Crime Club", LocalDate.of(1937, 11, 1), EstadoLibro.EXCELENTE, sofia.id)
        val libro154 = LibroConDedicatoria("https://images-na.ssl-images-amazon.com/images/S/compressed.photo.goodreads.com/books/1645279427i/60450490.jpg", "Diez negritos", "Diez personas atrapadas en una isla", Genero.DRAMA, "Agatha Christie", 272, "9780062073488", Idioma.INGLES, "Collins Crime Club", LocalDate.of(1939, 11, 6), EstadoLibro.MUY_BUENO, laura.id)
        val libro155 = LibroComun("https://http2.mlstatic.com/D_NQ_NP_959279-MLM54914536864_042023-O.webp", "El asesinato de Roger Ackroyd", "Misterio en una aldea inglesa", Genero.DRAMA, "Agatha Christie", 312, "9780062073563", Idioma.INGLES, "Collins Crime Club", LocalDate.of(1926, 6, 1), EstadoLibro.BUENO, sofia.id)
        val libro156 = LibroComun("https://biblioteca.tajamar.es/wp-content/uploads/2018/11/Testigo-de-cargo.jpg", "Testigo de cargo", "Relatos de misterio y suspenso", Genero.DRAMA, "Agatha Christie", 240, "9780062094131", Idioma.INGLES, "Collins Crime Club", LocalDate.of(1948, 1, 1), EstadoLibro.MUY_BUENO, laura.id)


        val libro157 = LibroColeccionable("https://tienda.acropolisperu.org/wp-content/uploads/2020/12/Apologia-a-Socrates-cub.jpg", "Apología de Sócrates", "Defensa de Sócrates ante el tribunal ateniense", Genero.LITERATURA, "Platón", 64, "9788420633213", Idioma.ESPANOL, "Clásico", LocalDate.of(-399, 1, 1), EstadoLibro.EXCELENTE, marina.id)
        val libro158 = LibroColeccionable("https://m.media-amazon.com/images/I/81C8TCDywBL._SL1500_.jpg", "La República", "Diálogos sobre justicia y el estado ideal", Genero.LITERATURA, "Platón", 416, "9780140455113", Idioma.ESPANOL, "Clásico", LocalDate.of(-380, 1, 1), EstadoLibro.MUY_BUENO, valentina.id)
        val libro159 = LibroColeccionable("https://m.media-amazon.com/images/I/81KmLbP+UCL._SL1500_.jpg", "El Banquete", "Diálogo sobre el amor y la belleza", Genero.LITERATURA, "Platón", 128, "9788420633220", Idioma.ESPANOL, "Clásico", LocalDate.of(-385, 1, 1), EstadoLibro.BUENO, marina.id)
        val libro160 = LibroColeccionable("https://http2.mlstatic.com/D_NQ_NP_614214-MLU69754843498_062023-O.webp", "Fedón", "Sobre la inmortalidad del alma", Genero.LITERATURA, "Platón", 160, "9788420633237", Idioma.ESPANOL, "Clásico", LocalDate.of(-360, 1, 1), EstadoLibro.MUY_BUENO, ricardo.id)
        val libro161 = LibroColeccionable("https://pictures.abebooks.com/isbn/9788422676782-es.jpg", "Analectas", "Recopilación de enseñanzas confucianas", Genero.LITERATURA, "Confucio", 256, "9780140443486", Idioma.ESPANOL, "Clásico", LocalDate.of(-479, 1, 1), EstadoLibro.EXCELENTE, marina.id)
        val libro162 = LibroColeccionable("https://images.nextory.com/9786071688613.jpg?fit=clip&auto=format&w=630", "Tao Te Ching", "Texto fundacional del taoísmo", Genero.LITERATURA, "Lao Tse", 112, "9780060812454", Idioma.ESPANOL, "Clásico", LocalDate.of(-600, 1, 1), EstadoLibro.MUY_BUENO, valentina.id)


        val libro163 = LibroComun("https://m.media-amazon.com/images/I/718WmVP-7EL._SL1489_.jpg", "Discurso del método", "Sobre el razonamiento y la verdad", Genero.LITERATURA, "René Descartes", 96, "9788420633244", Idioma.ESPANOL, "Clásico", LocalDate.of(1637, 1, 1), EstadoLibro.MUY_BUENO, marina.id)
        val libro164 = LibroComun("https://th.bing.com/th/id/R.6d46c571bfca0a3558a80574c96e505e?rik=YcgCrk71Xy%2fyOA&pid=ImgRaw&r=0", "Meditaciones metafísicas", "Reflexiones sobre la existencia y Dios", Genero.LITERATURA, "René Descartes", 144, "9788420633251", Idioma.ESPANOL, "Clásico", LocalDate.of(1641, 1, 1), EstadoLibro.BUENO, valentina.id)
        val libro165 = LibroColeccionable("https://planetalibro.net/lector/s/p/spinoza/spinoza-baruch-etica-demostrada-segun-el-orden-geometrico/Images/cover.jpg", "Ética demostrada según el orden geométrico", "Tratado sobre Dios, naturaleza y libertad", Genero.LITERATURA, "Baruch Spinoza", 336, "9788420633268", Idioma.ESPANOL, "Clásico", LocalDate.of(1677, 1, 1), EstadoLibro.EXCELENTE, ricardo.id)
        val libro166 = LibroComun("https://helicon.es/pen/img/8542205.jpg", "Monadología", "Sobre la naturaleza de la realidad", Genero.LITERATURA, "Gottfried Leibniz", 80, "9788420633275", Idioma.ESPANOL, "Clásico", LocalDate.of(1714, 1, 1), EstadoLibro.MUY_BUENO, marina.id)
        val libro167 = LibroComun("https://pictures.abebooks.com/isbn/9789681612061-es.jpg", "Ensayo sobre el entendimiento humano", "Sobre el conocimiento y la experiencia", Genero.LITERATURA, "John Locke", 704, "9780140434828", Idioma.INGLES, "Clásico", LocalDate.of(1689, 1, 1), EstadoLibro.BUENO, valentina.id)
        val libro168 = LibroComun("https://tse4.mm.bing.net/th/id/OIP.fIZXTa11IDjchw6FFR4DDQHaL6?rs=1&pid=ImgDetMain&o=7&rm=3", "Tratado sobre los principios del conocimiento humano", "Crítica del materialismo", Genero.LITERATURA, "George Berkeley", 208, "9780915145607", Idioma.INGLES, "Clásico", LocalDate.of(1710, 1, 1), EstadoLibro.MUY_BUENO, marina.id)
        val libro169 = LibroComun("https://tse4.mm.bing.net/th/id/OIP.7iZORFMq5nJ2hCU5aoBHJwHaMM?rs=1&pid=ImgDetMain&o=7&rm=3", "Investigación sobre el entendimiento humano", "Sobre el escepticismo y la causalidad", Genero.LITERATURA, "David Hume", 192, "9780199549900", Idioma.INGLES, "Clásico", LocalDate.of(1748, 1, 1), EstadoLibro.EXCELENTE, ricardo.id)
        val libro170 = LibroComun("https://cdn2.penguin.com.au/covers/original/9780141395098.jpg", "Leviatán", "Sobre el contrato social y el Estado", Genero.LITERATURA, "Thomas Hobbes", 544, "9780140431957", Idioma.INGLES, "Clásico", LocalDate.of(1651, 1, 1), EstadoLibro.MUY_BUENO, valentina.id)
        val libro171 = LibroComun("https://editoresmexicanosunidos.mx/wp-content/uploads/2025/12/9786071443908_EL-ESPIRITU-DE-LAS-LEYES_1-1-1000x1580.jpg", "El espíritu de las leyes", "Sobre la separación de poderes", Genero.LITERATURA, "Montesquieu", 752, "9780521369749", Idioma.FRANCES, "Clásico", LocalDate.of(1748, 1, 1), EstadoLibro.BUENO, marina.id)
        val libro172 = LibroComun("", "Cándido", "Sátira filosófica sobre el optimismo", Genero.LITERATURA, "Voltaire", 144, "9780140455106", Idioma.FRANCES, "Clásico", LocalDate.of(1759, 1, 1), EstadoLibro.EXCELENTE, ricardo.id)
        val libro173 = LibroComun("https://pendulo.com/imagenes_grandes/9788418/978841893323.GIF", "El contrato social", "Sobre la voluntad general y la soberanía", Genero.LITERATURA, "Jean-Jacques Rousseau", 192, "9780140442014", Idioma.FRANCES, "Clásico", LocalDate.of(1762, 1, 1), EstadoLibro.MUY_BUENO, valentina.id)
        val libro174 = LibroColeccionable("https://www.tiposinfames.com/media/img/portadas/9788419599957.jpg", "Crítica de la razón pura", "Investigación sobre los límites del conocimiento", Genero.LITERATURA, "Immanuel Kant", 784, "9780140447477", Idioma.ESPANOL, "Clásico", LocalDate.of(1781, 1, 1), EstadoLibro.EXCELENTE, marina.id)
        val libro175 = LibroComun("https://media.s-bol.com/g2ENJPmEwvvl/550x734.jpg", "Fundamentación de la metafísica de las costumbres", "Sobre el imperativo categórico", Genero.LITERATURA, "Immanuel Kant", 128, "9788420633282", Idioma.ESPANOL, "Clásico", LocalDate.of(1785, 1, 1), EstadoLibro.MUY_BUENO, ricardo.id)
        val libro176 = LibroColeccionable("https://cdn.kobo.com/book-images/378a64c3-def8-4a6a-9624-5d9a334602c3/1200/1200/False/fenomenologia-del-espiritu-3.jpg", "Fenomenología del espíritu", "Sobre la conciencia y el saber absoluto", Genero.LITERATURA, "Georg Wilhelm Friedrich Hegel", 592, "9780198245971", Idioma.ESPANOL, "Clásico", LocalDate.of(1807, 1, 1), EstadoLibro.BUENO, valentina.id)
        val libro177 = LibroComun("https://media.s-bol.com/J6Z1wrX76NJD/525x840.jpg", "Sobre la libertad", "Defensa del individualismo y la libertad", Genero.LITERATURA, "John Stuart Mill", 176, "9780140432077", Idioma.INGLES, "Clásico", LocalDate.of(1859, 1, 1), EstadoLibro.MUY_BUENO, marina.id)
        val libro178 = LibroComun("https://th.bing.com/th/id/R.8de9e405ba9ec76411ad02b5f7c14eb4?rik=xClfL54UG0XNcA&pid=ImgRaw&r=0", "Temor y temblor", "Sobre la fe y el sacrificio de Abraham", Genero.LITERATURA, "Søren Kierkegaard", 160, "9780140444490", Idioma.ESPANOL, "Clásico", LocalDate.of(1843, 1, 1), EstadoLibro.EXCELENTE, ricardo.id)
        val libro179 = LibroColeccionable("https://www.popularlibros.com/imagenes_grandes/9788494/978849463996.JPG", "El capital", "Crítica de la economía política", Genero.LITERATURA, "Karl Marx", 1152, "9780140445688", Idioma.ESPANOL, "Clásico", LocalDate.of(1867, 1, 1), EstadoLibro.MUY_BUENO, valentina.id)


        val libro180 = LibroComun("https://archive.org/services/img/putnam-hilary.-el-pragmatismo-un-debate-abierto-ocr-1999/full/pct:200/0/default.jpg", "Pragmatismo", "Sobre la verdad y el método pragmático", Genero.LITERATURA, "Charles Sanders Peirce", 224, "9780915144914", Idioma.INGLES, "Clásico", LocalDate.of(1907, 1, 1), EstadoLibro.BUENO, marina.id)
        val libro181 = LibroComun("https://http2.mlstatic.com/D_NQ_NP_800619-MLM72694748466_112023-O-ideas-relativas-a-una-fenomenologia-pura-edmund-husserl-unam.webp", "Ideas relativas a una fenomenología pura", "Fundamentos de la fenomenología", Genero.LITERATURA, "Edmund Husserl", 432, "9780415506755", Idioma.ESPANOL, "Clásico", LocalDate.of(1913, 1, 1), EstadoLibro.MUY_BUENO, ricardo.id)
        val libro182 = LibroComun("https://images-na.ssl-images-amazon.com/images/S/compressed.photo.goodreads.com/books/1669053261i/63390992.jpg", "Principia Mathematica", "Fundamentos de las matemáticas", Genero.LITERATURA, "Bertrand Russell", 688, "9781603861823", Idioma.INGLES, "Clásico", LocalDate.of(1910, 1, 1), EstadoLibro.EXCELENTE, valentina.id)
        val libro183 = LibroColeccionable("https://pendulo.com/imagenes_grandes/9788430/978843096583.GIF", "El ser y el tiempo", "Análisis existencial del Dasein", Genero.LITERATURA, "Martin Heidegger", 592, "9780061575594", Idioma.ESPANOL, "Clásico", LocalDate.of(1927, 1, 1), EstadoLibro.MUY_BUENO, marina.id)
        val libro184 = LibroComun("https://th.bing.com/th/id/R.5f103196bec75ae47df01b94f2e0c910?rik=wthNWqKjoiyiFw&pid=ImgRaw&r=0", "El ser y la nada", "Ensayo de ontología fenomenológica", Genero.LITERATURA, "Jean-Paul Sartre", 688, "9780671867805", Idioma.ESPANOL, "Clásico", LocalDate.of(1943, 1, 1), EstadoLibro.BUENO, ricardo.id)
        val libro185 = LibroComun("https://th.bing.com/th/id/R.d61ab63bf308fa07d79e3e74cb03fd59?rik=J7UCqgFx8So%2fWA&riu=http%3a%2f%2fprodimage.images-bn.com%2fpimages%2f9786073113755_p0_v1_s1200x630.jpg&ehk=9iDcBd7%2fEtMVlkaSC8DuOf6YbcmxmbiwEiTU3f0sa2g%3d&risl=&pid=ImgRaw&r=0", "El segundo sexo", "Sobre la condición de la mujer", Genero.LITERATURA, "Simone de Beauvoir", 832, "9780307277787", Idioma.ESPANOL, "Gallimard", LocalDate.of(1949, 1, 1), EstadoLibro.EXCELENTE, valentina.id)
        val libro186 = LibroComun("https://cloud10.todocoleccion.online/libros-segunda-mano-psicologia/tc/2019/09/02/11/175397535.jpg", "Vigilar y castigar", "Sobre el nacimiento de la prisión", Genero.LITERATURA, "Michel Foucault", 352, "9780679752554", Idioma.ESPANOL, "Gallimard", LocalDate.of(1975, 1, 1), EstadoLibro.MUY_BUENO, marina.id)
        val libro187 = LibroComun("https://http2.mlstatic.com/D_NQ_NP_2X_941542-MLB79974322770_102024-F.webp", "De la gramatología", "Crítica de la metafísica occidental", Genero.LITERATURA, "Jacques Derrida", 456, "9780801858307", Idioma.ESPANOL, "Éditions de Minuit", LocalDate.of(1967, 1, 1), EstadoLibro.BUENO, ricardo.id)
        val libro188 = LibroComun("https://comunaliteraria.cl/331425-large_default/Mil-mesetas-Capitalismo-y-esquizofrenia-Usado.jpg", "Mil mesetas", "Capitalismo y esquizofrenia", Genero.LITERATURA, "Gilles Deleuze", 592, "9780816614028", Idioma.ESPANOL, "Éditions de Minuit", LocalDate.of(1980, 1, 1), EstadoLibro.EXCELENTE, valentina.id)
        val libro189 = LibroComun("https://s3.amazonaws.com/s3.timetoast.com/public/uploads/photo/16786360/image/ee18dbdd1c96d1d36f8b4ce14222a364", "Aspectos de la teoría de la sintaxis", "Fundamentos de la gramática generativa", Genero.LITERATURA, "Noam Chomsky", 251, "9780262530071", Idioma.INGLES, "MIT Press", LocalDate.of(1965, 1, 1), EstadoLibro.MUY_BUENO, marina.id)


        val libro190 = LibroComun("https://editoresmexicanosunidos.mx/wp-content/uploads/2025/11/9786071445537_El-hombre-y-sus-simbolos_1-1-scaled.jpg", "El hombre y sus símbolos", "Introducción al inconsciente colectivo", Genero.LITERATURA, "Carl Gustav Jung", 320, "9780440351832", Idioma.ESPANOL, "Doubleday", LocalDate.of(1964, 1, 1), EstadoLibro.EXCELENTE, ricardo.id)
        val libro191 = LibroComun("https://m.media-amazon.com/images/I/81ny46uEFUL._SL1500_.jpg", "Arquetipos e inconsciente colectivo", "Sobre los arquetipos universales", Genero.LITERATURA, "Carl Gustav Jung", 208, "9788449304736", Idioma.ESPANOL, "Clásico", LocalDate.of(1959, 1, 1), EstadoLibro.MUY_BUENO, valentina.id)
        val libro192 = LibroComun("https://iltuffatore.es/wp-content/uploads/2021/10/10578.jpg", "Recuerdos, sueños, pensamientos", "Autobiografía de Jung", Genero.LITERATURA, "Carl Gustav Jung", 464, "9780679723950", Idioma.ESPANOL, "Random House", LocalDate.of(1961, 1, 1), EstadoLibro.BUENO, marina.id)


        val libro193 = LibroColeccionable("https://bookscompany.pe/wp-content/uploads/2025/02/9788412584172.jpg", "Mitología griega y romana", "Relatos de dioses y héroes clásicos", Genero.LITERATURA, "Anónimo", 384, "9788420633299", Idioma.ESPANOL, "Clásico", LocalDate.of(-500, 1, 1), EstadoLibro.EXCELENTE, pablo.id)
        val libro194 = LibroColeccionable("https://http2.mlstatic.com/D_NQ_NP_997671-MLM91995723472_092025-O.webp", "Los mitos chinos", "Leyendas del dragón y el emperador", Genero.LITERATURA, "Anónimo", 256, "9781846860621", Idioma.ESPANOL, "Clásico", LocalDate.of(-1000, 1, 1), EstadoLibro.MUY_BUENO, jorge.id)
        val libro195 = LibroColeccionable("https://d28hgpri8am2if.cloudfront.net/book_images/onix/cvr9781683839200/mahabharata-9781683839200_hr.jpg", "Mahabharata", "Epopeya hindú sobre guerra y dharma", Genero.LITERATURA, "Vyasa", 912, "9780140446814", Idioma.ESPANOL, "Clásico", LocalDate.of(-400, 1, 1), EstadoLibro.BUENO, lucia.id)
        val libro196 = LibroColeccionable("https://libreriasiglo.com/35181-large_360/kojiki-cronicas-de-antiguos-hechos-de-japon.jpg", "Kojiki", "Registro de cosas antiguas del Japón", Genero.LITERATURA, "Ō no Yasumaro", 304, "9780804836746", Idioma.ESPANOL, "Clásico", LocalDate.of(712, 1, 1), EstadoLibro.EXCELENTE, mateo.id)
        val libro197 = LibroColeccionable("https://m.media-amazon.com/images/I/81nzZYc3IdL._SL1500_.jpg", "Edda poética", "Mitos nórdicos de dioses y héroes", Genero.LITERATURA, "Anónimo", 352, "9780199675340", Idioma.ESPANOL, "Clásico", LocalDate.of(1200, 1, 1), EstadoLibro.MUY_BUENO, pablo.id)
        val libro198 = LibroColeccionable("https://m.media-amazon.com/images/I/8172q6pmFNL._SL1500_.jpg", "Popol Vuh", "Libro sagrado maya quiché", Genero.LITERATURA, "Anónimo", 224, "9780806122663", Idioma.ESPANOL, "Clásico", LocalDate.of(1550, 1, 1), EstadoLibro.BUENO, jorge.id)


        //dsp agregar sueño de una noche de verano

        val libro199 = LibroComun("https://http2.mlstatic.com/D_NQ_NP_858700-MLM49525687292_032022-O.webp", "Un mundo feliz revisitado", "Ensayo sobre el futuro de la humanidad", Genero.LITERATURA, "Aldous Huxley", 128, "9780060898526", Idioma.INGLES, "Harper", LocalDate.of(1958, 1, 1), EstadoLibro.MUY_BUENO, ana.id)
        val libro200 = LibroComun("https://http2.mlstatic.com/D_NQ_NP_641042-MLU32604676654_102019-O.webp", "Las puertas de la percepción", "Experiencias con mescalina", Genero.LITERATURA, "Aldous Huxley", 96, "9780060595180", Idioma.INGLES, "Chatto & Windus", LocalDate.of(1954, 1, 1), EstadoLibro.EXCELENTE, carlos.id)
        val libro201 = LibroComun("https://tse2.mm.bing.net/th/id/OIP.zzztA9LD15hQGbB-xK3u6QHaLU?rs=1&pid=ImgDetMain&o=7&rm=3", "El siglo de las luces", "Novela sobre la Revolución en el Caribe", Genero.LITERATURA, "Alejo Carpentier", 374, "9788432207297", Idioma.ESPANOL, "Alianza", LocalDate.of(1962, 1, 1), EstadoLibro.BUENO, laura.id)
        val libro202 = LibroComun("https://images-na.ssl-images-amazon.com/images/I/51EHtVYVCYL.jpg", "Los pasos perdidos", "Viaje al corazón de la selva", Genero.LITERATURA, "Alejo Carpentier", 288, "9788432208041", Idioma.ESPANOL, "EDAF", LocalDate.of(1953, 1, 1), EstadoLibro.MUY_BUENO, marcos.id)
        val libro203 = LibroColeccionable("https://images-na.ssl-images-amazon.com/images/S/compressed.photo.goodreads.com/books/1636084528i/59543205.jpg", "Los tres mosqueteros", "Aventuras en la corte francesa", Genero.LITERATURA, "Alexandre Dumas", 704, "9780140449242", Idioma.FRANCES, "Pétion", LocalDate.of(1844, 1, 1), EstadoLibro.EXCELENTE, pablo.id)
        val libro204 = LibroColeccionable("https://foto.acernuda.com/conde-montecristo-alejandro-dumas.jpg", "El conde de Montecristo", "Venganza y redención", Genero.LITERATURA, "Alexandre Dumas", 1276, "9780140449266", Idioma.FRANCES, "Pétion", LocalDate.of(1844, 8, 28), EstadoLibro.MUY_BUENO, jorge.id)
        val libro205 = LibroComun("https://m.media-amazon.com/images/I/51EWZwSOCVL.jpg", "La gaviota", "Drama sobre amor y ambición", Genero.DRAMA, "Antón Chéjov", 96, "9780140449143", Idioma.ESPANOL, "Clásico", LocalDate.of(1896, 1, 1), EstadoLibro.BUENO, ricardo.id)
        val libro206 = LibroComun("https://images.cdn2.buscalibre.com/fit-in/360x360/4b/33/4b3304f77876c25cd3e8babde159401d.jpg", "El jardín de los cerezos", "Sobre el fin de una era", Genero.DRAMA, "Antón Chéjov", 112, "9780802144676", Idioma.ESPANOL, "Clásico", LocalDate.of(1904, 1, 17), EstadoLibro.EXCELENTE, lucia.id)
        val libro207 = LibroComun("https://tse1.mm.bing.net/th/id/OIP.JOUPILu48n1SvOOdQXfELAHaLT?rs=1&pid=ImgDetMain&o=7&rm=3", "Una temporada en el infierno", "Poesía visionaria", Genero.LITERATURA, "Arthur Rimbaud", 80, "9780811218702", Idioma.FRANCES, "Clásico", LocalDate.of(1873, 1, 1), EstadoLibro.MUY_BUENO, valentina.id)
        val libro208 = LibroColeccionable("https://kitab-evi.com/wp-content/uploads/2024/10/William-Shakesp.jpg", "Hamlet", "Tragedia del príncipe de Dinamarca", Genero.DRAMA, "William Shakespeare", 342, "9780743477123", Idioma.INGLES, "Clásico", LocalDate.of(1603, 1, 1), EstadoLibro.EXCELENTE, lucia.id)
        val libro209 = LibroColeccionable("https://i.pinimg.com/736x/55/e2/19/55e219a0e4ad26fa2fcacc1e83b4ce72.jpg", "Macbeth", "Tragedia de ambición y poder", Genero.DRAMA, "William Shakespeare", 249, "9780743477109", Idioma.INGLES, "Clásico", LocalDate.of(1606, 1, 1), EstadoLibro.MUY_BUENO, pablo.id)
        val libro210 = LibroColeccionable("https://mestasediciones.com/wp-content/uploads/2020/06/C40-Romeo-y-Julieta-480x760.jpg", "Romeo y Julieta", "Tragedia de amor prohibido", Genero.ROMANCE, "William Shakespeare", 304, "9780743477116", Idioma.INGLES, "Clásico", LocalDate.of(1597, 1, 1), EstadoLibro.BUENO, lucia.id)
        val libro211 = LibroComun("https://th.bing.com/th/id/R.42fe3d2a16332983eaa0e327fd5a8029?rik=WWhF%2f4P58aVMkQ&pid=ImgRaw&r=0", "Madre Coraje y sus hijos", "Drama sobre la guerra", Genero.DRAMA, "Bertolt Brecht", 128, "9780802130822", Idioma.ESPANOL, "Clásico", LocalDate.of(1941, 1, 1), EstadoLibro.EXCELENTE, ricardo.id)
        val libro212 = LibroColeccionable("https://http2.mlstatic.com/D_NQ_NP_2X_825729-MLM29389128791_022019-F.jpg", "La Divina Comedia", "Viaje por Infierno, Purgatorio y Paraíso", Genero.LITERATURA, "Dante Alighieri", 798, "9780142437223", Idioma.ESPANOL, "Clásico", LocalDate.of(1320, 1, 1), EstadoLibro.EXCELENTE, jorge.id)
        val libro213 = LibroComun("https://imgv2-2-f.scribdassets.com/img/document/560722954/original/16f747ccb1/1?v=1", "El cuervo", "Poema sobre pérdida y melancolía", Genero.LITERATURA, "Edgar Allan Poe", 64, "9780486266855", Idioma.INGLES, "Clásico", LocalDate.of(1845, 1, 1), EstadoLibro.MUY_BUENO, mateo.id)
        val libro214 = LibroComun("https://images-na.ssl-images-amazon.com/images/S/compressed.photo.goodreads.com/books/1594059780i/54420019.jpg", "Cuentos de lo grotesco y arabesco", "Relatos de terror", Genero.DRAMA, "Edgar Allan Poe", 288, "9780140437614", Idioma.INGLES, "Clásico", LocalDate.of(1840, 1, 1), EstadoLibro.BUENO, lucia.id)
        val libro215 = LibroComun("https://www.agapea.com/Debolsillo/El-viejo-y-el-mar-i6n6763861.jpg", "El viejo y el mar", "Lucha de un pescador contra un pez", Genero.LITERATURA, "Ernest Hemingway", 127, "9780684801223", Idioma.INGLES, "Scribner", LocalDate.of(1952, 1, 1), EstadoLibro.EXCELENTE, carlos.id)
        val libro216 = LibroComun("https://planetalibro.net/biblioteca/e/r/ernest/ernest-hemingway-por-quien-doblan-las-campanas/ernest-hemingway-por-quien-doblan-las-campanas.webp", "Por quién doblan las campanas", "Novela sobre la Guerra Civil Española", Genero.DRAMA, "Ernest Hemingway", 471, "9780684803357", Idioma.INGLES, "Scribner", LocalDate.of(1940, 10, 21), EstadoLibro.MUY_BUENO, ana.id)
        val libro217 = LibroComun("https://cadaverexquisito.com.ar/storage/images/6wU7hoxx3Alz8z0HCihrQ7c8j66yuzTT6etm2vQ9.jpg", "Sobre héroes y tumbas", "Novela existencial argentina", Genero.LITERATURA, "Ernesto Sábato", 528, "9788432208058", Idioma.ESPANOL, "Seix Barral", LocalDate.of(1961, 1, 1), EstadoLibro.BUENO, laura.id)
        val libro218 = LibroComun("", "El túnel", "Relato de obsesión y crimen", Genero.DRAMA, "Ernesto Sábato", 158, "9788432208072", Idioma.ESPANOL, "Sur", LocalDate.of(1948, 1, 1), EstadoLibro.EXCELENTE, marcos.id)
        val libro219 = LibroComun("https://m.media-amazon.com/images/I/91rv3F0jVLL._SL1500_.jpg", "Las venas abiertas de América Latina", "Ensayo sobre el saqueo continental", Genero.LITERATURA, "Eduardo Galeano", 379, "9788432315824", Idioma.ESPANOL, "Siglo XXI", LocalDate.of(1971, 1, 1), EstadoLibro.MUY_BUENO, ricardo.id)
        val libro220 = LibroComun("https://m.media-amazon.com/images/I/816uGzVvmhL.jpg", "Romancero gitano", "Poesía andaluza", Genero.LITERATURA, "Federico García Lorca", 128, "9788437620985", Idioma.ESPANOL, "Revista de Occidente", LocalDate.of(1928, 1, 1), EstadoLibro.BUENO, valentina.id)
        val libro221 = LibroComun("https://cadaverexquisito.com.ar/storage/images/cuc2EnUOvORt4eT5M1EtjczRQTg6JlB5cgbH7G6n.jpg", "Bodas de sangre", "Tragedia rural española", Genero.DRAMA, "Federico García Lorca", 96, "9788437621005", Idioma.ESPANOL, "Clásico", LocalDate.of(1933, 3, 8), EstadoLibro.EXCELENTE, lucia.id)
        val libro222 = LibroComun("https://th.bing.com/th/id/R.da8682bba51f3da739726687c54ad9ff?rik=b0Whye6CREZ%2bSg&riu=http%3a%2f%2fwww.acantilado.es%2fwp-content%2fuploads%2flibro-del-desasosiego.jpg&ehk=KOkBVioSq7eCnVDqqpM6sNPwutWRJqxmPR%2bhPzOuVa8%3d&risl=&pid=ImgRaw&r=0", "El libro del desasosiego", "Reflexiones fragmentarias", Genero.LITERATURA, "Fernando Pessoa", 544, "9788420633305", Idioma.PORTUGUES, "Ática", LocalDate.of(1982, 1, 1), EstadoLibro.MUY_BUENO, marina.id)
        val libro223 = LibroComun("https://http2.mlstatic.com/D_NQ_NP_637744-MLC83979039827_042025-O.webp", "Desolación", "Primer poemario de Mistral", Genero.LITERATURA, "Gabriela Mistral", 168, "9788437621012", Idioma.ESPANOL, "Instituto de las Españas", LocalDate.of(1922, 1, 1), EstadoLibro.BUENO, valentina.id)
        val libro224 = LibroColeccionable("https://ww2.ebookelo.com/images/cover/55758.jpg", "Fausto", "Pacto con el diablo", Genero.DRAMA, "Johann Wolfgang von Goethe", 368, "9780140449013", Idioma.ESPANOL, "Clásico", LocalDate.of(1808, 1, 1), EstadoLibro.EXCELENTE, jorge.id)
        val libro225 = LibroComun("https://pendulo.com/imagenes/9788420/978842067365.GIF", "Las penas del joven Werther", "Novela epistolar romántica", Genero.ROMANCE, "Johann Wolfgang von Goethe", 144, "9780140445039", Idioma.ESPANOL, "Clásico", LocalDate.of(1774, 1, 1), EstadoLibro.MUY_BUENO, lucia.id)
        val libro226 = LibroComun("https://cdn1.booknode.com/book_cover/1455/full/madame-bovary-1454898.jpg", "Madame Bovary", "Tragedia de una mujer insatisfecha", Genero.ROMANCE, "Gustave Flaubert", 341, "9780140449129", Idioma.FRANCES, "Revue de Paris", LocalDate.of(1856, 1, 1), EstadoLibro.BUENO, pablo.id)
        val libro227 = LibroComun("https://m.media-amazon.com/images/I/91LX0C8Ow2L._SL1500_.jpg", "Tokio blues", "Novela sobre amor y pérdida", Genero.ROMANCE, "Haruki Murakami", 386, "9788483832950", Idioma.ESPANOL, "Kodansha", LocalDate.of(1987, 1, 1), EstadoLibro.EXCELENTE, sofia.id)
        val libro228 = LibroComun("https://pdlibrosarg.cdnstatics2.com/usuaris/libros/thumbs/a79c2e05-42f5-4d72-b2ac-e42470b5fbac/d_295_510/portada_kafka-en-la-orilla_haruki-murakami_202509072035.webp", "Kafka en la orilla", "Realismo mágico japonés", Genero.LITERATURA, "Haruki Murakami", 615, "9788483832967", Idioma.ESPANOL, "Shinchosha", LocalDate.of(2002, 9, 12), EstadoLibro.MUY_BUENO, carlos.id)
        val libro229 = LibroComun("https://http2.mlstatic.com/D_NQ_NP_895604-MLU77477783801_072024-O.webp", "1Q84", "Novela distópica en dos mundos", Genero.CIENCIA_FICCION, "Haruki Murakami", 928, "9788483832974", Idioma.ESPANOL, "Shinchosha", LocalDate.of(2009, 5, 29), EstadoLibro.BUENO, ana.id)
        val libro230 = LibroComun("https://www.adelphi.it/spool/i__id2921_mw300__1x.jpg", "Siddhartha", "Búsqueda espiritual en la India", Genero.LITERATURA, "Hermann Hesse", 152, "9780553208849", Idioma.ESPANOL, "S. Fischer Verlag", LocalDate.of(1922, 1, 1), EstadoLibro.EXCELENTE, laura.id)
        val libro231 = LibroComun("https://4.bp.blogspot.com/-Qubro0XnM1k/VWadUP0nBiI/AAAAAAAACb0/F2Z5I51yvik/s1600/IMG_20150507_0010.jpg", "El lobo estepario", "Novela existencial", Genero.LITERATURA, "Hermann Hesse", 237, "9780312278670", Idioma.ESPANOL, "S. Fischer Verlag", LocalDate.of(1927, 1, 1), EstadoLibro.MUY_BUENO, marcos.id)
        val libro232 = LibroComun("https://www.tiposinfames.com/media/img/portadas/9788491813583.jpg", "Veinte mil leguas de viaje submarino", "Aventuras en el Nautilus", Genero.CIENCIA_FICCION, "Jules Verne", 396, "9780140367621", Idioma.ESPANOL, "Pierre-Jules Hetzel", LocalDate.of(1870, 1, 1), EstadoLibro.BUENO, diego.id)
        val libro233 = LibroComun("https://m.media-amazon.com/images/I/41EOSCSbf2L._SY445_SX342_.jpg", "La vuelta al mundo en ochenta días", "Carrera contra el tiempo", Genero.CIENCIA_FICCION, "Jules Verne", 297, "9780140449068", Idioma.ESPANOL, "Pierre-Jules Hetzel", LocalDate.of(1873, 1, 31), EstadoLibro.EXCELENTE, pablo.id)
        val libro234 = LibroComun("https://images-na.ssl-images-amazon.com/images/S/compressed.photo.goodreads.com/books/1610853839i/56691207.jpg", "Viaje al centro de la Tierra", "Expedición subterránea", Genero.CIENCIA_FICCION, "Jules Verne", 240, "9780140367126", Idioma.ESPANOL, "Pierre-Jules Hetzel", LocalDate.of(1864, 11, 25), EstadoLibro.MUY_BUENO, jorge.id)
        val libro235 = LibroComun("https://tse3.mm.bing.net/th/id/OIP.HToG7dhN05xAgMi1YwRE1QHaMB?rs=1&pid=ImgDetMain&o=7&rm=3", "Cuentos de amor de locura y de muerte", "Relatos del horror selvático", Genero.DRAMA, "Horacio Quiroga", 208, "9788420633312", Idioma.ESPANOL, "Sociedad Cooperativa Editorial", LocalDate.of(1917, 1, 1), EstadoLibro.BUENO, mateo.id)
        val libro236 = LibroComun("https://libremos.com.ar/wp-content/uploads/2022/07/9789876131810-6245a6910113438f7f16462301349009-320-0-1.jpg", "En las montañas de la locura", "Expedición antártica terrorífica", Genero.CIENCIA_FICCION, "H. P. Lovecraft", 194, "9780345350800", Idioma.INGLES, "Astounding Stories", LocalDate.of(1936, 2, 1), EstadoLibro.EXCELENTE, pablo.id)
        val libro237 = LibroComun("https://www.libreriacasatomada.com/imagenes/9788412/978841229551.GIF", "La llamada de Cthulhu", "Culto a entidad cósmica", Genero.CIENCIA_FICCION, "H. P. Lovecraft", 48, "9780345350817", Idioma.INGLES, "Weird Tales", LocalDate.of(1928, 2, 1), EstadoLibro.MUY_BUENO, ana.id)
        val libro238 = LibroComun("https://http2.mlstatic.com/D_NQ_NP_623674-MLC54304791965_032023-O.webp", "El color que cayó del espacio", "Horror extraterrestre en granja", Genero.CIENCIA_FICCION, "H. P. Lovecraft", 64, "9780345350824", Idioma.INGLES, "Amazing Stories", LocalDate.of(1927, 9, 1), EstadoLibro.BUENO, carlos.id)
        val libro239 = LibroComun("https://m.media-amazon.com/images/I/A1sOxqCPaQL._SL1500_.jpg", "Fundación", "Caída y renacimiento galáctico", Genero.CIENCIA_FICCION, "Isaac Asimov", 255, "9780553293357", Idioma.INGLES, "Gnome Press", LocalDate.of(1951, 1, 1), EstadoLibro.EXCELENTE, diego.id)
        val libro240 = LibroComun("", "Yo, Robot", "Relatos sobre inteligencia artificial", Genero.CIENCIA_FICCION, "Isaac Asimov", 224, "9780553382563", Idioma.INGLES, "Gnome Press", LocalDate.of(1950, 12, 2), EstadoLibro.MUY_BUENO, ana.id)
        val libro241 = LibroComun("https://www.osolibros.com.uy/wp-content/uploads/2023/11/cuentos-de-los-hermanos-grimm.jpg", "Los cuentos de los hermanos Grimm", "Colección de cuentos de hadas", Genero.LITERATURA, "Hermanos Grimm", 672, "9780140424393", Idioma.ESPANOL, "Clásico", LocalDate.of(1812, 1, 1), EstadoLibro.BUENO, lucia.id)
        val libro242 = LibroComun("", "Ensayo sobre la ceguera", "Epidemia de ceguera blanca", Genero.DRAMA, "José Saramago", 349, "9788420478913", Idioma.PORTUGUES, "Caminho", LocalDate.of(1995, 1, 1), EstadoLibro.EXCELENTE, laura.id)
        val libro243 = LibroComun("https://m.media-amazon.com/images/I/714TowZuZHS._SL1500_.jpg", "El corazón de las tinieblas", "Viaje al Congo colonial", Genero.DRAMA, "Joseph Conrad", 96, "9780140449242", Idioma.INGLES, "Blackwood's Magazine", LocalDate.of(1899, 2, 1), EstadoLibro.MUY_BUENO, marcos.id)
        val libro244 = LibroComun("https://m.media-amazon.com/images/I/71pq2XqRp0L.jpg", "La campana de cristal", "Novela semiautobiográfica sobre depresión", Genero.DRAMA, "Sylvia Plath", 244, "9780061148514", Idioma.INGLES, "Heinemann", LocalDate.of(1963, 1, 14), EstadoLibro.BUENO, sofia.id)
        val libro245 = LibroColeccionable("https://www.estudioenescarlata.com/media/img/portadas/_visd_0001JPG01NBE.jpg", "El Señor de los Anillos: La Comunidad del Anillo", "Primera parte de la trilogía", Genero.CIENCIA_FICCION, "J.R.R. Tolkien", 423, "9780544003415", Idioma.INGLES, "Allen & Unwin", LocalDate.of(1954, 7, 29), EstadoLibro.EXCELENTE, diego.id)
        val libro246 = LibroColeccionable("https://m.media-amazon.com/images/I/811It16YpeL._SL1500_.jpg", "El Señor de los Anillos: Las Dos Torres", "Segunda parte de la trilogía", Genero.CIENCIA_FICCION, "J.R.R. Tolkien", 352, "9780544003422", Idioma.INGLES, "Allen & Unwin", LocalDate.of(1954, 11, 11), EstadoLibro.EXCELENTE, diego.id)
        val libro247 = LibroColeccionable("https://www.estudioenescarlata.com/media/img/portadas/_visd_0001JPG01PLF.jpg", "El Señor de los Anillos: El Retorno del Rey", "Tercera parte de la trilogía", Genero.CIENCIA_FICCION, "J.R.R. Tolkien", 416, "9780544003439", Idioma.INGLES, "Allen & Unwin", LocalDate.of(1955, 10, 20), EstadoLibro.EXCELENTE, diego.id)
        val libro248 = LibroColeccionable("https://m.media-amazon.com/images/I/914IU59afxL._SL1500_.jpg", "El Silmarillion", "Mitología de la Tierra Media", Genero.CIENCIA_FICCION, "J.R.R. Tolkien", 365, "9780544338012", Idioma.INGLES, "Allen & Unwin", LocalDate.of(1977, 9, 15), EstadoLibro.MUY_BUENO, pablo.id)
        val libro249 = LibroComun("https://imagessl6.casadellibro.com/a/l/t0/06/9788493442606.jpg", "Pedro Páramo", "Realismo mágico mexicano", Genero.LITERATURA, "Juan Rulfo", 124, "9788420633329", Idioma.ESPANOL, "Fondo de Cultura Económica", LocalDate.of(1955, 1, 1), EstadoLibro.BUENO, laura.id)
        val libro250 = LibroComun("https://libreriapensar.com/wp-content/uploads/2020/04/Rayuela-600x909.jpg", "Rayuela", "Novela experimental", Genero.LITERATURA, "Julio Cortázar", 600, "9788420633336", Idioma.ESPANOL, "Sudamericana", LocalDate.of(1963, 1, 1), EstadoLibro.EXCELENTE, marcos.id)
        val libro251 = LibroComun("https://3.bp.blogspot.com/-SyM6eou7apo/V1ZJyq045CI/AAAAAAAABVA/y4kqZ_KDIDUV4J6r2VW8aVT4ju6xVzI3gCLcB/s1600/Bestiario%2BJulio%2BCortazar.jpg", "Bestiario", "Cuentos fantásticos", Genero.LITERATURA, "Julio Cortázar", 160, "9788420633343", Idioma.ESPANOL, "Sudamericana", LocalDate.of(1951, 1, 1), EstadoLibro.MUY_BUENO, carlos.id)
        val libro252 = LibroColeccionable("https://m.media-amazon.com/images/I/91bx-1HHXGL._SL1500_.jpg", "Guerra y paz", "Épica sobre las guerras napoleónicas", Genero.DRAMA, "León Tolstói", 1296, "9780140447934", Idioma.ESPANOL, "The Russian Messenger", LocalDate.of(1869, 1, 1), EstadoLibro.EXCELENTE, ricardo.id)
        val libro253 = LibroColeccionable("https://th.bing.com/th/id/R.1e202df5b11af197c81571e5c4432bd1?rik=sSmQDLHZK4G4cA&pid=ImgRaw&r=0", "Anna Karénina", "Tragedia de adulterio en Rusia", Genero.ROMANCE, "León Tolstói", 864, "9780140449174", Idioma.ESPANOL, "The Russian Messenger", LocalDate.of(1877, 1, 1), EstadoLibro.MUY_BUENO, lucia.id)
        val libro254 = LibroColeccionable("https://m.media-amazon.com/images/I/71k3PH+5xjL._SY445_SX342_.jpg", "Alicia a través del espejo", "Continuación de Alicia en el País", Genero.LITERATURA, "Lewis Carroll", 208, "9780141439778", Idioma.INGLES, "Macmillan", LocalDate.of(1871, 12, 27), EstadoLibro.BUENO, pablo.id)
        val libro255 = LibroColeccionable("https://pictures.abebooks.com/isbn/9781535508339-de-300.jpg", "En busca del tiempo perdido", "Monumental obra sobre memoria", Genero.LITERATURA, "Marcel Proust", 4215, "9780142437964", Idioma.FRANCES, "Grasset", LocalDate.of(1913, 11, 14), EstadoLibro.EXCELENTE, jorge.id)
        val libro256 = LibroComun("https://2.bp.blogspot.com/-e9rPW3yv1T0/Ub8A-m3XYII/AAAAAAAABPY/64KD4f02eIA/s1600/Memorias+de+adriano.jpg", "Memorias de Adriano", "Reflexiones del emperador romano", Genero.LITERATURA, "Marguerite Yourcenar", 347, "9780374529260", Idioma.FRANCES, "Plon", LocalDate.of(1951, 1, 1), EstadoLibro.MUY_BUENO, lucia.id)
        val libro257 = LibroComun("https://m.media-amazon.com/images/I/81u8RSD9R7L.jpg", "La ciudad y los perros", "Novela sobre cadetes militares", Genero.LITERATURA, "Mario Vargas Llosa", 409, "9788420633350", Idioma.ESPANOL, "Seix Barral", LocalDate.of(1963, 1, 1), EstadoLibro.BUENO, laura.id)
        val libro258 = LibroComun("https://m.media-amazon.com/images/I/81Zcr3cVXEL._SL1485_.jpg", "Conversación en La Catedral", "Crítica al Perú dictatorial", Genero.LITERATURA, "Mario Vargas Llosa", 735, "9788420633367", Idioma.ESPANOL, "Seix Barral", LocalDate.of(1969, 1, 1), EstadoLibro.EXCELENTE, marcos.id)
        val libro259 = LibroComun("https://cicutadry.es/wp-content/uploads/2025/07/Portada-de-Niebla-de-Miguel-de-Unamuno.jpg", "Niebla", "Novela existencial española", Genero.LITERATURA, "Miguel de Unamuno", 256, "9788420633374", Idioma.ESPANOL, "Renacimiento", LocalDate.of(1914, 1, 1), EstadoLibro.MUY_BUENO, ricardo.id)
        val libro260 = LibroComun("https://img.perlego.com/book-covers/3038109/9786074571431_300_450.webp", "El maestro y Margarita", "Sátira fantástica soviética", Genero.LITERATURA, "Mijaíl Bulgákov", 384, "9780679760801", Idioma.ESPANOL, "Póstumo", LocalDate.of(1967, 1, 1), EstadoLibro.BUENO, valentina.id)
        val libro261 = LibroComun("https://m.media-amazon.com/images/I/619IGIw3alL.jpg", "La insoportable levedad del ser", "Novela filosófica sobre amor y existencia", Genero.ROMANCE, "Milan Kundera", 314, "9780060932138", Idioma.ESPANOL, "68 Publishers", LocalDate.of(1984, 1, 1), EstadoLibro.EXCELENTE, marina.id)
        val libro262 = LibroComun("https://www.planetalibro.net/biblioteca/m/o/mo/mo-yan-sorgo-rojo/mo-yan-sorgo-rojo.webp", "Sorgo rojo", "Saga familiar durante ocupación japonesa", Genero.LITERATURA, "Mo Yan", 359, "9780143106821", Idioma.ESPANOL, "Viking", LocalDate.of(1987, 1, 1), EstadoLibro.MUY_BUENO, carlos.id)
        val libro263 = LibroComun("https://images.cdn3.buscalibre.com/fit-in/360x360/30/4e/304e8acc8d578ef8212f11c215517fa7.jpg", "Almas muertas", "Sátira de la Rusia zarista", Genero.LITERATURA, "Nikolái Gógol", 432, "9780140448078", Idioma.ESPANOL, "The Contemporary", LocalDate.of(1842, 1, 1), EstadoLibro.BUENO, ricardo.id)
        val libro264 = LibroComun("https://th.bing.com/th/id/R.49fa06190f91b4fa192976d04f4c5a1f?rik=ltZAdFhkqzf2Dg&pid=ImgRaw&r=0", "El laberinto de la soledad", "Ensayo sobre identidad mexicana", Genero.LITERATURA, "Octavio Paz", 237, "9786071613912", Idioma.ESPANOL, "Cuadernos Americanos", LocalDate.of(1950, 1, 1), EstadoLibro.EXCELENTE, valentina.id)
        val libro265 = LibroComun("https://cadaverexquisito.com.ar/storage/images/FSERWG5LK7bJdsmFlLlXrewNWH7Fq1T9olBD2zYh.jpg", "Veinte poemas de amor y una canción desesperada", "Poesía amorosa", Genero.LITERATURA, "Pablo Neruda", 96, "9788420633381", Idioma.ESPANOL, "Nascimento", LocalDate.of(1924, 1, 1), EstadoLibro.MUY_BUENO, marina.id)
        val libro266 = LibroComun("https://tse4.mm.bing.net/th/id/OIP.xyxpDIAegkawyCiS2UkB0gHaL9?rs=1&pid=ImgDetMain&o=7&rm=3", "Barrabás", "Novela sobre perdón y redención", Genero.LITERATURA, "Pär Lagerkvist", 151, "9780679725442", Idioma.ESPANOL, "Albert Bonniers", LocalDate.of(1950, 1, 1), EstadoLibro.BUENO, lucia.id)
        val libro267 = LibroComun("https://images-na.ssl-images-amazon.com/images/S/compressed.photo.goodreads.com/books/1533129877i/53378.jpg", "Leviatán", "Trilogía sobre azar y destino", Genero.LITERATURA, "Paul Auster", 275, "9780140178111", Idioma.INGLES, "Viking Press", LocalDate.of(1992, 1, 1), EstadoLibro.EXCELENTE, carlos.id)
        val libro268 = LibroComun("https://th.bing.com/th/id/R.6ab374c6a732a28aa65e9c31cb87e5a6?rik=ihvTHDNnm8l%2fDg&pid=ImgRaw&r=0", "Crónicas marcianas", "Relatos sobre colonización de Marte", Genero.CIENCIA_FICCION, "Ray Bradbury", 222, "9781451678192", Idioma.INGLES, "Doubleday", LocalDate.of(1950, 5, 4), EstadoLibro.MUY_BUENO, ana.id)
        val libro269 = LibroComun("https://tse4.mm.bing.net/th/id/OIP.FpNRh16kl1wEKT-BDhOQ_QHaLU?rs=1&pid=ImgDetMain&o=7&rm=3", "Catedral", "Relatos minimalistas americanos", Genero.LITERATURA, "Raymond Carver", 228, "9780679723691", Idioma.INGLES, "Alfred A. Knopf", LocalDate.of(1983, 1, 1), EstadoLibro.BUENO, laura.id)
        val libro270 = LibroComun("https://www.isliada.org/static/images/2015/04/la-isla-del-tesoro-1-991x1536.jpg", "La isla del tesoro", "Aventura pirata clásica", Genero.LITERATURA, "Robert Louis Stevenson", 240, "9780141321004", Idioma.INGLES, "Cassell and Company", LocalDate.of(1883, 11, 14), EstadoLibro.EXCELENTE, pablo.id)
        val libro271 = LibroComun("https://www.libcientifica.com/imagenes/9786075/978607598525.GIF", "El extraño caso del Dr. Jekyll y Mr. Hyde", "Novela sobre dualidad humana", Genero.DRAMA, "Robert Louis Stevenson", 96, "9780486266886", Idioma.INGLES, "Longmans, Green & Co", LocalDate.of(1886, 1, 5), EstadoLibro.MUY_BUENO, mateo.id)
        val libro272 = LibroComun("https://images-na.ssl-images-amazon.com/images/S/compressed.photo.goodreads.com/books/1672791535i/63032.jpg", "2666", "Novela sobre violencia y literatura", Genero.LITERATURA, "Roberto Bolaño", 1119, "9788433968739", Idioma.ESPANOL, "Anagrama", LocalDate.of(2004, 1, 1), EstadoLibro.BUENO, marcos.id)
        val libro273 = LibroComun("https://www.anagrama-ed.es/uploads/media/portadas/0001/19/61a262954208d59d9d103c74c64be29d87c32582.jpeg", "Los detectives salvajes", "Búsqueda de una poeta desaparecida", Genero.LITERATURA, "Roberto Bolaño", 609, "9788433968746", Idioma.ESPANOL, "Anagrama", LocalDate.of(1998, 1, 1), EstadoLibro.EXCELENTE, laura.id)
        val libro274 = LibroComun("https://images-na.ssl-images-amazon.com/images/S/compressed.photo.goodreads.com/books/1483878321i/33818134.jpg", "El libro de la selva", "Relatos de Mowgli en la jungla", Genero.LITERATURA, "Rudyard Kipling", 240, "9780141325293", Idioma.INGLES, "Macmillan", LocalDate.of(1894, 1, 1), EstadoLibro.MUY_BUENO, lucia.id)
        val libro275 = LibroComun("https://images.cdn1.buscalibre.com/fit-in/360x360/8c/5c/8c5ce7866f00bfe59391cc0ad6fb3d30.jpg", "Esperando a Godot", "Teatro del absurdo", Genero.DRAMA, "Samuel Beckett", 109, "9780802144423", Idioma.FRANCES, "Éditions de Minuit", LocalDate.of(1953, 1, 5), EstadoLibro.BUENO, ricardo.id)
        val libro276 = LibroComun("https://loresumo.com/wp-content/uploads/2019/09/la-monta%C3%B1a-m%C3%A1gica-18.jpg", "La montaña mágica", "Novela sobre sanatorio en los Alpes", Genero.LITERATURA, "Thomas Mann", 720, "9780679772873", Idioma.ESPANOL, "S. Fischer Verlag", LocalDate.of(1924, 1, 1), EstadoLibro.EXCELENTE, valentina.id)
        val libro277 = LibroComun("https://tse3.mm.bing.net/th/id/OIP.aDbFhZj53LtjTt7lBgQ05AHaMH?rs=1&pid=ImgDetMain&o=7&rm=3", "Ensayos", "Reflexiones filosóficas y literarias", Genero.LITERATURA, "Ralph Waldo Emerson", 320, "9780140390452", Idioma.INGLES, "Clásico", LocalDate.of(1841, 1, 1), EstadoLibro.MUY_BUENO, marina.id)
        val libro278 = LibroColeccionable("https://1.bp.blogspot.com/-Qk5sUHIndjs/XgHte0Q2sgI/AAAAAAAABU0/7q-sleuOIpU6WLXAsMclxFd0LUK3C13PACLcBGAsYHQ/s1600/9788491816881-nuestra-senora-de-paris-edicion-ilustrada.jpg", "Nuestra Señora de París", "Novela sobre la catedral y Quasimodo", Genero.DRAMA, "Victor Hugo", 592, "9780140443530", Idioma.FRANCES, "Gosselin", LocalDate.of(1831, 1, 14), EstadoLibro.BUENO, jorge.id)
        val libro279 = LibroComun("https://i.gr-assets.com/images/S/compressed.photo.goodreads.com/books/1437335936l/229680._SY475_.jpg", "La señora Dalloway", "Un día en la vida londinense", Genero.LITERATURA, "Virginia Woolf", 194, "9780156030359", Idioma.INGLES, "Hogarth Press", LocalDate.of(1925, 5, 14), EstadoLibro.EXCELENTE, lucia.id)
        val libro280 = LibroComun("https://tse1.mm.bing.net/th/id/OIP.oNZrpwXRsHCa1QftEe3lrAHaMI?rs=1&pid=ImgDetMain&o=7&rm=3", "Al faro", "Novela modernista sobre familia", Genero.LITERATURA, "Virginia Woolf", 209, "9780156907392", Idioma.INGLES, "Hogarth Press", LocalDate.of(1927, 5, 5), EstadoLibro.MUY_BUENO, valentina.id)
        val libro281 = LibroComun("https://http2.mlstatic.com/D_NQ_NP_930645-MLB40150858925_122019-O.webp", "Lolita", "Novela controvertida sobre obsesión", Genero.LITERATURA, "Vladimir Nabokov", 336, "9780679723165", Idioma.INGLES, "Olympia Press", LocalDate.of(1955, 9, 15), EstadoLibro.BUENO, carlos.id)
        val libro282 = LibroComun("https://m.media-amazon.com/images/I/41dy9Q0cXqL.jpg", "Hojas de hierba", "Poesía trascendentalista americana", Genero.LITERATURA, "Walt Whitman", 464, "9780199539024", Idioma.INGLES, "Clásico", LocalDate.of(1855, 1, 1), EstadoLibro.EXCELENTE, marina.id)
        val libro283 = LibroComun("", "El ruido y la furia", "Narrativa experimental sureña", Genero.DRAMA, "William Faulkner", 321, "9780679732242", Idioma.INGLES, "Jonathan Cape", LocalDate.of(1929, 10, 7), EstadoLibro.MUY_BUENO, ricardo.id)
        val libro284 = LibroComun("https://http2.mlstatic.com/D_NQ_NP_739946-MLU78074703252_082024-O.webp", "El ocaso", "Novela sobre alienación humana", Genero.DRAMA, "Osamu Dazai", 176, "9780811204811", Idioma.ESPANOL, "Shinchōsha", LocalDate.of(1947, 1, 1), EstadoLibro.BUENO, mateo.id)
        val libro315 = LibroComun("https://website-assets.studocu.com/img/document_thumbnails/77d3af5aa6e39a884ebf9b5f56b9eab6/thumb_1200_1696.png", "Indigno de ser humano", "Relato íntimo de un hombre incapaz de encajar en la sociedad", Genero.DRAMA, "Osamu Dazai", 176, "9788491050293", Idioma.ESPANOL, "Shinchōsha", LocalDate.of(1948, 1, 1), EstadoLibro.BUENO, mateo.id)
        val libro285 = LibroColeccionable("https://pendulo.com/imagenes_grandes/9788423/978842334282.GIF", "Genji Monogatari", "Clásico de la literatura japonesa", Genero.LITERATURA, "Murasaki Shikibu", 1216, "9780143039495", Idioma.ESPANOL, "Clásico", LocalDate.of(1010, 1, 1), EstadoLibro.EXCELENTE, jorge.id)
        val libro286 = LibroComun("https://m.media-amazon.com/images/I/81w+VJEvPsL._SL1500_.jpg", "El libro de los cinco anillos", "Tratado sobre estrategia", Genero.LITERATURA, "Miyamoto Musashi", 96, "9781590302484", Idioma.ESPANOL, "Clásico", LocalDate.of(1645, 1, 1), EstadoLibro.MUY_BUENO, pablo.id)
        val libro287 = LibroComun("https://http2.mlstatic.com/D_NQ_NP_819085-MLA48265107970_112021-O.webp", "Rashōmon y otros cuentos", "Relatos sobre naturaleza humana", Genero.LITERATURA, "Ryūnosuke Akutagawa", 112, "9780486416700", Idioma.ESPANOL, "Clásico", LocalDate.of(1915, 1, 1), EstadoLibro.BUENO, mateo.id)
        val libro288 = LibroComun("https://imgv2-2-f.scribdassets.com/img/document/361159166/original/921960df04/1674790203?v=1", "Árbol de Diana", "Poesía surrealista", Genero.LITERATURA, "Alejandra Pizarnik", 64, "9788420633398", Idioma.ESPANOL, "Sur", LocalDate.of(1962, 1, 1), EstadoLibro.EXCELENTE, valentina.id)
        val libro289 = LibroComun("https://m.media-amazon.com/images/I/91JSjJgBbwL._SL1500_.jpg", "La furia y otros cuentos", "Relatos fantásticos argentinos", Genero.LITERATURA, "Silvina Ocampo", 176, "9788420633404", Idioma.ESPANOL, "Sur", LocalDate.of(1959, 1, 1), EstadoLibro.MUY_BUENO, laura.id)
        val libro290 = LibroComun("https://http2.mlstatic.com/D_NQ_NP_948077-MLA46489743612_062021-O.webp", "El dulce daño", "Poesía modernista argentina", Genero.LITERATURA, "Alfonsina Storni", 96, "9788420633411", Idioma.ESPANOL, "Cooperativa Editorial", LocalDate.of(1918, 1, 1), EstadoLibro.BUENO, marina.id)
        val libro291 = LibroComun("https://anoticiados.com/wp-content/uploads/2019/05/operacion-masacre-rodolfo-walsh-D_NQ_NP_938374-MLA26743146121_012018-F-735x1024.jpg", "Operación Masacre", "Periodismo narrativo sobre fusilamiento", Genero.LITERATURA, "Rodolfo Walsh", 208, "9789507310348", Idioma.ESPANOL, "Ediciones de la Flor", LocalDate.of(1957, 1, 1), EstadoLibro.EXCELENTE, ricardo.id)
        val libro292 = LibroComun("https://d2r9epyceweg5n.cloudfront.net/stores/001/351/376/products/97898737623831-3148a364c526a8879316080846103266-640-0.jpg", "El juguete rabioso", "Novela sobre marginalidad porteña", Genero.LITERATURA, "Roberto Arlt", 208, "9788420633428", Idioma.ESPANOL, "Latina", LocalDate.of(1926, 1, 1), EstadoLibro.MUY_BUENO, marcos.id)


        val libro293 = LibroComun("https://tse1.mm.bing.net/th/id/OIP.BKgHr3erFI6t6zVCbwMCagHaNR?rs=1&pid=ImgDetMain&o=7&rm=3", "Dune Messiah", "Segunda parte de Dune", Genero.CIENCIA_FICCION, "Frank Herbert", 331, "9780441172696", Idioma.INGLES, "Putnam", LocalDate.of(1969, 10, 1), EstadoLibro.EXCELENTE, ana.id)
        val libro294 = LibroComun("https://m.media-amazon.com/images/I/815GrZMJQcL._SL1500_.jpg", "Children of Dune", "Tercera parte de Dune", Genero.CIENCIA_FICCION, "Frank Herbert", 444, "9780441104024", Idioma.INGLES, "Putnam", LocalDate.of(1976, 4, 1), EstadoLibro.MUY_BUENO, carlos.id)
        val libro295 = LibroComun("https://tse4.mm.bing.net/th/id/OIP.iWuFEKpuJgSA4HIwe6MykwHaNR?rs=1&pid=ImgDetMain&o=7&rm=3", "God Emperor of Dune", "Cuarta parte de Dune", Genero.CIENCIA_FICCION, "Frank Herbert", 496, "9780441294671", Idioma.INGLES, "Putnam", LocalDate.of(1981, 5, 28), EstadoLibro.BUENO, diego.id)
        val libro296 = LibroComun("https://dunenovels.com/wp-content/uploads/2020/11/Heretics-of-Dune-Cover.jpg", "Heretics of Dune", "Quinta parte de Dune", Genero.CIENCIA_FICCION, "Frank Herbert", 480, "9780441328000", Idioma.INGLES, "Putnam", LocalDate.of(1984, 4, 1), EstadoLibro.EXCELENTE, ana.id)
        val libro297 = LibroComun("https://tse1.explicit.bing.net/th/id/OIP.KYoSPUcitRi5lE7I8uS_ywHaNR?rs=1&pid=ImgDetMain&o=7&rm=3", "Chapterhouse: Dune", "Sexta y última parte de Dune", Genero.CIENCIA_FICCION, "Frank Herbert", 464, "9780441102679", Idioma.INGLES, "Putnam", LocalDate.of(1985, 4, 1), EstadoLibro.MUY_BUENO, carlos.id)
        val libro298 = LibroComun("https://static.wikia.nocookie.net/laruedadeltiempo/images/7/7d/EODM_Ebook.jpg/revision/latest?cb=20110519184031&path-prefix=es", "El ojo del mundo", "Primer libro de La Rueda del Tiempo", Genero.CIENCIA_FICCION, "Robert Jordan", 782, "9780812511819", Idioma.INGLES, "Tor Books", LocalDate.of(1990, 1, 15), EstadoLibro.BUENO, diego.id)
        val libro299 = LibroComun("https://static.wikia.nocookie.net/laruedadeltiempo/images/d/db/LGC_Ebook.png/revision/latest?cb=20110520112255&path-prefix=es", "La gran cacería", "Segundo libro de La Rueda del Tiempo", Genero.CIENCIA_FICCION, "Robert Jordan", 681, "9780812517224", Idioma.INGLES, "Tor Books", LocalDate.of(1990, 11, 15), EstadoLibro.EXCELENTE, pablo.id)
        val libro300 = LibroComun("https://static.wikia.nocookie.net/laruedadeltiempo/images/6/6a/EDR_Ebook.jpg/revision/latest?cb=20110523203925&path-prefix=es", "El dragón renacido", "Tercer libro de La Rueda del Tiempo", Genero.CIENCIA_FICCION, "Robert Jordan", 675, "9780812513714", Idioma.INGLES, "Tor Books", LocalDate.of(1991, 10, 15), EstadoLibro.MUY_BUENO, jorge.id)
        val libro301 = LibroComun("https://tse4.mm.bing.net/th/id/OIP.YJ_T4V-TNy5NmeKXw5Cq8AHaLQ?w=505&h=768&rs=1&pid=ImgDetMain&o=7&rm=3", "El color de la magia", "Primer libro de Mundodisco", Genero.CIENCIA_FICCION, "Terry Pratchett", 206, "9780060855925", Idioma.INGLES, "Colin Smythe", LocalDate.of(1983, 11, 24), EstadoLibro.BUENO, carlos.id)
        val libro302 = LibroComun("https://www.tiposinfames.com/media/img/portadas/9788497931786.jpg", "La luz fantástica", "Segundo libro de Mundodisco", Genero.CIENCIA_FICCION, "Terry Pratchett", 241, "9780060855949", Idioma.INGLES, "Colin Smythe", LocalDate.of(1986, 6, 2), EstadoLibro.EXCELENTE, ana.id)
        val libro303 = LibroComun("https://www.raulalcantarilla.com/wp-content/uploads/2022/12/Rechicero.jpg", "Rechicero", "Tercer libro de Mundodisco", Genero.CIENCIA_FICCION, "Terry Pratchett", 240, "9780060855963", Idioma.INGLES, "Gollancz", LocalDate.of(1987, 11, 26), EstadoLibro.MUY_BUENO, diego.id)
        val libro304 = LibroComun("https://m.media-amazon.com/images/I/91J3m7G+4xL._SL1500_.jpg", "El imperio final", "Primer libro de Nacidos de la Bruma", Genero.CIENCIA_FICCION, "Brandon Sanderson", 541, "9780765311788", Idioma.INGLES, "Tor Books", LocalDate.of(2006, 7, 17), EstadoLibro.BUENO, pablo.id)
        val libro305 = LibroComun("https://m.media-amazon.com/images/I/91a0IEDZJxL._SL1500_.jpg", "El pozo de la ascensión", "Segundo libro de Nacidos de la Bruma", Genero.CIENCIA_FICCION, "Brandon Sanderson", 590, "9780765316882", Idioma.INGLES, "Tor Books", LocalDate.of(2007, 8, 21), EstadoLibro.EXCELENTE, jorge.id)
        val libro306 = LibroComun("https://m.media-amazon.com/images/I/91XQCIhRwDL._SL1500_.jpg", "El héroe de las eras", "Tercer libro de Nacidos de la Bruma", Genero.CIENCIA_FICCION, "Brandon Sanderson", 572, "9780765316899", Idioma.INGLES, "Tor Books", LocalDate.of(2008, 10, 14), EstadoLibro.MUY_BUENO, ana.id)
        val libro307 = LibroComun("https://img.ibs.it/images/9788834732267_0_0_1549_75.jpg", "Elantris", "Novela independiente de fantasía", Genero.CIENCIA_FICCION, "Brandon Sanderson", 496, "9780765311771", Idioma.INGLES, "Tor Books", LocalDate.of(2005, 4, 21), EstadoLibro.BUENO, carlos.id)
        val libro308 = LibroComun("https://m.media-amazon.com/images/I/91JPjj8CodL._SL1500_.jpg", "El problema de los tres cuerpos", "Primera parte de la trilogía", Genero.CIENCIA_FICCION, "Liu Cixin", 400, "9780765377067", Idioma.INGLES, "Chongqing Publishing", LocalDate.of(2008, 5, 1), EstadoLibro.EXCELENTE, diego.id)
        val libro309 = LibroComun("https://m.media-amazon.com/images/I/81onc2Bbf1L._SL1500_.jpg", "El bosque oscuro", "Segunda parte de la trilogía", Genero.CIENCIA_FICCION, "Liu Cixin", 512, "9780765386694", Idioma.INGLES, "Chongqing Publishing", LocalDate.of(2008, 5, 1), EstadoLibro.MUY_BUENO, pablo.id)
        val libro310 = LibroComun("https://m.media-amazon.com/images/I/51vGcSjlHmL._SY445_SX342_.jpg", "El fin de la muerte", "Tercera parte de la trilogía", Genero.CIENCIA_FICCION, "Liu Cixin", 604, "9780765377104", Idioma.INGLES, "Chongqing Publishing", LocalDate.of(2010, 11, 1), EstadoLibro.BUENO, jorge.id)
        val libro311 = LibroColeccionable("https://app.thebookpatch.com/Published/PublishedBooks/068b64b3-59c3-4794-9dbc-48ee6297bf0e/068b64b3-59c3-4794-9dbc-48ee6297bf0e_D.jpg", "Sacred and Terrible Air", "Novela sobre detectives en ciudad distópica", Genero.LITERATURA, "Robert Kurvitz", 680, "9789949274918", Idioma.INGLES, "Estonian Literature Centre", LocalDate.of(2013, 1, 1), EstadoLibro.EXCELENTE, yuki.id)


        val libro312 = LibroColeccionable("https://tse4.mm.bing.net/th/id/OIP.xHBXlxdEYw009eio8V9eAgAAAA?w=360&h=508&rs=1&pid=ImgDetMain&o=7&rm=3", "Dark Souls: Design Works", "Artbook oficial de Dark Souls", Genero.DISENO, "FromSoftware", 288, "9781927925539", Idioma.INGLES, "Udon Entertainment", LocalDate.of(2014, 1, 1), EstadoLibro.EXCELENTE, yuki.id)
        val libro313 = LibroColeccionable("https://conceptartworld.com/wp-content/uploads/2015/06/Dark_Souls_II_Design_Works_Art_Book_01.jpg", "Dark Souls II: Design Works", "Artbook oficial de Dark Souls II", Genero.DISENO, "FromSoftware", 304, "9781772940459", Idioma.INGLES, "Udon Entertainment", LocalDate.of(2016, 7, 19), EstadoLibro.MUY_BUENO, mateo.id)
        val libro314 = LibroColeccionable("https://tse4.mm.bing.net/th/id/OIP.83F1cDywQZAzq53ivHbgRwAAAA?w=356&h=500&rs=1&pid=ImgDetMain&o=7&rm=3", "Dark Souls III: Design Works", "Artbook oficial de Dark Souls III", Genero.DISENO, "FromSoftware", 288, "9781772940893", Idioma.INGLES, "Udon Entertainment", LocalDate.of(2017, 11, 21), EstadoLibro.EXCELENTE, yuki.id)

        val libro316 = LibroColeccionable("https://comicvine.gamespot.com/a/uploads/scale_large/4/47703/3059841-sayonara%20v-1.jpg", "Sayonara Zetsubou Sensei VOL.1", "Comedia oscura sobre un profesor extremadamente pesimista y sus estudiantes excéntricos.", Genero.DRAMA, "Kōji Kumeta", 192, "9781612620001", Idioma.INGLES, "Kodansha", LocalDate.of(2007, 5, 17), EstadoLibro.MUY_BUENO, yuki.id)
        val libro317 = LibroColeccionable("https://comicvine.gamespot.com/a/uploads/scale_large/11/113021/3063671-5433%20v02_front.jpg", "Sayonara Zetsubou Sensei VOL.2", "a", Genero.DRAMA, "Kōji Kumeta", 192, "9781612620002", Idioma.INGLES, "Kodansha", LocalDate.of(2007, 8, 17), EstadoLibro.MUY_BUENO, yuki.id)
        val libro318 = LibroColeccionable("https://comicvine.gamespot.com/a/uploads/scale_large/11/113021/3063672-5433%20v03_front.jpg", "Sayonara Zetsubou Sensei VOL.3", "a", Genero.DRAMA, "Kōji Kumeta", 192, "9781612620003", Idioma.INGLES, "Kodansha", LocalDate.of(2007, 11, 17), EstadoLibro.MUY_BUENO, yuki.id)
        val libro319 = LibroColeccionable("https://comicvine.gamespot.com/a/uploads/scale_large/11/113021/3063673-5433%20v04_front.jpg", "Sayonara Zetsubou Sensei VOL.4", "a", Genero.DRAMA, "Kōji Kumeta", 192, "9781612620004", Idioma.INGLES, "Kodansha", LocalDate.of(2008, 2, 17), EstadoLibro.MUY_BUENO, yuki.id)
        val libro320 = LibroColeccionable("https://comicvine.gamespot.com/a/uploads/scale_large/11/113021/3063691-5433%20v05_front.jpg", "Sayonara Zetsubou Sensei VOL.5", "a", Genero.DRAMA, "Kōji Kumeta", 192, "9781612620005", Idioma.INGLES, "Kodansha", LocalDate.of(2008, 5, 17), EstadoLibro.MUY_BUENO, yuki.id)
        val libro321 = LibroColeccionable("https://comicvine.gamespot.com/a/uploads/scale_large/11/113021/3063693-5433%20v06_front.jpg", "Sayonara Zetsubou Sensei VOL.6", "a", Genero.DRAMA, "Kōji Kumeta", 192, "9781612620006", Idioma.INGLES, "Kodansha", LocalDate.of(2008, 8, 17), EstadoLibro.MUY_BUENO, yuki.id)
        val libro322 = LibroColeccionable("https://comicvine.gamespot.com/a/uploads/scale_large/11/113021/3063694-5433%20v07_front.jpg", "Sayonara Zetsubou Sensei VOL.7", "a", Genero.DRAMA, "Kōji Kumeta", 192, "9781612620007", Idioma.INGLES, "Kodansha", LocalDate.of(2008, 11, 17), EstadoLibro.MUY_BUENO, yuki.id)
        val libro323 = LibroColeccionable("https://comicvine.gamespot.com/a/uploads/scale_large/11/113021/3063695-5433%20v08_front.jpg", "Sayonara Zetsubou Sensei VOL.8", "a", Genero.DRAMA, "Kōji Kumeta", 192, "9781612620008", Idioma.INGLES, "Kodansha", LocalDate.of(2009, 2, 17), EstadoLibro.MUY_BUENO, yuki.id)
        val libro324 = LibroColeccionable("https://comicvine.gamespot.com/a/uploads/scale_large/11/113021/3063696-5433%20v09_front.jpg", "Sayonara Zetsubou Sensei VOL.9", "a", Genero.DRAMA, "Kōji Kumeta", 192, "9781612620009", Idioma.INGLES, "Kodansha", LocalDate.of(2009, 5, 17), EstadoLibro.MUY_BUENO, yuki.id)
        val libro325 = LibroColeccionable("https://comicvine.gamespot.com/a/uploads/scale_large/11/113021/3063698-5433%20v10_front.jpg", "Sayonara Zetsubou Sensei VOL.10", "a", Genero.DRAMA, "Kōji Kumeta", 192, "9781612620010", Idioma.INGLES, "Kodansha", LocalDate.of(2009, 8, 17), EstadoLibro.MUY_BUENO, yuki.id)

        val libro326 = LibroColeccionable("https://comicvine.gamespot.com/a/uploads/scale_large/11/113021/3301871-5433%20v11_front.jpg", "Sayonara Zetsubou Sensei VOL.11", "a", Genero.DRAMA, "Kōji Kumeta", 192, "9781612620011", Idioma.INGLES, "Kodansha", LocalDate.of(2009, 11, 17), EstadoLibro.MUY_BUENO, yuki.id)
        val libro327 = LibroColeccionable("https://comicvine.gamespot.com/a/uploads/scale_large/11/113021/3301894-5433%20v12_front.jpg", "Sayonara Zetsubou Sensei VOL.12", "a", Genero.DRAMA, "Kōji Kumeta", 192, "9781612620012", Idioma.INGLES, "Kodansha", LocalDate.of(2010, 2, 17), EstadoLibro.MUY_BUENO, yuki.id)
        val libro328 = LibroColeccionable("https://comicvine.gamespot.com/a/uploads/scale_large/11/113021/3301915-5433%20v13_front.jpg", "Sayonara Zetsubou Sensei VOL.13", "a", Genero.DRAMA, "Kōji Kumeta", 192, "9781612620013", Idioma.INGLES, "Kodansha", LocalDate.of(2010, 5, 17), EstadoLibro.MUY_BUENO, yuki.id)
        val libro329 = LibroColeccionable("https://comicvine.gamespot.com/a/uploads/scale_large/11/113021/3302038-5433%20v14_front.jpg", "Sayonara Zetsubou Sensei VOL.14", "a", Genero.DRAMA, "Kōji Kumeta", 192, "9781612620014", Idioma.INGLES, "Kodansha", LocalDate.of(2010, 8, 17), EstadoLibro.MUY_BUENO, yuki.id)
        val libro330 = LibroColeccionable("https://comicvine.gamespot.com/a/uploads/scale_large/11/113021/3302064-5433%20v15_front.jpg", "Sayonara Zetsubou Sensei VOL.15", "a", Genero.DRAMA, "Kōji Kumeta", 192, "9781612620015", Idioma.INGLES, "Kodansha", LocalDate.of(2010, 11, 17), EstadoLibro.MUY_BUENO, yuki.id)
        val libro331 = LibroColeccionable("https://comicvine.gamespot.com/a/uploads/scale_large/11/113021/3302066-5433%20v16_front.jpg", "Sayonara Zetsubou Sensei VOL.16", "a", Genero.DRAMA, "Kōji Kumeta", 192, "9781612620016", Idioma.INGLES, "Kodansha", LocalDate.of(2011, 2, 17), EstadoLibro.MUY_BUENO, yuki.id)
        val libro332 = LibroColeccionable("https://comicvine.gamespot.com/a/uploads/scale_large/11/113021/3302067-5433%20v17_front.jpg", "Sayonara Zetsubou Sensei VOL.17", "a", Genero.DRAMA, "Kōji Kumeta", 192, "9781612620017", Idioma.INGLES, "Kodansha", LocalDate.of(2011, 5, 17), EstadoLibro.MUY_BUENO, yuki.id)
        val libro333 = LibroColeccionable("https://comicvine.gamespot.com/a/uploads/scale_large/11/113021/3302068-5433%20v18_front.jpg", "Sayonara Zetsubou Sensei VOL.18", "a", Genero.DRAMA, "Kōji Kumeta", 192, "9781612620018", Idioma.INGLES, "Kodansha", LocalDate.of(2011, 8, 17), EstadoLibro.MUY_BUENO, yuki.id)
        val libro334 = LibroColeccionable("https://comicvine.gamespot.com/a/uploads/scale_large/11/113021/3302069-5433%20v19_front.jpg", "Sayonara Zetsubou Sensei VOL.19", "a", Genero.DRAMA, "Kōji Kumeta", 192, "9781612620019", Idioma.INGLES, "Kodansha", LocalDate.of(2011, 11, 17), EstadoLibro.MUY_BUENO, yuki.id)
        val libro335 = LibroColeccionable("https://comicvine.gamespot.com/a/uploads/scale_large/11/113021/3302074-5433%20v20_front.jpg", "Sayonara Zetsubou Sensei VOL.20", "a", Genero.DRAMA, "Kōji Kumeta", 192, "9781612620020", Idioma.INGLES, "Kodansha", LocalDate.of(2012, 2, 17), EstadoLibro.MUY_BUENO, yuki.id)

        val libro336 = LibroColeccionable("https://comicvine.gamespot.com/a/uploads/scale_large/11/113021/3443326-5433%20v21_front.jpg", "Sayonara Zetsubou Sensei VOL.21", "a", Genero.DRAMA, "Kōji Kumeta", 192, "9781612620021", Idioma.INGLES, "Kodansha", LocalDate.of(2012, 5, 17), EstadoLibro.MUY_BUENO, yuki.id)
        val libro337 = LibroColeccionable("https://comicvine.gamespot.com/a/uploads/scale_large/11/113021/3443327-5433%20v22_front.jpg", "Sayonara Zetsubou Sensei VOL.22", "a", Genero.DRAMA, "Kōji Kumeta", 192, "9781612620022", Idioma.INGLES, "Kodansha", LocalDate.of(2012, 8, 17), EstadoLibro.MUY_BUENO, yuki.id)
        val libro338 = LibroColeccionable("https://comicvine.gamespot.com/a/uploads/scale_large/11/113021/3443334-5433%20v23_front.jpg", "Sayonara Zetsubou Sensei VOL.23", "a", Genero.DRAMA, "Kōji Kumeta", 192, "9781612620023", Idioma.INGLES, "Kodansha", LocalDate.of(2012, 11, 17), EstadoLibro.MUY_BUENO, yuki.id)
        val libro339 = LibroColeccionable("https://comicvine.gamespot.com/a/uploads/scale_large/11/113021/3443336-5433%20v24_front.jpg", "Sayonara Zetsubou Sensei VOL.24", "a", Genero.DRAMA, "Kōji Kumeta", 192, "9781612620024", Idioma.INGLES, "Kodansha", LocalDate.of(2013, 2, 17), EstadoLibro.MUY_BUENO, yuki.id)
        val libro340 = LibroColeccionable("https://comicvine.gamespot.com/a/uploads/scale_large/11/113021/3443341-5433%20v25_front.jpg", "Sayonara Zetsubou Sensei VOL.25", "a", Genero.DRAMA, "Kōji Kumeta", 192, "9781612620025", Idioma.INGLES, "Kodansha", LocalDate.of(2013, 5, 17), EstadoLibro.MUY_BUENO, yuki.id)
        val libro341 = LibroColeccionable("https://comicvine.gamespot.com/a/uploads/scale_large/11/113021/3490151-5433%20v26_front.jpg", "Sayonara Zetsubou Sensei VOL.26", "a", Genero.DRAMA, "Kōji Kumeta", 192, "9781612620026", Idioma.INGLES, "Kodansha", LocalDate.of(2013, 8, 17), EstadoLibro.MUY_BUENO, yuki.id)
        val libro342 = LibroColeccionable("https://comicvine.gamespot.com/a/uploads/scale_large/11/113021/3490158-5433%20v27_front.jpg", "Sayonara Zetsubou Sensei VOL.27", "a", Genero.DRAMA, "Kōji Kumeta", 192, "9781612620027", Idioma.INGLES, "Kodansha", LocalDate.of(2013, 11, 17), EstadoLibro.MUY_BUENO, yuki.id)
        val libro343 = LibroColeccionable("https://comicvine.gamespot.com/a/uploads/scale_large/11133/111331711/6452645-28%201.jpg", "Sayonara Zetsubou Sensei VOL.28", "a", Genero.DRAMA, "Kōji Kumeta", 192, "9781612620028", Idioma.INGLES, "Kodansha", LocalDate.of(2014, 2, 17), EstadoLibro.MUY_BUENO, yuki.id)
        val libro344 = LibroColeccionable("https://comicvine.gamespot.com/a/uploads/scale_large/11133/111331711/6452649-29.jpg", "Sayonara Zetsubou Sensei VOL.29", "a", Genero.DRAMA, "Kōji Kumeta", 192, "9781612620029", Idioma.INGLES, "Kodansha", LocalDate.of(2014, 5, 17), EstadoLibro.MUY_BUENO, yuki.id)
        val libro345 = LibroColeccionable("https://comicvine.gamespot.com/a/uploads/scale_large/11133/111331711/6452651-30.jpg", "Sayonara Zetsubou Sensei VOL.30", "a", Genero.DRAMA, "Kōji Kumeta", 192, "9781612620030", Idioma.INGLES, "Kodansha", LocalDate.of(2014, 8, 17), EstadoLibro.MUY_BUENO, yuki.id)

        val libro346 = LibroColeccionable("https://static.wikia.nocookie.net/xxxholic/images/9/99/Holic_Volume_1.jpg/revision/latest?cb=20220225062846", "xxxHolic VOL.1", "Historia sobrenatural sobre deseos y consecuencias.", Genero.DRAMA, "CLAMP", 208, "9780345470401", Idioma.INGLES, "Del Rey", LocalDate.of(2004, 7, 1), EstadoLibro.MUY_BUENO, yuki.id)
        val libro347 = LibroColeccionable("https://static.wikia.nocookie.net/xxxholic/images/7/72/Holic_Volume_2.jpg/revision/latest?cb=20230305042122", "xxxHolic VOL.2", "a", Genero.DRAMA, "CLAMP", 208, "9780345470402", Idioma.INGLES, "Del Rey", LocalDate.of(2004, 10, 1), EstadoLibro.MUY_BUENO, yuki.id)
        val libro348 = LibroColeccionable("https://static.wikia.nocookie.net/xxxholic/images/0/0c/Holic_Volume_3.jpg/revision/latest?cb=20230305042254", "xxxHolic VOL.3", "a", Genero.DRAMA, "CLAMP", 208, "9780345470403", Idioma.INGLES, "Del Rey", LocalDate.of(2005, 1, 1), EstadoLibro.MUY_BUENO, yuki.id)
        val libro349 = LibroColeccionable("https://static.wikia.nocookie.net/xxxholic/images/f/f6/Holic_Volume_4.jpg/revision/latest?cb=20230305042344", "xxxHolic VOL.4", "a", Genero.DRAMA, "CLAMP", 208, "9780345470404", Idioma.INGLES, "Del Rey", LocalDate.of(2005, 4, 1), EstadoLibro.MUY_BUENO, yuki.id)
        val libro350 = LibroColeccionable("https://static.wikia.nocookie.net/xxxholic/images/2/2e/Holic_Volume_5.jpg/revision/latest?cb=20230305042507", "xxxHolic VOL.5", "a", Genero.DRAMA, "CLAMP", 208, "9780345470405", Idioma.INGLES, "Del Rey", LocalDate.of(2005, 7, 1), EstadoLibro.MUY_BUENO, yuki.id)
        val libro351 = LibroColeccionable("https://static.wikia.nocookie.net/xxxholic/images/f/f0/Holic_Volume_6.jpg/revision/latest?cb=20230305043402", "xxxHolic VOL.6", "a", Genero.DRAMA, "CLAMP", 208, "9780345470406", Idioma.INGLES, "Del Rey", LocalDate.of(2005, 10, 1), EstadoLibro.MUY_BUENO, yuki.id)
        val libro352 = LibroColeccionable("https://static.wikia.nocookie.net/xxxholic/images/f/f1/Holic_Volume_7.jpg/revision/latest?cb=20230305043451", "xxxHolic VOL.7", "a", Genero.DRAMA, "CLAMP", 208, "9780345470407", Idioma.INGLES, "Del Rey", LocalDate.of(2006, 1, 1), EstadoLibro.MUY_BUENO, yuki.id)
        val libro353 = LibroColeccionable("https://static.wikia.nocookie.net/xxxholic/images/6/6f/Holic_Volume_8.jpg/revision/latest?cb=20230305043534", "xxxHolic VOL.8", "a", Genero.DRAMA, "CLAMP", 208, "9780345470408", Idioma.INGLES, "Del Rey", LocalDate.of(2006, 4, 1), EstadoLibro.MUY_BUENO, yuki.id)
        val libro354 = LibroColeccionable("https://static.wikia.nocookie.net/xxxholic/images/0/07/Holic_Volume_9.jpg/revision/latest?cb=20230305043604", "xxxHolic VOL.9", "a", Genero.DRAMA, "CLAMP", 208, "9780345470409", Idioma.INGLES, "Del Rey", LocalDate.of(2006, 7, 1), EstadoLibro.MUY_BUENO, yuki.id)
        val libro355 = LibroColeccionable("https://static.wikia.nocookie.net/xxxholic/images/4/45/Holic_Volume_10.jpg/revision/latest?cb=20230305043649", "xxxHolic VOL.10", "a", Genero.DRAMA, "CLAMP", 208, "9780345470410", Idioma.INGLES, "Del Rey", LocalDate.of(2006, 10, 1), EstadoLibro.MUY_BUENO, yuki.id)

        val libro356 = LibroColeccionable("https://static.wikia.nocookie.net/xxxholic/images/0/05/Holic_Volume_11.jpg/revision/latest?cb=20230305043736", "xxxHolic VOL.11", "a", Genero.DRAMA, "CLAMP", 208, "9780345470411", Idioma.INGLES, "Del Rey", LocalDate.of(2007, 1, 1), EstadoLibro.MUY_BUENO, yuki.id)
        val libro357 = LibroColeccionable("https://static.wikia.nocookie.net/xxxholic/images/7/72/Holic_Volume_12.jpg/revision/latest?cb=20230305043820", "xxxHolic VOL.12", "a", Genero.DRAMA, "CLAMP", 208, "9780345470412", Idioma.INGLES, "Del Rey", LocalDate.of(2007, 4, 1), EstadoLibro.MUY_BUENO, yuki.id)
        val libro358 = LibroColeccionable("https://static.wikia.nocookie.net/xxxholic/images/0/0c/Holic_Volume_13.jpg/revision/latest?cb=20230305043913", "xxxHolic VOL.13", "a", Genero.DRAMA, "CLAMP", 208, "9780345470413", Idioma.INGLES, "Del Rey", LocalDate.of(2007, 7, 1), EstadoLibro.MUY_BUENO, yuki.id)
        val libro359 = LibroColeccionable("https://static.wikia.nocookie.net/xxxholic/images/4/40/Holic_Volume_14.jpg/revision/latest?cb=20230325220136", "xxxHolic VOL.14", "a", Genero.DRAMA, "CLAMP", 208, "9780345470414", Idioma.INGLES, "Del Rey", LocalDate.of(2007, 10, 1), EstadoLibro.MUY_BUENO, yuki.id)
        val libro360 = LibroColeccionable("https://static.wikia.nocookie.net/xxxholic/images/4/4a/Holic_Volume_15.jpg/revision/latest?cb=20230305044159", "xxxHolic VOL.15", "a", Genero.DRAMA, "CLAMP", 208, "9780345470415", Idioma.INGLES, "Del Rey", LocalDate.of(2008, 1, 1), EstadoLibro.MUY_BUENO, yuki.id)
        val libro361 = LibroColeccionable("https://static.wikia.nocookie.net/xxxholic/images/1/11/Holic_Volume_16.jpg/revision/latest?cb=20230325220414", "xxxHolic VOL.16", "a", Genero.DRAMA, "CLAMP", 208, "9780345470416", Idioma.INGLES, "Del Rey", LocalDate.of(2008, 4, 1), EstadoLibro.MUY_BUENO, yuki.id)
        val libro362 = LibroColeccionable("https://static.wikia.nocookie.net/xxxholic/images/a/a8/Holic_Volume_17.jpg/revision/latest?cb=20230325220805", "xxxHolic VOL.17", "a", Genero.DRAMA, "CLAMP", 208, "9780345470417", Idioma.INGLES, "Del Rey", LocalDate.of(2008, 7, 1), EstadoLibro.MUY_BUENO, yuki.id)
        val libro363 = LibroColeccionable("https://static.wikia.nocookie.net/xxxholic/images/d/d5/Holic_Volume_18.jpg/revision/latest?cb=20230325221326", "xxxHolic VOL.18", "a", Genero.DRAMA, "CLAMP", 208, "9780345470418", Idioma.INGLES, "Del Rey", LocalDate.of(2008, 10, 1), EstadoLibro.MUY_BUENO, yuki.id)
        val libro364 = LibroColeccionable("https://static.wikia.nocookie.net/xxxholic/images/1/1e/Holic_Volume_19.jpg/revision/latest?cb=20230325223245", "xxxHolic VOL.19", "a", Genero.DRAMA, "CLAMP", 208, "9780345470419", Idioma.INGLES, "Del Rey", LocalDate.of(2009, 1, 1), EstadoLibro.MUY_BUENO, yuki.id)

        // ----------------------- RESERVAS -----------------------
        val reserva1 = Reserva(diego.id!!, LocalDate.now(), LocalDate.now().plusDays(1))
        libro1.agregarReserva(reserva1)

        val reserva2 = Reserva(ana.id!!, LocalDate.now().minusDays(20), LocalDate.now().minusDays(15))
        libro5.agregarReserva(reserva2)

        val reserva3 = Reserva(laura.id!!, LocalDate.now().minusDays(8), LocalDate.now().minusDays(5))
        libro2.agregarReserva(reserva3)

        val reserva4 = Reserva(carlos.id!!, LocalDate.now().minusDays(30), LocalDate.now().minusDays(25))
        libro7.agregarReserva(reserva4)

        val reserva5 = Reserva(marcos.id!!, LocalDate.now().minusDays(12), LocalDate.now().minusDays(9))
        libro3.agregarReserva(reserva5)

        val reserva6 = Reserva(sofia.id!!,  LocalDate.now().minusDays(18), LocalDate.now().minusDays(14))
        libro10.agregarReserva(reserva6)

        val reserva7 = Reserva(pablo.id!!, LocalDate.now().minusDays(6), LocalDate.now().minusDays(3))
        libro6.agregarReserva(reserva7)

        val reserva8 = Reserva(yuki.id!!, LocalDate.now().minusDays(16), LocalDate.now().minusDays(11))
        libro25.agregarReserva(reserva8)

        val reserva9 = Reserva(marina.id!!, LocalDate.now().minusDays(13), LocalDate.now().minusDays(10))
        libro4.agregarReserva(reserva9)

        val reserva10 = Reserva(ricardo.id!!, LocalDate.now().minusDays(22), LocalDate.now().minusDays(19))
        libro17.agregarReserva(reserva10)

        val reserva11 = Reserva(lucia.id!!, LocalDate.now().minusDays(9), LocalDate.now().minusDays(6))
        libro8.agregarReserva(reserva11)

        val reserva12 = Reserva(mateo.id!!, LocalDate.now().minusDays(40), LocalDate.now().minusDays(35))
        libro19.agregarReserva(reserva12)

        val reserva13 = Reserva(valentina.id!!, LocalDate.now().minusDays(50), LocalDate.now().minusDays(45))
        libro1.agregarReserva(reserva13)

        val reserva14 = Reserva(jorge.id!!, LocalDate.now().minusDays(35), LocalDate.now().minusDays(30))
        libro14.agregarReserva(reserva14)

        val reserva15 = Reserva(diego.id!!, LocalDate.now().minusDays(25), LocalDate.now().minusDays(20))
        libro27.agregarReserva(reserva15)

        val reserva16 = Reserva(ana.id!!, LocalDate.now().minusDays(60), LocalDate.now().minusDays(55))
        libro20.agregarReserva(reserva16)

        val reserva17 = Reserva(laura.id!!, LocalDate.now().minusDays(5), LocalDate.now().plusDays(1))
        libro13.agregarReserva(reserva17)

        val reserva18 = Reserva(carlos.id!!, LocalDate.now().minusDays(3), LocalDate.now().plusDays(2))
        libro9.agregarReserva(reserva18)

        val reserva19 = Reserva(marcos.id!!, LocalDate.now().minusDays(7), LocalDate.now())
        libro16.agregarReserva(reserva19)

        val reserva20 = Reserva(sofia.id!!, LocalDate.now().minusDays(6), LocalDate.now().plusDays(2))
        libro23.agregarReserva(reserva20)

        val reserva21 = Reserva(pablo.id!!, LocalDate.now().minusDays(2), LocalDate.now().plusDays(1))
        libro15.agregarReserva(reserva21)

        val reserva22 = Reserva(yuki.id!!, LocalDate.now().minusDays(14), LocalDate.now().minusDays(10))
        libro6.agregarReserva(reserva22)

        val reserva23 = Reserva(marina.id!!, LocalDate.now().minusYears(2), LocalDate.now().minusYears(2).plusDays(1))
        libro2.agregarReserva(reserva23)

        val reserva24 = Reserva(ricardo.id!!, LocalDate.now().minusYears(2).plusDays(2), LocalDate.now().minusYears(2).plusDays(3))
        libro2.agregarReserva(reserva24)

        val reserva25 = Reserva(lucia.id!!, LocalDate.now().minusYears(2), LocalDate.now().minusYears(2).plusDays(1))
        libro2.agregarReserva(reserva25)

        val reserva26 = Reserva(mateo.id!!, LocalDate.now().minusYears(2), LocalDate.now().minusYears(2).plusDays(1))
        libro2.agregarReserva(reserva26)

        val reserva27 = Reserva(valentina.id!!, LocalDate.now().minusDays(45), LocalDate.now().minusDays(40))
        libro28.agregarReserva(reserva27)

        val reserva28 = Reserva(jorge.id!!, LocalDate.now().minusDays(38), LocalDate.now().minusDays(33))
        libro29.agregarReserva(reserva28)

        val reserva29 = Reserva(diego.id!!, LocalDate.now().minusDays(31), LocalDate.now().minusDays(26))
        libro30.agregarReserva(reserva29)

        val reserva30 = Reserva(ana.id!!, LocalDate.now().minusDays(24), LocalDate.now().minusDays(19))
        libro31.agregarReserva(reserva30)

        val reserva31 = Reserva(laura.id!!, LocalDate.now().minusDays(17), LocalDate.now().minusDays(12))
        libro32.agregarReserva(reserva31)

        val reserva32 = Reserva(carlos.id!!, LocalDate.now().minusDays(10), LocalDate.now().minusDays(5))
        libro33.agregarReserva(reserva32)

        val reserva33 = Reserva(marcos.id!!, LocalDate.now().minusDays(3), LocalDate.now().minusDays(1))
        libro31.agregarReserva(reserva33)

        val reserva34 = Reserva(sofia.id!!, LocalDate.now().minusDays(100), LocalDate.now().minusDays(95))
        libro41.agregarReserva(reserva34)

        val reserva35 = Reserva(pablo.id!!, LocalDate.now().minusDays(88), LocalDate.now().minusDays(83))
        libro42.agregarReserva(reserva35)

        val reserva36 = Reserva(yuki.id!!, LocalDate.now().minusDays(76), LocalDate.now().minusDays(71))
        libro43.agregarReserva(reserva36)

        val reserva37 = Reserva(marina.id!!, LocalDate.now().minusDays(64), LocalDate.now().minusDays(59))
        libro44.agregarReserva(reserva37)

        val reserva38 = Reserva(ricardo.id!!, LocalDate.now().minusDays(52), LocalDate.now().minusDays(47))
        libro45.agregarReserva(reserva38)

        val reserva39 = Reserva(lucia.id!!, LocalDate.now().minusDays(40), LocalDate.now().minusDays(35))
        libro4.agregarReserva(reserva39)

        val reserva40 = Reserva(mateo.id!!, LocalDate.now().minusDays(28), LocalDate.now().minusDays(23))
        libro1.agregarReserva(reserva40)

        val reserva41 = Reserva(valentina.id!!, LocalDate.now().minusDays(55), LocalDate.now().minusDays(50))
        libro70.agregarReserva(reserva41)

        val reserva42 = Reserva(jorge.id!!, LocalDate.now().minusDays(48), LocalDate.now().minusDays(43))
        libro71.agregarReserva(reserva42)

        val reserva43 = Reserva(diego.id!!, LocalDate.now().minusDays(36), LocalDate.now().minusDays(31))
        libro75.agregarReserva(reserva43)

        val reserva44 = Reserva(ana.id!!, LocalDate.now().minusDays(24), LocalDate.now().minusDays(19))
        libro78.agregarReserva(reserva44)

        val reserva45 = Reserva(laura.id!!, LocalDate.now().minusDays(12), LocalDate.now().minusDays(7))
        libro79.agregarReserva(reserva45)

        val reserva46 = Reserva(carlos.id!!, LocalDate.now().minusDays(5), LocalDate.now().minusDays(1))
        libro14.agregarReserva(reserva46)

        val reserva47 = Reserva(marcos.id!!, LocalDate.now().minusDays(4), LocalDate.now().minusDays(1))
        libro21.agregarReserva(reserva47)

        val reserva48 = Reserva(sofia.id!!, LocalDate.now().minusDays(2), LocalDate.now().minusDays(1))
        libro22.agregarReserva(reserva48)

        val reserva49 = Reserva(pablo.id!!, LocalDate.now().minusDays(1), LocalDate.now())
        libro24.agregarReserva(reserva49)

        val reserva50 = Reserva(yuki.id!!, LocalDate.now().minusDays(80), LocalDate.now().minusDays(75))
        libro59.agregarReserva(reserva50)

        val reserva51 = Reserva(marina.id!!, LocalDate.now().minusDays(68), LocalDate.now().minusDays(63))
        libro60.agregarReserva(reserva51)

        val reserva52 = Reserva(ricardo.id!!, LocalDate.now().minusDays(56), LocalDate.now().minusDays(51))
        libro61.agregarReserva(reserva52)

        val reserva53 = Reserva(lucia.id!!, LocalDate.now().minusDays(44), LocalDate.now().minusDays(39))
        libro65.agregarReserva(reserva53)

        val reserva54 = Reserva(mateo.id!!, LocalDate.now().minusDays(32), LocalDate.now().minusDays(27))
        libro66.agregarReserva(reserva54)

        val reserva55 = Reserva(valentina.id!!, LocalDate.now().minusDays(20), LocalDate.now().minusDays(15))
        libro67.agregarReserva(reserva55)

        val reserva56 = Reserva(jorge.id!!, LocalDate.now().minusDays(8), LocalDate.now().minusDays(3))
        libro9.agregarReserva(reserva56)

        val reserva57 = Reserva(diego.id!!, LocalDate.now().minusDays(90), LocalDate.now().minusDays(85))
        libro80.agregarReserva(reserva57)

        val reserva58 = Reserva(ana.id!!, LocalDate.now().minusDays(78), LocalDate.now().minusDays(73))
        libro81.agregarReserva(reserva58)

        val reserva59 = Reserva(laura.id!!, LocalDate.now().minusDays(66), LocalDate.now().minusDays(61))
        libro82.agregarReserva(reserva59)

        val reserva60 = Reserva(carlos.id!!, LocalDate.now().minusDays(54), LocalDate.now().minusDays(49))
        libro84.agregarReserva(reserva60)

        val reserva61 = Reserva(marcos.id!!, LocalDate.now().minusDays(42), LocalDate.now().minusDays(37))
        libro85.agregarReserva(reserva61)

        val reserva62 = Reserva(sofia.id!!, LocalDate.now().minusDays(30), LocalDate.now().minusDays(25))
        libro86.agregarReserva(reserva62)

        val reserva63 = Reserva(pablo.id!!, LocalDate.now().minusDays(18), LocalDate.now().minusDays(13))
        libro89.agregarReserva(reserva63)

        val reserva64 = Reserva(yuki.id!!, LocalDate.now().minusDays(6), LocalDate.now().minusDays(1))
        libro90.agregarReserva(reserva64)

        val reserva65 = Reserva(marina.id!!, LocalDate.now().minusDays(70), LocalDate.now().minusDays(65))
        libro46.agregarReserva(reserva65)

        val reserva66 = Reserva(ricardo.id!!, LocalDate.now().minusDays(58), LocalDate.now().minusDays(53))
        libro47.agregarReserva(reserva66)

        val reserva67 = Reserva(lucia.id!!, LocalDate.now().minusDays(46), LocalDate.now().minusDays(41))
        libro48.agregarReserva(reserva67)

        val reserva68 = Reserva(mateo.id!!, LocalDate.now().minusDays(34), LocalDate.now().minusDays(29))
        libro77.agregarReserva(reserva68)

        val reserva69 = Reserva(valentina.id!!, LocalDate.now().minusDays(22), LocalDate.now().minusDays(17))
        libro76.agregarReserva(reserva69)

        val reserva70 = Reserva(jorge.id!!, LocalDate.now().minusDays(70), LocalDate.now().minusDays(65))
        libro87.agregarReserva(reserva70)

        val reserva71 = Reserva(diego.id!!, LocalDate.now().minusDays(58), LocalDate.now().minusDays(53))
        libro88.agregarReserva(reserva71)

        val reserva72 = Reserva(ana.id!!, LocalDate.now().minusDays(60), LocalDate.now().minusDays(55))
        libro72.agregarReserva(reserva72)

        val reserva73 = Reserva(laura.id!!, LocalDate.now().minusDays(48), LocalDate.now().minusDays(43))
        libro73.agregarReserva(reserva73)

        val reserva74 = Reserva(carlos.id!!, LocalDate.now().minusDays(36), LocalDate.now().minusDays(31))
        libro74.agregarReserva(reserva74)

        val reserva75 = Reserva(marcos.id!!, LocalDate.now().minusDays(24), LocalDate.now().minusDays(19))
        libro76.agregarReserva(reserva75)

        val reserva76 = Reserva(sofia.id!!, LocalDate.now().minusDays(12), LocalDate.now().minusDays(7))
        libro77.agregarReserva(reserva76)

        val reserva77 = Reserva(pablo.id!!, LocalDate.now().minusDays(4), LocalDate.now().plusDays(1))
        libro70.agregarReserva(reserva77)

        val reserva78 = Reserva(yuki.id!!, LocalDate.now().minusDays(120), LocalDate.now().minusDays(115))
        libro53.agregarReserva(reserva78)

        val reserva79 = Reserva(marina.id!!, LocalDate.now().minusDays(108), LocalDate.now().minusDays(103))
        libro54.agregarReserva(reserva79)

        val reserva80 = Reserva(ricardo.id!!, LocalDate.now().minusDays(96), LocalDate.now().minusDays(91))
        libro55.agregarReserva(reserva80)

        val reserva81 = Reserva(lucia.id!!, LocalDate.now().minusDays(84), LocalDate.now().minusDays(79))
        libro56.agregarReserva(reserva81)

        val reserva82 = Reserva(mateo.id!!, LocalDate.now().minusDays(72), LocalDate.now().minusDays(67))
        libro57.agregarReserva(reserva82)

        val reserva83 = Reserva(valentina.id!!, LocalDate.now().minusDays(60), LocalDate.now().minusDays(55))
        libro58.agregarReserva(reserva83)

        val reserva84 = Reserva(jorge.id!!, LocalDate.now().minusDays(48), LocalDate.now().minusDays(43))
        libro18.agregarReserva(reserva84)

        val reserva85 = Reserva(diego.id!!, LocalDate.now().minusDays(36), LocalDate.now().minusDays(31))
        libro81.agregarReserva(reserva85)

        // ----------------------- RESEÑAS (AJUSTADAS) -----------------------
        println("Agregando reseñas y recalculando ratings...")

        reserva13.agregarResenia(Resenia(reserva13.lectorId, 5.0, "Una construcción de mundo inigualable. La mezcla de política, religión y ecología en Arrakis es fascinante. Un poco denso al principio, pero vale la pena cada página.", LocalDate.now().minusDays(10)))
        reserva3.agregarResenia(Resenia(reserva3.lectorId,5.0, "Es aterrador cómo Orwell predijo tantas dinámicas de vigilancia actuales. La sensación de asfixia y desesperanza está increíblemente lograda. Imprescindible.", LocalDate.now().minusMonths(1)))
        reserva7.agregarResenia(Resenia(reserva7.lectorId,5.0, "Este libro me cambió la forma de ver hasta un picaporte. Don Norman explica por qué la culpa no es del usuario, sino de un mal diseño. Es la biblia de la usabilidad.", LocalDate.of(2025, 12, 20)))
        reserva14.agregarResenia(Resenia(reserva14.lectorId,4.0, "Meursault es un personaje que genera un rechazo fascinante. La prosa de Camus es directa y fría, perfecta para transmitir el sentimiento de absurdo ante la vida.", LocalDate.now().minusWeeks(2)))
        reserva6.agregarResenia(Resenia(reserva6.lectorId,5.0, "La tensión entre Elizabeth y Darcy es magistral. Austen no solo escribe romance, hace una crítica social agudísima con un humor muy fino para su época.", LocalDate.now().minusDays(3)))
        reserva16.agregarResenia(Resenia(reserva16.lectorId,5.0, "Lo leo y releo. Es la base de la novela moderna. Esta edición en particular tiene un valor histórico que como coleccionista aprecio muchísimo.", LocalDate.now().minusYears(1)))
        reserva15.agregarResenia(Resenia(reserva15.lectorId,4.0, "Es uno de los relatos más perturbadores que leí. AM es la inteligencia artificial más cruel de la literatura. Corto, pero te deja pensando días.", LocalDate.now().minusDays(5)))
        reserva24.agregarResenia(Resenia(reserva24.lectorId,1.0, "Booooo propaganda comunista", LocalDate.now().minusYears(2).plusDays(1)))
        reserva25.agregarResenia(Resenia(reserva25.lectorId,5.0, "El libro mas caro, 25k + $1500k en sesiones de terapia para recuperarme lol", LocalDate.now().minusYears(2).plusDays(1)))
        reserva30.agregarResenia(Resenia(reserva30.lectorId,5.0, "El inicio perfecto de esta serie única. Nisio Isin tiene una forma única de escribir diálogos que te atrapan. Hitagi es un personaje increíble.", LocalDate.now().minusDays(39)))
        reserva31.agregarResenia(Resenia(reserva31.lectorId,5.0, "La segunda parte mejora aún más. El desarrollo de Mayoi y el humor absurdo están en su punto. No puedo parar de leer.", LocalDate.now().minusDays(32)))
        reserva32.agregarResenia(Resenia(reserva32.lectorId,4.5, "Nadeko y Suruga son fascinantes. Cada arco aporta algo nuevo y profundiza en la mitología de los oddities. Simplemente brillante.", LocalDate.now().minusDays(25)))
        reserva33.agregarResenia(Resenia(reserva33.lectorId,5.0, "Kizumonogatari es el corazón de toda la serie. Ver cómo Araragi conoció a Shinobu me dio una nueva perspectiva de todo. Oscuro y hermoso.", LocalDate.now().minusDays(18)))
        reserva34.agregarResenia(Resenia(reserva34.lectorId,4.0, "Las hermanas Fire Sisters son geniales. Karen es pura energía. Aunque hay partes un poco raras, el desarrollo de personajes es top.", LocalDate.now().minusDays(11)))
        reserva35.agregarResenia(Resenia(reserva35.lectorId,4.5, "Tsukihi es tan misteriosa. El climax con Kagenui fue épico. Nisio sabe cómo mantener el suspenso hasta el final.", LocalDate.now().minusDays(4)))
        reserva37.agregarResenia(Resenia(reserva37.lectorId,5.0, "George R.R. Martin redefine la fantasía épica. Los Stark, los Lannister, el juego de poder... todo es perfecto. Me enganchó desde la primera página.", LocalDate.now().minusDays(94)))
        reserva38.agregarResenia(Resenia(reserva38.lectorId,5.0, "La complejidad política aumenta exponencialmente. Tyrion se convierte en mi personaje favorito. La Batalla del Aguasnegras es épica.", LocalDate.now().minusDays(82)))
        reserva39.agregarResenia(Resenia(reserva39.lectorId,5.0, "La Boda Roja me dejó en shock por días. GRRM no perdona a nadie. Es brutal, realista y adictivo. Obra maestra.", LocalDate.now().minusDays(70)))
        reserva40.agregarResenia(Resenia(reserva40.lectorId,4.0, "Un cambio de ritmo interesante. Brienne y Cersei tienen arcos fascinantes. Aunque extrañé a algunos POVs, sigue siendo genial.", LocalDate.now().minusDays(58)))
        reserva41.agregarResenia(Resenia(reserva41.lectorId,4.5, "El regreso de personajes que creía muertos. Jon en el Muro, Daenerys con sus dragones. Cada capítulo es oro puro.", LocalDate.now().minusDays(46)))
        reserva42.agregarResenia(Resenia(reserva42.lectorId,5.0, "Después de ASOIAF necesitaba más fantasía. Tolkien es el maestro original. El Hobbit es pura aventura y encanto.", LocalDate.now().minusDays(34)))
        reserva44.agregarResenia(Resenia(reserva44.lectorId,5.0, "Zaratustra es una montaña rusa filosófica. El concepto del superhombre me hizo replantear todo. Nietzsche es un genio provocador.", LocalDate.now().minusDays(49)))
        reserva45.agregarResenia(Resenia(reserva45.lectorId,4.5, "La crítica a la moral cristiana es devastadora pero necesaria. Nietzsche te obliga a pensar por ti mismo. Duro pero transformador.", LocalDate.now().minusDays(42)))
        reserva46.agregarResenia(Resenia(reserva46.lectorId,4.0, "Schopenhauer es pesimista pero honesto. La voluntad como esencia del mundo es una idea poderosa. Denso pero vale la pena.", LocalDate.now().minusDays(30)))
        reserva47.agregarResenia(Resenia(reserva47.lectorId,5.0, "El Tractatus es brillante en su concisión. Wittgenstein logra decir tanto con tan poco. Los límites del lenguaje son los límites de mi mundo.", LocalDate.now().minusDays(18)))
        reserva48.agregarResenia(Resenia(reserva48.lectorId,4.5, "Las Investigaciones marcan un giro radical. Los juegos de lenguaje cambiaron mi forma de entender la comunicación. Filosóficamente revolucionario.", LocalDate.now().minusDays(6)))
        reserva50.agregarResenia(Resenia(reserva50.lectorId,5.0, "Dostoievski penetra en la psicología humana como nadie. Raskolnikov es uno de los personajes más complejos de la literatura. Magistral.", LocalDate.now().minusDays(74)))
        reserva51.agregarResenia(Resenia(reserva51.lectorId,5.0, "Los Karamazov es la cumbre de Dostoievski. Fe, duda, parricidio, amor... todo está aquí. El Gran Inquisidor es una joya dentro de la joya.", LocalDate.now().minusDays(62)))
        reserva52.agregarResenia(Resenia(reserva52.lectorId,4.5, "El Príncipe Myshkin encarna la bondad pura en un mundo corrupto. El resultado es trágico y hermoso. Dostoievski nunca decepciona.", LocalDate.now().minusDays(50)))
        reserva53.agregarResenia(Resenia(reserva53.lectorId,5.0, "Kafka crea una sensación de absurdo y alienación inigualable. Gregor Samsa es todos nosotros. Breve pero devastador.", LocalDate.now().minusDays(38)))
        reserva54.agregarResenia(Resenia(reserva54.lectorId,4.5, "El Proceso es kafkiano en su máxima expresión. La burocracia como laberinto existencial. Josef K. es víctima de un sistema incomprensible.", LocalDate.now().minusDays(26)))
        reserva55.agregarResenia(Resenia(reserva55.lectorId,4.0, "El Castillo es enigmático hasta el final. K. busca algo que tal vez nunca existió. Kafka murió sin terminarlo, pero eso lo hace aún más kafkiano.", LocalDate.now().minusDays(14)))
        reserva57.agregarResenia(Resenia(reserva57.lectorId,5.0, "Alicia es fantasía pura y lógica absurda. Lewis Carroll juega con el lenguaje de forma magistral. Un clásico atemporal que nunca envejece.", LocalDate.now().minusDays(84)))
        reserva58.agregarResenia(Resenia(reserva58.lectorId,5.0, "Joyce es desafiante pero gratificante. Ulises redefine lo que puede ser una novela. Cada lectura revela nuevas capas de significado.", LocalDate.now().minusDays(72)))
        reserva59.agregarResenia(Resenia(reserva59.lectorId,4.5, "Moby Dick es épica y filosófica. Melville escribe sobre ballenas pero habla del alma humana. Ahab es obsesión personificada.", LocalDate.now().minusDays(60)))
        reserva60.agregarResenia(Resenia(reserva60.lectorId,5.0, "Dorian Gray es oscuro y seductor. Wilde critica la superficialidad victoriana con una prosa brillante. El retrato como espejo del alma es genial.", LocalDate.now().minusDays(48)))
        reserva61.agregarResenia(Resenia(reserva61.lectorId,4.0, "Frankenstein es más que terror, es ciencia ficción filosófica. Mary Shelley plantea preguntas sobre la creación y la responsabilidad que siguen vigentes.", LocalDate.now().minusDays(36)))
        reserva62.agregarResenia(Resenia(reserva62.lectorId,4.5, "Drácula inventó el género. Stoker crea una atmósfera de terror que perdura. El formato epistolar añade realismo al horror.", LocalDate.now().minusDays(24)))
        reserva63.agregarResenia(Resenia(reserva63.lectorId,5.0, "Gatsby es la crítica definitiva al sueño americano. Fitzgerald escribe con una prosa lírica que duele. Jay Gatsby es trágico y hermoso.", LocalDate.now().minusDays(12)))
        reserva65.agregarResenia(Resenia(reserva65.lectorId,4.5, "Kara no Kyoukai es atmosférico y perturbador. Nasu crea un mundo de magia y misterio. Shiki es una protagonista fascinante.", LocalDate.now().minusDays(64)))
        reserva66.agregarResenia(Resenia(reserva66.lectorId,4.0, "La segunda novela profundiza en los asesinatos. El estilo narrativo de Nasu es único, a veces confuso pero siempre intrigante.", LocalDate.now().minusDays(52)))
        reserva67.agregarResenia(Resenia(reserva67.lectorId,4.5, "Oscuro y melancólico. La relación entre Shiki y Mikiya se desarrolla de forma hermosa y trágica.", LocalDate.now().minusDays(40)))
        reserva72.agregarResenia(Resenia(reserva72.lectorId,4.5, "El nacimiento de la tragedia es denso pero revelador. Nietzsche analiza Apolo y Dionisio de forma brillante. Fundamental para entender su filosofía.", LocalDate.now().minusDays(54)))
        reserva73.agregarResenia(Resenia(reserva73.lectorId,5.0, "La genealogía es devastadora. Nietzsche desnuda los orígenes de la moral con una precisión quirúrgica. Incómodo pero necesario.", LocalDate.now().minusDays(42)))
        reserva74.agregarResenia(Resenia(reserva74.lectorId,4.0, "El Anticristo es provocador hasta el extremo. No es para todos, pero la crítica es coherente con su filosofía. Nietzsche sin filtros.", LocalDate.now().minusDays(30)))
        reserva75.agregarResenia(Resenia(reserva75.lectorId,4.5, "Schopenhauer y su dialéctica erística son herramientas para entender debates. Cínico pero práctico. Te enseña a ganar discusiones.", LocalDate.now().minusDays(18)))
        reserva76.agregarResenia(Resenia(reserva76.lectorId,4.0, "Parerga y Paralipómena es un cajón de sastre filosófico. Algunos ensayos brillan, otros son más densos. Schopenhauer en estado puro.", LocalDate.now().minusDays(6)))
        reserva78.agregarResenia(Resenia(reserva78.lectorId,5.0, "Ficciones es la cumbre de Borges. Cada cuento es un universo. Tlön, Uqbar, Orbis Tertius me voló la cabeza. Genio absoluto.", LocalDate.now().minusDays(114)))
        reserva79.agregarResenia(Resenia(reserva79.lectorId,5.0, "El Aleph es pura magia borgiana. El cuento titular es una experiencia metafísica. Borges juega con el infinito y lo hace parecer simple.", LocalDate.now().minusDays(102)))
        reserva80.agregarResenia(Resenia(reserva80.lectorId,4.5, "El libro de arena mantiene la calidad. Borges más maduro pero igualmente genial. Los espejos y laberintos nunca pasan de moda.", LocalDate.now().minusDays(90)))
        reserva81.agregarResenia(Resenia(reserva81.lectorId,4.0, "Historia universal de la infamia muestra a un Borges más joven. No tan refinado como Ficciones pero ya se ve el talento.", LocalDate.now().minusDays(78)))
        reserva82.agregarResenia(Resenia(reserva82.lectorId,4.5, "El informe de Brodie es Borges haciendo realismo a su manera. Menos metafísica pero igual de profundo. Cuentos que parecen simples pero no lo son.", LocalDate.now().minusDays(66)))
        reserva83.agregarResenia(Resenia(reserva83.lectorId,5.0, "Borges oral me permite escuchar su voz. Las conferencias son lúcidas y llenas de erudición. Como tener una charla con el maestro.", LocalDate.now().minusDays(54)))
        reserva84.agregarResenia(Resenia(reserva84.lectorId,5.0, "Esta edición de Ficciones es una joya de coleccionista. Borges es atemporal y esta edición le hace justicia.", LocalDate.now().minusDays(42)))

        val librosConResenias = listOf(
            libro1, libro2, libro6, libro14, libro10, libro20, libro27, libro31, libro32,
            libro41, libro42, libro43, libro44, libro45, libro70, libro71, libro78, libro79,
            libro21, libro22, libro59, libro60, libro61, libro65, libro66, libro67, libro80,
            libro81, libro82, libro84, libro85, libro86, libro89, libro46, libro47, libro48,
            libro72, libro73, libro74, libro75, libro76, libro53, libro54, libro55, libro56,
            libro57, libro58, libro18
        ).distinct()

        librosConResenias.forEach { libro ->
            libro.recalcularRatingPromedio()
        }

        val libros = listOf(
            libro1, libro2, libro3, libro4, libro5, libro6, libro7, libro8, libro9, libro10,
            libro11, libro12, libro13, libro14, libro15, libro16, libro17, libro18, libro19, libro20,
            libro21, libro22, libro23, libro24, libro25, libro26, libro27, libro28, libro29, libro30,
            libro31, libro32, libro33, libro34, libro35, libro36, libro37, libro38, libro39, libro40,
            libro41, libro42, libro43, libro44, libro45, libro46, libro47, libro48, libro49, libro50,
            libro51, libro52, libro53, libro54, libro55, libro56, libro57, libro58, libro59, libro60,
            libro61, libro62, libro63, libro64, libro65, libro66, libro67, libro68, libro69, libro70,
            libro71, libro72, libro73, libro74, libro75, libro76, libro77, libro78, libro79, libro80,
            libro81, libro82, libro83, libro84, libro85, libro86, libro87, libro88, libro89, libro90,
            libro91, libro92, libro93, libro94, libro95, libro96, libro97, libro98, libro99, libro100,
            libro101, libro102, libro103, libro104, libro105, libro106, libro107, libro108, libro109, libro110,
            libro111, libro112, libro113, libro114, libro115, libro116, libro117, libro118, libro119, libro120,
            libro121, libro122, libro123, libro124, libro125, libro126, libro127, libro128, libro129, libro130,
            libro131, libro132, libro133, libro134, libro135, libro136, libro137, libro138, libro139, libro140,
            libro141, libro142, libro143, libro144, libro145, libro146, libro147, libro148, libro149, libro150,
            libro151, libro152, libro153, libro154, libro155, libro156, libro157, libro158, libro159, libro160,
            libro161, libro162, libro163, libro164, libro165, libro166, libro167, libro168, libro169, libro170,
            libro171, libro172, libro173, libro174, libro175, libro176, libro177, libro178, libro179, libro180,
            libro181, libro182, libro183, libro184, libro185, libro186, libro187, libro188, libro189, libro190,
            libro191, libro192, libro193, libro194, libro195, libro196, libro197, libro198, libro199, libro200,
            libro201, libro202, libro203, libro204, libro205, libro206, libro207, libro208, libro209, libro210,
            libro211, libro212, libro213, libro214, libro215, libro216, libro217, libro218, libro219, libro220,
            libro221, libro222, libro223, libro224, libro225, libro226, libro227, libro228, libro229, libro230,
            libro231, libro232, libro233, libro234, libro235, libro236, libro237, libro238, libro239, libro240,
            libro241, libro242, libro243, libro244, libro245, libro246, libro247, libro248, libro249, libro250,
            libro251, libro252, libro253, libro254, libro255, libro256, libro257, libro258, libro259, libro260,
            libro261, libro262, libro263, libro264, libro265, libro266, libro267, libro268, libro269, libro270,
            libro271, libro272, libro273, libro274, libro275, libro276, libro277, libro278, libro279, libro280,
            libro281, libro282, libro283, libro284, libro285, libro286, libro287, libro288, libro289, libro290,
            libro291, libro292, libro293, libro294, libro295, libro296, libro297, libro298, libro299, libro300,
            libro301, libro302, libro303, libro304, libro305, libro306, libro307, libro308, libro309, libro310,
            libro311, libro312, libro313, libro314, libro315, libro316, libro317, libro318, libro319, libro320,
            libro321, libro322, libro323, libro324, libro325, libro326, libro327, libro328, libro329, libro330,
            libro331, libro332, libro333, libro334, libro335, libro336, libro337, libro338, libro339, libro340,
            libro341, libro342, libro343, libro344, libro345, libro346, libro347, libro348, libro349, libro350,
            libro351, libro352, libro353, libro354, libro355, libro356, libro357, libro358, libro359, libro360,
            libro361, libro362, libro363, libro364
        )

        libroRepository.saveAll(libros)

        println("Base de datos inicializada correctamente")
    }
}