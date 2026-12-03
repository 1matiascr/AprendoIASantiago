# Aprendo IA Santiago

Aplicación móvil educativa y gamificada desarrollada en **Kotlin** y **Jetpack Compose** para Android. Su objetivo es democratizar el aprendizaje sobre **Inteligencia Artificial** mientras los usuarios recorren puntos históricos y turísticos emblemáticos de Santiago de Chile (Plaza de Armas, Palacio de La Moneda, Cerro Santa Lucía, entre otros) mediante geolocalización, escaneo de códigos QR, cápsulas de video educativas y retos fotográficos.

---

## 1. Integrantes del Equipo

* **Matias Currin**
* **ALEJANDRO ANDRES RODRIGUEZ**
* **Asignatura:** Desarrollo de Aplicaciones Móviles (DSY1105) – Duoc UC.

---

## 2. Funcionalidades Principales

* **Autenticación y Roles de Usuario:** Registro e inicio de sesión con soporte para perfiles de **Explorador/Jugador**, **Creador de Contenido** y **Administrador**, sincronizando SQLite local (`PlayerDatabaseHelper`) con el backend remoto (`ms-jugadores`).
* **Mapa Interactivo y Geolocalización:** Visualización en tiempo real de rutas y puntos de interés en Santiago mediante mapas integrados (`OSMDroid` / `Google Maps Compose`), diferenciando locaciones pendientes y completadas.
* **Escaneo de Códigos QR y Gamificación:** Validación presencial en puntos turísticos mediante escáner QR (`Google Play Services Code Scanner`), acreditando puntos de experiencia y sincronizando el avance entre microservicios.
* **Cápsulas de Video Educativas:** Reproducción y publicación de contenido audiovisual sobre Inteligencia Artificial por parte de los creadores de contenido (`ms-contenido`).
* **Reto Selfie Turística y Ranking:** Captura de evidencia fotográfica en locaciones con bonificación de puntaje y tabla de clasificación actualizada.
* **Persistencia Híbrida (Local + Remota):** Almacenamiento local en SQLite combinado con sincronización REST en tiempo real hacia Spring Boot y consumo de API externa de clima.

---

## 3. Arquitectura y Endpoints Utilizados

La aplicación implementa una arquitectura **MVVM** con repositorio híbrido (`GameRepository`) conectada a **3 microservicios propios en Spring Boot** y **1 API externa** vía Retrofit:

### A. Microservicios Propios (Spring Boot)

| Microservicio | Método | Endpoint | Descripción |
| :--- | :--- | :--- | :--- |
| **`ms-jugadores`** | `GET` | `/api/players` | Obtiene el listado completo de jugadores y puntajes. |
| **`ms-jugadores`** | `POST` | `/api/players` | Registra un nuevo jugador en el servidor antes de persistir en SQLite. |
| **`ms-jugadores`** | `PUT` | `/api/players/{id}` | Actualiza perfil, avatar y puntaje acumulado del jugador. |
| **`ms-contenido`** | `GET` | `/api/points` | Lista las locaciones y puntos QR disponibles en Santiago. |
| **`ms-contenido`** | `POST` | `/api/points` | Crea una nueva locación QR (rol Administrador/Creador). |
| **`ms-contenido`** | `PUT` | `/api/points/{id}` | Actualiza información o coordenadas de un punto QR existente. |
| **`ms-contenido`** | `DELETE` | `/api/points/{id}` | Elimina una locación QR del catálogo. |
| **`ms-contenido`** | `POST` | `/api/videos` | Publica una nueva cápsula de video educativa. |
| **`ms-progreso`** | `POST` | `/api/progreso` | Registra el escaneo QR validando jugador (`ms-jugadores`) y punto (`ms-contenido`). |

### B. API Externa (Open-Meteo Weather API)

* **Base URL:** `https://api.open-meteo.com/`
* **Endpoint:** `GET /v1/forecast?latitude=-33.4489&longitude=-70.6693&current_weather=true`
* **Uso en la App:** Consulta las condiciones meteorológicas actuales de Santiago de Chile en tiempo real para enriquecer la experiencia de recorrido al aire libre.

---

## 4. Guía de Instalación y Ejecución del Proyecto Completo

### Prerrequisitos
* **JDK 11** o superior (JDK 17 recomendado para Spring Boot).
* **Android Studio Ladybug / Meerkat** (AGP 8.13+, SDK 35).
* **Docker Desktop** (opcional, si levantas los microservicios con contenedores) o Maven.
* Dispositivo físico Android (API 24+) o Emulador Android configurado.

### Paso 1: Clonar el Repositorio
```bash
git clone [https://github.com/](https://github.com/)[TU_USUARIO]/[NOMBRE_DEL_REPOSITORIO].git
cd [NOMBRE_DEL_REPOSITORIO]

```

### Paso 2: Levantar los Microservicios Backend (Spring Boot)

1. Si cuentas con `docker-compose.yml` en la carpeta del backend, ejecutar:
```bash
cd backend
docker-compose up --build -d

```


*(Alternativa sin Docker: abrir cada proyecto `ms-jugadores`, `ms-contenido` y `ms-progreso` y ejecutar `./mvnw spring-boot:run`).*
2. Verificar en el navegador que los servicios estén activos en sus puertos locales:
* Jugadores: `http://localhost:8081/api/players`
* Contenido: `http://localhost:8082/api/points`
* Progreso: `http://localhost:8083/api/progreso`



### Paso 3: Configurar la Red y Ejecutar la App Android

1. Abrir la carpeta raíz del proyecto en **Android Studio** y esperar la sincronización de Gradle.
2. Verificar la IP en `app/src/main/java/com/example/aprendoiasantiago/network/RetrofitCliente.kt`:
* **En Emulador Android:** usar `http://10.0.2.2:[PUERTO]/`
* **En Dispositivo Físico (Wi-Fi):** usar la IPv4 local del PC (`http://192.168.X.X:[PUERTO]/`).


3. Ejecutar la aplicación con **Run 'app'** (`Shift + F10`).
4. **Credenciales de prueba precargadas:**
* **Administrador:** Usuario `Admin` / Contraseña `123`
* **Creador de Contenido:** Usuario `GenCont` / Contraseña `123`
* **Jugador:** Usuario `AnitaA` / Contraseña `1234`



---

## 5. Pruebas Unitarias y Cobertura de Código (80%+)

La lógica de negocio (`GameRepository`, `ViewModels`, `Model` y `Network`) cuenta con pruebas unitarias automatizadas desarrolladas con **JUnit 4**, **MockK** y **Kotlin Coroutines Test**:

* **Ejecutar suite de pruebas unitarias (100% aprobadas):**
```bash
./gradlew testDebugUnitTest

```


*Reporte HTML:* `app/build/reports/tests/testDebugUnitTest/index.html`
* **Generar reporte de cobertura de código (JaCoCo):**
```bash
./gradlew createDebugUnitTestCoverageReport

```


*Reporte HTML:* `app/build/reports/coverage/test/debug/index.html`

---

## 6. Planificación Colaborativa (Trello) y Evidencias

<img width="1919" height="914" alt="Trellojeje" src="https://github.com/user-attachments/assets/7ef69326-17d6-455c-98be-831f5be72cef" />

* **APK Firmado (`release`):** `app/release/app-release.apk`
* **Keystore (`.jks`):** `aprendoiasantiago_key.jks` (Alias: `aprendoiasantiago_alias`)

  # Aprendo IA Santiago

Aplicación móvil Android desarrollada en **Kotlin** y **Jetpack Compose** con arquitectura **MVVM**, conectada mediante **Retrofit** a un ecosistema de **microservicios en Spring Boot** orquestados con **Docker**, **Eureka Server** y **API Gateway**.

---

## Arquitectura del Sistema

* **Frontend Móvil:** Android (Kotlin, Jetpack Compose, Retrofit, Corrutinas, MVVM).
* **API Gateway:** Enrutador único de peticiones REST en el puerto `8080`.
* **Service Discovery:** Eureka Server (`8761`) para el registro dinámico de instancias.
* **Microservicios:**
  * `ms-jugadores` (`/api/players`)
  * `ms-contenido` (`/api/points`, `/api/videos`)
  * `ms-progreso` (`/api/progress`)
* **Infraestructura:** Contenedores Docker con bases de datos independientes por servicio.

---

## Ejecución del Proyecto

### 1. Levantar el Backend (Docker)
Desde la carpeta `Backend`:
```bash
docker-compose up -d --build
