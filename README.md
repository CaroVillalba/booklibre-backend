<div align="center">

<h1>📚 BookLibre</h1>

<h3>Backend · Programación con herramientas modernas</h3>

<p><i>Plataforma de préstamo de libros entre usuarios</i></p>

![Kotlin](https://img.shields.io/badge/kotlin-%237F52FF.svg?style=for-the-badge&logo=kotlin&logoColor=white)
![Spring](https://img.shields.io/badge/spring-%236DB33F.svg?style=for-the-badge&logo=spring&logoColor=white)
![JWT](https://img.shields.io/badge/JWT-black?style=for-the-badge&logo=JSON%20web%20tokens)
![GraphQL](https://img.shields.io/badge/-GraphQL-E10098?style=for-the-badge&logo=graphql&logoColor=white)
![Netflix DGS](https://img.shields.io/badge/Netflix_DGS-E50914?style=for-the-badge&logo=netflix&logoColor=white)

![PostgreSQL](https://img.shields.io/badge/postgres-%23316192.svg?style=for-the-badge&logo=postgresql&logoColor=white)
![MongoDB](https://img.shields.io/badge/MongoDB-%234ea94b.svg?style=for-the-badge&logo=mongodb&logoColor=white)
![Redis](https://img.shields.io/badge/redis-%23DD0031.svg?style=for-the-badge&logo=redis&logoColor=white)

![Gradle](https://img.shields.io/badge/Gradle-02303A.svg?style=for-the-badge&logo=Gradle&logoColor=white)
![Docker](https://img.shields.io/badge/docker-%230db7ed.svg?style=for-the-badge&logo=docker&logoColor=white)
![GitHub Actions](https://img.shields.io/badge/github%20actions-%232671E5.svg?style=for-the-badge&logo=githubactions&logoColor=white)
![Render](https://img.shields.io/badge/Render-%2346E3B7.svg?style=for-the-badge&logo=render&logoColor=white)

</div>

---

## Índice

* [Descripción del proyecto](#descripción-del-proyecto)
* [Funcionalidades](#funcionalidades)
* [Arquitectura y persistencia políglota](#arquitectura-y-persistencia-políglota)
  * [DER PostgreSQL](#der-de-postgresql)
  * [DER MongoDB](#der-de-mongodb)
  * [Estructuras en Redis](#estructuras-en-redis)
  * [UML](#diagrama-uml)
* [Tecnologías utilizadas](#tecnologías-utilizadas)
* [Requisitos para ejecutar el proyecto](#requisitos-para-ejecutar-el-proyecto)
* [Como correr el proyecto](#cómo-correr-el-proyecto)
* [Deploy](#deploy)
* [Apredizajes](#aprendizajes)
* [Equipo de trabajo](#equipo-de-trabajo)
 
## Descripción del proyecto

**BookLibre** es una aplicación de préstamo de libros entre usuarios. Cualquier usuario puede **subir libros** a la plataforma o **pedir prestados** los que otros publicaron. Este repositorio contiene el backend, desarrollado en **Kotlin con Spring Boot**.

El proyecto aplica **persistencia políglota**: cada tipo de dato se guarda en la base más adecuada según sus necesidades.

| Base de datos | Uso |
| --- | --- |
| **MongoDB** | Catálogo de libros |
| **Redis** | Ranking que se muestra en el inicio |
| **PostgreSQL** | Datos sensibles, como las transacciones de los préstamos |

Además, implementa **autenticación con JWT**, expone **APIs REST** para el consumo de servicios y **GraphQL** (con **Netflix DGS**) para un tablero de **KPIs**.

El proyecto fue **desplegado en Render**, tanto el backend como el frontend.

## Funcionalidades

* Registro e inicio de sesión de usuarios con JWT
* Publicación de libros en el catálogo
* Búsqueda y consulta del catálogo
* Solicitud y gestión de préstamos de libros
* Ranking de libros más populares en la pantalla de inicio
* Sección de usuario:
  * Modificación de los datos del perfil
  * Historial de libros prestados y adquiridos
* Tablero de KPIs mediante GraphQL

## Arquitectura y persistencia políglota

* **MongoDB** almacena el catálogo. Su modelo de documentos permite guardar libros con atributos variables y buscarlos con flexibilidad.
* **Redis** guarda el ranking del inicio. Al ser una base en memoria, permite leerlo rápido y actualizarlo con frecuencia.
* **PostgreSQL** guarda las transacciones de los préstamos. Al ser datos delicados, se necesita consistencia y garantías transaccionales (ACID).

## DER de PostgreSQL

Las tablas se generan automáticamente desde las entidades JPA (`ddl-auto: update`). Los libros viven en MongoDB, por eso las referencias a ellos son **lógicas**: se guarda el `ObjectId` del libro, sin clave foránea.

```mermaid
erDiagram
    USUARIOS ||--o{ RESERVA : "lector"
    USUARIOS ||--o{ RESENIA : "autor"
    USUARIOS ||..o{ RESERVA : "dueño del libro (lógica)"
    RESERVA |o--o| RESENIA : "tiene"
    LIBROS_ESTADO ||..o{ RESERVA : "mongo_id = libro_id (lógica)"

    USUARIOS {
        bigint id PK
        string nombre
        string descripcion
        string email UK
        string celular
        string ciudad
        string tipo_usuario "LECTOR, PUBLICADOR o LECTOR_PUBLICADOR"
        int biblio_karmas
        string foto_perfil
        date fecha_registro
        string password "hash BCrypt"
    }

    RESERVA {
        bigint id PK
        bigint lector_id FK
        bytea libro_id "ObjectId del libro en MongoDB"
        date fecha_desde
        date fecha_hasta
        string titulo_libro
        string autor_libro
        string img_url_libro
        string tipo_libro
        bigint duenio_id "referencia lógica a USUARIOS"
        string duenio_nombre
        int bibliokarmas_calculados
        datetime fecha_agregado
        bigint resenia_id FK
    }

    RESENIA {
        bigint id PK
        double rating
        string texto
        date fecha
        bigint autor_id FK
        string calculated_usuario_nombre
    }

    REFRESH_TOKENS {
        bigint id PK
        string token_hash UK
        string username "email del usuario"
        datetime expiration_date
        boolean revoked
    }

    LIBROS_ESTADO {
        bigint id PK
        bytea mongo_id "ObjectId del libro en MongoDB"
        boolean activo
    }
```

## DER de MongoDB

Colecciones `libros` y `clicksLibro`. El libro **embebe** sus reservas y sus últimas 3 reseñas, y cada click referencia al libro por su `libroId`.

```mermaid
erDiagram
    LIBROS ||--o{ RESERVA_EMBEBIDA : "embebe"
    LIBROS ||--o{ RESENIA_EMBEBIDA : "embebe las últimas 3"
    LIBROS ||--o{ CLICKS_LIBRO : "referenciado por libroId"

    LIBROS {
        objectid id PK
        string tipo "COMUN, DEDICATORIA o COLECCIONABLE"
        string imgUrl
        string titulo
        string descripcion
        string genero
        string autor
        int cantidadPaginas
        string isbn13
        string idioma
        string editorial
        date fechaPublicacion
        string estado
        long duenioId
        string duenioNombre
        int cantidadDeReservas
        boolean activo
        datetime fechaAgregado
        double ratingPromedio
    }

    RESERVA_EMBEBIDA {
        date fechaDesde
        date fechaHasta
    }

    RESENIA_EMBEBIDA {
        long autorId
        string autorNombre
        double rating
        string texto
    }

    CLICKS_LIBRO {
        objectid id PK
        string nombreUsuario
        datetime tiempo
        objectid libroId FK
    }
```

## Estructuras en Redis

| Dato | Clave | Estructura | Contenido | Vigencia |
| --- | --- | --- | --- | --- |
| Ranking de libros populares | `ranking` | Sorted Set | Miembro: id del libro. Score: cantidad de clicks | Sin vencimiento |
| Posiciones del leaderboard | `leaderboard:ranking` | Sorted Set | Miembro: id del usuario. Score: BiblioKarmas | 30 minutos |
| Datos del leaderboard | `leaderboard:usuarios` | Hash | Id del usuario → JSON con nombre y BiblioKarmas | 30 minutos |
| Caché de libros | `libro:{id}` | Hash (`@RedisHash`) | `LibroDTO` | 10 minutos |

* El **ranking** alimenta el top 10 del inicio y el KPI de tasa de conversión (top 5).
* El **leaderboard** se calcula desde PostgreSQL (top 5 de usuarios) y se cachea. Si las claves vencieron, se vuelve a calcular.

## Diagrama UML

Muestra solo el **dominio**, agrupado según la base de datos donde se persiste cada clase.

```mermaid
classDiagram
    namespace PostgreSQL {
        class Usuario {
            +Long id
            +String nombre
            +String descripcion
            +String email
            +String celular
            +String ciudad
            +TipoUsuario tipoUsuario
            +Int biblioKarmas
            +String fotoPerfil
            +LocalDate fechaRegistro
            +String password
            +changePassword(String)
            -getDefaultEncoder() PasswordEncoder
            +validarCredenciales(String)
            +realizarReserva(Libro, LocalDate, LocalDate) Reserva
            +sumarBibliokarmas(Int)
            +buildUser() User
        }

        class Reserva {
            +Long id
            +ObjectId libroId
            +LocalDate fechaDesde
            +LocalDate fechaHasta
            +String tituloLibro
            +String autorLibro
            +String imgUrlLibro
            +String tipoLibro
            +Long duenioId
            +String duenioNombre
            +Int bibliokarmasCalculados
            +LocalDateTime fechaAgregado
            +diasDeReserva() Int
            +calcularBibliokarmas(Libro) Int
            +fechasPasadas() Boolean
            +seSuperponeConRango(LocalDate, LocalDate) Boolean
            +diasRestantes() Int
            +estaProximaAVencer() Boolean
            +estaActiva() Boolean
            +estaVencida() Boolean
            +esFutura() Boolean
            +agregarResenia(Resenia)
            +validarResenia(Resenia)
        }

        class Resenia {
            +Long id
            +Double rating
            +String texto
            +LocalDate fecha
            +String calculatedUsuarioNombre
        }

        class RefreshToken {
            +Long id
            +String tokenHash
            +String username
            +LocalDateTime expirationDate
            +Boolean revoked
            +isValid() Boolean
        }

        class LibroEstado {
            +Long id
            +ObjectId mongoId
            +Boolean activo
        }
    }

    namespace MongoDB {
        class Libro {
            <<abstract>>
            +ObjectId id
            +String imgUrl
            +String titulo
            +String descripcion
            +Genero genero
            +String autor
            +Int cantidadPaginas
            +String isbn13
            +Idioma idioma
            +String editorial
            +LocalDate fechaPublicacion
            +EstadoLibro estado
            +Long duenioId
            +String duenioNombre
            +Int cantidadDeReservas
            +Boolean activo
            +LocalDateTime fechaAgregado
            +Double ratingPromedio
            +calcularPlus(Usuario) Int
            +validar()
            +agregarReservaEmbebida(ReservaEmbebida)
            +agregarReseniaEmbebida(ReseniaEmbebida)
        }

        class LibroComun {
            +calcularPlus(Usuario) Int
        }

        class LibroConDedicatoria {
            +calcularPlus(Usuario) Int
        }

        class LibroColeccionable {
            +calcularPlus(Usuario) Int
        }

        class ReservaEmbebida {
            +LocalDate fechaDesde
            +LocalDate fechaHasta
        }

        class ReseniaEmbebida {
            +Long autorId
            +String autorNombre
            +Double rating
            +String texto
        }

        class LogLibro {
            +ObjectId id
            +String nombreUsuario
            +LocalDateTime tiempo
            +ObjectId libroId
        }
    }

    namespace Redis {
        class LibroCache {
            +String id
            +LibroDTO libro
            +Long ttl
        }
    }

    class TipoUsuario {
        <<enumeration>>
        LECTOR
        PUBLICADOR
        LECTOR_PUBLICADOR
    }

    class EstadoLibro {
        <<enumeration>>
        EXCELENTE
        MUY_BUENO
        BUENO
        REGULAR
        MALO
    }

    class Genero {
        <<enumeration>>
        DRAMA
        CIENCIA_FICCION
        ROMANCE
        AUTOAYUDA
        DISENO
        LITERATURA
    }

    class Idioma {
        <<enumeration>>
        FRANCES
        ESPANOL
        INGLES
        PORTUGUES
    }

    Libro <|-- LibroComun
    Libro <|-- LibroConDedicatoria
    Libro <|-- LibroColeccionable
    Libro "1" *-- "0..*" ReservaEmbebida : reservas
    Libro "1" *-- "0..3" ReseniaEmbebida : reseñas

    Reserva "0..*" --> "1" Usuario : lector
    Reserva "1" *-- "0..1" Resenia
    Resenia "0..*" --> "1" Usuario : autor

    Usuario --> TipoUsuario
    Libro --> EstadoLibro
    Libro --> Genero
    Libro --> Idioma

    Usuario ..> Reserva : crea
    Usuario ..> Libro : realizarReserva
    Libro ..> Usuario : calcularPlus
    Reserva ..> Libro : libroId
    LogLibro ..> Libro : libroId
    LibroEstado ..> Libro : mongoId
    RefreshToken ..> Usuario : username = email
```

## Tecnologías utilizadas

**Backend**

* Kotlin
* Spring Boot
* Spring Security + JWT
* REST
* GraphQL

**Bases de datos**

* PostgreSQL
* MongoDB
* Redis

**Herramientas**

* Gradle (Kotlin DSL)
* Docker y Docker Compose
* GitHub Actions
* Render (deploy del frontend y del backend)


## GraphQL y KPIs

Además de la API REST, el backend expone una API **GraphQL** que modela un **tablero de KPIs** (indicadores clave de desempeño) para un eventual administrador de la plataforma. Está implementada con **Netflix DGS** sobre Spring Boot y **no reemplaza** a los endpoints REST existentes, los complementa.

* KPIs disponibles:
  * `<KPI 1, Tasa de Conversión (Clicks vs. Reservas)>`
  * `<KPI 2, Leaderboard de Comunidad (Caché con Redis)>`
  * `<KPI 3, Estado de Salud del Catálogo>`
  * `<KPI 4, Análisis de Calificaciones>`
  * `<KPI 5, Feed de Actividad Reciente>`

## Requisitos para ejecutar el proyecto

* JDK 21
* Docker y Docker Compose
* Gradle (se incluye el wrapper `gradlew`)


## Cómo correr el proyecto

1. Clonar el repositorio
2. Configurar JDK 21
3. Levantar las bases de datos y servicios con Docker:

```
docker compose up -d
```

4. Ejecutar el backend:

```
./gradlew bootRun
``` 


## Deploy

El frontend y el backend fueron desplegados en **Render**.

El backend se despliega a partir del `Dockerfile` del repositorio. Las variables de entorno (conexiones a las bases de datos y clave JWT) se configuran desde el panel de Render, sin subirlas al repositorio.

> Si el servicio está en el plan gratuito de Render, puede tardar unos segundos en responder la primera vez porque se suspende tras un período de inactividad.

## Notas adicionales

* El archivo `docker-compose-sharding.yml` permite levantar el entorno con sharding para <MongoDB / la base correspondiente>:

```
docker compose -f docker-compose-sharding.yml up -d
```

* Repositorios usados:
  * Backend: este repositorio
  * Frontend: `https://github.com/CaroVillalba/booklibre-frontend`

## Aprendizajes

Este proyecto permitió:

* Diseñar una arquitectura con persistencia políglota
* Elegir la base de datos adecuada según el caso de uso
* Implementar autenticación y autorización con JWT
* Exponer servicios con REST y modelar un tablero de KPIs con GraphQL usando Netflix DGS
* Extender un esquema GraphQL y construir Data Fetchers que delegan en los servicios
* Contenerizar el entorno de desarrollo con Docker
* Desplegar el frontend y el backend en Render
* Trabajar en equipo con control de versiones y CI

## Equipo de trabajo

* Carolina Villalba
* Valentino Salguero
* Lucía Arrieta
* Ulises Zagare
* Matias Anastasio
