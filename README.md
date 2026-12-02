# Induztek Protocolos

AplicaciÃ³n Android para registrar pruebas elÃ©ctricas en terreno. Las operaciones de pruebas usan Retrofit para comunicarse con un backend monolÃ­tico Spring Boot. El backend persiste los datos en MySQL o en el mÃ³dulo MariaDB de XAMPP. Android conserva los datos locales con Room.

## Integrantes

- Xaviera Bradanovich
- Ossmar Herrera

## Funcionalidades

- Inicio de sesiÃ³n local con menÃºs para administraciÃ³n y tÃ©cnicos.
- Registro y ediciÃ³n de pruebas con cÃ³digo de equipo, empresa, mediciones y observaciones.
- Captura de fotos con CameraX y registro de ubicaciÃ³n con los permisos de Android. Ambos datos son opcionales.
- Historial con bÃºsqueda por equipo o empresa y comparaciÃ³n con la prueba anterior mÃ¡s reciente del mismo cÃ³digo.
- AdministraciÃ³n de usuarios y tipos de usuario. El catÃ¡logo de empresas se puede ampliar desde el formulario.

## CÃ³mo ejecutar

1. Desde la carpeta que contiene este README, abre PowerShell y ejecuta `powershell -ExecutionPolicy Bypass -File .\Iniciar-Backend.ps1`. El script usa el motor de XAMPP y crea una base local de demostraciÃ³n separada. Si XAMPP estÃ¡ instalado en otra carpeta, pasa su ruta con `-XamppRoot`. MantÃ©n la terminal abierta.
2. Comprueba el backend en `http://127.0.0.1:8083/api/pruebas/contador`. Si prefieres arrancarlo a mano, configura la base `induztek_protocolos` y las variables `DB_URL`, `DB_USER`, `DB_PASSWORD`, y ejecuta `.\mvnw.cmd spring-boot:run` desde `backend` con Java 21.
3. Abre la carpeta raíz del repositorio en Android Studio.
4. Selecciona JDK 17 para Gradle e instala Android SDK 36 desde el SDK Manager. Sincroniza el proyecto para descargar las dependencias. El proyecto incluye el wrapper de Gradle 8.13.
5. Instala `entrega/InduztekProtocolos-release.apk` en un emulador limpio del mismo computador. TambiÃ©n puedes ejecutar el mÃ³dulo `app` desde Android Studio para desarrollo. La app usa `http://10.0.2.2:8083/api/` para llegar al backend desde el emulador.
6. Ingresa con la cuenta local de demostraciÃ³n `admin@duoc.cl` y la contraseÃ±a `admin123`.

Para generar el APK desde PowerShell, ejecuta `.\gradlew.bat :app:assembleDebug` desde la carpeta raíz del repositorio.

## DemostraciÃ³n y pruebas

1. Crea una prueba ficticia con el equipo `TAB-01` y mediciones `1.25` y `2.5` mientras el backend estÃ© funcionando.
2. Abre `http://127.0.0.1:8083/api/pruebas` y verifica el registro y sus mediciones. Edita la prueba desde Android y vuelve a consultar el mismo ID numÃ©rico.
3. Si el guardado ocurre sin conexiÃ³n, el registro puede quedar solo en Room. La demostraciÃ³n de comunicaciÃ³n exige confirmar el registro en la API.

- Android tiene dos pruebas unitarias, para guardar y eliminar una prueba con el servidor y Room. Ejecuta `.\gradlew.bat :app:testDebugUnitTest` desde raíz del repositorio.
- Spring Boot conserva una prueba de integraciÃ³n con H2 en memoria. Ejecuta `.\mvnw.cmd test` desde `backend`.
- El APK `release` se firma con el JKS privado del proyecto. El almacÃ©n y su contraseÃ±a se guardan por separado.

## OrganizaciÃ³n del cÃ³digo

| Carpeta | Responsabilidad |
| --- | --- |
| `navegations` | Rutas, menÃº y navegaciÃ³n entre pantallas. |
| `view` | Pantallas Compose, tema, animaciones y utilidades de cÃ¡mara. |
| `viewmodels` | Estado de sesiÃ³n, operaciones de la app y reglas de validaciÃ³n. |
| `repository` | Entidades, DAO y configuraciÃ³n de Room sobre SQLite. |
