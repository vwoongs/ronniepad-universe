// Configuración pública estándar de Firebase Web para Ronniepad.
// Para activar la sincronización en la nube desde tu propio dominio web:
// 1. Abre Firebase Console → Proyecto "gen-lang-client-0394816600" → Configuración del proyecto.
// 2. Añade una app Web (</>) y copia el objeto firebaseConfig en las constantes de abajo.
// 3. En Authentication → Settings → Authorized domains, agrega tu dominio de Hosting.
// Mientras `appId` esté vacío o sea de ejemplo, el Modo Invitado en localStorage funcionará al 100%.

export const RONNIEPAD_FIREBASE_CONFIG = {
  apiKey: "REPLACE_WITH_WEB_API_KEY",
  authDomain: "gen-lang-client-0394816600.firebaseapp.com",
  projectId: "gen-lang-client-0394816600",
  storageBucket: "gen-lang-client-0394816600.firebasestorage.app",
  messagingSenderId: "80502311348",
  appId: "REPLACE_WITH_WEB_APP_ID"
};

export const FIRESTORE_DATABASE_ID =
  "ai-studio-android-ronniepa-840bd2bf-71d1-43a6-a90a-d5cf2afb2904";

export const ADMIN_EMAILS = ["semprunveronica77@gmail.com"];

export function isFirebaseWebConfigured() {
  return (
    RONNIEPAD_FIREBASE_CONFIG.apiKey &&
    !RONNIEPAD_FIREBASE_CONFIG.apiKey.startsWith("REPLACE_") &&
    RONNIEPAD_FIREBASE_CONFIG.appId &&
    !RONNIEPAD_FIREBASE_CONFIG.appId.startsWith("REPLACE_")
  );
}
