package ar.edu.unsam.phm.bootstrap

import ar.edu.unsam.phm.domain.*
import ar.edu.unsam.phm.repository.LibroRepository
import ar.edu.unsam.phm.repository.ReservaRepository
import ar.edu.unsam.phm.repository.UsuarioRepository
import jakarta.annotation.PostConstruct
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Component
import java.time.LocalDate

@Component
class DataInitializer(
    private val libroRepository: LibroRepository,
    private val usuarioRepository: UsuarioRepository,
    private val reservaRepository: ReservaRepository,
    private val passwordEncoder: PasswordEncoder
) {
    //Cambiar esto si se corren los test de integracion
    val TESTING: Boolean = false

    @PostConstruct
    fun init() {
        if (usuarioRepository.count() > 0 || TESTING) {
            println("Base de datos ya tiene datos, saltando inicialización")
            return
        }

        println("Inicializando base de datos con datos de prueba...")

        // ----------------------- USUARIOS ------------------------------------
        val ana = usuarioRepository.save(Usuario("Ana García", "Lectora ávida y coleccionista", "ana@example.com", "1123456789", "Buenos Aires", TipoUsuario.LECTOR_PUBLICADOR, 0, fotoPerfil = "https://i.pravatar.cc/150?img=32", fechaRegistro = LocalDate.of(2021, 3, 15), _password = "password123"))
        val carlos = usuarioRepository.save(Usuario("Carlos Méndez", "Fanático de la ciencia ficción", "carlos@example.com", "1134567890", "Rosario", TipoUsuario.LECTOR_PUBLICADOR, 0, fotoPerfil = "https://i.pravatar.cc/150?img=17", fechaRegistro = LocalDate.of(2022, 7, 29), _password = "contraseñasegura"))
        val laura = usuarioRepository.save(Usuario("Laura Romero", "Apasionada por los clásicos", "laura@example.com", "1145678901", "Córdoba", TipoUsuario.PUBLICADOR, 0, fotoPerfil = "https://i.pravatar.cc/150?img=21", fechaRegistro = LocalDate.of(2019, 11, 9), _password = "perritoslindos1"))
        val marcos = usuarioRepository.save(Usuario("Marcos Díaz", "Le gustan los libros de diseño", "marcos@example.com", "1156789012", "Mendoza", TipoUsuario.LECTOR_PUBLICADOR, 0, fotoPerfil = "https://i.pravatar.cc/150?img=12", fechaRegistro = LocalDate.of(2024, 2, 21), _password = "muchalucha"))
        val sofia = usuarioRepository.save(Usuario("Sofía Torres", "Lectora de romance y drama", "sofia@example.com", "1167890123", "La Plata", TipoUsuario.LECTOR, 0, fotoPerfil = "https://i.pravatar.cc/150?img=24", _password = "123456789"))
        val pablo = usuarioRepository.save(Usuario("Pablo Fernández", "Coleccionista de literatura clásica", "pablo@example.com", "1178901234", "San Martín", TipoUsuario.LECTOR_PUBLICADOR, 0, fotoPerfil = null, _password = "hacker123"))

        // Nuevos usuarios
        val yuki = usuarioRepository.save(Usuario("PepitaAA", "Otaku empedernida, fan de light novels y anime", "yuki@example.com", "1189012345", "Buenos Aires", TipoUsuario.LECTOR_PUBLICADOR, 0, fotoPerfil = "https://i.pravatar.cc/150?img=45", fechaRegistro = LocalDate.of(2020, 5, 12), _password = "kawaii123"))
        val diego = usuarioRepository.save(Usuario("Diego Morales", "Lector de fantasía épica y saga de hielo y fuego", "diego@example.com", "1190123456", "Tucumán", TipoUsuario.LECTOR_PUBLICADOR, 0, fotoPerfil = "https://i.pravatar.cc/150?img=14", fechaRegistro = LocalDate.of(2018, 9, 3), _password = "winter123"))
        val marina = usuarioRepository.save(Usuario("Marina Sánchez", "Filósofa aficionada, lectora de existencialismo", "marina@example.com", "1101234567", "Salta", TipoUsuario.LECTOR_PUBLICADOR, 0, fotoPerfil = "https://i.pravatar.cc/150?img=26", fechaRegistro = LocalDate.of(2023, 1, 18), _password = "filosofia"))
        val ricardo = usuarioRepository.save(Usuario("Ricardo Blanco", "Profesor de literatura, especialista en Kafka y Dostoievski", "ricardo@example.com", "1112345678", "Neuquén", TipoUsuario.PUBLICADOR, 0, fotoPerfil = "https://i.pravatar.cc/150?img=51", fechaRegistro = LocalDate.of(2017, 4, 7), _password = "literatura"))
        val lucia = usuarioRepository.save(Usuario("Lucía Vega", "Amante de los clásicos universales", "lucia@example.com", "1123456780", "Mar del Plata", TipoUsuario.LECTOR_PUBLICADOR, 0, fotoPerfil = "https://i.pravatar.cc/150?img=29", fechaRegistro = LocalDate.of(2021, 11, 22), _password = "clasicos"))
        val mateo = usuarioRepository.save(Usuario("Mateo Ruiz", "Fan del terror japonés y novelas visuales", "mateo@example.com", "1134567891", "Santa Fe", TipoUsuario.LECTOR, 0, fotoPerfil = "https://i.pravatar.cc/150?img=15", fechaRegistro = LocalDate.of(2022, 3, 30), _password = "horror123"))
        val valentina = usuarioRepository.save(Usuario("Valentina Ortiz", "Lectora de filosofía moderna y contemporánea", "valentina@example.com", "1145678902", "Corrientes", TipoUsuario.LECTOR_PUBLICADOR, 0, fotoPerfil = "https://i.pravatar.cc/150?img=47", fechaRegistro = LocalDate.of(2020, 8, 14), _password = "nietzsche"))
        val jorge = usuarioRepository.save(Usuario("Jorge Paz", "Coleccionista de primeras ediciones de Borges", "jorge@example.com", "1156789023", "Buenos Aires", TipoUsuario.LECTOR_PUBLICADOR, 0, fotoPerfil = "https://i.pravatar.cc/150?img=33", fechaRegistro = LocalDate.of(2016, 2, 9), _password = "aleph123"))

        // ----------------------- LIBROS COMUNES -----------------------------
        val libro1 = libroRepository.save(LibroComun("https://images.cdn2.buscalibre.com/fit-in/360x360/50/a6/50a6be83ca56322a70e2d07c4bcfed3e.jpg", "Dune", "Épica de ciencia ficción en Arrakis", Genero.CIENCIA_FICCION, "Frank Herbert", 688, "9780441172719", Idioma.INGLES, "Ace Books", LocalDate.of(1965, 8, 1), EstadoLibro.EXCELENTE, ana))
        val libro2 = libroRepository.save(LibroComun("https://th.bing.com/th/id/R.f1b4e91832c4615a43955f2d0f5d1795?rik=MW2%2bzNXYZBR9hw&riu=http%3a%2f%2fwww.bookerworm.com%2fimages%2f1984.jpg&ehk=l8MIFhiWt69hsoMix5qeAYOzlObLECDEUWhhsiywKk4%3d&risl=&pid=ImgRaw&r=0", "1984", "Distopía sobre vigilancia total", Genero.DRAMA, "George Orwell", 328, "9780451524935", Idioma.INGLES, "Signet Classics", LocalDate.of(1949, 6, 8), EstadoLibro.MUY_BUENO, ana))
        val libro3 = libroRepository.save(LibroComun("https://lahistoriadeldiablog.wordpress.com/wp-content/uploads/2015/08/fahrenheit-451.jpg", "Fahrenheit 451", "Sociedad donde queman libros", Genero.CIENCIA_FICCION, "Ray Bradbury", 249, "9781451673319", Idioma.INGLES, "Simon & Schuster", LocalDate.of(1953, 10, 19), EstadoLibro.BUENO, ana))
        val libro4 = libroRepository.save(LibroComun("https://images.cdn3.buscalibre.com/fit-in/360x360/82/a7/82a7badc78d25426ba3d419ef8685253.jpg", "El Hobbit", "Aventura en la Tierra Media", Genero.CIENCIA_FICCION, "J.R.R. Tolkien", 310, "9780345339683", Idioma.INGLES, "Allen & Unwin", LocalDate.of(1937, 9, 21), EstadoLibro.EXCELENTE, ana))
        val libro5 = libroRepository.save(LibroComun("https://www.animal.farm/wp-content/uploads/2018/04/Animal-Farm-Book-Cover-New-1.jpg", "Rebelión en la granja", "Sátira política donde los animales de una granja se rebelan contra los humanos", Genero.DRAMA, "George Orwell", 112, "9780451526342", Idioma.INGLES, "Secker & Warburg", LocalDate.of(1945, 8, 17), EstadoLibro.EXCELENTE, carlos))
        val libro6 = libroRepository.save(LibroComun("https://images.cdn2.buscalibre.com/fit-in/360x360/d2/87/d28753516bb9819d77a77a19431251fb.jpg", "El diseño de las cosas cotidianas", "Clásico sobre diseño centrado en el usuario", Genero.DISENO, "Don Norman", 368, "9780465050659", Idioma.INGLES, "Basic Books", LocalDate.of(2013, 11, 5), EstadoLibro.MUY_BUENO, marcos))
        val libro7 = libroRepository.save(LibroComun("https://upload.wikimedia.org/wikipedia/en/9/9b/LordOfTheFliesBookCover.jpg", "El señor de las moscas", "Un grupo de niños queda varado en una isla desierta y su sociedad comienza a desmoronarse", Genero.DRAMA, "William Golding", 224, "9780399501487", Idioma.INGLES, "Faber and Faber", LocalDate.of(1954, 9, 17), EstadoLibro.MUY_BUENO, laura))
        val libro8 = libroRepository.save(LibroComun("https://imagenes.leadersummaries.com/lsm/Entity/884338C8D3549F65ABF0302612AFF74E/DFE3BAFD4DB6DDFFB253EE8E9E00EDB7/88f2cec9-6181-4e17-90b9-09d755d5cf3f.jpg@300@490@75", "Los 7 hábitos de la gente altamente efectiva", "Libro de desarrollo personal sobre hábitos y liderazgo", Genero.AUTOAYUDA, "Stephen R. Covey", 381, "9781451639612", Idioma.ESPANOL, "Free Press", LocalDate.of(1989, 8, 15), EstadoLibro.BUENO, laura))
        val libro9 = libroRepository.save(LibroComun("https://m.media-amazon.com/images/S/compressed.photo.goodreads.com/books/1454413447i/18214329.jpg", "Noches Blancas y Nietochka Nezvanova", "Dos novelas tempranas de Dostoievski", Genero.DRAMA, "Fiódor Dostoievski", 320, "9788420674321", Idioma.ESPANOL, "Alianza", LocalDate.of(1848, 1, 1), EstadoLibro.MUY_BUENO, laura))


        val libro28 = libroRepository.save(LibroComun("https://i.imgur.com/6VzMAop.jpeg", "Bakemonogatari Parte 1", "Primera parte de Bakemonogatari, inicio de la serie", Genero.DRAMA, "Nisio Isin", 236, "9781941220986", Idioma.INGLES, "Kodansha", LocalDate.of(2006, 11, 1), EstadoLibro.EXCELENTE, yuki))
        val libro29 = libroRepository.save(LibroComun("https://i.imgur.com/QLWwcQ3.jpeg", "Bakemonogatari Parte 2", "Segunda parte de Bakemonogatari", Genero.DRAMA, "Nisio Isin", 228, "9781941220993", Idioma.INGLES, "Kodansha", LocalDate.of(2006, 12, 1), EstadoLibro.EXCELENTE, yuki))
        val libro30 = libroRepository.save(LibroComun("https://i.imgur.com/yPWai2e.jpeg", "Bakemonogatari Parte 3", "Tercera y última parte de Bakemonogatari", Genero.DRAMA, "Nisio Isin", 240, "9781941221006", Idioma.INGLES, "Kodansha", LocalDate.of(2007, 5, 1), EstadoLibro.EXCELENTE, yuki))
        val libro31 = libroRepository.save(LibroComun("https://i.imgur.com/4ijGFB1.jpeg", "Kizumonogatari", "Precuela de la serie, la historia de Araragi y Shinobu", Genero.DRAMA, "Nisio Isin", 320, "9781941220658", Idioma.INGLES, "Kodansha", LocalDate.of(2008, 5, 1), EstadoLibro.MUY_BUENO, yuki))
        val libro32 = libroRepository.save(LibroComun("https://i.imgur.com/1pVj0uV.jpeg", "Nisemonogatari Parte 1", "Primera parte con las hermanas Araragi", Genero.DRAMA, "Nisio Isin", 256, "9781941220825", Idioma.INGLES, "Kodansha", LocalDate.of(2008, 9, 1), EstadoLibro.MUY_BUENO, yuki))
        val libro33 = libroRepository.save(LibroComun("https://i.imgur.com/cIeLdaJ.jpeg", "Nisemonogatari Parte 2", "Segunda parte con Karen y Tsukihi", Genero.DRAMA, "Nisio Isin", 272, "9781941220832", Idioma.INGLES, "Kodansha", LocalDate.of(2008, 10, 1), EstadoLibro.MUY_BUENO, yuki))
        val libro34 = libroRepository.save(LibroComun("https://i.imgur.com/OhIKv8E.jpeg", "Nekomonogatari Black", "La historia del gato negro de Hanekawa", Genero.DRAMA, "Nisio Isin", 224, "9781941220849", Idioma.INGLES, "Kodansha", LocalDate.of(2010, 7, 1), EstadoLibro.BUENO, yuki))
        val libro35 = libroRepository.save(LibroComun("https://i.imgur.com/d4MrCrf.jpeg", "Nekomonogatari White", "La continuación de la historia de Hanekawa", Genero.DRAMA, "Nisio Isin", 240, "9781941220856", Idioma.INGLES, "Kodansha", LocalDate.of(2010, 8, 1), EstadoLibro.BUENO, yuki))
        val libro36 = libroRepository.save(LibroComun("https://i.imgur.com/MJgcGK9.jpeg", "Kabukimonogatari", "La historia de Mayoi Hachikuji", Genero.DRAMA, "Nisio Isin", 208, "9781941220863", Idioma.INGLES, "Kodansha", LocalDate.of(2010, 9, 1), EstadoLibro.BUENO, yuki))
        val libro37 = libroRepository.save(LibroComun("https://i.imgur.com/RdICZ56.jpeg", "Hanamonogatari", "La historia de Kanbaru Suruga", Genero.DRAMA, "Nisio Isin", 256, "9781941220870", Idioma.INGLES, "Kodansha", LocalDate.of(2010, 11, 1), EstadoLibro.EXCELENTE, yuki))
        val libro38 = libroRepository.save(LibroComun("https://i.imgur.com/ys8hVFa.jpeg", "Otorimonogatari", "La historia de Nadeko Sengoku", Genero.DRAMA, "Nisio Isin", 240, "9781941220887", Idioma.INGLES, "Kodansha", LocalDate.of(2010, 12, 1), EstadoLibro.EXCELENTE, yuki))
        val libro39 = libroRepository.save(LibroComun("https://i.imgur.com/IDgjN31.jpeg", "Onimonogatari", "La historia de Shinobu", Genero.DRAMA, "Nisio Isin", 224, "9781941220894", Idioma.INGLES, "Kodansha", LocalDate.of(2011, 1, 1), EstadoLibro.MUY_BUENO, yuki))
        val libro40 = libroRepository.save(LibroComun("https://i.imgur.com/t6XFwT1.jpeg", "Koimonogatari", "La historia de Kaiki y Nadeko", Genero.DRAMA, "Nisio Isin", 272, "9781941220900", Idioma.INGLES, "Kodansha", LocalDate.of(2011, 2, 1), EstadoLibro.MUY_BUENO, mateo))

        val libro41 = libroRepository.save(LibroComun("https://i.imgur.com/qVsFBl0.jpeg", "Juego de Tronos", "Primera entrega de Canción de Hielo y Fuego", Genero.CIENCIA_FICCION, "George R.R. Martin", 694, "9780553103540", Idioma.INGLES, "Bantam Books", LocalDate.of(1996, 8, 1), EstadoLibro.MUY_BUENO, diego))
        val libro42 = libroRepository.save(LibroComun("https://i.imgur.com/eRnCgrR.jpeg", "Choque de Reyes", "Segunda entrega de Canción de Hielo y Fuego", Genero.CIENCIA_FICCION, "George R.R. Martin", 768, "9780553108033", Idioma.INGLES, "Bantam Books", LocalDate.of(1998, 11, 16), EstadoLibro.MUY_BUENO, diego))
        val libro43 = libroRepository.save(LibroComun("https://i.imgur.com/6CAtTac.jpeg", "Tormenta de Espadas", "Tercera entrega de Canción de Hielo y Fuego", Genero.CIENCIA_FICCION, "George R.R. Martin", 973, "9780553106633", Idioma.INGLES, "Bantam Books", LocalDate.of(2000, 8, 8), EstadoLibro.BUENO, diego))
        val libro44 = libroRepository.save(LibroComun("https://i.imgur.com/0LoStNa.jpeg", "Festín de Cuervos", "Cuarta entrega de Canción de Hielo y Fuego", Genero.CIENCIA_FICCION, "George R.R. Martin", 753, "9780553801507", Idioma.INGLES, "Bantam Books", LocalDate.of(2005, 10, 17), EstadoLibro.BUENO, diego))
        val libro45 = libroRepository.save(LibroComun("https://i.pinimg.com/originals/38/1d/3c/381d3c8aac78c62f5a43b76a8e3490d5.jpg", "Danza de Dragones", "Quinta entrega de Canción de Hielo y Fuego", Genero.CIENCIA_FICCION, "George R.R. Martin", 1016, "9780553801477", Idioma.INGLES, "Bantam Books", LocalDate.of(2011, 7, 12), EstadoLibro.EXCELENTE, diego))

        val libro46 = libroRepository.save(LibroComun("https://emptyboundaries.wordpress.com/wp-content/uploads/2011/07/vol1-cover.jpg", "Kara no Kyoukai Vol.1", "Primera novela de la serie Garden of Sinners", Genero.DRAMA, "Kinoko Nasu", 280, "9784063721119", Idioma.INGLES, "Kodansha", LocalDate.of(1998, 12, 1), EstadoLibro.MUY_BUENO, mateo))
        val libro47 = libroRepository.save(LibroComun("https://emptyboundaries.wordpress.com/wp-content/uploads/2011/07/vol2-cover.jpg", "Kara no Kyoukai Vol.2", "Segunda novela de Garden of Sinners", Genero.DRAMA, "Kinoko Nasu", 256, "9784063721126", Idioma.INGLES, "Kodansha", LocalDate.of(1998, 12, 1), EstadoLibro.MUY_BUENO, mateo))
        val libro48 = libroRepository.save(LibroComun("https://emptyboundaries.wordpress.com/wp-content/uploads/2011/07/vol3-cover.jpg", "Kara no Kyoukai Vol.3", "Tercera novela de Garden of Sinners", Genero.DRAMA, "Kinoko Nasu", 240, "9784063721133", Idioma.INGLES, "Kodansha", LocalDate.of(1999, 2, 1), EstadoLibro.BUENO, mateo))

        val libro53 = libroRepository.save(LibroColeccionable("https://tse4.mm.bing.net/th/id/OIP.UGcNN1IFH9wd_lPhN4LVugHaLP?rs=1&pid=ImgDetMain&o=7&rm=3", "Ficciones", "Colección de cuentos fantásticos", Genero.LITERATURA, "Jorge Luis Borges", 174, "9788420633138", Idioma.ESPANOL, "Sur", LocalDate.of(1944, 1, 1), EstadoLibro.EXCELENTE, jorge))
        val libro54 = libroRepository.save(LibroColeccionable("https://th.bing.com/th/id/R.3ab446223aee4676665b80d678a746d1?rik=r62hEAJWtuOzow&pid=ImgRaw&r=0", "El Aleph", "Colección de cuentos incluyendo El Aleph", Genero.LITERATURA, "Jorge Luis Borges", 203, "9788420633121", Idioma.ESPANOL, "Losada", LocalDate.of(1949, 6, 1), EstadoLibro.EXCELENTE, jorge))
        val libro55 = libroRepository.save(LibroComun("https://ideasylibros.com/libros_covers/el-libro-de-arena.jpg", "El libro de arena", "Relatos fantásticos tardíos de Borges", Genero.LITERATURA, "Jorge Luis Borges", 180, "9788420633145", Idioma.ESPANOL, "Emecé", LocalDate.of(1975, 8, 1), EstadoLibro.MUY_BUENO, jorge))
        val libro56 = libroRepository.save(LibroComun("https://www.librosdemario.com/covers/01/07/84/cover.jpg", "Historia universal de la infamia", "Primeros relatos de Borges", Genero.LITERATURA, "Jorge Luis Borges", 156, "9788420633152", Idioma.ESPANOL, "Tor", LocalDate.of(1935, 1, 1), EstadoLibro.BUENO, jorge))
        val libro57 = libroRepository.save(LibroComun("https://tse4.mm.bing.net/th/id/OIP.fJHNLT_jpGdDEAgWtLw0qgHaLQ?rs=1&pid=ImgDetMain&o=7&rm=3", "El informe de Brodie", "Cuentos realistas de Borges", Genero.LITERATURA, "Jorge Luis Borges", 160, "9788420633169", Idioma.ESPANOL, "Emecé", LocalDate.of(1970, 8, 1), EstadoLibro.MUY_BUENO, jorge))
        val libro58 = libroRepository.save(LibroColeccionable("https://tse1.mm.bing.net/th/id/OIP.VIUOZeswxBjCt-0nEa2-vQAAAA?rs=1&pid=ImgDetMain&o=7&rm=3", "Borges oral", "Conferencias y textos orales", Genero.LITERATURA, "Jorge Luis Borges", 112, "9788420633176", Idioma.ESPANOL, "Emecé", LocalDate.of(1979, 1, 1), EstadoLibro.BUENO, jorge))

        val libro59 = libroRepository.save(LibroColeccionable("https://m.media-amazon.com/images/I/81ycYc9h+gL._SL1500_.jpg", "Crimen y Castigo", "Novela psicológica sobre un asesinato", Genero.DRAMA, "Fiódor Dostoievski", 671, "9780140449136", Idioma.ESPANOL, "The Russian Messenger", LocalDate.of(1866, 1, 1), EstadoLibro.MUY_BUENO, ricardo))
        val libro60 = libroRepository.save(LibroColeccionable("https://tse3.mm.bing.net/th/id/OIP.GG3B1vOtoiZLI8E4B1IG2QHaKQ?rs=1&pid=ImgDetMain&o=7&rm=3", "Los Hermanos Karamazov", "Obra maestra sobre familia, fe y moralidad", Genero.DRAMA, "Fiódor Dostoievski", 796, "9780140449242", Idioma.ESPANOL, "The Russian Messenger", LocalDate.of(1880, 1, 1), EstadoLibro.EXCELENTE, ricardo))
        val libro61 = libroRepository.save(LibroComun("https://images-na.ssl-images-amazon.com/images/I/51iAS76yk-L.jpg", "El Idiota", "Historia de un hombre genuinamente bueno", Genero.DRAMA, "Fiódor Dostoievski", 656, "9780140449013", Idioma.ESPANOL, "The Russian Messenger", LocalDate.of(1869, 1, 1), EstadoLibro.MUY_BUENO, ricardo))
        val libro62 = libroRepository.save(LibroComun("https://3.bp.blogspot.com/-M9eBkLzmoJs/WUUBfeyHSNI/AAAAAAABmzo/eHZk_C5xxbkYfPLN6F6KoFFwvlnESuIZgCLcBGAs/s1600/LOS%2BDEMONIOS%252C%2Bpor%2BFedor%2BDostoievski%2B%25281%2529.jpg", "Demonios", "Novela política sobre el nihilismo", Genero.DRAMA, "Fiódor Dostoievski", 768, "9780140449150", Idioma.ESPANOL, "The Russian Messenger", LocalDate.of(1872, 1, 1), EstadoLibro.BUENO, ricardo))
        val libro63 = libroRepository.save(LibroComun("https://imagessl9.casadellibro.com/a/l/t0/29/9788437620329.jpg", "Memorias del subsuelo", "Novela existencialista temprana", Genero.DRAMA, "Fiódor Dostoievski", 136, "9780679734529", Idioma.ESPANOL, "Epoch", LocalDate.of(1864, 1, 1), EstadoLibro.MUY_BUENO, ricardo))
        val libro64 = libroRepository.save(LibroComun("https://tse2.mm.bing.net/th/id/OIP.IqJNoE8a5EBof7qWESvISwHaLR?rs=1&pid=ImgDetMain&o=7&rm=3", "El Jugador", "Novela sobre la adicción al juego", Genero.DRAMA, "Fiódor Dostoievski", 212, "9780140449273", Idioma.ESPANOL, "The Russian Messenger", LocalDate.of(1867, 1, 1), EstadoLibro.BUENO, ricardo))

        val libro65 = libroRepository.save(LibroComun("https://www.tiposinfames.com/media/img/portadas/9791387833138.jpg", "La Metamorfosis", "Relato sobre un hombre convertido en insecto", Genero.DRAMA, "Franz Kafka", 88, "9780805209990", Idioma.ESPANOL, "Kurt Wolff Verlag", LocalDate.of(1915, 10, 1), EstadoLibro.EXCELENTE, ricardo))
        val libro66 = libroRepository.save(LibroComun("https://tse2.mm.bing.net/th/id/OIP.qVGIHk36Gm4j7LioQJygVwHaLt?rs=1&pid=ImgDetMain&o=7&rm=3", "El Proceso", "Novela sobre un arresto sin motivo", Genero.DRAMA, "Franz Kafka", 255, "9780805209990", Idioma.ESPANOL, "Verlag Die Schmiede", LocalDate.of(1925, 1, 1), EstadoLibro.MUY_BUENO, ricardo))
        val libro67 = libroRepository.save(LibroComun("https://tse4.mm.bing.net/th/id/OIP.QytlpRluhGjyg-9qCYSLlAHaLy?rs=1&pid=ImgDetMain&o=7&rm=3", "El Castillo", "Novela inconclusa sobre un agrimensor", Genero.DRAMA, "Franz Kafka", 352, "9780805211061", Idioma.ESPANOL, "Kurt Wolff Verlag", LocalDate.of(1926, 1, 1), EstadoLibro.MUY_BUENO, ricardo))
        val libro68 = libroRepository.save(LibroComun("https://tse2.mm.bing.net/th/id/OIP.2OPMDzGP-9q5FJBfRl2PUwHaLi?rs=1&pid=ImgDetMain&o=7&rm=3", "América", "Primera novela de Kafka", Genero.DRAMA, "Franz Kafka", 298, "9780805210644", Idioma.ESPANOL, "Kurt Wolff Verlag", LocalDate.of(1927, 1, 1), EstadoLibro.BUENO, ricardo))
        val libro69 = libroRepository.save(LibroComun("https://1.bp.blogspot.com/-9I3X2jBiEEA/WB3-8hG9vUI/AAAAAAAAAMw/27JBGpfsqiAP1_9gfN_e9ygJ1kfZBiKngCEw/s1600/9788420633527.jpg", "La Condena y otros relatos", "Colección de relatos breves", Genero.DRAMA, "Franz Kafka", 192, "9788420633183", Idioma.ESPANOL, "Varios", LocalDate.of(1913, 1, 1), EstadoLibro.BUENO, ricardo))

        val libro70 = libroRepository.save(LibroComun("https://www.gonvill.com.mx/imagenes/9788413/978841337020.JPG", "Así habló Zaratustra", "Obra filosófica sobre el superhombre", Genero.LITERATURA, "Friedrich Nietzsche", 352, "9780140441185", Idioma.ESPANOL, "Ernst Schmeitzner", LocalDate.of(1883, 1, 1), EstadoLibro.MUY_BUENO, valentina))
        val libro71 = libroRepository.save(LibroComun("https://1.bp.blogspot.com/-X9HYGr7Tyro/V8jfyE09pDI/AAAAAAAAAvs/iYvqZeTfwMYXN5IMVRK9giLcgUaXqyOTACLcB/s1600/mas-alla-del-bien-y-del-mal-friedrich-nietzsche-4095-MLA125399587_7610-F.jpg", "Más allá del bien y del mal", "Crítica a la moral tradicional", Genero.LITERATURA, "Friedrich Nietzsche", 272, "9780679724650", Idioma.ESPANOL, "C. G. Naumann", LocalDate.of(1886, 1, 1), EstadoLibro.MUY_BUENO, valentina))
        val libro72 = libroRepository.save(LibroComun("https://pendulo.com/imagenes_grandes/9786071/978607143241.GIF", "El nacimiento de la tragedia", "Análisis de la cultura griega", Genero.LITERATURA, "Friedrich Nietzsche", 160, "9780679724629", Idioma.ESPANOL, "E. W. Fritzsch", LocalDate.of(1872, 1, 1), EstadoLibro.BUENO, valentina))
        val libro73 = libroRepository.save(LibroComun("https://mestasediciones.com/wp-content/uploads/2021/04/9788417782726-C130-genealogia-de-la-moral-friedrich-nietzsche.jpg", "La genealogía de la moral", "Ensayo sobre el origen de los valores", Genero.LITERATURA, "Friedrich Nietzsche", 208, "9780679724629", Idioma.ESPANOL, "C. G. Naumann", LocalDate.of(1887, 1, 1), EstadoLibro.MUY_BUENO, valentina))
        val libro74 = libroRepository.save(LibroComun("https://images.cdn2.buscalibre.com/fit-in/360x360/60/12/6012b414ad2c2f65426dc60edc76b9d5.jpg", "El Anticristo", "Crítica al cristianismo", Genero.LITERATURA, "Friedrich Nietzsche", 96, "9780140449136", Idioma.ESPANOL, "Póstumo", LocalDate.of(1895, 1, 1), EstadoLibro.BUENO, valentina))

        val libro75 = libroRepository.save(LibroComun("https://m.media-amazon.com/images/I/91VVOg3eq6L._SL1500_.jpg", "El mundo como voluntad y representación", "Obra principal de Schopenhauer", Genero.LITERATURA, "Arthur Schopenhauer", 534, "9780486217611", Idioma.ESPANOL, "F. A. Brockhaus", LocalDate.of(1818, 12, 1), EstadoLibro.MUY_BUENO, marina))
        val libro76 = libroRepository.save(LibroComun("https://global-uploads.webflow.com/6034d7d1f3e0f52c50b2adee/625452c80e2a9fdcc10c4953_615ff701b559ce3deb937887_9788418395215_alta-p-800.jpeg", "El arte de tener razón", "Dialéctica erística en 38 estratagemas", Genero.LITERATURA, "Arthur Schopenhauer", 128, "9788420633190", Idioma.ESPANOL, "Póstumo", LocalDate.of(1864, 1, 1), EstadoLibro.BUENO, marina))
        val libro77 = libroRepository.save(LibroComun("https://tse2.mm.bing.net/th/id/OIP.7OR46pThVevDrNac2UFXbwAAAA?rs=1&pid=ImgDetMain&o=7&rm=3", "Parerga y Paralipómena", "Ensayos filosóficos diversos", Genero.LITERATURA, "Arthur Schopenhauer", 672, "9788420633206", Idioma.ESPANOL, "A. W. Hayn", LocalDate.of(1851, 1, 1), EstadoLibro.MUY_BUENO, marina))

        val libro78 = libroRepository.save(LibroComun("https://prodimage.images-bn.com/pimages/9781614278030_p0_v2_s600x595.jpg", "Tractatus Logico-Philosophicus", "Obra temprana sobre lógica y lenguaje", Genero.LITERATURA, "Ludwig Wittgenstein", 108, "9780415254083", Idioma.ESPANOL, "Routledge & Kegan Paul", LocalDate.of(1921, 1, 1), EstadoLibro.EXCELENTE, marina))
        val libro79 = libroRepository.save(LibroComun("https://tse1.mm.bing.net/th/id/OIP.Uj8Aml6yZktDdD_MaP-yfwHaKe?w=595&h=842&rs=1&pid=ImgDetMain&o=7&rm=3", "Investigaciones filosóficas", "Obra tardía sobre filosofía del lenguaje", Genero.LITERATURA, "Ludwig Wittgenstein", 464, "9780631231271", Idioma.ESPANOL, "Blackwell", LocalDate.of(1953, 1, 1), EstadoLibro.MUY_BUENO, marina))

        val libro80 = libroRepository.save(LibroColeccionable("https://mestasediciones.com/storage/2020/06/C1-Alicia-en-el-pais-de-las-maravillas.jpg", "Alicia en el País de las Maravillas", "Fantasía infantil clásica", Genero.LITERATURA, "Lewis Carroll", 192, "9780141439761", Idioma.INGLES, "Macmillan", LocalDate.of(1865, 11, 26), EstadoLibro.EXCELENTE, lucia))
        val libro81 = libroRepository.save(LibroColeccionable("https://images-na.ssl-images-amazon.com/images/S/compressed.photo.goodreads.com/books/1674320960i/82888222.jpg", "Ulises", "Obra maestra del modernismo", Genero.LITERATURA, "James Joyce", 732, "9780679722762", Idioma.INGLES, "Sylvia Beach", LocalDate.of(1922, 2, 2), EstadoLibro.MUY_BUENO, lucia))
        val libro82 = libroRepository.save(LibroComun("https://tse4.mm.bing.net/th/id/OIP.8IZWTtQ4JDVAOS-law87JAAAAA?rs=1&pid=ImgDetMain&o=7&rm=3", "Moby Dick", "Épica sobre la caza de la ballena blanca", Genero.LITERATURA, "Herman Melville", 624, "9780142437247", Idioma.INGLES, "Harper & Brothers", LocalDate.of(1851, 10, 18), EstadoLibro.BUENO, lucia))
        val libro83 = libroRepository.save(LibroComun("https://tse4.mm.bing.net/th/id/OIP.zdEzJ8NJ5HECciKcoVy3WAHaLQ?w=1316&h=2000&rs=1&pid=ImgDetMain&o=7&rm=3", "Orgullo y Prejuicio", "Clásico romance inglés", Genero.ROMANCE, "Jane Austen", 432, "9780141439518", Idioma.INGLES, "Penguin Classics", LocalDate.of(1813, 1, 28), EstadoLibro.BUENO, lucia))
        val libro84 = libroRepository.save(LibroColeccionable("https://th.bing.com/th/id/R.654c79a0d1c7bae49bd7677beff65f88?rik=Iqw%2fVte%2bwhb5Ow&pid=ImgRaw&r=0", "El retrato de Dorian Gray", "Novela gótica sobre belleza y corrupción", Genero.DRAMA, "Oscar Wilde", 254, "9780141439570", Idioma.INGLES, "Lippincott's Monthly Magazine", LocalDate.of(1890, 7, 1), EstadoLibro.EXCELENTE, lucia))
        val libro85 = libroRepository.save(LibroComun("https://www.otroangulo.info/fabricaweb/wp-content/uploads/Frankenstein-6.jpg", "Frankenstein", "Historia del moderno Prometeo", Genero.CIENCIA_FICCION, "Mary Shelley", 280, "9780141439471", Idioma.INGLES, "Lackington, Hughes", LocalDate.of(1818, 1, 1), EstadoLibro.MUY_BUENO, lucia))
        val libro86 = libroRepository.save(LibroComun("https://m.media-amazon.com/images/I/617OArwKDAL._AC_UF1000,1000_QL80_.jpg", "Drácula", "Novela gótica de vampiros", Genero.DRAMA, "Bram Stoker", 418, "9780141439846", Idioma.INGLES, "Archibald Constable", LocalDate.of(1897, 5, 26), EstadoLibro.BUENO, lucia))
        val libro87 = libroRepository.save(LibroColeccionable("https://tse4.mm.bing.net/th/id/OIP.EWGpKoMyRMNxasikxpQK-wHaLn?rs=1&pid=ImgDetMain&o=7&rm=3", "Cumbres Borrascosas", "Romance trágico en los páramos", Genero.ROMANCE, "Emily Brontë", 416, "9780141439556", Idioma.INGLES, "Thomas Cautley Newby", LocalDate.of(1847, 12, 1), EstadoLibro.MUY_BUENO, lucia))
        val libro88 = libroRepository.save(LibroComun("https://cdn2.penguin.com.au/covers/original/9780141441146.jpg", "Jane Eyre", "Historia de una institutriz independiente", Genero.ROMANCE, "Charlotte Brontë", 532, "9780141441146", Idioma.INGLES, "Smith, Elder & Co.", LocalDate.of(1847, 10, 16), EstadoLibro.BUENO, lucia))
        val libro89 = libroRepository.save(LibroComun("https://tse3.mm.bing.net/th/id/OIP.NZXyiMwBJWxirsiJxXFinwHaLy?rs=1&pid=ImgDetMain&o=7&rm=3", "El Gran Gatsby", "Crítica al sueño americano en los años 20", Genero.DRAMA, "F. Scott Fitzgerald", 180, "9780141182636", Idioma.INGLES, "Charles Scribner's Sons", LocalDate.of(1925, 4, 10), EstadoLibro.EXCELENTE, lucia))
        val libro90 = libroRepository.save(LibroComun("https://4.bp.blogspot.com/-HHhM6QQ135I/V0NJyac7eMI/AAAAAAAABd8/_EWyt9zag7A1xuVmPu3MbEtrh2D_10fdQCLcB/s1600/9780718076375_6cb73-853x1280.jpg", "Matar un ruiseñor", "Novela sobre racismo en el sur de EE.UU.", Genero.DRAMA, "Harper Lee", 324, "9780061120084", Idioma.INGLES, "J. B. Lippincott & Co.", LocalDate.of(1960, 7, 11), EstadoLibro.MUY_BUENO, lucia))
        val libro91 = libroRepository.save(LibroComun("https://tse2.mm.bing.net/th/id/OIP.-TSAC2x7cxZIQXTfNfla3wHaLQ?w=987&h=1500&rs=1&pid=ImgDetMain&o=7&rm=3", "Un Mundo Feliz", "Una sociedad perfecta basada en control, placer y conformismo, donde la libertad y la individualidad han sido sacrificadas.", Genero.DRAMA, "Aldous Huxley", 328, "9780060850524", Idioma.INGLES, "Signet Classics", LocalDate.of(1932, 6, 8), EstadoLibro.MUY_BUENO, ana))


        // ----------------------- LIBROS CON DEDICATORIA ----------------------
        val libro10 = libroRepository.save(LibroConDedicatoria("https://acdn-us.mitiendanube.com/stores/004/088/117/products/577666-1905950e1b6372b15917273704306206-1024-1024.webp", "Orgullo y Prejuicio", "Clásico romance inglés", Genero.ROMANCE, "Jane Austen", 432, "9780141439518", Idioma.INGLES, "Penguin Classics", LocalDate.of(1813, 1, 28), EstadoLibro.BUENO, laura))
        val libro11 = libroRepository.save(LibroConDedicatoria("https://images.cdn1.buscalibre.com/fit-in/360x360/0b/3b/0b3b5778165bc3dad053eac37ee0ebb7.jpg", "La tregua", "Historia íntima en Montevideo", Genero.ROMANCE, "Mario Benedetti", 240, "9788420422145", Idioma.ESPANOL, "Alianza", LocalDate.of(1960, 1, 1), EstadoLibro.BUENO, pablo))
        val libro12 = libroRepository.save(LibroConDedicatoria("https://images.cdn1.buscalibre.com/fit-in/360x360/75/1a/751a104ecc4eb34bf44886a31af7fa9d.jpg", "Eso", "Novela de terror sobre un ente", Genero.DRAMA, "Stephen King", 1138, "9781501142970", Idioma.INGLES, "Viking Press", LocalDate.of(1986, 9, 15), EstadoLibro.MUY_BUENO, marcos))
        val libro13 = libroRepository.save(LibroConDedicatoria("https://images.cdn3.buscalibre.com/fit-in/360x360/61/8d/618d227e8967274cd9589a549adff52d.jpg", "Cien años de soledad", "Historia de la familia Buendía", Genero.DRAMA, "Gabriel García Márquez", 417, "9780307474728", Idioma.ESPANOL, "Sudamericana", LocalDate.of(1967, 5, 30), EstadoLibro.MUY_BUENO, carlos))
        val libro14 = libroRepository.save(LibroConDedicatoria("https://acdn-us.mitiendanube.com/stores/003/425/766/products/fuci-31719789500443159-df5c878a569652862817708557450572-1024-1024.webp", "El extranjero", "Novela existencialista", Genero.DRAMA, "Albert Camus", 184, "9782070360024", Idioma.FRANCES, "Gallimard", LocalDate.of(1942, 5, 1), EstadoLibro.MALO, carlos))
        val libro15 = libroRepository.save(LibroConDedicatoria("https://images.cdn2.buscalibre.com/fit-in/360x360/cc/1c/cc1c0a5d441173fbeeb188e41f7af9f8.jpg", "Todos los mañanas", "Relato de evolución especulativa", Genero.CIENCIA_FICCION, "C. M. Kosemen", 111, "9789750013904", Idioma.INGLES, "Self-published", LocalDate.of(2006, 1, 1), EstadoLibro.BUENO, carlos))
        val libro16 = libroRepository.save(LibroConDedicatoria("https://pdlibrosarg.cdnstatics2.com/usuaris/libros/thumbs/ded31e21-aa2a-40e2-b35b-cd9c85b793da/d_1200_1200/383561_portada_el-alquimista_paulo-coelho_201612191218.webp", "El alquimista", "Novela espiritual", Genero.AUTOAYUDA, "Paulo Coelho", 208, "9780061122415", Idioma.PORTUGUES, "HarperCollins", LocalDate.of(1988, 1, 1), EstadoLibro.BUENO, carlos))
        val libro17 = libroRepository.save(LibroConDedicatoria("https://www.penguinlibros.com/ar/2666682-thickbox_default/meridiano-de-sangre.jpg", "Meridiano de sangre", "Violenta novela del oeste", Genero.DRAMA, "Cormac McCarthy", 337, "9780679728757", Idioma.INGLES, "Random House", LocalDate.of(1985, 4, 28), EstadoLibro.BUENO, ana))
        val libro18 = libroRepository.save(LibroConDedicatoria("https://images.cdn3.buscalibre.com/fit-in/360x360/46/85/4685286dbc1ec2013245afe1d537acfb.jpg", "Ficciones", "Colección de cuentos fantásticos", Genero.LITERATURA, "Jorge Luis Borges", 174, "9788420633138", Idioma.ESPANOL, "Sur", LocalDate.of(1944, 1, 1), EstadoLibro.EXCELENTE, ana))

        // ----------------------- LIBROS COLECCIONABLES -----------------------
        val libro19 = libroRepository.save(LibroColeccionable("https://images.cdn2.buscalibre.com/fit-in/360x360/3f/5f/3f5ff08715043ce997f5791db8b30e95.jpg", "Herbert West–Reanimador", "Relato de terror", Genero.CIENCIA_FICCION, "H. P. Lovecraft", 120, "9788498009231", Idioma.INGLES, "Home Brew Press", LocalDate.of(1922, 2, 1), EstadoLibro.EXCELENTE, pablo))
        val libro20 = libroRepository.save(LibroColeccionable("https://www.elejandria.com/covers/Don_Quijote_de_la_Mancha-Cervantes_Miguel-md.png", "Don Quijote de la Mancha", "Aventuras del caballero", Genero.LITERATURA, "Miguel de Cervantes", 863, "9780060934347", Idioma.ESPANOL, "Harper", LocalDate.of(1605, 1, 16), EstadoLibro.REGULAR, pablo))
        val libro21 = libroRepository.save(LibroColeccionable("https://www.loqueleo.com/do/uploads/2021/08/resized/800_portada-la-odisea.jpg", "La Odisea", "Viaje de Ulises", Genero.LITERATURA, "Homero", 500, "9780140268867", Idioma.INGLES, "Blackie Books", LocalDate.of(-800, 1, 1), EstadoLibro.BUENO, pablo))
        val libro22 = libroRepository.save(LibroColeccionable("https://www.elejandria.com/covers/La_Iliada-Homero-md.png", "La Ilíada", "Guerra de Troya", Genero.LITERATURA, "Homero", 540, "9780140275360", Idioma.INGLES, "Penguin Classics", LocalDate.of(-750, 1, 1), EstadoLibro.BUENO, pablo))
        val libro23 = libroRepository.save(LibroColeccionable("https://www.elejandria.com/covers/Los_Miserables-Hugo_Victor-md.png", "Los Miserables", "Historia social francesa", Genero.DRAMA, "Victor Hugo", 1232, "9780451419439", Idioma.FRANCES, "A. Lacroix", LocalDate.of(1862, 1, 1), EstadoLibro.REGULAR, pablo))
        val libro24 = libroRepository.save(LibroColeccionable("https://m.media-amazon.com/images/I/41R6ZuZOvDL._SY445_SX342_QL70_FMwebp_.jpg", "Cuando las Gaviotas Lloran", "Novela de misterio", Genero.DRAMA, "Ryukishi07", 1200, "9784861821912", Idioma.PORTUGUES, "Alchemist", LocalDate.of(2007, 8, 17), EstadoLibro.EXCELENTE, pablo))
        val libro25 = libroRepository.save(LibroColeccionable("https://images.cdn2.buscalibre.com/fit-in/360x360/f8/24/f824e7c4b1f395640405b337467ce138.jpg", "No me hagas pensar", "Libro de usabilidad", Genero.DISENO, "Steve Krug", 216, "9780321965516", Idioma.INGLES, "New Riders", LocalDate.of(2013, 1, 1), EstadoLibro.MALO, marcos))
        val libro26 = libroRepository.save(LibroColeccionable("https://images.cdn2.buscalibre.com/fit-in/360x360/da/1b/da1b2246341aab20f0eb22c52cba3a29.jpg", "Pensar con tipos", "Guía de tipografía", Genero.DISENO, "Ellen Lupton", 224, "9781568989693", Idioma.INGLES, "Princeton Architectural Press", LocalDate.of(2010, 6, 1), EstadoLibro.BUENO, marcos))
        val libro27 = libroRepository.save(LibroColeccionable("https://blogger.googleusercontent.com/img/b/R29vZ2xl/AVvXsEh7ZHPtvzGtZWcHFR3Ub9bWVfgSAuBdFQ0dOY_R6vCvB99IB0KXxwseXRQk5vXu7S4lTR75mMfZlibmosQlsMZ5uxSeew8bEfZfNy1-5i_Yy4l3K1ACsQwFzTMCX9vFyGugk44h4oqct2A/s1600/Cover.jpg", "No tengo boca y debo gritar", "Relato de sci-fi oscuro", Genero.CIENCIA_FICCION, "Harlan Ellison", 11, "9781491515846", Idioma.INGLES, "Open Road Media", LocalDate.of(1967, 3, 1), EstadoLibro.MUY_BUENO, ana))

        // ----------------------- RESERVAS -----------------------
        // Reservas originales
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

        // Reservas de Yuki (fan de Monogatari y anime)
        val reserva30 = reservaRepository.save(Reserva(yuki, libro28, LocalDate.now().minusDays(45), LocalDate.now().minusDays(40)))
        val reserva31 = reservaRepository.save(Reserva(yuki, libro29, LocalDate.now().minusDays(38), LocalDate.now().minusDays(33)))
        val reserva32 = reservaRepository.save(Reserva(yuki, libro30, LocalDate.now().minusDays(31), LocalDate.now().minusDays(26)))
        val reserva33 = reservaRepository.save(Reserva(yuki, libro31, LocalDate.now().minusDays(24), LocalDate.now().minusDays(19)))
        val reserva34 = reservaRepository.save(Reserva(yuki, libro32, LocalDate.now().minusDays(17), LocalDate.now().minusDays(12)))
        val reserva35 = reservaRepository.save(Reserva(yuki, libro33, LocalDate.now().minusDays(10), LocalDate.now().minusDays(5)))
        val reserva36 = reservaRepository.save(Reserva(yuki, libro34, LocalDate.now().minusDays(3), LocalDate.now().plusDays(2)))

        // Reservas de Diego (fan de ASOIAF)
        val reserva37 = reservaRepository.save(Reserva(diego, libro41, LocalDate.now().minusDays(100), LocalDate.now().minusDays(95)))
        val reserva38 = reservaRepository.save(Reserva(diego, libro42, LocalDate.now().minusDays(88), LocalDate.now().minusDays(83)))
        val reserva39 = reservaRepository.save(Reserva(diego, libro43, LocalDate.now().minusDays(76), LocalDate.now().minusDays(71)))
        val reserva40 = reservaRepository.save(Reserva(diego, libro44, LocalDate.now().minusDays(64), LocalDate.now().minusDays(59)))
        val reserva41 = reservaRepository.save(Reserva(diego, libro45, LocalDate.now().minusDays(52), LocalDate.now().minusDays(47)))
        val reserva42 = reservaRepository.save(Reserva(diego, libro4, LocalDate.now().minusDays(40), LocalDate.now().minusDays(35)))
        val reserva43 = reservaRepository.save(Reserva(diego, libro1, LocalDate.now().minusDays(28), LocalDate.now().minusDays(23)))

        // Reservas de Marina (filósofa)
        val reserva44 = reservaRepository.save(Reserva(marina, libro70, LocalDate.now().minusDays(55), LocalDate.now().minusDays(50)))
        val reserva45 = reservaRepository.save(Reserva(marina, libro71, LocalDate.now().minusDays(48), LocalDate.now().minusDays(43)))
        val reserva46 = reservaRepository.save(Reserva(marina, libro75, LocalDate.now().minusDays(36), LocalDate.now().minusDays(31)))
        val reserva47 = reservaRepository.save(Reserva(marina, libro78, LocalDate.now().minusDays(24), LocalDate.now().minusDays(19)))
        val reserva48 = reservaRepository.save(Reserva(marina, libro79, LocalDate.now().minusDays(12), LocalDate.now().minusDays(7)))
        val reserva49 = reservaRepository.save(Reserva(marina, libro14, LocalDate.now().minusDays(5), LocalDate.now()))

        // Reservas de Ricardo (profesor de literatura)
        val reserva50 = reservaRepository.save(Reserva(ricardo, libro59, LocalDate.now().minusDays(80), LocalDate.now().minusDays(75)))
        val reserva51 = reservaRepository.save(Reserva(ricardo, libro60, LocalDate.now().minusDays(68), LocalDate.now().minusDays(63)))
        val reserva52 = reservaRepository.save(Reserva(ricardo, libro61, LocalDate.now().minusDays(56), LocalDate.now().minusDays(51)))
        val reserva53 = reservaRepository.save(Reserva(ricardo, libro65, LocalDate.now().minusDays(44), LocalDate.now().minusDays(39)))
        val reserva54 = reservaRepository.save(Reserva(ricardo, libro66, LocalDate.now().minusDays(32), LocalDate.now().minusDays(27)))
        val reserva55 = reservaRepository.save(Reserva(ricardo, libro67, LocalDate.now().minusDays(20), LocalDate.now().minusDays(15)))
        val reserva56 = reservaRepository.save(Reserva(ricardo, libro9, LocalDate.now().minusDays(8), LocalDate.now().minusDays(3)))

        // Reservas de Lucía (clásicos universales)
        val reserva57 = reservaRepository.save(Reserva(lucia, libro80, LocalDate.now().minusDays(90), LocalDate.now().minusDays(85)))
        val reserva58 = reservaRepository.save(Reserva(lucia, libro81, LocalDate.now().minusDays(78), LocalDate.now().minusDays(73)))
        val reserva59 = reservaRepository.save(Reserva(lucia, libro82, LocalDate.now().minusDays(66), LocalDate.now().minusDays(61)))
        val reserva60 = reservaRepository.save(Reserva(lucia, libro84, LocalDate.now().minusDays(54), LocalDate.now().minusDays(49)))
        val reserva61 = reservaRepository.save(Reserva(lucia, libro85, LocalDate.now().minusDays(42), LocalDate.now().minusDays(37)))
        val reserva62 = reservaRepository.save(Reserva(lucia, libro86, LocalDate.now().minusDays(30), LocalDate.now().minusDays(25)))
        val reserva63 = reservaRepository.save(Reserva(lucia, libro89, LocalDate.now().minusDays(18), LocalDate.now().minusDays(13)))
        val reserva64 = reservaRepository.save(Reserva(lucia, libro90, LocalDate.now().minusDays(6), LocalDate.now().minusDays(1)))

        // Reservas de Mateo (terror japonés)
        val reserva65 = reservaRepository.save(Reserva(mateo, libro46, LocalDate.now().minusDays(70), LocalDate.now().minusDays(65)))
        val reserva66 = reservaRepository.save(Reserva(mateo, libro47, LocalDate.now().minusDays(58), LocalDate.now().minusDays(53)))
        val reserva67 = reservaRepository.save(Reserva(mateo, libro48, LocalDate.now().minusDays(46), LocalDate.now().minusDays(41)))


        // Reservas de Valentina (filosofía moderna)
        val reserva72 = reservaRepository.save(Reserva(valentina, libro72, LocalDate.now().minusDays(60), LocalDate.now().minusDays(55)))
        val reserva73 = reservaRepository.save(Reserva(valentina, libro73, LocalDate.now().minusDays(48), LocalDate.now().minusDays(43)))
        val reserva74 = reservaRepository.save(Reserva(valentina, libro74, LocalDate.now().minusDays(36), LocalDate.now().minusDays(31)))
        val reserva75 = reservaRepository.save(Reserva(valentina, libro76, LocalDate.now().minusDays(24), LocalDate.now().minusDays(19)))
        val reserva76 = reservaRepository.save(Reserva(valentina, libro77, LocalDate.now().minusDays(12), LocalDate.now().minusDays(7)))
        val reserva77 = reservaRepository.save(Reserva(valentina, libro70, LocalDate.now().minusDays(4), LocalDate.now().plusDays(1)))

        // Reservas de Jorge (coleccionista de Borges)
        val reserva78 = reservaRepository.save(Reserva(jorge, libro53, LocalDate.now().minusDays(120), LocalDate.now().minusDays(115)))
        val reserva79 = reservaRepository.save(Reserva(jorge, libro54, LocalDate.now().minusDays(108), LocalDate.now().minusDays(103)))
        val reserva80 = reservaRepository.save(Reserva(jorge, libro55, LocalDate.now().minusDays(96), LocalDate.now().minusDays(91)))
        val reserva81 = reservaRepository.save(Reserva(jorge, libro56, LocalDate.now().minusDays(84), LocalDate.now().minusDays(79)))
        val reserva82 = reservaRepository.save(Reserva(jorge, libro57, LocalDate.now().minusDays(72), LocalDate.now().minusDays(67)))
        val reserva83 = reservaRepository.save(Reserva(jorge, libro58, LocalDate.now().minusDays(60), LocalDate.now().minusDays(55)))
        val reserva84 = reservaRepository.save(Reserva(jorge, libro18, LocalDate.now().minusDays(48), LocalDate.now().minusDays(43)))
        val reserva85 = reservaRepository.save(Reserva(jorge, libro81, LocalDate.now().minusDays(36), LocalDate.now().minusDays(31)))

        // ----------------------- RESEÑAS -----------------------
        println("Agregando reseñas y recalculando ratings...")

        // Reseñas originales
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

        reserva30.agregarResenia(Resenia(5.0, "El inicio perfecto de mi serie favorita. Nisio Isin tiene una forma única de escribir diálogos que te atrapan. Hitagi es un personaje increíble.", LocalDate.now().minusDays(39), yuki))
        reserva31.agregarResenia(Resenia(5.0, "La segunda parte mejora aún más. El desarrollo de Mayoi y el humor absurdo están en su punto. No puedo parar de leer.", LocalDate.now().minusDays(32), yuki))
        reserva32.agregarResenia(Resenia(4.5, "Nadeko y Suruga son fascinantes. Cada arco aporta algo nuevo y profundiza en la mitología de los oddities. Simplemente brillante.", LocalDate.now().minusDays(25), yuki))
        reserva33.agregarResenia(Resenia(5.0, "Kizumonogatari es el corazón de toda la serie. Ver cómo Araragi conoció a Shinobu me dio una nueva perspectiva de todo. Oscuro y hermoso.", LocalDate.now().minusDays(18), yuki))
        reserva34.agregarResenia(Resenia(4.0, "Las hermanas Fire Sisters son geniales. Karen es pura energía. Aunque hay partes un poco raras, el desarrollo de personajes es top.", LocalDate.now().minusDays(11), yuki))
        reserva35.agregarResenia(Resenia(4.5, "Tsukihi es tan misteriosa. El climax con Kagenui fue épico. Nisio sabe cómo mantener el suspenso hasta el final.", LocalDate.now().minusDays(4), yuki))

        reserva37.agregarResenia(Resenia(5.0, "George R.R. Martin redefine la fantasía épica. Los Stark, los Lannister, el juego de poder... todo es perfecto. Me enganchó desde la primera página.", LocalDate.now().minusDays(94), ana))
        reserva38.agregarResenia(Resenia(5.0, "La complejidad política aumenta exponencialmente. Tyrion se convierte en mi personaje favorito. La Batalla del Aguasnegras es épica.", LocalDate.now().minusDays(82), diego))
        reserva39.agregarResenia(Resenia(5.0, "La Boda Roja me dejó en shock por días. GRRM no perdona a nadie. Es brutal, realista y adictivo. Obra maestra.", LocalDate.now().minusDays(70), diego))
        reserva40.agregarResenia(Resenia(4.0, "Un cambio de ritmo interesante. Brienne y Cersei tienen arcos fascinantes. Aunque extrañé a algunos POVs, sigue siendo genial.", LocalDate.now().minusDays(58), diego))
        reserva41.agregarResenia(Resenia(4.5, "El regreso de personajes que creía muertos. Jon en el Muro, Daenerys con sus dragones. Cada capítulo es oro puro.", LocalDate.now().minusDays(46), diego))
        reserva42.agregarResenia(Resenia(5.0, "Después de ASOIAF necesitaba más fantasía. Tolkien es el maestro original. El Hobbit es pura aventura y encanto.", LocalDate.now().minusDays(34), diego))

        reserva44.agregarResenia(Resenia(5.0, "Zaratustra es una montaña rusa filosófica. El concepto del superhombre me hizo replantear todo. Nietzsche es un genio provocador.", LocalDate.now().minusDays(49), marina))
        reserva45.agregarResenia(Resenia(4.5, "La crítica a la moral cristiana es devastadora pero necesaria. Nietzsche te obliga a pensar por ti mismo. Duro pero transformador.", LocalDate.now().minusDays(42), marina))
        reserva46.agregarResenia(Resenia(4.0, "Schopenhauer es pesimista pero honesto. La voluntad como esencia del mundo es una idea poderosa. Denso pero vale la pena.", LocalDate.now().minusDays(30), marina))
        reserva47.agregarResenia(Resenia(5.0, "El Tractatus es brillante en su concisión. Wittgenstein logra decir tanto con tan poco. Los límites del lenguaje son los límites de mi mundo.", LocalDate.now().minusDays(18), marina))
        reserva48.agregarResenia(Resenia(4.5, "Las Investigaciones marcan un giro radical. Los juegos de lenguaje cambiaron mi forma de entender la comunicación. Filosóficamente revolucionario.", LocalDate.now().minusDays(6), marina))

        reserva50.agregarResenia(Resenia(5.0, "Dostoievski penetra en la psicología humana como nadie. Raskolnikov es uno de los personajes más complejos de la literatura. Magistral.", LocalDate.now().minusDays(74), ricardo))
        reserva51.agregarResenia(Resenia(5.0, "Los Karamazov es la cumbre de Dostoievski. Fe, duda, parricidio, amor... todo está aquí. El Gran Inquisidor es una joya dentro de la joya.", LocalDate.now().minusDays(62), ricardo))
        reserva52.agregarResenia(Resenia(4.5, "El Príncipe Myshkin encarna la bondad pura en un mundo corrupto. El resultado es trágico y hermoso. Dostoievski nunca decepciona.", LocalDate.now().minusDays(50), ricardo))
        reserva53.agregarResenia(Resenia(5.0, "Kafka crea una sensación de absurdo y alienación inigualable. Gregor Samsa es todos nosotros. Breve pero devastador.", LocalDate.now().minusDays(38), ricardo))
        reserva54.agregarResenia(Resenia(4.5, "El Proceso es kafkiano en su máxima expresión. La burocracia como laberinto existencial. Josef K. es víctima de un sistema incomprensible.", LocalDate.now().minusDays(26), ricardo))
        reserva55.agregarResenia(Resenia(4.0, "El Castillo es enigmático hasta el final. K. busca algo que tal vez nunca existió. Kafka murió sin terminarlo, pero eso lo hace aún más kafkiano.", LocalDate.now().minusDays(14), ricardo))

        reserva57.agregarResenia(Resenia(5.0, "Alicia es fantasía pura y lógica absurda. Lewis Carroll juega con el lenguaje de forma magistral. Un clásico atemporal que nunca envejece.", LocalDate.now().minusDays(84), lucia))
        reserva58.agregarResenia(Resenia(5.0, "Joyce es desafiante pero gratificante. Ulises redefine lo que puede ser una novela. Cada lectura revela nuevas capas de significado.", LocalDate.now().minusDays(72), lucia))
        reserva59.agregarResenia(Resenia(4.5, "Moby Dick es épica y filosófica. Melville escribe sobre ballenas pero habla del alma humana. Ahab es obsesión personificada.", LocalDate.now().minusDays(60), lucia))
        reserva60.agregarResenia(Resenia(5.0, "Dorian Gray es oscuro y seductor. Wilde critica la superficialidad victoriana con una prosa brillante. El retrato como espejo del alma es genial.", LocalDate.now().minusDays(48), lucia))
        reserva61.agregarResenia(Resenia(4.0, "Frankenstein es más que terror, es ciencia ficción filosófica. Mary Shelley plantea preguntas sobre la creación y la responsabilidad que siguen vigentes.", LocalDate.now().minusDays(36), lucia))
        reserva62.agregarResenia(Resenia(4.5, "Drácula inventó el género. Stoker crea una atmósfera de terror que perdura. El formato epistolar añade realismo al horror.", LocalDate.now().minusDays(24), lucia))
        reserva63.agregarResenia(Resenia(5.0, "Gatsby es la crítica definitiva al sueño americano. Fitzgerald escribe con una prosa lírica que duele. Jay Gatsby es trágico y hermoso.", LocalDate.now().minusDays(12), lucia))

        reserva65.agregarResenia(Resenia(4.5, "Kara no Kyoukai es atmosférico y perturbador. Nasu crea un mundo de magia y misterio. Shiki es una protagonista fascinante.", LocalDate.now().minusDays(64), mateo))
        reserva66.agregarResenia(Resenia(4.0, "La segunda novela profundiza en los asesinatos. El estilo narrativo de Nasu es único, a veces confuso pero siempre intrigante.", LocalDate.now().minusDays(52), mateo))
        reserva67.agregarResenia(Resenia(4.5, "Oscuro y melancólico. La relación entre Shiki y Mikiya se desarrolla de forma hermosa y trágica.", LocalDate.now().minusDays(40), mateo))


        reserva72.agregarResenia(Resenia(4.5, "El nacimiento de la tragedia es denso pero revelador. Nietzsche analiza Apolo y Dionisio de forma brillante. Fundamental para entender su filosofía.", LocalDate.now().minusDays(54), valentina))
        reserva73.agregarResenia(Resenia(5.0, "La genealogía es devastadora. Nietzsche desnuda los orígenes de la moral con una precisión quirúrgica. Incómodo pero necesario.", LocalDate.now().minusDays(42), valentina))
        reserva74.agregarResenia(Resenia(4.0, "El Anticristo es provocador hasta el extremo. No es para todos, pero la crítica es coherente con su filosofía. Nietzsche sin filtros.", LocalDate.now().minusDays(30), valentina))
        reserva75.agregarResenia(Resenia(4.5, "Schopenhauer y su dialéctica erística son herramientas para entender debates. Cínico pero práctico. Te enseña a ganar discusiones.", LocalDate.now().minusDays(18), valentina))
        reserva76.agregarResenia(Resenia(4.0, "Parerga y Paralipómena es un cajón de sastre filosófico. Algunos ensayos brillan, otros son más densos. Schopenhauer en estado puro.", LocalDate.now().minusDays(6), valentina))

        reserva78.agregarResenia(Resenia(5.0, "Ficciones es la cumbre de Borges. Cada cuento es un universo. Tlön, Uqbar, Orbis Tertius me voló la cabeza. Genio absoluto.", LocalDate.now().minusDays(114), jorge))
        reserva79.agregarResenia(Resenia(5.0, "El Aleph es pura magia borgiana. El cuento titular es una experiencia metafísica. Borges juega con el infinito y lo hace parecer simple.", LocalDate.now().minusDays(102), jorge))
        reserva80.agregarResenia(Resenia(4.5, "El libro de arena mantiene la calidad. Borges más maduro pero igualmente genial. Los espejos y laberintos nunca pasan de moda.", LocalDate.now().minusDays(90), jorge))
        reserva81.agregarResenia(Resenia(4.0, "Historia universal de la infamia muestra a un Borges más joven. No tan refinado como Ficciones pero ya se ve el talento.", LocalDate.now().minusDays(78), jorge))
        reserva82.agregarResenia(Resenia(4.5, "El informe de Brodie es Borges haciendo realismo a su manera. Menos metafísica pero igual de profundo. Cuentos que parecen simples pero no lo son.", LocalDate.now().minusDays(66), jorge))
        reserva83.agregarResenia(Resenia(5.0, "Borges oral me permite escuchar su voz. Las conferencias son lúcidas y llenas de erudición. Como tener una charla con el maestro.", LocalDate.now().minusDays(54), jorge))
        reserva84.agregarResenia(Resenia(5.0, "Esta edición de Ficciones es una joya de coleccionista. Borges es atemporal y esta edición le hace justicia.", LocalDate.now().minusDays(42), jorge))

        reservaRepository.saveAll(listOf(
            reserva13, reserva3, reserva7, reserva14, reserva6, reserva16, reserva15,
            reserva24, reserva25, reserva26, reserva27, reserva28, reserva29,
            reserva30, reserva31, reserva32, reserva33, reserva34, reserva35,
            reserva37, reserva38, reserva39, reserva40, reserva41, reserva42,
            reserva44, reserva45, reserva46, reserva47, reserva48,
            reserva50, reserva51, reserva52, reserva53, reserva54, reserva55,
            reserva57, reserva58, reserva59, reserva60, reserva61, reserva62, reserva63,
            reserva65, reserva66, reserva67,
            reserva72, reserva73, reserva74, reserva75, reserva76,
            reserva78, reserva79, reserva80, reserva81, reserva82, reserva83, reserva84
        ))

        println("Recalculando ratings de libros con reseñas...")
        val librosConResenia = setOf(
            libro1, libro2, libro4, libro6, libro9, libro10, libro14, libro20, libro27,
            libro28, libro29, libro30, libro31, libro32, libro33,
            libro41, libro42, libro43, libro44, libro45,
            libro46, libro47, libro48,
            libro53, libro54, libro55, libro56, libro57, libro58, libro18,
            libro59, libro60, libro61, libro65, libro66, libro67,
            libro70, libro71, libro72, libro73, libro74, libro75, libro76, libro77,
            libro80, libro81, libro82, libro84, libro85, libro86, libro89
        )
        librosConResenia.forEach { libro ->
            val libroConReservas = libroRepository.findByIdAndActivoTrue(libro.id!!).orElseThrow()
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