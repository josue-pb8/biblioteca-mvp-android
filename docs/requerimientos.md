# BiblioApp — Documento de Ingeniería de Requerimientos (MVP · Unidad 4)

## 1. Dominio del problema

Una biblioteca necesita digitalizar la consulta de su acervo, el préstamo y la
devolución de ejemplares, la reserva de libros prestados y la comunicación con
sus usuarios. El MVP entrega una app Android nativa (Kotlin, Compose) que
consume una API REST sobre HTTPS y conserva datos localmente con Room.

**Propuesta de valor:** que un lector encuentre y solicite un libro en minutos y
que el bibliotecario mantenga el inventario y los préstamos al día desde el
móvil.

## 2. Alcance del MVP

Incluido:

- Autenticación (login, registro, cierre de sesión) y contacto.
- Catálogo con búsqueda por título, autor, categoría o ISBN y detalle.
- Solicitud, renovación y devolución de préstamos; historial.
- Reserva y cancelación de reservas.
- Panel del bibliotecario: resumen, inventario CRUD, devoluciones y avisos.
- Persistencia local (Room) y remota (API REST).
- Hardware: cámara (ISBN/QR), GPS y biometría.
- Recordatorios de devolución locales (WorkManager) y push (FCM).

Fuera de alcance (fase 2): aplicación web, gestión avanzada de lectores,
sanciones, multi-sucursal real, pagos y escaneo para préstamo/devolución.

## 3. Actores y roles

| Rol | Descripción | Permisos |
|---|---|---|
| Lector (`READER`) | Usuario final de la biblioteca | Catálogo, detalle, préstamos, reservas, historial, perfil |
| Bibliotecario (`LIBRARIAN`) | Personal de la biblioteca | Todo lo del lector (sin solicitar préstamos), panel con inventario CRUD, devoluciones y supervisión |

La app restringe la ruta `admin` a `LIBRARIAN` y oculta las acciones de
préstamo/reserva cuando la sesión es de bibliotecario.

## 4. Procesos de negocio

1. **Gestión de catálogo y búsqueda:** consulta, filtrado, detalle y
   administración del inventario según el rol.
2. **Préstamos y devoluciones:** solicitud, seguimiento de fechas, renovación,
   devolución e historial.
3. **Reservas y avisos:** reserva de ejemplares no disponibles, cancelación y
   recordatorios de vencimiento 2 días antes y el mismo día.
4. **Acceso, cuenta y contacto:** registro, login, cierre de sesión, biometría y
   mensajes de contacto (transversal a los anteriores).

## 5. Historias de usuario

### Proceso 0 — Acceso, cuenta y contacto

| ID | Historia | Criterios de aceptación | Evidencia |
|---|---|---|---|
| HU-01 | Como usuario no autenticado quiero iniciar sesión | Credenciales válidas → sesión guardada y catálogo; inválidas → error | `LoginScreen`, `AuthRepositoryImpl`, `POST /auth/login` |
| HU-02 | Como usuario nuevo quiero registrarme | Nombre, correo y contraseña válidos → cuenta creada y sesión | `RegisterScreen`, `POST /auth/register` |
| HU-03 | Como usuario quiero enviar un mensaje de contacto | Campos completos → confirmación de envío | `ContactScreen`, `POST /contact` |
| HU-04 | Como usuario quiero cerrar sesión | Se limpia la sesión activa y se vuelve a login | `ProfileScreen`, `LogoutUseCase` |
| HU-05 | Como usuario quiero entrar con biometría | Huella/rostro válido → sesión de la última cuenta recordada | `LoginScreen`, `BiometricAuthManager` |

### Proceso 1 — Gestión de catálogo y búsqueda

| ID | Historia | Criterios de aceptación | Evidencia |
|---|---|---|---|
| HU-06 | Como lector quiero ver el catálogo con disponibilidad | Lista con título, autor y copias disponibles | `CatalogScreen`, `GET /books` |
| HU-07 | Como lector quiero buscar por título, autor, categoría o ISBN | El filtro se aplica mientras escribo o al escanear | `CatalogViewModel`, `BookDao.observeBooks` |
| HU-08 | Como lector quiero ver el detalle de un libro | Muestra sinopsis, ISBN y disponibilidad | `BookDetailScreen`, `GET /books/{id}` |
| HU-09 | Como bibliotecario quiero registrar un libro | Formulario válido → aparece en inventario y catálogo | `AdminScreen`, `POST /books` |
| HU-10 | Como bibliotecario quiero editar o eliminar un libro | Cambios reflejados en catálogo e inventario | `AdminScreen`, `PUT/DELETE /books/{id}` |

### Proceso 2 — Préstamos y devoluciones

| ID | Historia | Criterios de aceptación | Evidencia |
|---|---|---|---|
| HU-11 | Como lector quiero solicitar un préstamo disponible | Se crea el préstamo y baja la disponibilidad | `BookDetailScreen`, `POST /loans` |
| HU-12 | Como lector quiero consultar mis préstamos | Lista con estado y fecha límite | `LoansScreen`, `GET /loans` |
| HU-13 | Como lector quiero renovar un préstamo vigente | Se extiende la fecha si es renovable | `LoansScreen`, `POST /loans/{id}/renew` |
| HU-14 | Como lector quiero consultar mi historial | Lista de préstamos devueltos con fechas | `HistoryScreen` |
| HU-15 | Como bibliotecario quiero registrar devoluciones | El préstamo cambia a devuelto y sube la disponibilidad | `AdminScreen`, `POST /loans/{id}/return` |

### Proceso 3 — Reservas y avisos

| ID | Historia | Criterios de aceptación | Evidencia |
|---|---|---|---|
| HU-16 | Como lector quiero reservar un libro prestado | Se crea reserva pendiente | `CatalogScreen`, `POST /reservations` |
| HU-17 | Como lector quiero cancelar una reserva | La reserva desaparece de la lista | `LoansScreen`, `DELETE /reservations/{id}` |
| HU-18 | Como usuario quiero recibir recordatorios de devolución | Aviso 2 días antes y el día del vencimiento | `LoanReminderWorker`, `BiblioFirebaseMessagingService` |

## 6. Pantallas obligatorias

| Pantalla | Ruta | Estado |
|---|---|---|
| Login | `login` | Implementada |
| Register | `register` | Implementada |
| Contacto | `contact` | Implementada |

Pantallas del dominio: catálogo, detalle, préstamos, historial, perfil, panel
bibliotecario, escáner y sedes.

## 7. Hardware (mínimo 3)

| Tipo | Uso en el producto | Implementación |
|---|---|---|
| Cámara | Escaneo de ISBN/QR para buscar y agilizar préstamos/devoluciones | CameraX + ML Kit Barcode (`IsbnScannerScreen`) |
| GPS / ubicación | Ubicar sedes y validar presencia | `FusedLocationProviderClient` (`HardwareManagers`) |
| Biometría | Acceso rápido y confirmación de identidad | `BiometricPrompt` (`BiometricAuthManager`) |

## 8. Recordatorios y notificaciones

- Permiso `POST_NOTIFICATIONS` solicitado en `MainActivity`.
- Canal `biblio_alerts` con nombre "Avisos BiblioApp".
- Recordatorio local con `WorkManager`: se programa a las 09:00 hora del
  dispositivo y revisa los préstamos activos del lector.
- Se avisa **2 días antes** del vencimiento y **el mismo día** del vencimiento.
- Anti-duplicados con `ReminderPreferences` (DataStore); la clave es
  `loanId|dueDate|tipo`.
- FCM con `BiblioFirebaseMessagingService`; el token se registra en
  `POST /devices` después del login y se elimina con `DELETE /devices` al cerrar
  sesión.
- El backend envía los mismos recordatorios a las 09:00 (zona `TZ`, por defecto
  `America/Mexico_City`) cuando FCM está configurado.
- Los mensajes FCM son **data-only** para que el cliente aplique el mismo
  anti-duplicados que el recordatorio local.
- Configuración de FCM (pasos):
  1. Crear un proyecto en Firebase Console y añadir una app Android con el
     paquete `com.jp.biblioteca_mvp_android`.
  2. Descargar `google-services.json` y colocarlo en `app/`. El plugin de
     Google Services se aplica automáticamente cuando el archivo existe
     (`app/build.gradle.kts`).
  3. En *Configuración del proyecto → Cuentas de servicio*, generar una clave
     privada y guardarla como `server/service-account.json` (ignorado por Git).
  4. Crear `server/.env` con
     `FIREBASE_SERVICE_ACCOUNT=C:\ruta\server\service-account.json`.
  5. Reiniciar `npm start`; el log debe mostrar «FCM habilitado».
  - Alternativa sin archivo: definir `GOOGLE_APPLICATION_CREDENTIALS` o el JSON
    de la service account en línea en la misma variable.
  - Sin credenciales, el servidor arranca con FCM deshabilitado y los
    recordatorios locales siguen funcionando.
- **Estado:** recordatorio local verificado en dispositivo. El push real se
  activa al colocar `app/google-services.json` y la service account; se valida
  con `POST /devices/test`.

## 9. Arquitectura y stack

- **presentation:** Compose Material 3, Navigation Compose, ViewModel +
  `StateFlow` observado con `collectAsStateWithLifecycle`.
- **domain:** modelos, interfaces de repositorio y casos de uso puros.
- **data:** Retrofit 3 + kotlinx.serialization + OkHttp (interceptor Bearer),
  Room (SQLite), DataStore para la sesión, hardware y FCM.
- **di:** Hilt.
- **Dependencias:** Version Catalog (`gradle/libs.versions.toml`).
- **Red:** HTTPS + `Authorization: Bearer <token>`.

## 10. API REST

| Método | Ruta | Descripción | Auth |
|---|---|---|---|
| GET | `/health` | Estado del servicio | No |
| POST | `/auth/login` | Inicio de sesión | No |
| POST | `/auth/register` | Registro de lector | No |
| POST | `/contact` | Mensaje de contacto | No |
| POST | `/devices` | Registrar token FCM del usuario | Sí |
| DELETE | `/devices?token=...` | Eliminar token FCM del usuario | Sí |
| POST | `/devices/test` | Enviar push de prueba al usuario | Sí |
| GET | `/books` | Listar catálogo | Sí |
| GET | `/books/{id}` | Detalle de libro | Sí |
| POST | `/books` | Crear libro | Bibliotecario |
| PUT | `/books/{id}` | Actualizar libro | Bibliotecario |
| DELETE | `/books/{id}` | Eliminar libro | Bibliotecario |
| GET | `/loans` | Préstamos (propios o todos si es bibliotecario) | Sí |
| POST | `/loans` | Solicitar préstamo | Lector |
| POST | `/loans/{id}/renew` | Renovar préstamo | Sí |
| POST | `/loans/{id}/return` | Registrar devolución | Bibliotecario |
| GET | `/reservations` | Reservas (propias o todas si es bibliotecario) | Sí |
| POST | `/reservations` | Reservar libro | Lector |
| DELETE | `/reservations/{id}` | Cancelar reserva | Sí |

Respuestas en JSON. Libros, préstamos y reservas usan `snake_case` en los campos
compuestos (`available_copies`, `book_id`, `due_date`, etc.); el usuario usa
`role` en mayúsculas (`READER`, `LIBRARIAN`).

### Backend de desarrollo

- Implementado en `server/` con Node.js, Express y `node:sqlite`.
- Arranque: `cd server`, `npm install`, `npm start`; escucha en
  `http://0.0.0.0:3000` y siembra `server/biblio.sqlite` en el primer arranque.
- La URL base de la API se resuelve, en orden, desde `-PAPI_BASE_URL`, la clave
  `API_BASE_URL` en `local.properties`, la variable de entorno `API_BASE_URL` o
  el valor por defecto; siempre se normaliza para terminar en `/`.
  - Recomendado: añadir `API_BASE_URL=https://<host>/` en `local.properties` y
    compilar con `.\gradlew.bat :app:assembleDebug`.
- Para HTTPS en pruebas, exponer el puerto con un túnel, por ejemplo
  `cloudflared tunnel --url http://localhost:3000`, y usar la URL `https://...`
  resultante. Las URLs gratuitas son temporales y pueden cambiar al reiniciar.
- Verificado en dispositivo: login de lector y bibliotecario, catálogo desde
  el servidor, préstamo/devolución y panel con datos remotos.
- Recordatorios: `npm start` registra la tarea diaria a las 09:00; con
  `FIREBASE_SERVICE_ACCOUNT` definido envía el push, y sin él informa
  "FCM deshabilitado" sin impedir el arranque.
- Endpoint de prueba push: con un dispositivo registrado,
  `POST /devices/test` con el token de sesión envía un mensaje de prueba.

## 11. Modelo de datos (Room)

- `books(id, title, author, category, isbn, synopsis, availableCopies, totalCopies)`
- `loans(id, bookId, bookTitle, userId, loanDate, dueDate, returnDate, status, renewable)`
- `reservations(id, bookId, bookTitle, userId, status, createdAt)`

La sesión (`token`, usuario y rol) se guarda en DataStore detrás de
`SessionRepository`; se conserva una copia separada para el acceso biométrico.

## 12. Requisitos no funcionales

- UI 100 % Compose + Material 3, sin XML de pantallas.
- Sin bloquear el hilo principal: corrutinas y `viewModelScope`.
- Manejo de errores de red con mensajes al usuario.
- Sesión limpiada al cerrar sesión; el token no se registra en logs.
- Código organizado por capas y principios SOLID/KISS/YAGNI/DRY.

## 13. Trazabilidad de procesos → pantallas → API

| Proceso | Pantallas | Endpoints |
|---|---|---|
| Catálogo y búsqueda | Catálogo, Detalle, Admin | `/books` |
| Préstamos y devoluciones | Detalle, Préstamos, Historial, Admin | `/loans` |
| Reservas y avisos | Catálogo, Préstamos, FCM | `/reservations` |
| Acceso y contacto | Login, Register, Contacto, Perfil | `/auth`, `/contact` |

## 14. Credenciales de demostración

Backend de desarrollo (`server/`):

| Rol | Correo | Contraseña |
|---|---|---|
| Lector | `lector@biblio.app` | `1234` |
| Bibliotecario | `admin@biblio.app` | `1234` |

Sin backend disponible, la app en `DEBUG` usa datos de demostración locales.

## 15. Evidencia de aceptación

- `.\gradlew.bat :app:testDebugUnitTest` → pruebas unitarias en verde.
- `.\gradlew.bat :app:assembleDebug` → APK generado.
- Backend `server/` probado con `Invoke-RestMethod`: login, catálogo, préstamo,
  renovación, devolución, reserva y contacto.
- App verificada contra la API HTTPS: el catálogo mostró un libro sembrado solo
  en el servidor y las peticiones aparecieron en el log del backend.
- Devolución en modo demo persistida localmente cuando la API no está disponible.
- Pruebas en dispositivo: login lector/bibliotecario, biometría, catálogo,
  préstamo, devolución, reserva y panel administrador.
- Recordatorio local verificado: con un préstamo que vencía en 2 días se mostró
  «Kotlin in Action» vence el 8 de diciembre. Tienes 2 días para devolverlo.
- Registro de token y prueba FCM: `POST /devices` respondió 201 y
  `POST /devices/test` respondió 503 al no haber service account configurada.
