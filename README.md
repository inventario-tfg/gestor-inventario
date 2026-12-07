# Gestor de Inventario

Aplicación web para gestionar el inventario de pequeñas empresas: catálogo de materiales y herramientas, control de stock, ubicaciones y custodia de herramientas por trabajador. Spring Boot + React + MySQL.

Trabajo de Fin de Grado del ciclo de **Desarrollo de Aplicaciones Multiplataforma (DAM)**.

## Integrantes

- _Nombre Apellido_ — GitHub: [@usuario](https://github.com/usuario)
- _Nombre Apellido_ — GitHub: [@usuario](https://github.com/usuario)
- _Nombre Apellido_ — GitHub: [@usuario](https://github.com/usuario)

## Tecnologías

| Capa          | Tecnología                         |
|---------------|------------------------------------|
| Backend       | Java + Spring Boot (API REST)      |
| Frontend      | React                              |
| Base de datos | MySQL 8.4                          |
| Entorno       | Docker Compose (base de datos)     |
| Seguimiento   | GitHub Projects (`inventario-tfg`) |

## Estructura del repositorio

```
gestor-inventario/
├── backend/            API REST con Spring Boot
├── frontend/           Aplicación React
├── docker-compose.yml  MySQL para desarrollo local
└── README.md
```

## Puesta en marcha

### Requisitos

- [Git](https://git-scm.com/)
- [Docker](https://www.docker.com/) con Docker Compose
- JDK 21 (para el backend)
- Node.js LTS (para el frontend)

### 1. Clonar el repositorio

```bash
git clone git@github.com:inventario-tfg/gestor-inventario.git
cd gestor-inventario
```

### 2. Levantar la base de datos

```bash
docker compose up -d
```

Consulta la sección [Base de datos en local](#base-de-datos-en-local) para los datos de conexión y más detalles.

### 3. Arrancar el backend

Con la base de datos ya levantada (paso 2):

```bash
cd backend
./mvnw spring-boot:run
```

O desde IntelliJ IDEA: clic derecho en `backend/pom.xml` → **Add as Maven Project** y ejecutar `GestorInventarioApplication`.

La API queda en `http://localhost:8080/api`. Mientras no haya rutas, `http://localhost:8080` responde 404: es lo esperado.

### 4. Arrancar el frontend

_Pendiente: cuando exista el proyecto React en `frontend/`._

```bash
cd frontend
npm install
npm run dev
```

## Base de datos en local

### Levantar MySQL

```bash
docker compose up -d
```

Cuando el contenedor esté `healthy` (unos 30 segundos la primera vez) la base de datos está lista.

### Datos de conexión (solo desarrollo)

| Parámetro     | Valor        |
|---------------|--------------|
| Host          | `localhost`  |
| Puerto        | `3306`       |
| Base de datos | `inventario` |
| Usuario       | `inventario` |
| Contraseña    | `inventario` |

### Esquema y datos de prueba (Flyway)

Docker solo levanta un MySQL vacío. Las tablas las crea la **aplicación al arrancar**, con las migraciones de Flyway que hay en `backend/src/main/resources/db/`:

| Carpeta | Contenido | Cuándo se aplica |
|---|---|---|
| `db/migration/` | Esquema (`V1__...`, `V2__...`) | Siempre |
| `db/dev/` | Datos de prueba (`R__datos_prueba.sql`) | Solo con el perfil `dev`, que es el de por defecto en local |

**Para cambiar el esquema:** crear un script nuevo `V<siguiente número>__descripcion.sql` en `db/migration/`. **Nunca modificar un `V` ya aplicado.** Al arrancar, Flyway aplica solo los scripts nuevos, sin borrar datos.

**Para empezar desde cero** (por ejemplo, si algo se ha quedado en mal estado):

```bash
docker compose down -v
docker compose up -d
```

y arrancar el backend.

### Si el puerto 3306 está ocupado

Si ya tenéis un MySQL local en ejecución, el contenedor no podrá arrancar. Cambiad el puerto externo en `docker-compose.yml`:

```yaml
ports:
  - "3307:3306"   # puerto externo → puerto interno del contenedor
```

Y actualizad la conexión en `backend/src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3307/inventario
```

## Flujo de trabajo con Git

- Nadie trabaja directamente sobre `main`.
- `develop` es la rama de integración. Cada tarea se hace en su propia rama creada desde `develop`:
  `feature/datos`, `feature/backend-items`, `feature/frontend-items`…
- Los cambios entran en `develop` mediante **Pull Request revisado por otra persona**.
- Cada tarea es una issue del tablero de GitHub Projects. El Pull Request que la resuelve incluye `Closes #n` en la descripción.
- Las issues se etiquetan con `backend` o `frontend` para filtrarlas en el tablero.

## Licencia

Pendiente de decidir. Mientras no se añada un archivo `LICENSE`, todos los derechos quedan reservados a sus autores.
