# Campus Virtual Melit

Plataforma de aula virtual desarrollada con JHipster (Spring Boot + Angular) para la gestión de cursos, contenidos, tareas, entregas y comunicación entre alumnos y profesores.

## Descripción general

Campus Virtual Melit permite a un centro gestionar cursos online: los profesores crean cursos, los organizan en temas con material descargable, publican tareas con fecha límite y corrigen las entregas de sus alumnos. Además incluye chat entre usuarios, foro por curso, calendario de tareas y notificaciones.

## Características principales

- Gestión de cursos con acceso público o restringido por contraseña
- Organización de contenidos en temas y materiales (archivos o enlaces externos)
- Tareas con fecha límite y entregas con calificación y feedback del profesor
- Chat en tiempo real entre usuarios (WebSocket sobre STOMP)
- Foro de discusión por curso
- Calendario de tareas y entregas
- Sistema de notificaciones
- Internacionalización (español / inglés)
- Modo claro / oscuro
- Roles diferenciados: administrador, profesor y alumno

## Stack tecnológico

- **Backend:** Spring Boot 3, Spring Security (JWT), Spring Data JPA, MySQL
- **Frontend:** Angular, Bootstrap
- **Generador:** JHipster 9
- **Comunicación en tiempo real:** WebSocket / STOMP
- **Build:** Maven (backend) + npm/Angular CLI (frontend)
- **Calidad:** ESLint, Prettier, Checkstyle, SonarQube (configuración incluida)

## Modelo de datos

Entidades principales y relación entre ellas:

- **Curso** — pertenece a un profesor (`User`); tiene alumnos matriculados; puede ser público o requerir contraseña de acceso
- **Tema** — pertenece a un curso; agrupa material y tareas, con un orden definido
- **Material** — pertenece a un tema; puede ser un archivo subido o un enlace externo
- **Tarea** — pertenece a un tema; tiene fecha límite y enunciado
- **Entrega** — pertenece a una tarea y a un alumno; tiene estado (`PENDIENTE`, `ENTREGADO`, `CALIFICADO`), nota y feedback del profesor
- **Chat** — puede estar asociado a un curso; tiene varios usuarios participantes
- **Mensaje** — pertenece a un chat y a un creador

El modelo completo está definido en [`campus-virtual.jdl`](campus-virtual.jdl).

## Roles de usuario

| Rol | Descripción |
|---|---|
| `ROLE_ADMIN` | Administración completa de la plataforma y de usuarios |
| `ROLE_PROFESOR` | Crea y gestiona sus propios cursos, temas, tareas y materiales; corrige entregas |
| `ROLE_USER` | Alumno: se matricula en cursos, consulta contenidos y entrega tareas |

## Requisitos previos

- Java 21
- Node.js >= 24.14.0
- MySQL (local o vía Docker)
- Maven Wrapper y npm Wrapper incluidos en el proyecto (`./mvnw`, `./npmw`), no es necesario instalarlos aparte

## Puesta en marcha en local

1. Instala las dependencias del frontend:

   ```bash
   ./npmw install
   ```

2. Configura los secretos de desarrollo. Copia `src/main/resources/config/application-secret-samples.yml` a `application-secret.yml` (en la misma carpeta) y ajusta los valores si lo necesitas. Este fichero está en `.gitignore` y nunca debe subirse al repositorio.

3. Define las variables de entorno necesarias para el perfil `dev` (por ejemplo en tu shell o en tu IDE):

   ```bash
   export MAIL_PASSWORD=tu_contraseña_de_aplicacion_de_gmail
   ```

4. Levanta la base de datos (si usas Docker):

   ```bash
   ./npmw run docker:db:up
   ```

5. Arranca backend y frontend en dos terminales separadas:

   ```bash
   ./npmw run backend:start
   ./npmw run start
   ```

6. La aplicación quedará disponible en `http://localhost:4200` (frontend con proxy al backend) y la API en `http://localhost:8080`.

## Variables de entorno / secretos

| Variable | Uso |
|---|---|
| `MAIL_PASSWORD` | Contraseña de aplicación de la cuenta de Gmail usada para el envío de correos (activación de cuenta, recuperación de contraseña) |

Los secretos de JWT y credenciales de base de datos para desarrollo se gestionan a través de `application-secret.yml` (no versionado), basado en `application-secret-samples.yml`.

## Compilación para producción

```bash
./mvnw -Pprod clean verify
java -jar target/*.jar
```

## Tests

```bash
# Backend
./mvnw verify

# Frontend
./npmw test
```

## Estructura del proyecto

```
src/main/java/com/app/campusvirtual/   Backend Spring Boot (dominio, servicios, REST, seguridad, websocket)
src/main/webapp/app/                   Frontend Angular (entidades, cuenta, calendario, layouts, core)
src/main/resources/config/             Configuración por perfil (dev, prod, secretos)
src/main/docker/                       Docker Compose para MySQL, monitorización y SonarQube
campus-virtual.jdl                     Modelo de dominio (JDL de JHipster)
```

## Equipo

Proyecto desarrollado por el equipo de Melit: Hiba Samraoui, Guillermo Beltrán y Javier Municio, entre otros colaboradores. Actualiza esta lista si falta o sobra alguien.

## Licencia

Proyecto académico / interno de Melit. Pendiente de definir licencia pública si se decide distribuir el código abiertamente.
