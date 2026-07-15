# SendaVerde 🌿

SendaVerde es una aplicación Android diseñada para la gestión y exploración de especies en un entorno de reserva natural o parque botánico. La aplicación permite a los usuarios conocer a fondo la biodiversidad del lugar mediante el uso de tecnologías modernas como Firebase para datos en tiempo real y escaneo de códigos QR.

## 📱 ¿Qué hace la App?

La aplicación ofrece dos experiencias distintas según el tipo de usuario:

### Para Visitantes (Usuarios):
- **Exploración de Especies:** Visualización de una lista completa de especies con fotos y nombres.
- **Información Detallada:** Acceso a descripciones profundas, taxonomía y curiosidades de cada especie.
- **Ubicación:** Mapa o referencia de dónde encontrar a la especie dentro de la reserva.
- **Escaneo QR:** Escanea códigos físicos en la reserva para obtener información instantánea de la especie frente a ti.
- **Realidad Aumentada (AR):** Visualización interactiva de especies (Soporte técnico integrado mediante Unity).

### Para Administradores:
- **Gestión de Contenido:** Crear, actualizar y eliminar registros de especies.
- **Gestión de Multimedia:** Subida de imágenes a Firebase Storage.
- **Control de Acceso:** Gestión de otros administradores y seguridad de la cuenta.

---

## 🛠️ Tecnologías Utilizadas

- **Lenguaje:** Java ☕
- **Base de Datos:** Firebase Realtime Database (Sincronización en tiempo real y soporte offline).
- **Autenticación:** Firebase Auth (Login seguro con correo y Google).
- **Almacenamiento:** Firebase Storage (Para imágenes de las especies).
- **Arquitectura:** View Binding y Navigation Component para una navegación fluida.
- **UI/UX:**
  - [Material Design](https://material.io/) para componentes modernos y consistentes.
  - [Lottie](https://airbnb.io/lottie/) para animaciones vectoriales.
  - [Picasso](https://square.github.io/picasso/) para la carga eficiente y caché de imágenes.
- **Herramientas:** ZXing para el escaneo y procesamiento de códigos QR.

---

## 📂 Estructura del Proyecto

El código sigue una estructura organizada por funcionalidad para facilitar el mantenimiento:

```text
app/src/main/java/com/jalgoz/sendaverde/
├── adapters/      # Adaptadores para listas (RecyclerView) de especies y administradores.
├── dialogs/       # Diálogos personalizados para mensajes de error y confirmación.
├── models/        # Clases de datos (POJOs) como Species y Admin.
├── qr/            # Lógica y utilidades para el escaneo de códigos QR.
├── ui/            # Interfaz de Usuario
│   ├── admin/     # Actividades y fragmentos exclusivos para la gestión administrativa.
│   ├── user/      # Actividades y fragmentos orientados al usuario final.
│   └── fragments/ # Fragmentos de información de especie (detalles, imágenes, ubicación).
├── utils/         # Clases de apoyo, constantes y helpers globales.
├── MainActivity.java      # Punto de entrada principal para la vista de usuario.
├── MainActivityAdmin.java # Panel de administración principal.
└── LoadingActivity.java   # Splash screen y lógica de inicialización de datos.
```

---

## 🚀 Cómo levantar el proyecto

Para ejecutar SendaVerde localmente, sigue estos pasos:

1. **Clonar el repositorio:**
   ```bash
   git clone https://github.com/tu-usuario/SendaVerde.git
   ```

2. **Configurar Firebase:**
   - Ve a [Firebase Console](https://console.firebase.google.com/).
   - Crea un nuevo proyecto.
   - Registra una aplicación Android con el package name `com.jalgoz.sendaverde`.
   - Descarga el archivo `google-services.json` y colócalo en la carpeta `app/`.
   - En la consola de Firebase, habilita:
     - **Authentication** (Email/Password y Google).
     - **Realtime Database**.
     - **Storage**.

3. **Abrir en Android Studio:**
   - Importa el proyecto.
   - Espera a que Gradle sincronice todas las dependencias.

4. **Ejecutar:**
   - Conecta un dispositivo físico o inicia un emulador (API 23+).
   - Haz clic en el botón `Run`.

---

## 🛠️ Requisitos del Sistema

- **Android Studio** Arctic Fox (2020.3.1) o superior.
- **Java Development Kit (JDK):** 8 o superior.
- **Min SDK:** 23 (Android 6.0 Marshmallow).
- **Target SDK:** 31 (Android 12).

---

## 🏗️ Lo que NO utiliza actualmente
- **Kotlin:** El proyecto está desarrollado íntegramente en Java.
- **Jetpack Compose:** Utiliza el sistema tradicional de layouts XML.
- **Room/SQLite Local:** Los datos se gestionan y persisten principalmente a través de la nube con Firebase.

---
Desarrollado con el objetivo de fomentar la educación ambiental y la conservación.
