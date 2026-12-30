# MiEmprendimiento

Aplicación Android desarrollada por Agustín Tomás Wilson para gestionar un pequeño emprendimiento, con almacenamiento local.

## Funcionalidades

- Dashboard con indicadores de ventas e inventario.
- Catálogo y búsqueda de productos.
- Gestión de stock: ingreso, egreso, ajustes e historial de movimientos.
- Registro, consulta y gestión de ventas.
- Gestión de clientes e importación de contactos con autorización del usuario.

La aplicación se encuentra en desarrollo. Algunas opciones de la interfaz están previstas para futuras versiones.

## Tecnologías

- Kotlin con Jetpack Compose y Material 3.
- Android, navegación y ViewModels.
- Room sobre SQLite para persistencia local, con entidades, DAOs, repositorios y migraciones.
- Gradle Wrapper y KSP.

## Estructura

- `app/src/main/java/com/miemprendimiento/app/data`: persistencia, entidades, DAOs y repositorios.
- `app/src/main/java/com/miemprendimiento/app/navigation`: navegación.
- `app/src/main/java/com/miemprendimiento/app/ui`: pantallas y tema.
- `app/src/main/java/com/miemprendimiento/app/viewmodel`: lógica de presentación.
- `app/schemas`: esquemas versionados de Room.

## Ejecutar

Abrir la carpeta raíz del proyecto en Android Studio y sincronizar Gradle.

La configuración suministrada utiliza Gradle 9.6.0, Android Gradle Plugin 9.5.3, SDK de compilación 37, mínimo API 26 (Android 8.0), y toolchain Java 25. Instalar las herramientas correspondientes si hacen falta. Android Studio genera `local.properties` con la ruta del SDK de cada equipo.

En Windows, para compilar una APK debug:

```powershell
.\gradlew.bat assembleDebug
```

En Linux/macOS:

```bash
./gradlew assembleDebug
```

La APK se genera normalmente en `app/build/outputs/apk/debug/`.

El permiso READ_CONTACTS se utiliza para importar clientes; la aplicación mantiene su información en almacenamiento local. Antes de distribuir una versión final, realizar pruebas y revisar permisos, copias de seguridad y firma de publicación.

## Autor

Agustín Tomás Wilson — [GitHub](https://github.com/wilson2204).

