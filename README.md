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
├── database/           Scripts SQL (esquema y datos de prueba)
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

MySQL queda disponible en `localhost:3306` con estos datos de conexión (solo para desarrollo):

| Parámetro     | Valor        |
|---------------|--------------|
| Base de datos | `inventario` |
| Usuario       | `inventario` |
| Contraseña    | `inventario` |

La primera vez que arranca, MySQL ejecuta en orden alfabético los scripts de `database/` (`01-schema.sql`, `02-...`).

> **Importante:** esos scripts solo se ejecutan cuando la base de datos está vacía. Si cambiáis el modelo, hay que borrar el volumen para que se vuelvan a cargar:
>
> ```bash
> docker compose down -v
> docker compose up -d
> ```

### 3. Arrancar el backend

_Pendiente: cuando exista el proyecto Spring Boot en `backend/`._

Desde IntelliJ IDEA, o por terminal:

```bash
cd backend
./mvnw spring-boot:run
```

La API queda en `http://localhost:8080/api`.

### 4. Arrancar el frontend

_Pendiente: cuando exista el proyecto React en `frontend/`._

```bash
cd frontend
npm install
npm run dev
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
