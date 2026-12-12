# DAWI_ES_SUPO — Proyecto Final (CyberTurismo)

**Curso:** Desarrollo de Aplicaciones Web · **Herramienta:** Spring Tool Suite (STS)
**Stack:** Java 17+ · Spring Boot 3.2.5 · Spring Web · Spring Data JPA · MySQL · Spring Security (Basic Auth)

> **Sin Lombok a propósito:** las entidades usan getters/setters explícitos.
> El proyecto compila en cualquier JDK 17/21/25 y en STS no requiere activar
> *annotation processing* ni instalar ningún plugin.

---

## 1. Cómo ejecutar (orden exacto)

### Paso 1 — Crear la base de datos (Pregunta 01)
Con MySQL corriendo, ejecuta el script **como root** (crea BD, tablas, datos
y el usuario `dbuser`/`dbpass` que usa `application.properties`):

```bash
mysql -u root -p < scripts/bd_supo.sql
```

### Paso 2 — Ejecutar la aplicación
En STS: clic derecho en el proyecto → **Run As → Spring Boot App**.
Por terminal:

```bash
mvn spring-boot:run
```

La API queda en `http://localhost:8080`.

### (Opcional) Verificar sin MySQL
Las pruebas automáticas usan H2 en memoria y **no** necesitan MySQL:

```bash
mvn test
```

---

## 2. Cumplimiento por pregunta

### Pregunta 01 — Base de datos `BD_SUPO` ✅
Archivo: `scripts/bd_supo.sql` (dentro del proyecto).

| Tabla | Columnas | Datos de prueba |
|-------|----------|-----------------|
| `destino` | `id_destino` (PK), `nom_destino`, `pre_destino` | 3: Machu Picchu, Cusco, Lago Titicaca |
| `reserva` | `num_reserva` (PK), `fch_reserva`, `nom_cliente`, `id_destino` (FK), `cantidad`, `estado`* | 3 reservas |

\* `estado` se agrega porque la Pregunta 03 exige mostrarlo en el reporte.

Conexión configurada en `src/main/resources/application.properties`
(`jdbc:mysql://localhost:3306/bd_supo`, usuario `dbuser`).

### Pregunta 02 — API REST de reservas ✅
Entidades JPA (`entity/`), repositorios (`repository/`), servicio (`service/`)
y controlador (`controller/ReservaController.java`). Todas las respuestas usan
el formato unificado `{ "message": ..., "status": ..., "data": ... }`.

| Operación | Endpoint | Éxito | Error |
|-----------|----------|-------|-------|
| `listarReservas` | `GET /reservas` | 200 + lista | 500 |
| `obtenerReservaPorId` | `GET /reservas/{numReserva}` | 200 + objeto | 404 no existe |
| `registrarReserva` | `POST /reservas` | 201 + objeto guardado | 400 validación · 404 destino inexistente |

### Pregunta 03 — Reporte ✅
`GET /reportes` con `ReporteController` + `ReporteReservaDTO` y JOIN
`reserva INNER JOIN destino` (`ReservaRepository`).

- `?fch_reserva=2024-01-15` → por fecha
- `?nom_cliente=Juan` → por nombre (búsqueda parcial)
- `?fch_reserva=2024-01-15&nom_cliente=Juan` → ambos criterios
- Sin criterios o fecha inválida → **400** · Sin coincidencias → **404**

Cada fila muestra: **número, fecha, cliente, destino (tipo de atención),
precio, cantidad, monto total (precio × cantidad) y estado**.

### Pregunta 04 — Spring Security ✅
`config/SecurityConfig.java`: **solo `POST /reservas` requiere autenticación**
(Basic Auth, usuario en memoria `dawi_user` / `secret123`).
Los GET de reservas y reportes son públicos. Verificado por tests:
POST sin auth → **401** · POST con auth → **201** · GET sin auth → **200**.

---

## 3. Estructura del proyecto

```
DAWI_ES_SUPO/
├── pom.xml
├── scripts/bd_supo.sql                      # Pregunta 01
├── docs/POSTMAN_TESTING_GUIDE.md            # requests/respuestas para tus capturas
└── src/main/java/com/example/dawi/es/supo/
    ├── DawiEsSupoApplication.java
    ├── entity/        Destino.java · Reserva.java
    ├── repository/    DestinoRepository.java · ReservaRepository.java
    ├── service/       ReservaService.java
    ├── controller/    ReservaController.java (P02) · ReporteController.java (P03)
    ├── dto/           ReporteReservaDTO.java
    └── config/        SecurityConfig.java (P04)
```

## 4. Capturas en Postman

Sigue `docs/POSTMAN_TESTING_GUIDE.md`: trae cada request, body, credenciales
y la respuesta JSON exacta esperada. Guarda las capturas con los nombres
sugeridos (`pregunta02_*.png`, `pregunta03_*.png`, `pregunta04_*.png`).

## 5. Pruebas automáticas incluidas

`src/test/java/com/example/dawi/es/supo/controller/DAWI_ES_SUPOTests.java` —
13 tests de integración (H2 + MockMvc) que cubren las Preguntas 02, 03 y 04,
incluidos casos de éxito y de error (400/401/404).
