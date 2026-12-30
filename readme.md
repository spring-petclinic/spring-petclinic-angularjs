# AngularJS and Spring Boot version of the Spring PetClinic Sample Application [![Java CI with Maven](https://github.com/spring-petclinic/spring-petclinic-angularjs/actions/workflows/maven-build.yml/badge.svg)](https://github.com/spring-petclinic/spring-petclinic-angularjs/actions/workflows/maven-build.yml)

> [!NOTE]
> **AngularJS 1.8 End-of-Life (EOL):** This fork intentionally keeps the official `angular@1.8.3` package for historical and demonstration purposes. Because AngularJS 1.x reached End-of-Life in December 2021, `angular@1.8.3` contains unpatched post-EOL CVEs reported by `npm audit` / security scanners and should not be used for new production applications. For an actively maintained modern Angular frontend, see [spring-petclinic/spring-petclinic-angular](https://github.com/spring-petclinic/spring-petclinic-angular).

## Understanding the Spring Petclinic application with a few diagrams

[See the presentation here](https://fr.slideshare.net/AntoineRey/spring-framework-petclinic-sample-application)

## Running Petclinic locally

Prerequisites: **Java 17+** (Node.js 22 LTS and npm are automatically downloaded and invoked by Maven during the build via `frontend-maven-plugin`).

```bash
git clone https://github.com/spring-petclinic/spring-petclinic-angularjs.git
cd spring-petclinic-angularjs
./mvnw clean install
./mvnw spring-boot:run -pl spring-petclinic-server
```

You can then access Petclinic here: http://localhost:8080/

<img width="782" alt="spring-petclinic" src="https://cloud.githubusercontent.com/assets/838318/19653851/61c1986a-9a16-11e6-8b94-03fd7f775bb3.png">

## In case you find a bug/suggested improvement for Spring Petclinic

Our issue tracker is available here: https://github.com/spring-petclinic/spring-petclinic-angularjs/issues

## Database configuration

In its default configuration, Petclinic uses an in-memory database (**H2**) which gets populated at startup with data.
Similar setups are provided for **MySQL** and **PostgreSQL** in case a persistent database configuration is needed.

To start a database locally using Docker Compose:

```bash
docker compose up mysql
# or
docker compose up postgres
```

Then run Petclinic with the corresponding Spring profile:

```bash
./mvnw spring-boot:run -pl spring-petclinic-server -Dspring-boot.run.profiles=mysql
# or
./mvnw spring-boot:run -pl spring-petclinic-server -Dspring-boot.run.profiles=postgres
```

You can override the default connection properties via environment variables (`MYSQL_URL`, `MYSQL_USER`, `MYSQL_PASS` or `POSTGRES_URL`, `POSTGRES_USER`, `POSTGRES_PASS`) or by editing [application-mysql.properties](spring-petclinic-server/src/main/resources/application-mysql.properties) / [application-postgres.properties](spring-petclinic-server/src/main/resources/application-postgres.properties).

## Building a container image

You can build an OCI container image directly with Spring Boot Buildpacks:

```bash
./mvnw clean install -DskipTests
./mvnw spring-boot:build-image -pl spring-petclinic-server
```

## Development mode (`dev` profile)

In development mode, you can activate the `dev` Spring profile to serve static client files directly from `spring-petclinic-client`:

```bash
./mvnw spring-boot:run -pl spring-petclinic-server -Dspring-boot.run.profiles=dev
```

See [application-dev.properties](spring-petclinic-server/src/main/resources/application-dev.properties) for details.

## Client-side Architecture

Compared to the [canonical Petclinic based on Thymeleaf](https://github.com/spring-projects/spring-petclinic),
this Spring Boot 4 / AngularJS 1.8 Petclinic is split into 2 Maven modules — a client module and a server module:

* `spring-petclinic-client`: AngularJS 1.8 SPA assets (Bootstrap 5 SCSS compiled to CSS, minified AngularJS 1.8 + UI-Router scripts, HTML templates, fonts, images) built with Node.js/npm (`sass` + `esbuild`) and packaged into a JAR served from `/public`.
* `spring-petclinic-server`: Spring Boot 4.2 / Spring MVC REST API, Spring Data JPA, Caffeine cache, H2/MySQL/PostgreSQL support, and the `index.html` entry point.

## Looking for something in particular?

| Spring Boot Configuration | Files |
|---------------------------|-------|
| The Main Class | [PetClinicApplication.java](spring-petclinic-server/src/main/java/org/springframework/samples/petclinic/PetClinicApplication.java) |
| Common properties file | [application.properties](spring-petclinic-server/src/main/resources/application.properties) |
| MySQL properties file | [application-mysql.properties](spring-petclinic-server/src/main/resources/application-mysql.properties) |
| PostgreSQL properties file | [application-postgres.properties](spring-petclinic-server/src/main/resources/application-postgres.properties) |
| Development properties file | [application-dev.properties](spring-petclinic-server/src/main/resources/application-dev.properties) |
| Production properties file | [application-prod.properties](spring-petclinic-server/src/main/resources/application-prod.properties) |
| Caching (Caffeine) | [CacheConfig.java](spring-petclinic-server/src/main/java/org/springframework/samples/petclinic/config/CacheConfig.java) |
| Homepage | Map root context to `index.html`: [WebConfig.java](spring-petclinic-server/src/main/java/org/springframework/samples/petclinic/config/WebConfig.java) |

| Front-end module | Files |
|------------------|-------|
| Maven + Node/npm | [frontend-maven-plugin downloads Node.js 22 and runs `npm ci` and `npm run build`](spring-petclinic-client/pom.xml) |
| npm manifest | [AngularJS 1.8, `@uirouter/angularjs`, Bootstrap 5, Font Awesome, Sass, esbuild](spring-petclinic-client/package.json) |
| Asset build script | [Compiles SCSS with Bootstrap 5, minifies JS with esbuild, copies templates & vendor assets](spring-petclinic-client/build.mjs) |
| AngularJS 1.8 SPA | [app.js, components, controllers and templates](spring-petclinic-client/src/scripts/) |

## Interesting Spring Petclinic forks

The Spring Petclinic main branch in the [spring-projects](https://github.com/spring-projects/spring-petclinic)
GitHub org is the "canonical" implementation, currently based on Spring Boot and Thymeleaf.

This [spring-petclinic-angularjs](https://github.com/spring-petclinic/spring-petclinic-angularjs) project is one of the [several forks](https://spring-petclinic.github.io/docs/forks.html)
hosted in the [spring-petclinic](https://github.com/spring-petclinic) GitHub org.
If you have a special interest in a different technology stack
that could be used to implement the Pet Clinic then please join the community there.

## Contributing

The [issue tracker](https://github.com/spring-petclinic/spring-petclinic-angularjs/issues) is the preferred channel for bug reports, feature requests, and submitting pull requests.

For pull requests, editor preferences are available in the [.editorconfig](.editorconfig) file. Read more and download plugins at <https://editorconfig.org>.
