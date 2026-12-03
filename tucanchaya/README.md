# TuCanchaYa

Sistema de reserva de canchas deportivas — Proyecto final de Diseño de Patrones (UTP).
Spring Boot 3.3 · Java 17 · H2 en memoria · JPA · JUnit 5 · JaCoCo.

## Cómo ejecutarlo

```bash
mvn spring-boot:run          # levanta en http://localhost:8080
mvn clean test               # pruebas + reporte de cobertura (target/site/jacoco/index.html)
mvn javadoc:javadoc          # documentación (target/site/apidocs) para los anexos
```

Consola H2: `http://localhost:8080/h2-console` — JDBC URL `jdbc:h2:mem:tucanchaya`, usuario `sa`, sin contraseña.

Datos de prueba (se cargan solos, ver `config/DataInitializer`):
`admin@tucanchaya.pe / Admin123` · `cliente@tucanchaya.pe / Cliente123` · código promocional `TUCANCHA10`.

## Arquitectura en capas

`controller` → `service` (interfaces) → `service.impl` → `repository` → `model` (15 clases de dominio).
Paquetes de apoyo: `dto`, `exception`, `config`, `pattern.*`.

## Patrones de diseño

| Patrón | Tipo | Dónde | Qué resuelve |
|---|---|---|---|
| Singleton | Creacional | `pattern.singleton.ConfiguracionSistema` | Reglas globales únicas (cancelación, máx. bloques, cargo, hora punta) |
| Factory Method | Creacional | `pattern.factory.PagoCreator` y subclases | Crear el procesador según el método de pago |
| Builder | Creacional | `pattern.builder.ReservaBuilder` | Armar una `Reserva` con detalles, promoción y total |
| Decorator | Estructural | `pattern.decorator.*` | Total = base + descuento + cargo por servicio, combinables |
| Strategy | Comportamiento | `pattern.strategy.*` | Tarifa normal / hora punta / fin de semana |
| Observer | Comportamiento | `pattern.observer.*` | Notificar y bloquear/liberar horarios al crear/confirmar/cancelar |

Diagramas (PlantUML, se renderizan en plantuml.com o con la extensión de VS Code/IntelliJ):
`docs/diagrama-clases.puml`, `docs/diagrama-paquetes.puml`, `docs/diagramas-patrones.puml`.

## Flujo principal (probado en `ReservaServiceIntegrationTest`)

1. `POST /api/canchas/{id}/disponibilidad/generar?fecha=YYYY-MM-DD` (opcional; el seed ya genera 7 días)
2. `GET  /api/canchas/{id}/disponibilidad?fecha=YYYY-MM-DD`
3. `POST /api/reservas` → `{"usuarioId":2,"disponibilidadIds":[10],"codigoPromocion":"TUCANCHA10"}`
4. `POST /api/pagos` → `{"reservaId":1,"metodoPagoId":2}` (pago simulado; confirma la reserva)
5. `PUT  /api/reservas/{id}/cancelar` (mínimo 2 h de anticipación; libera el horario)

Otros: `POST /api/usuarios/registro`, `POST /api/usuarios/login`, `GET /api/complejos`, `GET /api/canchas`,
`GET /api/metodos-pago`, `GET /api/notificaciones/usuario/{id}`, `POST /api/valoraciones`,
`GET /api/valoraciones/cancha/{id}/resenas`, `GET /api/valoraciones/cancha/{id}/promedio`.

## Regla clave

Un horario no puede tener dos reservas activas: el bloque pasa a `RESERVADA` al crear la reserva y la
tabla `disponibilidad` tiene una restricción única (cancha, fecha, hora de inicio).

## Calidad de código (rúbrica: 2 herramientas + cobertura)

```bash
mvn clean verify                 # pruebas + JaCoCo   -> target/site/jacoco/index.html
mvn pmd:pmd                      # PMD                -> target/site/pmd.html
mvn checkstyle:checkstyle        # Checkstyle (Google)-> target/site/checkstyle.html
mvn javadoc:javadoc              # Javadoc            -> target/site/apidocs/index.html
mvn sonar:sonar -Dsonar.host.url=http://localhost:9000 -Dsonar.token=<token>   # SonarQube / SonarCloud
```

## Diagramas

Fuentes PlantUML en `docs/*.puml`; imágenes ya renderizadas en `docs/img/` (clases de dominio, paquetes, capas y un diagrama por patrón).
