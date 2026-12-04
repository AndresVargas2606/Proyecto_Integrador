# Proyecto Integrador Final – App Android MVVM

## Integrantes
- Andrés Felipe Vargas Restrepo
- Nombre completo de tu compañero

## Descripción funcional
App Android desarrollada en Kotlin y Jetpack Compose, con arquitectura MVVM y navegación por pestañas mediante `NavigationBar` (Material 3). Tiene tres módulos:

1. **Monitoreo físico (sensores):** lee de forma continua el acelerómetro con `SensorManager` y muestra los ejes X, Y, Z y la magnitud en tiempo real. La escucha se activa al entrar a la pestaña y se libera con `DisposableEffect` / `onDispose` al cambiar de pantalla o minimizar la app.
2. **Gestión local de pacientes (Room):** formulario para registrar pacientes (nombre, edad, documento, observación), lista reactiva con `LazyColumn` alimentada por `Flow` → `StateFlow` → `collectAsState()`, y botón para eliminar registros individualmente.
3. **Consultas y reportes en red (Retrofit + Corrutinas):** consulta `GET` de publicaciones y envío `POST` de nuevos reportes a JSONPlaceholder. El `ViewModel` maneja los estados Cargando ⏳, Éxito y Error ❌ con una `sealed interface`.

## Arquitectura MVVM y flujo de datos

```mermaid
flowchart LR
    V[view: Composables] -- eventos del usuario --> VM[viewmodel: StateFlow]
    VM -- estado --> V
    VM --> L[data/local: Room DAO]
    VM --> R[data/remote: Retrofit ApiService]
    L --> DB[(SQLite)]
    R --> API[(JSONPlaceholder)]
    S[SensorManager] -- lecturas --> V
    V -- actualizar --> VM
```

1. El usuario interactúa con la **vista** (Composables).
2. La vista envía el evento al **ViewModel**.
3. El ViewModel consulta la capa de datos: **Room** (SQLite local) o **Retrofit** (API remota).
4. El resultado vuelve al ViewModel como `StateFlow`, y la vista se redibuja automáticamente al observarlo.

## Estructura de paquetes
- `model`: clases de datos (`Post`, `LecturaSensor`)
- `data/local`: Room (`PacienteEntity`, `PacienteDao`, `AppDatabase`)
- `data/remote`: Retrofit (`ApiService`, `RetrofitInstance`)
- `viewmodel`: `SensorViewModel`, `PacienteViewModel`, `PostViewModel`
- `view`: pantallas Compose
- `navigation`: rutas y `NavHost`

## Tecnologías
Kotlin, Jetpack Compose (Material 3), Navigation Compose, Room + KSP, Retrofit + Gson, Corrutinas.

## Capturas de pantalla

| Monitoreo (sensores) | Pacientes (Room) | Reportes (Retrofit) |
|---|---|---|
| ![Sensores](docs/sensores.png) | ![Pacientes](docs/pacientes.png) | ![Reportes](docs/reportes.png) |
