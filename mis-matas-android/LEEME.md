# Mis matas: app para Android

App para llevar el registro de agua de tus matas, con un recordatorio diario.
Tus datos se guardan en el teléfono.

## Opción A: con Android Studio (en tu computador)
1. Instala Android Studio (gratis): https://developer.android.com/studio
2. Descomprime esta carpeta. En Android Studio: File > Open > elige la carpeta `mis-matas-android`.
3. Espera a que termine de sincronizar (la primera vez descarga cosas y tarda unos minutos).
4. Menú Build > Build App Bundle(s) / APK(s) > Build APK(s).
5. Cuando termine, toca "locate": ahí está `app-debug.apk`.
6. Pasa ese archivo al celular (por WhatsApp, Drive o cable) y ábrelo.
   Android te pedirá permitir "instalar apps desconocidas": acéptalo para esa app.

## Opción B: sin instalar nada, con GitHub
1. Crea una cuenta en https://github.com y un repositorio nuevo.
2. Sube todo el contenido de esta carpeta (incluida la carpeta oculta `.github`).
3. Ve a la pestaña "Actions": se construye sola. Al terminar (unos 5 minutos)
   entra a la ejecución y descarga "MisMatas-apk".
4. Descomprime, pasa el .apk al celular e instálalo.

## Al abrir la app
- Acepta el permiso de notificaciones para recibir el recordatorio.
- Abajo puedes cambiar la hora del recordatorio o apagarlo.
