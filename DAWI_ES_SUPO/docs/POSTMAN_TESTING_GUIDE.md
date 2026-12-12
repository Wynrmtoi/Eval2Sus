# Guía de Testing con Postman - DAWI_ES_SUPO

> **Contrato de respuestas (todas las preguntas):** la API responde SIEMPRE con
> `{ "message": "...", "status": <http>, "data": ... }`, tanto en éxito como en error.
> En reportes además incluye `"criterios"`. Así se visualizan los mensajes de
> éxito/error que pide la rúbrica en cada captura.

## Requisitos Previos
1. MySQL corriendo en localhost:3306
2. Base de datos creada ejecutando `scripts/bd_supo.sql` **con un usuario administrador**
   (el script crea la BD `bd_supo`, las tablas, los datos y el usuario `dbuser/dbpass`):
   ```bash
   mysql -u root -p < scripts/bd_supo.sql
   ```
3. Aplicación Spring Boot en puerto 8080:
   ```bash
   mvn spring-boot:run
   ```

---

## Pregunta 02 - API REST de Reservas

### 1. Listar todas las reservas
**GET** `http://localhost:8080/reservas`

**Respuesta Exitosa (200):**
```json
{
  "message": "Listado de reservas obtenido correctamente",
  "status": 200,
  "data": [
    {"numReserva":1,"fchReserva":"2024-01-15","nomCliente":"Juan Pérez","idDestino":1,"cantidad":2,"estado":"CONFIRMADO"}
  ]
}
```

**Captura:** `pregunta02_listar_reservas.png`

### 2. Obtener reserva por ID
**GET** `http://localhost:8080/reservas/1`

**Respuesta Exitosa (200):**
```json
{
  "message": "Reserva obtenida correctamente",
  "status": 200,
  "data": {"numReserva":1,"fchReserva":"2024-01-15","nomCliente":"Juan Pérez","idDestino":1,"cantidad":2,"estado":"CONFIRMADO"}
}
```

**Respuesta Error (404) - GET /reservas/999:**
```json
{"message":"Reserva no encontrada con id: 999","status":404}
```

**Captura:** `pregunta02_obtener_reserva_id.png`

### 3. Registrar nueva reserva  ⚠️ (requiere autenticación, Pregunta 04)
**POST** `http://localhost:8080/reservas`
- Headers: `Content-Type: application/json`
- Authorization → pestaña **Authorization** de Postman → Type: **Basic Auth**
  → Username: `dawi_user` · Password: `secret123`

Body (raw → JSON):
```json
{
  "fchReserva":"2024-05-15",
  "nomCliente":"Ana Torres",
  "idDestino":2,
  "cantidad":2,
  "estado":"PENDIENTE"
}
```

**Respuesta Exitosa (201):**
```json
{
  "message": "Reserva registrada correctamente",
  "status": 201,
  "data": {"numReserva":4,"fchReserva":"2024-05-15","nomCliente":"Ana Torres","idDestino":2,"cantidad":2,"estado":"PENDIENTE"}
}
```

**Respuesta Error validación (400)** — ej. sin `nomCliente`:
```json
{"message":"El nombre del cliente es obligatorio","status":400}
```

**Respuesta Error destino inexistente (404)** — ej. `"idDestino":999`:
```json
{"message":"Destino no encontrado con id: 999","status":404}
```

**Capturas:** `pregunta02_registrar_reserva.png`, `pregunta02_error_validacion.png`, `pregunta02_error_destino.png`

---
## Pregunta 03 - Reporte (por fecha y/o nombre de cliente)

Muestra: **número, fecha, nombre del cliente, destino (descripción del tipo de
atención), precio, cantidad, monto total y estado**.

### 1. Reporte por fecha
**GET** `http://localhost:8080/reportes?fch_reserva=2024-01-15`

**Respuesta Exitosa (200):**
```json
{
  "message": "Reporte generado exitosamente",
  "status": 200,
  "data": [
    {"numReserva":1,"fchReserva":"2024-01-15","nomCliente":"Juan Pérez","nomDestino":"Machu Picchu","cantidad":2,"preDestino":450.00,"montoTotal":900.00,"estado":"CONFIRMADO"}
  ],
  "criterios": {"fch_reserva":"2024-01-15","nom_cliente":null}
}
```
**Captura:** `pregunta03_reporte_fecha.png`

### 2. Reporte por nombre de cliente (búsqueda parcial)
**GET** `http://localhost:8080/reportes?nom_cliente=Juan`
**Captura:** `pregunta03_reporte_cliente.png`

### 3. Reporte por fecha Y cliente
**GET** `http://localhost:8080/reportes?fch_reserva=2024-01-15&nom_cliente=Juan`

### 4. Sin resultados → 404
**GET** `http://localhost:8080/reportes?fch_reserva=2020-01-01`
```json
{"message":"No hay reservas para los criterios especificados","status":404,"data":[],"criterios":{"fch_reserva":"2020-01-01","nom_cliente":null}}
```
**Captura:** `pregunta03_reporte_vacio.png`

### 5. Sin criterios → 400 · Fecha inválida → 400
**GET** `http://localhost:8080/reportes` *(sin parámetros)*
**GET** `http://localhost:8080/reportes?fch_reserva=15/01/2024`
**Captura (opcional):** `pregunta03_reporte_error400.png`

---

## Pregunta 04 - Spring Security

### Configuración
- Usuario: `dawi_user` / contraseña: `secret123` (Basic Auth)
- **Solo POST /reservas requiere autenticación**
- GET `/reservas`, GET `/reservas/{id}` y GET `/reportes` son **públicos**

### Cómo autenticarse en Postman
Pestaña **Authorization** → Type: **Basic Auth** → Username `dawi_user`, Password `secret123`.
(Equivalente manual: header `Authorization: Basic ZGF3aV91c2VyOnNlY3JldDEyMw==`)

### 1. POST sin autenticación → 401 Unauthorized
**POST** `http://localhost:8080/reservas` (sin Authorization, Body válido)
**Captura:** `pregunta04_post_sin_auth.png`

### 2. POST con autenticación → 201 Created
**POST** `http://localhost:8080/reservas` (con Basic Auth)
**Captura:** `pregunta04_post_con_auth.png`

### 3. GET público (sin autenticación) → 200 OK
**GET** `http://localhost:8080/reservas`
**GET** `http://localhost:8080/reportes?nom_cliente=Juan`
**Capturas:** `pregunta04_get_publico.png`, `pregunta04_reportes_publico.png`

---

## Checklist de capturas para entregar

| Pregunta | Caso | Archivo sugerido |
|----------|------|------------------|
| 01 | Script SQL ejecutado / tablas con datos | *(captura de MySQL Workbench o el .sql)* |
| 02 | `GET /reservas` 200 | `pregunta02_listar_reservas.png` |
| 02 | `GET /reservas/1` 200 | `pregunta02_obtener_reserva_id.png` |
| 02 | `GET /reservas/999` 404 | `pregunta02_obtener_404.png` |
| 02 | `POST /reservas` 201 (con auth) | `pregunta02_registrar_reserva.png` |
| 02 | `POST /reservas` 400 validación | `pregunta02_error_validacion.png` |
| 02 | `POST /reservas` 404 destino | `pregunta02_error_destino.png` |
| 03 | `GET /reportes?fch_reserva=2024-01-15` | `pregunta03_reporte_fecha.png` |
| 03 | `GET /reportes?nom_cliente=Juan` | `pregunta03_reporte_cliente.png` |
| 03 | `GET /reportes` sin resultados 404 | `pregunta03_reporte_vacio.png` |
| 04 | `POST /reservas` SIN auth → 401 | `pregunta04_post_sin_auth.png` |
| 04 | `POST /reservas` CON auth → 201 | `pregunta04_post_con_auth.png` |
| 04 | `GET /reservas` público → 200 | `pregunta04_get_publico.png` |
| 04 | `GET /reportes` público → 200 | `pregunta04_reportes_publico.png` |

---

## Problemas frecuentes

| Síntoma | Causa / solución |
|---------|------------------|
| `Communications link failure` / `Access denied for user 'dbuser'` | MySQL apagado o no ejecutaste `scripts/bd_supo.sql` como root (crea BD + usuario). |
| Error 401 en el POST | Falta Basic Auth en Postman (Authorization → Basic Auth, `dawi_user`/`secret123`). |
| Error 404 «Destino no encontrado» | `idDestino` inexistente (válidos de prueba: 1, 2, 3). |
| Reporte vacío | Verifica `fch_reserva` (formato `yyyy-MM-dd`) o el nombre del cliente. |
| Puerto 8080 ocupado | Cierra la otra app o cambia el puerto en `application.properties` (`server.port`). |

