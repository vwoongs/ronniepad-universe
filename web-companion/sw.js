const CACHE_NAME = "ronniepad-pwa-v1";
const STATIC_ASSETS = [
  "./",
  "./index.html",
  "./styles.css",
  "./app.js",
  "./store.js",
  "./catalog.js",
  "./firebase-config.js",
  "./manifest.webmanifest",
  "./assets/app_icon.jpg",
  "./assets/img_my_room_scene.png",
  "./assets/img_ronnie_avatar.png",
  "./assets/img_ronnie_portrait.png",
  "./assets/img_char_jasper.png",
  "./assets/img_char_johannes.png",
  "./assets/img_char_june.png",
  "./assets/img_char_jiwan.png",
  "./assets/img_char_dante.png",
  "./assets/img_char_jt.png",
  "./assets/img_npc_mika.png",
  "./assets/img_npc_elliot.png"
];

self.addEventListener("install", (event) => {
  event.waitUntil(
    caches.open(CACHE_NAME).then((cache) =>
      cache.addAll(STATIC_ASSETS).catch(() => {})
    )
  );
  self.skipWaiting();
});

self.addEventListener("activate", (event) => {
  event.waitUntil(
    caches.keys().then((keys) =>
      Promise.all(
        keys
          .filter((key) => key !== CACHE_NAME)
          .map((key) => caches.delete(key))
      )
    )
  );
  self.clients.claim();
});

self.addEventListener("fetch", (event) => {
  const req = event.request;
  if (req.method !== "GET") return;
  const url = new URL(req.url);
  // Never cache Firebase API calls, Auth endpoints, or cross-origin dynamic traffic
  if (url.origin !== self.location.origin) return;

  event.respondWith(
    caches.match(req).then((cached) => {
      const fetchPromise = fetch(req)
        .then((res) => {
          if (res && res.status === 200) {
            const copy = res.clone();
            caches.open(CACHE_NAME).then((cache) => cache.put(req, copy));
          }
          return res;
        })
        .catch(() => cached || caches.match("./index.html"));
      return cached || fetchPromise;
    })
  );
});
