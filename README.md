# WIM 100 · Microservicio Backend (Spring Boot)

**Asignatura:** DSY1105 – Desarrollo de Aplicaciones Móviles  
**Institución:** Duoc UC – Sede San Joaquín  
**Proyecto:** DYM Cyber · Woman and Mining (WIM 100)  
**Integrantes:** Oscar Inaipil · Ignacio Vilches Tapia  

Este repositorio contiene el microservicio REST en **Spring Boot** conectado a **PostgreSQL**, separado del cliente móvil Android ([Moviles_Grupo4](https://github.com/OscarInaipil/Moviles_Grupo4)) para ejecutarse de forma independiente desde **IntelliJ IDEA**.

---

## 1. Tecnologías
* Java 17
* Spring Boot 4 (Spring Web MVC + Spring Data JPA)
* PostgreSQL (`wim100_db`)
* Maven Wrapper (`mvnw` / `mvnw.cmd`)
* Docker y Docker Compose

---

## 2. Estructura del proyecto

```text
Moviles_Backend_Grupo4/
└── src/main/java/com/example/dymcyber/
    ├── WimBackendApplication.java
    ├── model/
    │   ├── CandidataEntity.java
    │   ├── EvaluacionDetalleDto.java
    │   ├── EvaluacionEntity.java
    │   ├── ResultadoConsolidadoDto.java
    │   └── UsuarioEntity.java
    ├── repository/
    │   ├── CandidataRepository.java
    │   ├── EvaluacionRepository.java
    │   └── UsuarioRepository.java
    ├── controller/
    │   ├── AuthController.java
    │   ├── CandidataController.java
    │   └── EvaluacionController.java
    └── util/
        ├── Encriptador.java
        └── SesionService.java
```

---

## 3. Endpoints disponibles

URL base local: `http://localhost:8080/api/`  
URL desde emulador Android: `http://10.0.2.2:8080/api/`

Todas las rutas de `/api/candidatas` y `/api/evaluaciones` requieren cabecera `Authorization: Bearer <token>`.

| Método | Endpoint | Rol / Descripción |
| :---: | :--- | :--- |
| POST | `/api/auth/login` | Valida correo y contraseña encriptada (SHA-256) y entrega rol y token |
| POST | `/api/auth/logout` | Invalida el token de sesión activo |
| GET | `/api/candidatas` | Autenticado: lista candidatas con estado calculado según el usuario en sesión |
| GET | `/api/candidatas/{id}` | Autenticado: obtiene una candidata por su ID |
| POST | `/api/candidatas` | Solo `ADMIN`: registra una nueva candidata |
| PUT | `/api/candidatas/{id}` | Solo `ADMIN`: actualiza los datos o CV de una candidata |
| DELETE | `/api/candidatas/{id}` | Solo `ADMIN`: elimina una candidata y sus evaluaciones asociadas |
| GET | `/api/evaluaciones/consolidadas` | Solo `ADMIN`: ranking consolidado con promedios individuales y evaluadoras faltantes |
| GET | `/api/evaluaciones/candidata/{candidataId}` | Solo `EVALUADORA`: obtiene únicamente su propia evaluación para la candidata |
| POST | `/api/evaluaciones` | Solo `EVALUADORA`: registra la evaluación de la sesión activa (sin duplicados) |

---

## 4. Base de datos y ejecución

### 4.1 Crear base de datos en PostgreSQL
```sql
CREATE DATABASE wim100_db;
```
La conexión se configura en `src/main/resources/application.properties` (por defecto puerto `5432`, usuario `postgres`, contraseña `postgres`). Las tablas se generan automáticamente al iniciar la aplicación.

### 4.2 Ejecutar desde IntelliJ IDEA o terminal
* **IntelliJ IDEA:** Abrir la carpeta `Moviles_Backend_Grupo4`, esperar a que Maven cargue el `pom.xml` y ejecutar `WimBackendApplication`.
* **Terminal (Windows):**
  ```bash
  mvnw.cmd spring-boot:run
  ```
* **Terminal (Linux / macOS):**
  ```bash
  ./mvnw spring-boot:run
  ```

Al iniciar por primera vez con la base vacía, se precargan 3 candidatas ficticias y 3 cuentas de prueba (2 evaluadoras y 1 administrador):

| Correo | Contraseña | Código | Rol |
| :--- | :--- | :--- | :--- |
| `evaluadora1@wim100.cl` | `wim2026` | `EVA-01` | `EVALUADORA` |
| `evaluadora2@wim100.cl` | `wim2026` | `EVA-02` | `EVALUADORA` |
| `admin@wim100.cl` | `admin2026` | `ADMIN` | `ADMIN` |

---

## 5. Pruebas unitarias
```bash
mvnw.cmd test
```
Las pruebas usan JUnit 5 y Mockito sin requerir PostgreSQL activo:
* `CandidataControllerTest`: CRUD, autorización por rol `ADMIN` y cálculo de estado por usuario.
* `EvaluacionControllerTest`: cálculo de promedios, prevención de duplicados, privacidad entre evaluadoras y consolidado para `ADMIN`.
* `AuthControllerTest`: inicio de sesión con emisión de token y rol, cierre de sesión, campos vacíos y credenciales inválidas.
* `EncriptadorTest`: generación consistente de hashes SHA-256.

---

## 6. Ejecutar con Docker
Con Docker Desktop instalado se puede levantar el backend y la base de datos sin instalar PostgreSQL ni Java. Desde la carpeta del repositorio:

```bash
docker compose up --build
```

Esto crea dos contenedores:

| Contenedor | Qué hace | Puerto en el computador |
| :--- | :--- | :--- |
| `wim100-db` | PostgreSQL 16 con la base `wim100_db` ya creada | `5433` |
| `wim100-backend` | El microservicio Spring Boot, que se conecta a la base por dentro de Docker | `8080` |

El backend queda en `http://localhost:8080` y la app Android se conecta igual que antes, por `http://10.0.2.2:8080/api/` desde el emulador. Al iniciar por primera vez se cargan las candidatas y las evaluadoras de prueba.

Para detenerlo:

```bash
docker compose down
```

Los datos quedan guardados en el volumen `datos_postgres`. Para borrarlos y partir de cero se usa `docker compose down -v`.

> [!NOTE]
> Si el backend ya está corriendo desde IntelliJ, hay que detenerlo antes, porque los dos usan el puerto `8080`. La base de Docker usa el puerto `5433` para no chocar con un PostgreSQL instalado en el computador.
