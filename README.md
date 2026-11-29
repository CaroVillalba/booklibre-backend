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
