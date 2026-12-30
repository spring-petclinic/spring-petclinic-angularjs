---
name: sync-canonical
description: >-
  Synchronize the spring-petclinic-angularjs repository with the original canonical
  spring-projects/spring-petclinic repository while strictly preserving AngularJS 1.8.
  Make sure to use this skill whenever the user asks to sync or port changes from the
  original/canonical/initial Spring Petclinic repository, align with upstream Petclinic
  commits, upgrade Spring Boot / Java / Bootstrap / SCSS / DB schemas by pulling from
  canonical/main, or keep this AngularJS fork up to date with canonical Petclinic.
---

# Synchronize with Canonical Spring Petclinic (`sync-canonical`)

This skill guides you through synchronizing `spring-petclinic-angularjs` with the official [spring-projects/spring-petclinic](https://github.com/spring-projects/spring-petclinic) repository (`canonical`) while strictly preserving the **AngularJS 1.8 SPA**, its 2-module Maven layout (`spring-petclinic-client` + `spring-petclinic-server`), and its REST API.

## Context & Goal

Unlike single-module Thymeleaf forks, `spring-petclinic-angularjs` is a **2-module Maven application** (`spring-petclinic-client` for the AngularJS 1.8 frontend + `spring-petclinic-server` for the Spring Boot REST backend) whose JPA domain model, database scripts, i18n bundles, Bootstrap 5 SCSS theme, and Maven/Docker/CI baseline originate from canonical `spring-petclinic`. Because the repository layout and git history diverge from `canonical/main` (no common git ancestor, 2 Maven modules, single `model/` package, REST controllers instead of Thymeleaf MVC controllers), **do not run a raw `git merge canonical/main`**. Instead, selectively inspect and port upgrades from `canonical/main`.

---

## Step-by-Step Workflow

### 1. Prepare Remotes and Branch

1. Verify git remotes (`upstream` → `spring-petclinic/spring-petclinic-angularjs`, `canonical` → `spring-projects/spring-petclinic`):
   ```bash
   git remote -v
   ```
   If `canonical` is missing, add it:
   ```bash
   git remote add canonical https://github.com/spring-projects/spring-petclinic.git
   ```
2. Fetch the latest commits:
   ```bash
   git fetch --multiple canonical upstream origin
   ```
3. Inspect what changed in `canonical/main`:
   ```bash
   git log canonical/main -n 20 --oneline
   git show canonical/main:pom.xml
   git show canonical/main:docker-compose.yml
   git show canonical/main:.mvn/wrapper/maven-wrapper.properties
   ```
   Look out for:
   - Spring Boot parent, Java version, and Maven Wrapper upgrades
   - Maven plugin version updates (`checkstyle`, `jacoco`, `maven-checkstyle`, `nohttp-checkstyle`)
   - Database image tags in `docker-compose.yml` (`mysql`, `postgres`) and SQL scripts in `src/main/resources/db/{h2,mysql,postgres}/`
   - Domain entity validation or behavior updates (`BaseEntity`, `NamedEntity`, `Person`, `Owner`, `Pet`, `PetType`, `Visit`, `Specialty`, `Vet`, `Vets`, `PetValidator`)
   - Updated Bootstrap / Font Awesome versions (`webjars-bootstrap.version`, `webjars-font-awesome.version`) and SCSS theme changes (`src/main/scss/`)
   - Updated or newly added `src/main/resources/messages/messages*.properties` bundles
4. Create a dedicated feature branch from `upstream/main` (or `origin/main`):
   ```bash
   git checkout -b feature/sync-spring-boot-<version> upstream/main
   ```
   *(Or `feature/sync-canonical` if not tied to a specific Spring Boot upgrade).*

---

### 2. Canonical-to-AngularJS File Mapping

Compare and selectively port improvements using this mapping:

| Canonical (`spring-projects/spring-petclinic`) | This Repo (`spring-petclinic-angularjs`) |
| --- | --- |
| `pom.xml` (Spring Boot parent, Java version, `enforcer`, `nohttp` checkstyle, `jacoco`) | Root `pom.xml` (keep multi-module parent `spring-petclinic-angular1`) + `spring-petclinic-server/pom.xml` (starters, `build-info`, `git-commit-id`, `cyclonedx`) |
| `mvnw`, `mvnw.cmd`, `.mvn/wrapper/maven-wrapper.properties` | Same paths at repo root (`only-script`, no binary `maven-wrapper.jar`) |
| `src/checkstyle/nohttp-checkstyle*.xml` | Same paths at repo root (preserve suppressions for `LICENSE`, `package-lock.json`, fonts/images) |
| `.github/workflows/maven-build.yml` | Same path (targeting `main` branch) |
| `docker-compose.yml` | Same path at repo root (`mysql`, `postgres`) |
| `src/main/resources/application*.properties` | `spring-petclinic-server/src/main/resources/application*.properties` (keep `dev`/`prod` profiles, `/manage` actuator base path, `server.error.include-binding-errors=always`) |
| `src/main/resources/db/{h2,mysql,postgres}/*` | `spring-petclinic-server/src/main/resources/db/{h2,mysql,postgres}/*` |
| `src/main/resources/messages/messages*.properties` | `spring-petclinic-server/src/main/resources/messages/messages*.properties` |
| `src/main/resources/banner.txt` | `spring-petclinic-server/src/main/resources/banner.txt` |
| `src/main/scss/*.scss` | `spring-petclinic-client/src/scss/*.scss` (preserve Bootstrap 5 `.navbar .dropdown-menu` styles in `header.scss`) |
| `src/main/resources/static/resources/images/spring-logo.svg` | `spring-petclinic-client/src/images/spring-logo.svg` |
| `webjars-bootstrap.version`, `webjars-font-awesome.version` | `bootstrap` and `font-awesome` versions in `spring-petclinic-client/package.json` |
| `src/main/java/.../model/{BaseEntity,NamedEntity,Person}.java` | `spring-petclinic-server/src/main/java/.../model/{BaseEntity,NamedEntity,Person}.java` |
| `src/main/java/.../owner/{Owner,Pet,PetType,Visit}.java` | `spring-petclinic-server/src/main/java/.../model/{Owner,Pet,PetType,Visit}.java` |
| `src/main/java/.../owner/PetValidator.java` | `spring-petclinic-server/src/main/java/.../web/PetValidator.java` |
| `src/main/java/.../vet/{Specialty,Vet,Vets}.java` | `spring-petclinic-server/src/main/java/.../model/{Specialty,Vet,Vets}.java` |
| `src/main/java/.../system/CacheConfiguration.java` | `spring-petclinic-server/src/main/java/.../config/CacheConfig.java` |
| `src/test/java/.../model/ValidatorTests.java` | `spring-petclinic-server/src/test/java/.../model/ValidatorTests.java` |
| `src/test/java/.../owner/PetValidatorTests.java` | `spring-petclinic-server/src/test/java/.../web/PetValidatorTests.java` |

---

### 3. Preserve `spring-petclinic-angularjs` Invariants & Known Pitfalls

When porting upstream upgrades, strictly preserve these invariants and watch for these pitfalls:

#### A. AngularJS 1.8 Frontend (`spring-petclinic-client`)
- **Keep AngularJS 1.x**: This fork's entire purpose is demonstrating **AngularJS 1.8** (`angular: 1.8.3` + `@uirouter/angularjs`). Never migrate the frontend to Angular 2+, React, Vue, or server-side Thymeleaf views.
- **No Bower / Gulp / jQuery**: All client libraries (`angular`, `@uirouter/angularjs`, `bootstrap`, `font-awesome`) are managed through `spring-petclinic-client/package.json` and `package-lock.json`, and built by `spring-petclinic-client/build.mjs` (invoked by `frontend-maven-plugin` using Node.js LTS via `npm ci` + `npm run build`). Output in `target/dist` is packaged into `classes/public/` of `spring-petclinic-client.jar`.
- **Bootstrap 5 SCSS Compilation**: Keep `sass` on the `1.x` line (`silenceDeprecations: ['import', 'global-builtin', 'color-functions', 'if-function']`) as long as canonical `petclinic.scss` and Bootstrap 5 use `@import`. Preserve the `.navbar .dropdown-menu` rules at the bottom of `spring-petclinic-client/src/scss/header.scss` so the `Owners` navbar dropdown remains readable and properly padded.
- **Calendar Dates (`yyyy-MM-dd`)**: Preserve `parseIsoDate(...)` and `$filter('date')(self.pet.birthDate, 'yyyy-MM-dd')` in `pet-form.controller.js` (and `$filter('date')(self.date, 'yyyy-MM-dd')` in `visits.controller.js`) so `<input type="date">` binds cleanly to Java `LocalDate` without UTC timezone off-by-one shifts.
- **HTTP Error Interceptor**: Keep `$q.reject(response)` in `httpErrorHandlingInterceptor.js` so failed HTTP requests (such as 400 Bean Validation errors) do not trigger `.then()` success navigation callbacks.

#### B. Multi-Module Maven, Code Style & Build Hygiene
- **4-space indentation**: Respect `.editorconfig` (`indent_style = space`, `indent_size = 4`). Do **not** apply canonical's tab-based `spring-javaformat` plugin across this repository.
- **Maven-only**: Do **not** copy Gradle files (`build.gradle`, `settings.gradle`, `gradlew`, `gradle/`) from `canonical/main`.
- **Root `nohttp` Checkstyle**: Keep `<inherited>false</inherited>` on `maven-checkstyle-plugin` in the root `pom.xml` so Checkstyle validates the entire repository once from the root, and preserve suppressions for `LICENSE`, `package-lock.json`, and binary font/image assets in `src/checkstyle/nohttp-checkstyle-suppressions.xml`.
- **Spring Boot Maven Plugin**: Keep `<workingDirectory>${session.executionRootDirectory}</workingDirectory>` in `spring-petclinic-server/pom.xml` so `./mvnw spring-boot:run -pl spring-petclinic-server` discovers the root `docker-compose.yml` and `spring-petclinic-client` dev paths.
- **Spring Boot 4+ Modular Starters**: Keep `spring-boot-starter-webmvc`, `spring-boot-starter-validation`, `spring-boot-starter-thymeleaf` (serves `index.html`), `spring-boot-starter-data-jpa`, `spring-boot-starter-cache`, `spring-boot-starter-actuator`, and the `*-test` starters (`spring-boot-starter-webmvc-test`, `spring-boot-starter-data-jpa-test`, `spring-boot-starter-test`).

#### C. JPA Domain Model, REST API & Configuration
- **Single `model` package**: Keep all JPA entities in `org.springframework.samples.petclinic.model` (do not move them to `owner/` or `vet/`).
- **Bidirectional JPA Relations**: Preserve `Owner.pets` (`mappedBy = "owner"`, `FetchType.EAGER`, `addPet` calling `pet.setOwner(this)`), `Pet.owner` (`@ManyToOne`, `@JsonIgnore`), `Pet.visits` (`mappedBy = "pet"`, `FetchType.EAGER`, `addVisit` calling `visit.setPet(this)`), and `Visit.pet` (`@ManyToOne`, `@JsonIgnore`). Both `PetResource.PetDetails` (which reads `pet.getOwner()`) and `VisitResource` rely on these relationships.
- **JSON Serialization**: Keep `@JsonIgnore` on `BaseEntity.isNew()`, `@JsonFormat(pattern = "yyyy-MM-dd")` on `LocalDate` fields (`Pet.birthDate`, `Visit.date`, `PetResource.PetRequest`, `PetResource.PetDetails`), and `FetchType.EAGER` on collections serialized by REST controllers because `spring.jpa.open-in-view=false` is enabled.
- **No Deprecated Spring Comparators**: Keep Java `Comparator.comparing(...)` sorting in `Owner`, `Pet`, and `Vet` instead of Spring's deprecated `PropertyComparator` / `MutableSortDefinition`.
- **REST Endpoints & Error Details**: Preserve all REST endpoints expected by the AngularJS SPA (`/owners`, `/owners/list`, `/owners/{ownerId}`, `/petTypes`, `/owners/{ownerId}/pets`, `/owners/{ownerId}/pets/{petId}`, `/owners/{ownerId}/pets/{petId}/visits`, `/vets`), `WebConfig` mapping `/` → `index`, and `server.error.include-binding-errors=always` + `server.error.include-message=always` in `application.properties` so `HttpErrorHandlingInterceptor` can display validation feedback.
- **Caching**: Keep Caffeine (`com.github.ben-manes.caffeine:caffeine`) configured via `application.properties` and `@Cacheable("vets")` on `ClinicServiceImpl.findVets()`.

#### D. Tests & i18n
- **Spring Boot 4 Test Packages**: Use `org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest` and `org.springframework.test.context.bean.override.mockito.MockitoBean` in `@WebMvcTest` resource tests (`OwnerResourceTests`, `PetResourceTests`, `VetResourceTests`, `VisitResourceTests`).
- **`I18nPropertiesSyncTest`**: Keep this test verifying key parity across `spring-petclinic-server/src/main/resources/messages/messages*.properties` without scanning AngularJS SPA HTML files for Thymeleaf `th:text` attributes.

---

### 4. Verification Checklist

Run all checks before committing, pushing, or opening a PR:

1. **Full Multi-Module Maven Build, Checkstyle (`nohttp`), Client npm Build & Backend Tests**:
   ```bash
   ./mvnw -B clean verify
   ```
2. **Smoke-Test the Packaged Application**:
   Start the fat JAR and verify the AngularJS 1.8 SPA loads cleanly at `http://localhost:8080/` (Welcome, Owners dropdown & list filter, Owner Details, Edit Pet date pre-fill, Add Visit, Veterinarians) with zero console or HTTP errors:
   ```bash
   java -jar spring-petclinic-server/target/petclinic.jar
   ```

---

### 5. Commit, Push, and Create the Pull Request

1. **Review Changes**:
   ```bash
   git status
   git diff --stat
   ```
2. **Commit on the Synchronization Branch**:
   ```bash
   git add -A
   git commit -m "Sync with canonical Spring Petclinic (Spring Boot <version>)"
   ```
3. **Push and Open a Pull Request** against `spring-petclinic/spring-petclinic-angularjs` (`main` branch), summarizing the canonical upgrades ported and confirming that AngularJS 1.8, the 2-module Maven layout, bidirectional JPA mappings, and REST endpoints were preserved.
