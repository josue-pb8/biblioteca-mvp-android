📚 BiblioApp — MVP Android Nativo (Kotlin)

Aplicación móvil nativa para Android desarrollada en Kotlin bajo un enfoque Compose-First, MVVM, Clean Architecture y principios SOLID, KISS, YAGNI y DRY, diseñada para el Proyecto Integrador Unidad 4 (MVP) en modalidad de parejas.

1. Propósito y Alcance del MVP

El objetivo de este MVP (Minimum Viable Product) es resolver la gestión cotidiana de una biblioteca mediante una aplicación móvil conectada a una API REST sobre HTTPS y persistencia local, entregando valor real tanto a los lectores como al personal bibliotecario desde su primera versión.

Pantallas Obligatorias del Documento

Login: Autenticación de usuarios contra la API REST y obtención de token de sesión.

Register: Registro de nuevas cuentas en el sistema.

Contacto: Canal para enviar dudas, reportes o solicitudes de soporte a la biblioteca.

Pantallas del Dominio (MVP de Biblioteca)

Catálogo de libros y detalle: Consulta de ejemplares, búsqueda, filtros y disponibilidad.

Préstamos, devoluciones y reservas: Gestión de préstamos activos, renovaciones, devoluciones y reservas.

Gestión de inventario (Rol Bibliotecario): Alta, edición y baja de libros/ejemplares.

Perfil de usuario: Visualización de datos, rol activo y cierre de sesión.

2. Roles, Procesos de Negocio e Historias de Usuario

Roles de Usuario (2)

Lector: Explora el catálogo, busca libros, solicita préstamos o renovaciones, realiza reservas, consulta su historial y gestiona su perfil.

Bibliotecario: Administra el catálogo (crear, actualizar, eliminar libros/ejemplares), gestiona préstamos y devoluciones, y supervisa el estado de los ejemplares.

Procesos de Negocio (3)

Gestión de Catálogo y Búsqueda: Consulta de libros disponibles, búsqueda y administración de inventario según el rol.

Préstamos y Devoluciones: Solicitud de préstamos, seguimiento de fechas de entrega, renovación y registro de devoluciones.

Reservas y Avisos: Reserva de ejemplares prestados y recepción de notificaciones push ante vencimientos o disponibilidad.

Historias de Usuario (Mínimo 15)

Proceso 0 — Acceso, Cuenta y Contacto

HU-01: Como usuario no autenticado, quiero iniciar sesión con mis credenciales para acceder a las funciones de la aplicación.

HU-02: Como usuario nuevo, quiero registrarme en la aplicación para crear mi cuenta de lector.

HU-03: Como usuario, quiero enviar un mensaje desde la pantalla de Contacto para comunicarme con la biblioteca.

HU-04: Como usuario autenticado, quiero cerrar sesión de forma segura para proteger mi cuenta y limpiar mis datos sensibles.

Proceso 1 — Gestión de Catálogo y Búsqueda

HU-05: Como lector, quiero ver el listado de libros con su disponibilidad para saber qué puedo solicitar.

HU-06: Como lector, quiero buscar y filtrar libros por título, autor, categoría o ISBN para encontrar lo que necesito rápidamente.

HU-07: Como lector, quiero ver el detalle de un libro para conocer su sinopsis, disponibilidad y opciones de préstamo o reserva.

HU-08: Como bibliotecario, quiero registrar un nuevo libro en el catálogo para mantener el inventario actualizado.

HU-09: Como bibliotecario, quiero editar o dar de baja un libro del catálogo para reflejar cambios en la colección.

Proceso 2 — Préstamos y Devoluciones

HU-10: Como lector, quiero solicitar el préstamo de un libro disponible para llevarlo en lectura.

HU-11: Como lector, quiero consultar mis préstamos activos y fechas límite para evitar retrasos.

HU-12: Como lector, quiero renovar un préstamo vigente para extender mi tiempo de lectura cuando aplique.

HU-13: Como bibliotecario, quiero registrar la devolución de un libro para liberar el ejemplar y actualizar el estado del préstamo.

HU-14: Como lector, quiero consultar mi historial de préstamos para revisar lecturas anteriores.

Proceso 3 — Reservas y Avisos

HU-15: Como lector, quiero reservar un libro que esté prestado para tener prioridad cuando vuelva a estar disponible.

HU-16: Como lector, quiero cancelar una reserva pendiente si ya no requiero el ejemplar.

HU-17: Como lector, quiero recibir notificaciones push sobre recordatorios de devolución o disponibilidad de libros reservados.

3. Hardware y Notificaciones Push

Hardware (Mínimo 3 tipos distintos)

Cámara: Escaneo de códigos ISBN/QR para localizar libros en el catálogo o agilizar préstamos/devoluciones, y captura de portada/evidencia si se requiere.

GPS / Ubicación: Localización de sucursales de la biblioteca, cálculo de distancia y validación de presencia en sede.

Biometría (Huella / Rostro): Autenticación rápida o confirmación de acciones sensibles en el dispositivo.

Notificaciones Push

Integración con Firebase Cloud Messaging (FCM) para notificar eventos clave del dominio (recordatorios de entrega, disponibilidad de reservas o confirmaciones).

4. Stack Técnico y Requisitos del Proyecto

Lenguaje: Kotlin.

Arquitectura: MVVM + Clean Architecture (enfoque Compose-First).

Principios de diseño: SOLID, KISS, YAGNI y DRY.

UI: Jetpack Compose con Material 3 (sin XML para pantallas).

Navegación: Navigation Compose.

Estado: ViewModel + StateFlow / UiState inmutable, observado con collectAsStateWithLifecycle().

Asincronía: Corrutinas (viewModelScope, funciones suspend).

Red: Retrofit 3 + kotlinx.serialization + OkHttp con interceptor que envíe Authorization: Bearer <token> sobre HTTPS.

Sesión: DataStore o SharedPreferences encapsulado detrás de una abstracción.

Inyección de dependencias: Hilt.

Persistencia local: Room (SQLite).

Notificaciones: Firebase Push Notifications.

Gestión de dependencias: Version Catalog (gradle/libs.versions.toml).

Control de versiones: Git + GitHub con commits frecuentes y descriptivos.

5. Clean Architecture y Principios SOLID

Capas de Clean Architecture

presentation: Composables de Material 3, navegación, UiState inmutable y ViewModel (StateFlow, viewModelScope). No contiene lógica de red ni SQL.

domain: Entidades del negocio (Book, Loan, Reservation, User), interfaces de repositorio y Use Cases puros en Kotlin. No depende de Android, Retrofit ni Room.

data: Implementaciones de repositorios, DTOs (@Serializable), servicios de Retrofit 3, entidades/DAOs de Room, abstracción de sesión (DataStore/SharedPreferences), wrappers de hardware y mensajería FCM.

di: Módulos de Hilt que proveen dependencias e interfaces hacia sus implementaciones.

Aplicación de los Principios SOLID

S — Single Responsibility Principle (Responsabilidad Única): Cada clase o componente tiene una única razón de cambio (por ejemplo, un UseCase por acción de negocio, un interceptor exclusivo para el header Authorization: Bearer <token>, y Composables enfocados en renderizar UI y emitir eventos).

O — Open/Closed Principle (Abierto/Cerrado): Extensión de comportamientos mediante interfaces y estrategias (por ejemplo, distintos proveedores de hardware o filtros de catálogo) sin modificar código existente ya probado.

L — Liskov Substitution Principle (Sustitución de Liskov): Cualquier implementación de una interfaz (como SessionStorage, BookRepository o un adaptador de hardware) puede sustituirse sin alterar el comportamiento esperado por las capas superiores.

I — Interface Segregation Principle (Segregación de Interfaces): Interfaces pequeñas y específicas por capacidad (por ejemplo, separar lectura/escritura de sesión o capacidades de hardware) en lugar de interfaces monolíticas con métodos no usados.

D — Dependency Inversion Principle (Inversión de Dependencias): presentation y domain dependen de abstracciones; los detalles concretos (Retrofit 3, Room, DataStore, FCM, APIs de hardware) se inyectan desde data y di con Hilt.

6. Estructura Propuesta del Proyecto

app/src/main/java/com/tuequipo/biblioapp/
├── di/
│   ├── NetworkModule.kt
│   ├── DatabaseModule.kt
│   ├── StorageModule.kt
│   └── HardwareModule.kt
├── domain/
│   ├── model/
│   │   ├── User.kt
│   │   ├── Book.kt
│   │   ├── Loan.kt
│   │   └── Reservation.kt
│   ├── repository/
│   │   ├── AuthRepository.kt
│   │   ├── BookRepository.kt
│   │   ├── LoanRepository.kt
│   │   └── SessionRepository.kt
│   └── usecase/
│       ├── LoginUseCase.kt
│       ├── RegisterUseCase.kt
│       ├── GetBooksUseCase.kt
│       ├── RequestLoanUseCase.kt
│       └── ReturnBookUseCase.kt
├── data/
│   ├── local/
│   │   ├── BiblioDatabase.kt
│   │   ├── BookDao.kt
│   │   ├── BookEntity.kt
│   │   └── SessionDataStore.kt
│   ├── remote/
│   │   ├── BiblioApiService.kt
│   │   ├── AuthInterceptor.kt
│   │   └── dto/
│   ├── hardware/
│   │   ├── ScannerManager.kt
│   │   ├── LocationManager.kt
│   │   └── BiometricAuthManager.kt
│   ├── notifications/
│   │   └── BiblioFirebaseMessagingService.kt
│   └── repository/
│       ├── AuthRepositoryImpl.kt
│       ├── BookRepositoryImpl.kt
│       └── LoanRepositoryImpl.kt
├── presentation/
│   ├── navigation/
│   │   └── AppNavGraph.kt
│   ├── theme/
│   │   └── Theme.kt
│   └── screens/
│       ├── login/
│       ├── register/
│       ├── contact/
│       ├── catalog/
│       ├── loans/
│       └── profile/
└── BiblioApp.kt


7. Puesta en Marcha y Flujo de Trabajo en Pareja

Clonar el repositorio:

git clone <URL_DEL_REPOSITORIO>


Configurar dependencias y Firebase:

Revisar gradle/libs.versions.toml para verificar versiones de Compose Material 3, Navigation Compose, Hilt, Retrofit 3, kotlinx.serialization, Room y Firebase.

Levantar el backend de desarrollo (carpeta hermana `../biblioapp-backend`: `npm install`, `npm start`) y exponerlo por HTTPS con un tunel, por ejemplo `cloudflared tunnel --url http://localhost:3000`. La URL HTTPS resultante termina en `/`.

Añadir `API_BASE_URL=https://<tu-tunel>/` en `local.properties` (gitignored). También se puede pasar con `-PAPI_BASE_URL=...` al compilar.

Firebase Cloud Messaging:

1. Crear un proyecto en Firebase Console y añadir una app Android con el paquete `com.jp.biblioteca_mvp_android`.
2. Descargar `google-services.json` en `app/` (el plugin de Google Services se aplica solo si el archivo existe).
3. En Configuración del proyecto → Cuentas de servicio, generar una clave privada y guardarla como `../biblioapp-backend/service-account.json` (gitignored).
4. Crear `../biblioapp-backend/.env` con `FIREBASE_SERVICE_ACCOUNT=C:\ruta\biblioapp-backend\service-account.json` y reiniciar `npm start`; el log debe mostrar «FCM habilitado».
5. Probar con un dispositivo registrado usando `POST /devices/test` con el token de sesión.

Los permisos de hardware (cámara, ubicación, biometría, notificaciones) ya están declarados en AndroidManifest.xml.

Convención de trabajo en Git:

Trabajar en ramas por feature o historia de usuario (feat/hu-01-login, feat/catalog-room, etc.).

Realizar commits frecuentes, atómicos y descriptivos (ej. feat(auth): agregar interceptor Bearer en OkHttp).

8. Entregables Asociados al Proyecto

Documento de Ingeniería de requerimientos validando alcance, roles, procesos de negocio, historias de usuario y pantallas obligatorias.

Repositorio en GitHub con el código fuente del MVP Android y este README.md.

Evidencia de evaluación alineada con la Rúbrica de evaluación Proyecto Unidad 4.
