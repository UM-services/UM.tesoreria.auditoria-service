# Changelog

Todos los cambios notables en este proyecto serán documentados en este archivo.

El formato está basado en [Keep a Changelog](https://keepachangelog.com/es-ES/1.0.0/),
y este proyecto adhiere a [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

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
