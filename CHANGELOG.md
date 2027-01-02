# Changelog

Todos los cambios notables en este proyecto serán documentados en este archivo.

El formato está basado en [Keep a Changelog](https://keepachangelog.com/es-ES/1.0.0/),
y este proyecto adhiere a [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [2.0.0] - 2027-01-02

### Agregado
- feat: autenticación JWT para los endpoints de consulta mediante `JwtAuthenticationFilter`, que valida el Bearer JWT contra el JWKS de `tesoreria-core` (`app.security.jwk-set-uri`), el issuer (`app.security.issuer`, default `tesoreria-core`) y la audiencia (`app.security.audiences`, default `tesoreria,tesoreria-auditoria-service`). Se incorpora la dependencia `spring-security-oauth2-jose`.
- feat: autorización por permiso `auditoria.consultar` en los endpoints de consulta del controller (`@RequierePermiso`, `PermisoInterceptor` y `PermisoEvaluator` con caché de 60 s contra `/permisoEfectivo/usuario/{userId}` de `tesoreria-core`); el rol `ROLE_SERVICE` queda exceptuado.
- feat: `ServiceTokenClient` para obtener y cachear tokens de servicio (client credentials) desde `/auth/service-token` de `tesoreria-core` según la audiencia del servicio destino.
- feat: API keys separadas por emisor para la ingesta (`app.api-keys.tesoreria-core`, `tesoreria-mercadopago` y `tesoreria-guarani`, inyectables por `TESORERIA_AUDIT_KEY_CORE`, `TESORERIA_AUDIT_KEY_MERCADOPAGO` y `TESORERIA_AUDIT_KEY_GUARANI`); el emisor se identifica con la cabecera `X-Audit-Service`.

### Cambiado
- feat!: la ingesta exige `X-Audit-Service` válido además de la `X-API-Key` correspondiente a ese emisor. Cabecera ausente/inválida o clave incorrecta responde `401`; clave del emisor sin configurar responde `503`. Reemplaza la única `APP_API_KEY` compartida.
- feat!: los endpoints de consulta dejan de ser públicos: requieren Bearer JWT válido y permiso `auditoria.consultar` (`401` sin token o inválido, `403` sin permiso).
- feat!: `PermissiveSecurityConfig` reemplaza a `SecurityConfig`: se desactiva HTTP Basic (incluida la protección de Swagger), form login y el usuario en memoria; `APP_SWAGGER_USER`/`APP_SWAGGER_PASSWORD` dejan de autenticar.
- feat: springdoc/Swagger queda deshabilitado por defecto (`APP_SWAGGER_ENABLED=false`); al habilitarlo, las rutas de documentación también exigen Bearer JWT cuando la seguridad está activa.
- chore(config): `bootstrap.yml` deja de tener defaults de host y credenciales MySQL (`APP_SERVER`, `APP_USER`, `APP_PASSWORD`) y de credenciales de Swagger; deben inyectarse por entorno. Se agregan/usan las propiedades `app.security.enabled` (default `true`), `app.security.jwk-set-uri`, `app.security.issuer`, `app.security.audiences`, `app.core.base-url` y `APP_SERVICE_CLIENT_ID`/`APP_SERVICE_CLIENT_SECRET`.
- test: la configuración de tests usa `app.api-keys.*` y `app.security.enabled: false`; los tests de ingesta envían `X-Audit-Service: tesoreria-core`.

## [1.0.5] - 2026-12-27

### Cambiado
- build: `Dockerfile` convertido en imagen runtime-only (`eclipse-temurin:25-jre-alpine`): ya no compila con Maven dentro de Docker; copia `target/um.tesoreria.auditoria-service.jar` con `--chown=appuser:appgroup` y crea el usuario no privilegiado y `curl` en una sola capa `apk`.
- build: `.dockerignore` reducido a un contexto mínimo (excluye `src`, `pom.xml`, `sql`, `docs`, `graphify-out`, `.mvn`, archivos de IDE y de entorno) y sólo permite `target/um.tesoreria.auditoria-service.jar` dentro de `target/`.
- ci: `maven.yml`, `deploy-develop.yml` y `deploy-staging.yml` suben el JAR como artefacto `tesoreria-auditoria-jar` (retención 1 día) y lo descargan en el job `build-image` antes de construir la imagen; en `maven.yml` `build-image` ahora depende de `build-and-analyze` (`needs`).
- ci: `generate-docs.yml` actualiza `actions/upload-pages-artifact` de v4 a v5.
- Sin cambios en el código de la aplicación, el contrato HTTP ni la configuración de runtime: la release es compatible hacia atrás.

### Corregido
- test: `src/test/resources/application.yml` usa una base H2 única por contexto de Spring (`jdbc:h2:mem:testdb_${random.uuid}`) para evitar que el `create-drop` de un contexto vacíe la base de otro en la misma JVM.

## [1.0.4] - 2026-12-13

### Cambiado
- chore(deps): Spring Boot 4.1.2 → 4.2.0 (`spring-boot-starter-parent`) y Spring Cloud 2025.1.4 → 2026.0.0 (`spring-cloud-dependencies`).
- chore(deps): `springdoc-openapi-starter-webmvc-ui` 3.1.1 → 3.3.0.
- build: `jacoco-maven-plugin` 0.8.15 → 0.8.16.
- build: eliminada la versión explícita de `mysql-connector-j` (26.10.0) y la entrada de `dependencyManagement` de `commons-lang3` (3.21.0). Ambas quedan gestionadas por el BOM de Spring Boot 4.2.0, que mantiene las mismas versiones (26.10.0 y 3.21.0) y ya no requiere pin manual.
- Sin cambios de código, contrato de API, endpoints ni configuración: la actualización es compatible hacia atrás.

## [1.0.3] - 2026-11-28

### Corregido
- fix: pool HikariCP configurado explícitamente en `bootstrap.yml` (`maximum-pool-size` 20, `minimum-idle` 5 y `connection-timeout` 30 s) para evitar el agotamiento del pool por defecto (10 conexiones) durante las ráfagas de ingesta REST por lote, que derivaba en timeouts de 30 s y reintentos. Los tres valores siguen siendo inyectables por entorno con `APP_DB_POOL_SIZE`, `APP_DB_MIN_IDLE` y `APP_DB_CONNECTION_TIMEOUT_MS`.

## [1.0.2] - 2026-11-08

### Corregido
- fix: host MySQL por defecto actualizado de `10.147.20.20:3306` a `192.168.201.132:3306` en `bootstrap.yml`; `APP_SERVER` sigue siendo inyectable por variable de entorno. Se actualizaron también los ejemplos de conexión de `README.md`.

### Cambiado
- test: configuración del contexto de test migrada de `src/test/resources/application.properties` a `application.yml` (H2 en memoria, Consul deshabilitado y `app.api-key=test-key`), sin cambios en los tests ni en el comportamiento del servicio.

## [1.0.1] - 2026-10-28

### Corregido
- fix: eliminada `app.kafka.concurrency` de `bootstrap.yml`. El servicio no tiene ningún `@KafkaListener` (la ingesta es REST, `POST /api/tesoreria/auditoria/evento/lote`) y la propiedad no se leía en el código.
- fix: `spring.kafka.admin.modify-topic-configs: true` para que el `KafkaAdmin` aplique `retention.ms` (14 días), `cleanup.policy=delete` y `min.insync.replicas` a la DLT `tesoreria-audit-evento.DLT` cuando el topic ya existe. El arranque sigue sin depender del broker (`spring.kafka.admin.fail-fast` es `false` por defecto): la ingesta REST continúa disponible y la DLT se declara en el siguiente arranque con broker accesible.

## [1.0.0] - 2026-10-27

### Agregado
- feat: modelo de auditoría estructurada `audit_event` (append-only). DDL versionado en `sql/001_audit_event.sql` (sin Flyway) sobre la base dedicada `tesium_aud`.
- feat: ingesta por lote (`POST /api/tesoreria/auditoria/evento/lote`, hasta 500 eventos) idempotente por `eventId`.
- feat: ingesta unitaria (`POST /api/tesoreria/auditoria/evento/`) con respuesta `202 Accepted`.
- feat: API de consulta por evento, correlación, entidad, actor, período, período por servicio y búsqueda compuesta (`POST /api/tesoreria/auditoria/evento/search`).
- feat: niveles `REQUEST`, `CHANGE` y `SUMMARY`; validación de `operation=BULK` (`affectedRows > 0` obligatorio, `entity` obligatorio para `CHANGE` y `SUMMARY`).
- feat: autenticación de la ingesta con `X-API-Key` (`APP_API_KEY`); la escritura responde `503` si la clave no está configurada y `401` si falta o no coincide.
- feat: validación de payloads, hashing canónico SHA-256 (`payload_hash`) y manejo de errores con `ProblemDetail`.
- feat: integración con Spring Cloud Consul (registro como `tesoreria-auditoria-service`, readiness en `/actuator/health/readiness`).
- feat: Spring Boot Actuator para health checks.
- feat: ruta pública `/api/tesoreria/auditoria/**` publicada por el gateway de tesorería.
- feat: workflows de CI (`maven.yml`, SonarCloud), despliegue para `develop` y `staging`, y generación de documentación.
- build: `bootstrap.yml` con host/base/credenciales inyectables por variables `APP_*`.
- build: puerto por defecto 8211 (8210 lo ocupa `haberes-auditoria-service`).
- build: `.dockerignore` para excluir `target/`, `.git/`, `graphify-out/` y archivos de IDE del contexto Docker.
- build: `spring-boot-starter-kafka` y declaración de la DLT `tesoreria-audit-evento.DLT` (3 particiones, retención de 14 días y `min.insync.replicas` acotado al replication factor ambiental `APP_KAFKA_TOPIC_REPLICAS`). El topic principal `tesoreria-audit-evento` lo declara `tesoreria-mercadopago`.
- test: datasource H2, Consul deshabilitado y `spring-boot-starter-webmvc-test` en el contexto de test; 11 tests de ingesta idempotente, validaciones, consultas y DLT.

### Notas
- La base `tesium_aud` es independiente de `tesium`. El outbox transaccional de `tesoreria-core` vive en `tesium` porque debe compartir la conexión con el cambio de negocio.
- `tesoreria-mercadopago` y `tesoreria-guarani` no tienen outbox: entregan desde una cola acotada en memoria. Ver `PLANIFICACION_AUDITORIA_TESORERIA.md` en el workspace.
- Kafka: el servicio todavía no consume `tesoreria-audit-evento`; por ahora sólo declara la DLT que usará el consumidor cuando se incorpore.
