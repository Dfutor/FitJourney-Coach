# FitJourney

Aplicación web 100% contenedorizada para planificar rutinas semanales de entrenamiento, asignarlas a usuarios y seguir la evolución física con mediciones históricas. Todo el ecosistema (Spring Boot + PostgreSQL + Vue 3) se orquesta con Docker Compose, ideal para entornos académicos donde no se desea instalar dependencias locales.

## 🚀 Características destacadas
- **Gestión de atletas**: alta/baja de usuarios con validación de correo único.
- **Planificación avanzada**: cada rutina se asigna a un usuario, se descompone por días de la semana y permite definir ejercicios con series, repeticiones, descanso y notas.
- **Seguimiento de progreso**: registro de mediciones (peso, % grasa, notas), eliminación individual o limpieza completa del historial.
- **Arquitectura modular**: backend Spring Boot 3 (Java 17) + JPA/Hibernate, frontend Vue 3 + Vite, base de datos PostgreSQL 16.
- **Experiencia profesional**: dashboard moderno en Vue con paneles para usuarios, diseño de rutina, overview semanal y progreso.
- **Infraestructura reproducible**: tres contenedores (db/api/web), volumen persistente para la base de datos y volumen nombrado para `node_modules`.

---

## 📁 Estructura del proyecto
```
fitjourney/
├── .env
├── docker-compose.yml
├── README.md
├── backend/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/java/com/fitjourney/app/
│       ├── config/WebConfig.java
│       ├── controller/
│       │   ├── MeasurementController.java
│       │   ├── RoutineController.java
│       │   └── UserController.java
│       ├── dto/...
│       ├── entity/
│       │   ├── AppUser.java
│       │   ├── Measurement.java
│       │   ├── Routine.java
│       │   ├── RoutineDay.java
│       │   └── RoutineExercise.java
│       ├── repository/...
│       └── service/RoutineService.java
└── frontend/
    ├── Dockerfile
    ├── package.json
    └── src/
        ├── App.vue
        ├── router/index.js
        ├── services/api.js
        ├── views/DashboardView.vue
        └── components/
            ├── MeasurementPanel.vue
            ├── RoutineBuilder.vue
            ├── RoutineList.vue
            ├── RoutineOverview.vue
            └── UserPanel.vue
```

---

## 🔧 Requisitos previos
- Docker ≥ 20.x
- Docker Compose Plugin (incluido en Docker Desktop / Docker Engine reciente)
- Puerto `5433` libre (o ajusta la exposición de PostgreSQL en `docker-compose.yml`)

> No necesitas instalar Java, Maven, Node ni PostgreSQL localmente.

---

## ⚙️ Variables de entorno (`.env`)
```dotenv
POSTGRES_DB=fitjourney
POSTGRES_USER=fituser
POSTGRES_PASSWORD=fitpass

SPRING_DATASOURCE_URL=jdbc:postgresql://db:5432/fitjourney
SPRING_DATASOURCE_USERNAME=fituser
SPRING_DATASOURCE_PASSWORD=fitpass
SPRING_JPA_HIBERNATE_DDL_AUTO=update
SPRING_JPA_SHOW_SQL=true

VITE_API_URL=http://localhost:8080
```
Ajusta los valores según tus necesidades (contraseñas, URL externa, etc.).

---

## 🐳 Levantar el entorno completo
Desde la raíz `fitjourney/`:

```bash
docker compose up -d --build
```

Servicios expuestos:

| Servicio | Puerto host | Descripción |
|----------|-------------|-------------|
| `db`     | `5433`      | PostgreSQL 16 con volumen persistente `dbdata` |
| `api`    | `8080`      | API Spring Boot |
| `web`    | `5173`      | Frontend Vue 3 (Vite en modo dev-server) |

> Si ya usas PostgreSQL en `5432`, mantenemos el contenedor en `5433`. Cambia el mapeo si necesitas otro puerto.

Verifica el estado:
```bash
docker compose ps
```

Logs (útiles en desarrollo):
```bash
docker compose logs -f api
docker compose logs -f web
```

Para detener servicios conservando datos:
```bash
docker compose down
```

Para eliminar también los datos de la base:
```bash
docker compose down -v
```

---

## 📦 Atención al volumen `node_modules`
`docker-compose.yml` incluye un volumen nombrado `node_modules` montado en `/app/node_modules` para evitar conflictos de permisos. Cada vez que añadas dependencias nuevas desde tu máquina host, hazlo dentro del contenedor:

```bash
docker compose run --rm web npm install <paquete>
```

---

## 📡 API REST
Prefijo base: `http://localhost:8080/api`

### Usuarios (`/users`)
| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/users` | Lista todos los usuarios registrados |
| GET | `/users/{id}` | Obtiene un usuario por ID |
| POST | `/users` | Crea un usuario (`fullName`, `email`) |
| DELETE | `/users/{id}` | Elimina un usuario y sus rutinas asociadas |

### Rutinas (`/routines`)
| Método | Ruta | Descripción |
|--------|------|-------------|
| POST | `/routines` | Crea una rutina para un usuario, con días y ejercicios |
| GET | `/routines` | Lista todas las rutinas (modo administrativo) |
| GET | `/routines/by-user/{userId}` | Rutinas asignadas a un usuario |
| GET | `/routines/{id}` | Obtiene una rutina específica |
| PUT | `/routines/{id}` | Actualiza datos y/o planificación semanal |
| DELETE | `/routines/{id}` | Elimina una rutina |

### Mediciones (`/measurements`)
| Método | Ruta | Descripción |
|--------|------|-------------|
| POST | `/measurements` | Registra una medición (rutina, fecha, peso, % grasa, notas) |
| GET | `/measurements/by-routine/{routineId}` | Historial ordenado por fecha (desc) |
| DELETE | `/measurements/{id}` | Elimina una medición puntual |
| DELETE | `/measurements/by-routine/{routineId}` | Limpia todas las mediciones de una rutina |

### Ejemplos `curl`
Registrar usuario:
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "Ana García",
    "email": "ana@fitjourney.test"
  }'
```

Crear rutina semanal con ejercicios:
```bash
curl -X POST http://localhost:8080/api/routines \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Fuerza Full Body",
    "goal": "Ganar fuerza y estabilidad",
    "level": "Intermedio",
    "description": "Enfoque en movimientos compuestos",
    "userId": 1,
    "days": [
      {
        "dayOfWeek": "LUNES",
        "exercises": [
          { "name": "Sentadilla back", "setsCount": 5, "repsCount": 5, "restSeconds": 120 },
          { "name": "Press banca", "setsCount": 5, "repsCount": 5 }
        ]
      },
      {
        "dayOfWeek": "JUEVES",
        "exercises": [
          { "name": "Peso muerto convencional", "setsCount": 3, "repsCount": 5 },
          { "name": "Press militar", "setsCount": 4, "repsCount": 6, "notes": "Barra" }
        ]
      }
    ]
  }'
```

Registrar medición y limpiar historial:
```bash
curl -X POST http://localhost:8080/api/measurements \
  -H "Content-Type: application/json" \
  -d '{
    "routineId": 1,
    "date": "2025-10-21",
    "weightKg": 73.5,
    "bodyFat": 15.2,
    "notes": "Semana 4"
  }'

curl -X DELETE http://localhost:8080/api/measurements/by-routine/1
```

---

## 🖥️ Frontend (Vue 3 + Vite)
La vista `DashboardView` unifica la operativa diaria en cuatro paneles:
1. **Usuarios** – listado y alta de nuevos atletas.
2. **Rutinas asignadas** – tarjetas con resumen de días y ejercicios; permite seleccionar y eliminar.
3. **Diseñador de rutina** – formulario avanzado para objetivos, nivel, descripción y planificación semanal con ejercicios.
4. **Seguimiento físico** – formulario de mediciones, historial ordenado y acciones de limpieza.

El servicio `src/services/api.js` centraliza las llamadas HTTP y lee `VITE_API_URL`. Para desarrollo fuera de Docker:
```bash
cd frontend
npm install
npm run dev -- --host 0.0.0.0 --port 5173
```
Asegúrate de que el backend siga disponible en `VITE_API_URL`.

---

## 🗃️ Persistencia & rebuilds
- Volumen `dbdata` → datos de PostgreSQL.
- Volumen `node_modules` → dependencias del frontend dentro del contenedor.
- Para reconstruir imágenes sin perder datos: `docker compose up -d --build api web`.
- Para ejecutar pruebas backend: `docker compose run --rm api mvn test`.

---

## 🧪 Checklist previo a entrega
- [ ] Usuarios se listan y pueden crearse desde el dashboard.
- [ ] Rutina semanal (con ejercicios) se crea y persiste (verificar en API y UI).
- [ ] Mediciones se registran, listan y eliminan correctamente.
- [ ] `docker compose ps` muestra los tres servicios `Up`.
- [ ] README y `.env` actualizados sin credenciales reales.

---

## 🏗️ Próximos pasos sugeridos
1. Implementar autenticación y autorización (Spring Security + JWT) para proteger la API.
2. Añadir exportación de rutinas en PDF/Excel para reportes.
3. Incorporar tests automatizados (JUnit/Vitest) y pipeline CI para validaciones previas a despliegue.
4. Habilitar almacenamiento de evidencias (capturas) en un bucket S3/MinIO para acompañar reportes.

---

## 🧠 Arquitectura resumida
- **Backend**: Java 17, Spring Boot 3.2, Spring Data JPA, validaciones Bean Validation, controladores REST, servicio de dominio para componer rutinas (usuarios → días → ejercicios).
- **Base de datos**: PostgreSQL 16 dentro de contenedor, comunicada por red interna, volumen `dbdata` para persistencia.
- **Frontend**: Vue 3 + Composition API, Axios, layout responsive y estilizado con CSS moderno.
- **Infraestructura**: Docker Compose crea red interna, publica puertos 8080/5173/5433 y maneja volúmenes.

Con esta base puedes presentar un proyecto universitario completo que demuestre integración de contenedores, arquitectura full-stack, planificación de entrenamiento y analítica de progreso.
