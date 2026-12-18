# Ronniepad ♡
A little space for all the things you love.

Aplicación Android nativa (Kotlin + Jetpack Compose + Material 3) que combina compañero virtual, juego Merge 7×9 con pedidos románticos y novela visual otome con decisiones ramificadas y sincronización en la nube.

## Funcionalidades principales
- **My Room (Home):** Interacción directa con 6 acompañantes (Jasper, Johannes, June, Jiwan, Dante y J.T.), vestuario por conjuntos o prendas individuales, decoración de habitación y entrega de regalos desde el tablero.
- **Merge 7×9 y Pedidos con Amor:** 3 generadores (*Tesoros*, *Neceseres*, *Pensamientos*) con multiplicador `x1`/`x2`/`x3`, almacén de 6 espacios, organización automática, venta y pedidos especiales de los chicos y NPCs/Extras (Mika, Elliot, Clara, Sora, Noel y cualquier extra añadido).
- **Stories & My Memories:** Mapa de episodios, ramas alternativas, editor *Studio Creadora* con episodios gratis o de pago por monedas y requisito configurable de nivel de afinidad, lector de novela visual con modo Auto y galería de recuerdos (*CGs*, *Títulos*, *Conjuntos* y *Muebles*).
- **My Profile & Temas:** Tema predeterminado **Normal en Rosa**, patrones sutiles de fondo (*Cuadrícula*, *Cuadernos*, *Estrellas*, *Hojas/Plantas*, *Flores*, *Luna*, *Huellitas*, entre otros), perfil editable, personaje favorito y galería.
- **More, Diario y Monetización opcional:** Diario con **Modo Simple** (predeterminado) y **Modo Avanzado** (BBCode, estilos y stickers), tienda con Google Play Billing y boutique con monedas, regalos diarios, códigos promocionales, anuncios con recompensa opcionales vía AdMob (`+30 ⚡`), Pomodoro con *Study With Me*, calendario, calculadora y ajustes.
- **Nube con Google:** Inicio de sesión con Google (Credential Manager) y respaldo automático en Cloud Firestore con caché local offline.

---

## Sección Máster de Colores (Chicos, NPCs y Extras)

Todos los colores base de los personajes están centralizados para editarse fácilmente desde un único archivo en el código:

- **Archivo Máster:** `app/src/main/java/com/example/ronniepad/ui/theme/CharacterMasterColors.kt`

### 1. Colores base de los 6 Chicos (`boyBaseColorsHex`)
Dentro de `CharacterMasterColors.boyBaseColorsHex` puedes editar el valor hexadecimal (`0xFFRRGGBB`) de cada chico:
- `jasper` — Jasper (`0xFF8B5CF6L`)
- `johannes` — Johannes (`0xFFD6B48FL`)
- `june` — June (`0xFF4CAF7DL`)
- `jiwan` — Jiwan (`0xFF9CA3AFL`)
- `dante` — Dante (`0xFF4F7CACL`)
- `jt` — J.T. (`0xFFE06D6DL`)

Estos colores aplican automáticamente en toda la app: botones resaltados, perfiles, banners, diálogos VN, etiquetas en Myworld, pedidos de Merge, barra superior y temas de cada chico.

### 2. Colores base de NPCs y Personajes Extras (`npcBaseColorsHex`)
Dentro de `CharacterMasterColors.npcBaseColorsHex` aparecen automáticamente todos los NPCs base y todos los NPCs/extras creados:
- **NPCs base:** `mika`, `elliot`, `clara` (`CompanionsCatalog.kt`)
- **NPCs / Extras:** `sora`, `noel` (`ExtraNpcsCatalog.kt`)

**Cómo añadir un nuevo NPC o Extra y darle color:**
1. Agrega el NPC o extra en `app/src/main/java/com/example/ronniepad/data/npcs/ExtraNpcsCatalog.kt` definiendo su `id` y usando `CharacterMasterColors.npcBaseColorHex("tu_id", 0xFFRRGGBBL)`.
2. Agrega `"tu_id" to 0xFFRRGGBBL` en `CharacterMasterColors.npcBaseColorsHex` (o edita su `signatureColorHex` en `NpcInfo`).
3. Su color se reflejará automáticamente en Pedidos con Amor, Myworld (posts, perfil y menciones `@`) y diálogos VN de Stories.

### 3. Color personalizable desbloqueable en Ajustes (In-Game)
Para cada uno de los 6 chicos, el usuario puede desbloquear la personalización de color en **More → Ajustes → Colores de los Chicos** al cumplir ambas condiciones:
1. Completar la **Ruta Verdadera** del chico (`trueRouteCompleted == true`).
2. Alcanzar el nivel máximo de rango de afinidad (**Nv. 12 — Obsesionado**).

Una vez desbloqueado, el color elegido en Ajustes (paleta o deslizadores RGB) sustituye dinámicamente el color de ese chico en toda la app y puede restaurarse a su color base en cualquier momento.

