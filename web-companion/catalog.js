export const COMPANIONS = [
  {
    id: "jasper",
    name: "Jasper",
    role: "Programador tsundere",
    emoji: "🟣",
    color: "#8B5CF6",
    avatar: "./assets/img_char_jasper.png",
    bannerGradient: "linear-gradient(135deg, #2E1A47 0%, #6D28D9 52%, #C084FC 100%)",
    bannerMotif: "🎧 💻 ✨",
    greeting: "Oh, viniste a verme. Bueno… me alegra que estés aquí. ♡"
  },
  {
    id: "johannes",
    name: "Johannes",
    role: "Repostero dulce",
    emoji: "🎀",
    color: "#B88B5E",
    avatar: "./assets/img_char_johannes.png",
    bannerGradient: "linear-gradient(135deg, #6B4D30 0%, #C69C72 52%, #F6D5B0 100%)",
    bannerMotif: "🥐 🍓 🎀",
    greeting: "¡Hola, corazoncito! Guardé algo recién horneado para ti ♡"
  },
  {
    id: "june",
    name: "June",
    role: "Botánico sereno",
    emoji: "🍵",
    color: "#3F9A6D",
    avatar: "./assets/img_char_june.png",
    bannerGradient: "linear-gradient(135deg, #1E563B 0%, #3F9A6D 52%, #A7E8C3 100%)",
    bannerMotif: "🌿 🍵 🤍",
    greeting: "Qué calma tan bonita hace hoy. ¿Te sirvo un té verde?"
  },
  {
    id: "jiwan",
    name: "Jiwan",
    role: "Artista lunar",
    emoji: "🌙",
    color: "#6B7B93",
    avatar: "./assets/img_char_jiwan.png",
    bannerGradient: "linear-gradient(135deg, #1E293B 0%, #475569 52%, #94A3B8 100%)",
    bannerMotif: "🌙 🎨 ✨",
    greeting: "Estaba bocetando las estrellas… y apareces tú ♡"
  },
  {
    id: "dante",
    name: "Dante",
    role: "Estratega caballeroso",
    emoji: "👑",
    color: "#3E6BA3",
    avatar: "./assets/img_char_dante.png",
    bannerGradient: "linear-gradient(135deg, #172554 0%, #3E6BA3 52%, #93C5FD 100%)",
    bannerMotif: "👑 ♟️ 💠",
    greeting: "Tu rincón sigue luciendo digno de la realeza, Ronnie."
  },
  {
    id: "jt",
    name: "J.T.",
    role: "Novelista apasionado",
    emoji: "✒️",
    color: "#D65A5A",
    avatar: "./assets/img_char_jt.png",
    bannerGradient: "linear-gradient(135deg, #6E2525 0%, #D65A5A 52%, #FCA5A5 100%)",
    bannerMotif: "✒️ 📖 🍂",
    greeting: "¡Justo a tiempo! Acabo de escribir una escena inspirada en ti ✨"
  }
];

export const NPCS = {
  mika: {
    id: "mika",
    name: "Mika",
    role: "NPC • Repostería Cozy",
    emoji: "🍰",
    avatar: "./assets/img_npc_mika.png",
    color: "#E56B8D",
    bannerGradient: "linear-gradient(135deg, #9D174D 0%, #E56B8D 55%, #FBCFE8 100%)",
    bannerMotif: "🍰 🍓 🧁",
    bio: "Siempre horneando postres suaves y compartiendo recetas del barrio."
  },
  elliot: {
    id: "elliot",
    name: "Elliot",
    role: "NPC • Librería del Barrio",
    emoji: "☕",
    avatar: "./assets/img_npc_elliot.png",
    color: "#8C6239",
    bannerGradient: "linear-gradient(135deg, #5C3D22 0%, #8C6239 55%, #DEC09F 100%)",
    bannerMotif: "📚 ☕ 🕯️",
    bio: "Cuida la librería de la esquina y siempre recomienda novelas tranquilas."
  },
  clara: {
    id: "clara",
    name: "Clara",
    role: "NPC • Floristería Pastel",
    emoji: "🌸",
    avatar: "./assets/img_ronnie_avatar.png",
    color: "#E879A9",
    bannerGradient: "linear-gradient(135deg, #9D4EDD 0%, #E879A9 55%, #FDE2EC 100%)",
    bannerMotif: "🌸 🌷 🎀",
    bio: "Prepara ramos pastel cada mañana para alegrar las casas del vecindario."
  },
  sora: {
    id: "sora",
    name: "Sora",
    role: "NPC • Cafetería Nocturna",
    emoji: "🫖",
    avatar: "./assets/img_npc_mika.png",
    color: "#7B8CDE",
    bannerGradient: "linear-gradient(135deg, #312E81 0%, #7B8CDE 55%, #C7D2FE 100%)",
    bannerMotif: "🫖 🌙 ✨",
    bio: "Barista amable de la esquina que siempre guarda té caliente para Ronnie."
  },
  noel: {
    id: "noel",
    name: "Noel",
    role: "NPC • Estudio de Fotografía",
    emoji: "📷",
    avatar: "./assets/img_npc_elliot.png",
    color: "#5FA896",
    bannerGradient: "linear-gradient(135deg, #134E4A 0%, #5FA896 55%, #CCFBF1 100%)",
    bannerMotif: "📷 🎞️ ✨",
    bio: "Fotógrafo freelance que captura los momentos especiales del barrio."
  },
  ronniepad_news: {
    id: "ronniepad_news",
    name: "Ronniepad News",
    role: "Boletín Oficial",
    emoji: "💌",
    avatar: "./assets/app_icon.jpg",
    color: "#C06C9B",
    bannerGradient: "linear-gradient(135deg, #831843 0%, #C06C9B 55%, #F5D0FE 100%)",
    bannerMotif: "💌 ✨ 💖",
    bio: "Noticias, eventos y sorpresas del mundo Ronniepad."
  }
};

export function actorById(id, displayName = "Ronnie") {
  if (id === "ronnie") {
    return { id: "ronnie", name: displayName || "Ronnie", emoji: "♡", avatar: "./assets/img_ronnie_avatar.png", color: "#C06C9B" };
  }
  return COMPANIONS.find((c) => c.id === id) || NPCS[id] || COMPANIONS[0];
}

// Ordenado igual que en Android: sistemas operativos primero, modos simples al final
export const ORDERS_CHAT_THEMES = [
  { id: "android", name: "Celular Android", emoji: "🤖", desc: "Cámara perforada y barra limpia" },
  { id: "ios", name: "Celular iOS", emoji: "📱", desc: "Dynamic Island y estilo clásico" },
  { id: "retro", name: "Celular Retro", emoji: "📟", desc: "SMS pixel y tipografía clásica" },
  { id: "whatsapp", name: "Modo WhatsApp", emoji: "💬", desc: "Burbujas clásicas de chat" },
  { id: "cozy", name: "Modo Moderno", emoji: "✨", desc: "Minimalista pastel" }
];

export const THEME_ACCENTS = [
  { id: "pink", label: "Rosa", primary: "#C06C9B", secondary: "#936582", darkPrimary: "#F497C6", lightBg: "#FFF7FB", mediumBg: "#F3E2EC" },
  { id: "lavender", label: "Lavanda", primary: "#8B5CF6", secondary: "#6D28D9", darkPrimary: "#C4B5FD", lightBg: "#F9F5FF", mediumBg: "#E9DFFA" },
  { id: "strawberry", label: "Fresa", primary: "#E56B8D", secondary: "#D14D72", darkPrimary: "#FBA1BA", lightBg: "#FFF3F6", mediumBg: "#F7DBE3" },
  { id: "mint", label: "Menta", primary: "#3E9E72", secondary: "#287A55", darkPrimary: "#6EE7B7", lightBg: "#F4FBF7", mediumBg: "#DCEDE4" },
  { id: "blue", label: "Azul", primary: "#4F7CAC", secondary: "#365985", darkPrimary: "#93C5FD", lightBg: "#F5F9FF", mediumBg: "#DCE7F5" },
  { id: "beige", label: "Caramelo", primary: "#B38456", secondary: "#8C6239", darkPrimary: "#E6C29F", lightBg: "#FAF6F0", mediumBg: "#EDE2D4" },
  { id: "red", label: "Rubí", primary: "#D95B6B", secondary: "#B3394A", darkPrimary: "#FCA5A5", lightBg: "#FFF5F6", mediumBg: "#F4DCE0" },
  { id: "silver", label: "Plata", primary: "#64748B", secondary: "#475569", darkPrimary: "#CBD5E1", lightBg: "#F4F7FA", mediumBg: "#E0E7EE" },
  { id: "boy_jasper", label: "Jasper", primary: "#8B5CF6", secondary: "#6D28D9", darkPrimary: "#C4B5FD", lightBg: "#F6F0FF", mediumBg: "#E8DBFF" },
  { id: "boy_johannes", label: "Johannes", primary: "#B88B5E", secondary: "#8E653E", darkPrimary: "#E6C29F", lightBg: "#FDF8F2", mediumBg: "#F0E3D4" },
  { id: "boy_june", label: "June", primary: "#3F9A6D", secondary: "#28744E", darkPrimary: "#6EE7B7", lightBg: "#F2FBF6", mediumBg: "#D9EFE3" },
  { id: "boy_jiwan", label: "Jiwan", primary: "#6B7B93", secondary: "#475569", darkPrimary: "#CBD5E1", lightBg: "#F5F7FA", mediumBg: "#E1E6EE" },
  { id: "boy_dante", label: "Dante", primary: "#3E6BA3", secondary: "#2B4F7D", darkPrimary: "#93C5FD", lightBg: "#F2F7FF", mediumBg: "#D9E6F7" },
  { id: "boy_jt", label: "J.T.", primary: "#D65A5A", secondary: "#B03737", darkPrimary: "#FCA5A5", lightBg: "#FFF4F4", mediumBg: "#F5DADA" }
];

export const MERGE_CHAINS = {
  music: {
    id: "music",
    name: "Música",
    emoji: "🎵",
    tiers: ["🎵", "🎧", "🎼", "🎹", "🎸", "💿", "✨"]
  },
  baking: {
    id: "baking",
    name: "Repostería",
    emoji: "🧁",
    tiers: ["🍓", "🍪", "🧁", "🍰", "🎂", "🫖", "💖"]
  },
  gaming: {
    id: "gaming",
    name: "Gaming",
    emoji: "🎮",
    tiers: ["🎲", "🕹️", "🎮", "👾", "💻", "🏆", "🌟"]
  }
};

export const JOURNAL_THEMES = [
  { id: "default", label: "Clásico pastel" },
  { id: "blog_post", label: "Post de blog" },
  { id: "old_notebook", label: "Libreta vintage" },
  { id: "modern_notebook", label: "Cuaderno moderno" },
  { id: "napkin_note", label: "Nota en servilleta" }
];

export const JOURNAL_STICKERS = [
  { id: "j_heart", emoji: "💖", label: "Corazón" },
  { id: "j_coffee", emoji: "☕", label: "Café" },
  { id: "j_music", emoji: "🎧", label: "Música" },
  { id: "j_moon", emoji: "🌙", label: "Noche" },
  { id: "j_study", emoji: "📚", label: "Estudio" },
  { id: "j_sakura", emoji: "🌸", label: "Sakura" }
];

export const CYCLE_MOODS = ["Tranquila", "Feliz", "Sensible", "Cansada", "Con cólicos", "Con antojos", "Irritable"];
export const CYCLE_FLOWS = ["Sin flujo", "Ligero", "Medio", "Abundante"];
export const CYCLE_SYMPTOMS = ["Cólicos", "Dolor lumbar", "Dolor de cabeza", "Hinchazón", "Poca energía", "Antojos dulces", "Dormí mal"];
export const MEDICAL_CATEGORIES = ["Salud Física", "Salud Mental", "Odontología", "Laboratorio", "Personal"];

export const BASE_STORY_EPISODES = {
  jasper: [
    {
      id: "ep_00",
      title: "Prólogo: Código bajo luces lilas",
      subtitle: "Una tarde tranquila frente al tablero",
      requiredAffinityLevel: 1,
      unlockSpecialCoins: 0,
      nodes: [
        { id: "n1", speaker: "Jasper", text: "¿Sigues despierta ajustando los colores de la habitación? Déjame revisar el código un segundo…", nextNodeId: "n2" },
        { id: "n2", speaker: "Ronnie", text: "Solo quería que todo se sintiera un poco más acogedor cuando entres.", choices: [
          { id: "A", label: "Te guardé un café tibio ♡", affinityDelta: 20, nextNodeId: "n3a" },
          { id: "B", label: "¿Me ayudas a elegir el acento?", affinityDelta: 15, nextNodeId: "n3b" }
        ]},
        { id: "n3a", speaker: "Jasper", text: "…No hagas eso si no quieres que me quede aquí toda la noche. Gracias, Ronnie. ♡", nextNodeId: null },
        { id: "n3b", speaker: "Jasper", text: "Lavanda. Siempre se ve mejor junto a ti… digo, junto a la pantalla.", nextNodeId: null }
      ]
    }
  ],
  johannes: [
    {
      id: "ep_00",
      title: "Prólogo: Galletas de patita",
      subtitle: "Aroma a vainilla y risas dulces",
      requiredAffinityLevel: 1,
      unlockSpecialCoins: 0,
      nodes: [
        { id: "n1", speaker: "Johannes", text: "¡Ronnie! Justo saqué la bandeja del horno. ¿Quieres probar la primera?", choices: [
          { id: "A", label: "¡Sí! Todo lo que haces es delicioso ♡", affinityDelta: 20, nextNodeId: "n2" },
          { id: "B", label: "Solo si la compartimos juntos", affinityDelta: 25, nextNodeId: "n2" }
        ]},
        { id: "n2", speaker: "Johannes", text: "Jeje, sabía que dirías algo tan lindo. Tu sonrisa es mi ingrediente favorito ♡", nextNodeId: null }
      ]
    }
  ],
  june: [
    {
      id: "ep_00",
      title: "Prólogo: Té verde al atardecer",
      subtitle: "Lectura tranquila en el jardín",
      requiredAffinityLevel: 1,
      unlockSpecialCoins: 0,
      nodes: [
        { id: "n1", speaker: "June", text: "El viento trae perfume de flores hoy. Quédate un momento, traje tu taza favorita.", choices: [
          { id: "A", label: "Me encanta la paz que das, June ♡", affinityDelta: 20, nextNodeId: "n2" },
          { id: "B", label: "Léeme tu capítulo favorito", affinityDelta: 25, nextNodeId: "n2" }
        ]},
        { id: "n2", speaker: "June", text: "Estar contigo siempre convierte un día común en un recuerdo hermoso.", nextNodeId: null }
      ]
    }
  ],
  jiwan: [
    {
      id: "ep_00",
      title: "Prólogo: Apuntes de luna",
      subtitle: "Trazos plateados en silencio",
      requiredAffinityLevel: 1,
      unlockSpecialCoins: 0,
      nodes: [
        { id: "n1", speaker: "Jiwan", text: "Estaba dibujando la habitación iluminada… ¿te molesta si también apareces en el margen?", choices: [
          { id: "A", label: "¡Quiero verlo cuando termines! ♡", affinityDelta: 25, nextNodeId: "n2" },
          { id: "B", label: "Me gusta posar para ti, Jiwan", affinityDelta: 20, nextNodeId: "n2" }
        ]},
        { id: "n2", speaker: "Jiwan", text: "Entonces me quedaré un rato más guardando este momento en papel ♡", nextNodeId: null }
      ]
    }
  ],
  dante: [
    {
      id: "ep_00",
      title: "Prólogo: Estrategia de zafiro",
      subtitle: "Brillo y promesas en el salón",
      requiredAffinityLevel: 1,
      unlockSpecialCoins: 0,
      nodes: [
        { id: "n1", speaker: "Dante", text: "No te preocupes por las monedas del día. Ya reservé la mejor recompensa para su majestad.", choices: [
          { id: "A", label: "Eres muy caballeroso, Dante ♡", affinityDelta: 20, nextNodeId: "n2" },
          { id: "B", label: "¿Y qué pides a cambio?", affinityDelta: 25, nextNodeId: "n2" }
        ]},
        { id: "n2", speaker: "Dante", text: "Solo una promesa: vuelve mañana para seguir conquistando este rincón juntos.", nextNodeId: null }
      ]
    }
  ],
  jt: [
    {
      id: "ep_00",
      title: "Prólogo: Borrador número siete",
      subtitle: "Café nocturno y páginas nuevas",
      requiredAffinityLevel: 1,
      unlockSpecialCoins: 0,
      nodes: [
        { id: "n1", speaker: "J.T.", text: "Mira esta línea nueva: la protagonista entra sin avisar y me roba toda la concentración.", choices: [
          { id: "A", label: "¡Oye, eso suena a mí! ✨", affinityDelta: 20, nextNodeId: "n2" },
          { id: "B", label: "Prometo no distraerte… demasiado ♡", affinityDelta: 25, nextNodeId: "n2" }
        ]},
        { id: "n2", speaker: "J.T.", text: "Qué aburrida sería mi historia si no me distrajeras, Ronnie ♡", nextNodeId: null }
      ]
    }
  ]
};

export function createStarterOrders() {
  return [
    {
      id: "starter_jasper",
      requesterId: "jasper",
      specialOrder: true,
      requiredItemKeys: ["music:1", "gaming:1"],
      rewardType: "boy_coin",
      rewardAmount: 50,
      affinityReward: 15,
      completed: false,
      templateId: "chat_jasper_night",
      cooldownUntilEpochMs: 0
    },
    {
      id: "starter_johannes",
      requesterId: "johannes",
      specialOrder: true,
      requiredItemKeys: ["baking:2"],
      rewardType: "coins",
      rewardAmount: 120,
      affinityReward: 15,
      completed: false,
      templateId: "chat_johannes_sweet",
      cooldownUntilEpochMs: 0
    },
    {
      id: "starter_mika",
      requesterId: "mika",
      specialOrder: false,
      requiredItemKeys: ["baking:1"],
      rewardType: "gems",
      rewardAmount: 20,
      affinityReward: 0,
      completed: false,
      templateId: "chat_mika_cafe",
      cooldownUntilEpochMs: 0
    }
  ];
}

export function createSeedTweets() {
  const now = Date.now();
  return [
    {
      id: "tweet_news_welcome",
      authorId: "ronniepad_news",
      authorType: "news",
      body: "¡Bienvenidos a Myworld Web! Todo lo que hagas aquí se sincroniza con tu app Android al iniciar sesión con Google, o se guarda en tu navegador si usas modo invitado ♡",
      imageFileNames: [],
      tag: "CozyNews",
      createdAtEpochMs: now - 86400000,
      likedByRonnie: false,
      likesCount: 142,
      bookmarkedByRonnie: false,
      isPinned: true,
      replyToTweetId: "",
      replyOptions: [],
      replyAffinities: [],
      hasReplied: false,
      likedByBoyIds: [],
      isPrivate: false,
      visibleBoyIds: []
    },
    {
      id: "tweet_jasper_1",
      authorId: "jasper",
      authorType: "boy",
      body: "Acabo de optimizar el tablero merge en la versión web. Si va súper fluido ahora, no me den las gracias, solo soy un genio del código. 🟣",
      imageFileNames: [],
      tag: "Gaming",
      createdAtEpochMs: now - 43200000,
      likedByRonnie: false,
      likesCount: 88,
      bookmarkedByRonnie: false,
      isPinned: false,
      replyToTweetId: "",
      replyOptions: [
        "¡Eres increíble, Jasper! Gracias por cuidarlo ♡",
        "Seguro fue pura suerte de programador tsundere 🤭",
        "Ven a descansar un poco de la pantalla."
      ],
      replyAffinities: [20, 10, 15],
      hasReplied: false,
      likedByBoyIds: [],
      isPrivate: false,
      visibleBoyIds: []
    },
    {
      id: "tweet_johannes_1",
      authorId: "johannes",
      authorType: "boy",
      body: "Preparé galletas de vainilla con forma de patita de gato. Guardé la mejor para cuando Ronnie visite la habitación. 🎀✨",
      imageFileNames: [],
      tag: "Mood ♡",
      createdAtEpochMs: now - 36000000,
      likedByRonnie: false,
      likesCount: 95,
      bookmarkedByRonnie: false,
      isPinned: false,
      replyToTweetId: "",
      replyOptions: [
        "¡Voy corriendo por mi galleta, Johannes! 🍪",
        "Eres demasiado tierno, te adoro ♡",
        "Me encantan los dulces que horneas."
      ],
      replyAffinities: [25, 20, 15],
      hasReplied: false,
      likedByBoyIds: [],
      isPrivate: false,
      visibleBoyIds: []
    },
    {
      id: "tweet_mika_npc",
      authorId: "mika",
      authorType: "npc",
      body: "¡Hola vecinos de Cozy Room! Hoy tenemos tarta de fresa doble en la repostería. ¡Las esperamos! 🍰",
      imageFileNames: [],
      tag: "CozyNews",
      createdAtEpochMs: now - 7200000,
      likedByRonnie: false,
      likesCount: 64,
      bookmarkedByRonnie: false,
      isPinned: false,
      replyToTweetId: "",
      replyOptions: [],
      replyAffinities: [],
      hasReplied: false,
      likedByBoyIds: [],
      isPrivate: false,
      visibleBoyIds: []
    }
  ];
}
