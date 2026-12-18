# Ronniepad Web Companion (PWA)

Versión web progresiva (instalable en celular, tablet y computadora) sincronizada en tiempo real con la app Android de **Ronniepad**, con soporte completo de **Perfil de Invitado** en `localStorage` y migración segura a **Google Sign-In + Firebase Firestore**.

## Qué incluye
- **Modo Invitado local (`localStorage`)**: crea tu perfil en segundos sin cuenta y usa todas las secciones; incluye banner amigable para respaldar en la nube con Google.
- **Migración segura Invitado → Nube**: si la cuenta de Google es nueva, sube automáticamente todo tu progreso local; si ya existe una partida en la nube, pide confirmación antes de reemplazar datos y permite exportar una copia JSON.
- **Sincronización bidireccional en tiempo real**: usa la misma base de datos nombrada de Firebase Firestore que la app Android (`ai-studio-android-ronniepa-840bd2bf-71d1-43a6-a90a-d5cf2afb2904`).
- **Módulos completos**: Habitación, Merge y Pedidos con Amor (con los temas ordenados *Android → iOS → Celular Retro → WhatsApp → Moderno* y barra sincronizada), Historias, Diario, Calendario, Tracker de Ciclo y Tracker de Citas Médicas separados, Pomodoro, MyWorld, Perfil/Posts y Apariencia.

## Cómo publicarla en Firebase Hosting (2 pasos)
1. En **Firebase Console** → proyecto `gen-lang-client-0394816600` → **Configuración del proyecto**:
   - Agrega una app **Web (`</>`)** y pega `apiKey` y `appId` en `web-companion/firebase-config.js`.
   - En **Authentication → Settings → Authorized domains**, confirma que tu dominio `*.web.app` / `*.firebaseapp.com` esté autorizado para Google Sign-In.
2. Desde la raíz del repositorio, ejecuta:
   ```bash
   firebase deploy --only hosting
   ```
   ¡Listo! La carpeta `web-companion` quedará publicada como PWA instalable.
