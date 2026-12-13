# FoodOnTheGo

Proyecto de fin de grado de DAM (2024–2025) de JLC Software Studio: aplicación Android de pedidos de comida a domicilio. Este repositorio contiene el código original de Android Studio, recursos de interfaz y pruebas, con las modificaciones de privacidad descritas abajo. La antigua página auxiliar de eliminación de cuentas está despublicada; su historial queda en un repositorio separado.

## Abrir el proyecto

- Usa Android Studio, JDK 17 y Android SDK Platform 34. El proyecto fija Android Gradle Plugin 8.5.0, el wrapper Gradle 8.9, `minSdk 28` y `targetSdk 34`.
- Se restauró el wrapper oficial de Gradle 8.9 y se fijó el checksum de la distribución.
- Abre la raíz y deja que Android Studio configure el SDK local y sincronice Gradle. No copies el archivo `local.properties` de otro equipo.
- Para compilar solo la variante de depuración: `./gradlew :app:assembleDebug` (en Windows, `gradlew.bat :app:assembleDebug`).
- Prueba en un emulador limpio y con datos ficticios. El proyecto académico no está validado para producción ni se ha probado aquí en un dispositivo real.

## Diferencias de seguridad respecto a la copia original

- No se importaron claves, datos de usuarios, bases de datos reales, APK, artefactos de compilación, carpetas de caché o configuración personal del IDE.
- El cliente ya no tiene credenciales SMTP ni envía contraseñas actuales por correo. El botón de recuperación informa de que el servicio no está configurado. No debe reintroducirse ningún secreto en los recursos Android ni en el APK. Una futura recuperación real necesita un backend y enlaces de un solo uso, no el envío de contraseñas.
- Una base Room nueva no crea cuentas privilegiadas con datos ni contraseñas prefijados. Los esquemas y la migración original se conservan; no debe usarse con bases de datos antiguas que contengan información real.
- Los canales de ayuda quedan desactivados hasta configurar contactos públicos del proyecto en `support_email` y `support_whatsapp`. Las pruebas usan datos ficticios y dominios reservados.
- La configuración local del SDK y del JDK se mantiene fuera de Git. No copies ninguna credencial usada en el proyecto histórico.

El código conserva los créditos originales de autoría. Que el repositorio sea visible no implica una licencia de reutilización. Las dependencias, recursos y marcas conservan sus propios términos.
