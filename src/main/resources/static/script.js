/* ============================================================================
   VENUEVOYAGE – FINAL STABLE PRESENTATION LAYER
   - Fully aligned with com.example.Controller and Service layer
   - Uses lat/lng naming (matches Location.java with @JsonProperty)
   - Map Explorer shows event info, carparks, MRT, and bus
============================================================================ */

/* ------------------- CONFIG & KEYS ------------------- */
const API_BASE = "http://localhost:8080";

const LS = Object.freeze({
  TOKEN: "vv_token",  
  USERNAME: "vv-username",
  USER_ID: "vv-user-id",
  MY_EVENTS: "vv_my_events",
  USERS: "vv_users",
  DARK: "vv_dark",
  // particles prefs
  P_COUNT: "vv_pCount",
  P_SIZE:  "vv_pSize",
  P_SPEED: "vv_pSpeed",
  // focus key used across ALL pages to open a specific event on map
  FOCUS_EVENT: "vv_focusEventId",
});

/* ------------------- THEME & PARTICLES ------------------- */
function restoreTheme() {
  const dark = localStorage.getItem(LS.DARK) === '1';
  document.documentElement.classList.toggle('dark', dark);
}

function initParticles() {
  if (!window.particlesJS) return;          // safe if CDN not loaded yet
  const count = Number(localStorage.getItem(LS.P_COUNT) || 120);
  const size  = Number(localStorage.getItem(LS.P_SIZE)  || 4.5);
  const speed = Number(localStorage.getItem(LS.P_SPEED) || 0.9);
  particlesJS('particles-js', {
    particles: {
      number: { value: count },
      size:   { value: size, random: true },
      move:   { enable: true, speed }
    },
    interactivity: { events: { onhover: { enable: false } } },
    retina_detect: true
  });
}
/* ---------------- DEMO FALLBACK DATA (if backend fails) ---------------- */
const DEMO = Object.freeze({
  EVENTS: [
    {
      id: "evt001",
      name: "Mock Concert",
      type: "Concert",
      description: "A lively mock concert event.",
      venue: { name: "Mock Concert Hall" },
      location: { lat: 1.300, lng: 103.800, address: "123 Mock St" },
      start: "2025-11-04T18:00:00+08:00",
      end: "2025-11-04T21:00:00+08:00",
    },
    {
      id: "evt002",
      name: "Mock Art Exhibit",
      type: "Exhibition",
      description: "An immersive mock art exhibition.",
      venue: { name: "Mock Art Gallery" },
      location: { lat: 1.310, lng: 103.810, address: "456 Fake Rd" },
      start: "2025-11-06T10:00:00+08:00",
      end: "2025-11-06T17:00:00+08:00",
    },
  ],
});

/* ============================================================================
   STARTUP ROUTER
============================================================================ */
document.addEventListener('DOMContentLoaded', () => {
  restoreTheme();
  initParticles();
  updateAuthUI();

  const page = document.documentElement.dataset.page;
  switch (page) {
    case 'home':      initDashboard(); break;
    case 'map':       initExplorer();  break;
    case 'myEvents':  initMyEvents();  break;
    case 'settings':  initSettings();  break;
    case 'login':     initLogin();     break;
    case 'signup':    initSignup();    break;
    default: console.warn('Unknown data-page:', page);
  }
});

/* ============================================================================
   HTTP HELPERS
============================================================================ */
function authHeader() {
  const t = localStorage.getItem(LS.TOKEN);
  return t ? { Authorization: "Bearer " + t } : {};
}
async function apiGet(path, params = {}) {
  const url = new URL(API_BASE + path);
  Object.entries(params).forEach(([k, v]) => {
    if (v != null && v !== "") url.searchParams.set(k, v);
  });
  const res = await fetch(url, { headers: { ...authHeader() } });
  if (!res.ok) throw new Error("HTTP " + res.status);
  return res.json();
}

/* ============================================================================
   UTILITIES
============================================================================ */
async function ensureLeaflet() {
  return new Promise((resolve) => {
    if (window.L) return resolve();
    const t = setInterval(() => { if (window.L) { clearInterval(t); resolve(); } }, 50);
  });
}
function fmtDateTime(s) { return s ? new Date(s).toLocaleString() : "—"; }
// Cache reverse geocode results to avoid repeating external lookups.
const reverseGeocodeCache = new Map();
function carparkVisuals(avail) {
  if (avail === 0)
    return {
      stroke: "#475569",
      fill: "#1e293b",
      glyph: "",
      glyphColor: "transparent",
      label: "Full",
      tier: "full",
      badgeBg: "rgba(148, 163, 184, 0.18)",
    };
  if (avail < 50)
    return {
      stroke: "#f0b35a",
      fill: "#fef5e7",
      glyph: "",
      glyphColor: "transparent",
      label: "Busy",
      tier: "busy",
      badgeBg: "rgba(240, 179, 90, 0.18)",
    };
  return {
    stroke: "#1f7a4d",
    fill: "#d7f3e3",
    glyph: "",
    glyphColor: "transparent",
    label: "Open",
    tier: "open",
    badgeBg: "rgba(31, 122, 77, 0.2)",
  };
}
function renderCarparkIcon({
  stroke,
  fill,
  glyph,
  glyphColor,
  size = 36,
  strokeWidth = 2.4,
}) {
  const innerRadius = Math.max(0, 18 - strokeWidth * 2.1);
  const textEl = glyph
    ? `<text x="18" y="18" text-anchor="middle" dominant-baseline="middle" fill="${glyphColor}" font-size="${size * 0.44}" font-family="'Inter','SF Pro Display','Segoe UI',sans-serif" font-weight="600" letter-spacing="0">${glyph}</text>`
    : "";
  return `<svg viewBox="0 0 36 36" width="${size}" height="${size}" aria-hidden="true" focusable="false" style="display:block">
    <circle cx="18" cy="18" r="${18 - strokeWidth / 2}" fill="${fill}" stroke="${stroke}" stroke-width="${strokeWidth}" />
    <circle cx="18" cy="18" r="${innerRadius}" fill="rgba(255,255,255,0.1)" />
    ${textEl}
  </svg>`;
}
async function reverseGeocode(lat, lng) {
  if (lat == null || lng == null) return null;
  const key = `${lat},${lng}`;
  if (reverseGeocodeCache.has(key)) {
    return reverseGeocodeCache.get(key);
  }
  try {
    const url = new URL("https://nominatim.openstreetmap.org/reverse");
    url.searchParams.set("format", "json");
    url.searchParams.set("lat", lat);
    url.searchParams.set("lon", lng);
    url.searchParams.set("zoom", "16");
    url.searchParams.set("addressdetails", "0");
    const res = await fetch(url.toString(), {
      headers: {
        Accept: "application/json",
        "Accept-Language": "en",
      },
    });
    if (!res.ok) throw new Error("HTTP " + res.status);
    const data = await res.json();
    const fromParts =
      [
        data?.address?.house_number,
        data?.address?.road,
        data?.address?.suburb,
        data?.address?.city || data?.address?.town,
      ]
        .filter(Boolean)
        .join(", ") || null;
    const address = data?.display_name || data?.name || fromParts;
    reverseGeocodeCache.set(key, address);
    return address;
  } catch (err) {
    console.warn("Reverse geocode failed:", err);
    reverseGeocodeCache.set(key, null);
    return null;
  }
}

function updateAuthUI() {
  const token = localStorage.getItem(LS.TOKEN);
  const username = localStorage.getItem(LS.USERNAME);
  const loginLink = document.querySelector('a[href="login.html"]');
  
  if (loginLink && token) {
    // User is logged in - show logout
    loginLink.innerHTML = '🚪';
    loginLink.title = 'Logout (' + (username || 'User') + ')';
    loginLink.href = '#';
    loginLink.addEventListener('click', (e) => {
      e.preventDefault();
      
      // Clear user-specific data
      localStorage.removeItem(LS.TOKEN);
      localStorage.removeItem(LS.USERNAME);
      localStorage.removeItem(LS.USER_ID);
      
      alert('Logged out successfully! Your saved events are preserved for when you log back in.');
      location.href = 'index.html';
    });
  }
}
/* ============================================================================
   EVENT NORMALIZATION
============================================================================ */
function normalizeEvent(e) {
  const lat =
    e.location?.lat ??
    e.location?.latitude ??
    e.venue?.coordinates?.latitude;
  const lng =
    e.location?.lng ??
    e.location?.longitude ??
    e.venue?.coordinates?.longitude;

  return {
    id: e.eventId || e.id,
    name: e.name,
    type: e.type,
    description: e.description,
    venue: e.venue,
    location: { lat, lng, address: e.location?.address || e.venue?.address },
    start: e.startDateTime || e.date,
    end: e.endDateTime
  };
}

/* ============================================================================
   DASHBOARD (index.html)
============================================================================ */
async function initDashboard() {
  await ensureLeaflet();
  
  // Show username if logged in
  const username = localStorage.getItem(LS.USERNAME);
  if (username) {
    const titleEl = document.querySelector('.section-title');
    if (titleEl) {
      titleEl.textContent = `Welcome, ${username}!`;
    }
  }

  // --- MAP ---
  const map = L.map("mapHome").setView([1.3521, 103.8198], 11);
  L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png").addTo(map);
  const layer = L.layerGroup().addTo(map);

  // --- DOM ---
  const searchInput = document.getElementById("searchInput");
  const resultCount = document.getElementById("resultCount");
  const list = document.getElementById("eventList");
  const clearBtn = document.getElementById("clearFilters");
  const filterChips = document.getElementById("filterChips");
  const guestHint = document.getElementById("guestHint");

  if (guestHint) {
    const loggedIn = !!localStorage.getItem(LS.TOKEN);
    guestHint.style.display = loggedIn ? "none" : "block";
  }

  // --- STATE ---
  let events = [];
  let activeType = "all";
  const keyword = "concert";

  // --- HELPERS ---
  const slugifyType = (str) =>
    (str || "other").toString().trim().toLowerCase().replace(/\s+/g, "-");

  function getEventById(id) {
    return events.find((x) => String(x.id) === String(id));
  }

  function openEventOnMap(id) {
    if (!id) return;
    localStorage.setItem(LS.FOCUS_EVENT, String(id));
    location.href = "map.html";
  }

  function renderTypeFilters() {
    if (!filterChips) return;
    const unique = Array.from(
      new Set(
        events
          .map((e) => (e.type || "").trim())
          .filter(Boolean)
      )
    );
    const chips = [
      { label: "All types", slug: "all" },
      ...unique.slice(0, 6).map((label) => ({
        label,
        slug: slugifyType(label),
      })),
    ];

    filterChips.innerHTML = chips
      .map(
        ({ label, slug }) => `
        <button
          class="filter-chip${activeType === slug ? " active" : ""}"
          data-type="${slug}"
          type="button"
        >${label}</button>`
      )
      .join("");
  }

  // --- Fetch events ---
  try {
    const res = await apiGet(`/api/events?name=${encodeURIComponent(keyword)}`);
    events = Array.isArray(res) ? res.map(normalizeEvent) : [];
  } catch (err) {
    console.error("Backend fetch failed:", err);
    events = DEMO.EVENTS.slice();
  }

  renderTypeFilters();

  // --- MARKERS ---
  function drawMarkers(arr) {
    layer.clearLayers();
    arr.forEach((ev) => {
      const { lat, lng } = ev.location || {};
      if (lat == null || lng == null) return;
      L.marker([lat, lng])
        .addTo(layer)
        .bindPopup(
          `<strong>${ev.name}</strong><br>${ev.location.address || ""}`
        );
    });
  }

  // --- EVENT LIST with SMOOTH LOADING ---
  function renderListSmoothly(arr) {
    const mine = getMyEventsCache();
    resultCount.textContent = `${arr.length} result(s)`;

    if (!arr.length) {
      list.innerHTML =
        '<div class="empty-state">No events found. Try a different search or filter.</div>';
      return;
    }

    list.innerHTML = '<div class="loading-text">Loading events…</div>';

    let index = 0;

    function addNextEvent() {
      if (index >= arr.length) {
        return;
      }

      const e = arr[index];
      const isAdded = !!mine.find((x) => String(x.id) === String(e.id));
      const sourceBadge = e.source
        ? `<span class="source-badge ${e.source.toLowerCase()}">${e.source}</span>`
        : "";
      const typeLabel = e.type || "Event";
      const typeSlug = slugifyType(e.type);
      const venueLine = [e.venue?.name, e.location?.address]
        .filter(Boolean)
        .join(" • ");
      const startLabel = fmtDateTime(e.start);
      const endLabel = fmtDateTime(e.end);
      const description =
        e.description?.trim() || "No description provided yet.";

      const eventElement = document.createElement("article");
      eventElement.className = "event-card";
      eventElement.dataset.id = e.id;
      eventElement.dataset.type = typeSlug;
      eventElement.setAttribute("role", "listitem");
      eventElement.tabIndex = 0;
      eventElement.style.opacity = "0";
      eventElement.style.transform = "translateY(20px)";

      eventElement.innerHTML = `
        <div class="event-card__header">
          <span class="event-card__type" data-type="${typeSlug}">${typeLabel}</span>
          ${sourceBadge}
        </div>
        <h3 class="event-card__title">${e.name}</h3>
        <div class="event-card__where">📍 ${venueLine || "Location to be confirmed"}</div>
        <div class="event-card__when">
          <span>🕒 ${startLabel}</span>
          <span>➡️ ${endLabel}</span>
        </div>
        <p class="event-card__description">${description}</p>
        <div class="event-card__footer">
          <div class="event-card__meta">${typeLabel}</div>
          <div class="event-card__actions">
            <button
              class="button btn-star"
              data-id="${e.id}"
              type="button"
              aria-pressed="${isAdded}"
            >${isAdded ? "★ Saved" : "☆ Save"}</button>
            <button
              class="button button-ghost btn-detail"
              data-id="${e.id}"
              type="button"
            >View map</button>
          </div>
        </div>
      `;

      if (index === 0) {
        list.innerHTML = "";
      }

      list.appendChild(eventElement);

      setTimeout(() => {
        eventElement.style.transition =
          "opacity 0.3s ease, transform 0.3s ease";
        eventElement.style.opacity = "1";
        eventElement.style.transform = "translateY(0)";
      }, 10);

      index++;

      if (index < arr.length) {
        setTimeout(addNextEvent, 90);
      }
    }

    addNextEvent();
  }

  // --- SEARCH + FILTERS ---
  function matchesFilters(ev) {
    const matchesType =
      activeType === "all" || slugifyType(ev.type) === activeType;
    const q = (searchInput.value || "").toLowerCase();
    const matchesQuery = `${ev.name} ${ev.venue?.name || ""} ${
      ev.location?.address || ""
    }`
      .toLowerCase()
      .includes(q);
    return matchesType && matchesQuery;
  }

  function applyFilter() {
    const filtered = events.filter(matchesFilters);
    drawMarkers(filtered);
    renderListSmoothly(filtered);
  }

  // --- INITIAL RENDER ---
  drawMarkers(events);
  renderListSmoothly(events);

  // --- LISTENERS ---
  searchInput.addEventListener("input", applyFilter);
  clearBtn.addEventListener("click", () => {
    searchInput.value = "";
    activeType = "all";
    renderTypeFilters();
    applyFilter();
  });

  filterChips?.addEventListener("click", (ev) => {
    const btn = ev.target.closest(".filter-chip");
    if (!btn) return;
    activeType = btn.dataset.type || "all";
    renderTypeFilters();
    applyFilter();
  });

  list.addEventListener("click", (ev) => {
    const starBtn = ev.target.closest(".btn-star");
    if (starBtn) {
      const eventObj = getEventById(starBtn.dataset.id);
      if (eventObj) {
        toggleMyEventCache(eventObj);
        applyFilter();
      }
      ev.stopPropagation();
      return;
    }

    const detailBtn = ev.target.closest(".btn-detail");
    if (detailBtn) {
      openEventOnMap(detailBtn.dataset.id);
      return;
    }

    const card = ev.target.closest(".event-card");
    if (card) {
      openEventOnMap(card.dataset.id);
    }
  });

  list.addEventListener("keydown", (ev) => {
    if (
      (ev.key === "Enter" || ev.key === " ") &&
      ev.target.classList.contains("event-card")
    ) {
      ev.preventDefault();
      openEventOnMap(ev.target.dataset.id);
    }
  });
}

/* ============================================================================
   MAP EXPLORER (map.html) – FIXED for coordinates + panel
============================================================================ */
async function initExplorer() {
  await ensureLeaflet();

  const map = L.map("map").setView([1.3521, 103.8198], 12);
  L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png").addTo(map);

  const eventLayer = L.layerGroup().addTo(map);   // all events (persistent)
  const detailLayer = L.layerGroup().addTo(map);  // selected event overlay

  const infoPanel = document.getElementById("infoPanel");
  const infoBody  = document.getElementById("infoBody");
  const resetView = document.getElementById("resetView");

  // Load events from backend (fallback)
  let events = [];
  try { 
    events = (await apiGet("/api/events?name=concert")).map(normalizeEvent); 
  } catch { 
    events = DEMO.EVENTS.slice(); 
  }

  // Draw all event pins (stay on map)
  events.forEach(ev => {
    if (!ev.location?.lat || !ev.location?.lng) return;
    const sourceInfo = ev.source ? ` (${ev.source})` : '';
    const marker = L.marker([ev.location.lat, ev.location.lng]).addTo(eventLayer);
    marker.bindPopup(`<b>${ev.name}</b>${sourceInfo}`);
    marker.on("click", () => showEventDetails(ev));
  });

  // Reset view button
  resetView?.addEventListener("click", () => {
    map.flyTo([1.3521, 103.8198], 12, { duration: 0.6 });
    infoPanel.classList.remove("visible");
    detailLayer.clearLayers();
  });

  // Check for focus event ID FIRST before doing anything else
  const focusId = localStorage.getItem(LS.FOCUS_EVENT);
  console.log("Focus event ID:", focusId); // Debug log
  
  if (focusId) {
    const targetEvent = events.find(e => String(e.id) === String(focusId));
    console.log("Found target event:", targetEvent); // Debug log
    
    if (targetEvent) {
      // Clear the focus immediately so it doesn't persist
      localStorage.removeItem(LS.FOCUS_EVENT);
      
      // Wait a bit for map to initialize, then show the focused event
      setTimeout(() => {
        showEventDetails(targetEvent, true);
      }, 500);
    } else {
      console.warn("Could not find event with ID:", focusId);
    }
  }

  // ───────────── SHOW EVENT DETAILS ─────────────
  function distanceMeters(lat1, lon1, lat2, lon2) {
  const R = 6371e3; // metres
  const φ1 = lat1 * Math.PI/180;
  const φ2 = lat2 * Math.PI/180;
  const Δφ = (lat2 - lat1) * Math.PI/180;
  const Δλ = (lon2 - lon1) * Math.PI/180;

  const a = Math.sin(Δφ/2) * Math.sin(Δφ/2) +
            Math.cos(φ1) * Math.cos(φ2) *
            Math.sin(Δλ/2) * Math.sin(Δλ/2);
  const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

  return R * c; // distance in metres
}

  async function showEventDetails(ev, fromDashboard = false) {
    console.log("Showing details for:", ev.name, "fromDashboard:", fromDashboard); // Debug
    
    detailLayer.clearLayers();

    // Focus marker & 300 m circle
    L.marker([ev.location.lat, ev.location.lng])
      .addTo(detailLayer)
      .bindPopup(`<b>${ev.name}</b>`)
      .openPopup();
    L.circle([ev.location.lat, ev.location.lng], {
      radius: 300, color: "#4f46e5", weight: 2, fillOpacity: 0.08
    }).addTo(detailLayer);

    // Only zoom if this is from dashboard or explicitly requested
    if (fromDashboard) {
      map.flyTo([ev.location.lat, ev.location.lng], 16, { duration: 0.9 });
    } else {
      // If clicked on map, just center without zooming too much
      map.setView([ev.location.lat, ev.location.lng], 15);
    }

    // Fetch nearby data (your existing code)
    let cps = [], mrt = [], bus = [];
    try { cps = await apiGet("/api/carparks", { lat: ev.location.lat, lng: ev.location.lng }); } catch { cps = []; }
    try { mrt = await apiGet("/api/nearby/mrt", { lat: ev.location.lat, lng: ev.location.lng }); } catch { mrt = []; }
    try { bus = await apiGet("/api/nearby/bus", { lat: ev.location.lat, lng: ev.location.lng }); } catch { bus = []; }
    const carparkCount = cps.length;
    const mrtCount = mrt.length;
    const busCount = bus.length;
    const eventLat = ev.location?.lat;
    const eventLng = ev.location?.lng;

    // Draw MRT
    mrt.forEach(m => {
      const lat = m.latitude ?? m.lat ?? m.coordinates?.latitude;
      const lng = m.longitude ?? m.lng ?? m.coordinates?.longitude;
      if (!lat || !lng) return;
      L.marker([lat, lng], {
        icon: L.divIcon({
          html: "🚇",
          className: "transport-icon mrt-icon",
          iconSize: [28,28],
          iconAnchor: [14,14],
        }),
        title: m.name
      }).addTo(detailLayer);
    });

    // Draw Bus
    bus.forEach(b => {
      const lat = b.latitude ?? b.lat ?? b.coordinates?.latitude;
      const lng = b.longitude ?? b.lng ?? b.coordinates?.longitude;
      if (!lat || !lng) return;
      L.marker([lat, lng], {
        icon: L.divIcon({
          html: "🚌",
          className: "transport-icon bus-icon",
          iconSize: [30,30],
          iconAnchor: [15,15],
        }),
        title: b.name
      }).addTo(detailLayer);
    });

    const formatDistance = (meters) => {
      if (meters == null || Number.isNaN(meters)) return "—";
      if (meters < 1000) return `${Math.round(meters)} m`;
      return `${(meters / 1000).toFixed(1)} km`;
    };

    const allCarparkEntries = cps
      .map((cp) => {
        const lat =
          cp.coordinates?.latitude ?? cp.latitude ?? cp.lat ?? cp.Latitude;
        const lng =
          cp.coordinates?.longitude ?? cp.longitude ?? cp.lng ?? cp.Longitude;
        if (lat == null || lng == null) return null;
        const distance =
          eventLat != null && eventLng != null
            ? distanceMeters(eventLat, eventLng, lat, lng)
            : null;
        const total = cp.totalLots ?? 0;
        const avail = cp.availableLots ?? 0;
        const visuals = carparkVisuals(avail);
        return {
          name: cp.name || cp.carparkId || "Carpark",
          total,
          avail,
          lat,
          lng,
          color: visuals.stroke,
          fill: visuals.fill,
          glyph: visuals.glyph,
          glyphColor: visuals.glyphColor,
          label: visuals.label,
          badgeBg: visuals.badgeBg,
          distance,
        };
      })
      .filter(Boolean)
      .sort(
        (a, b) =>
          (a.distance ?? Number.POSITIVE_INFINITY) -
          (b.distance ?? Number.POSITIVE_INFINITY)
      );

    const enrichedCarparks = allCarparkEntries.slice(0, 5);

    const CARPARK_MAP_LIMIT = 12;
    const CARPARK_MAP_DISTANCE = 450;
    allCarparkEntries
      .filter((cp) => {
        if (cp.lat == null || cp.lng == null) return false;
        if (cp.distance == null) return true;
        return cp.distance <= CARPARK_MAP_DISTANCE;
      })
      .slice(0, CARPARK_MAP_LIMIT)
      .forEach((cp) => {
        const iconHtml = `<div style="filter:drop-shadow(0 2px 6px rgba(15,23,42,0.16));border-radius:50%;background:rgba(15,23,42,0.03);padding:2px;">
          ${renderCarparkIcon({
            stroke: cp.color,
            fill: cp.fill,
            glyph: cp.glyph,
            glyphColor: cp.glyphColor,
            size: 28,
            strokeWidth: 2.6,
          })}
        </div>`;
        L.marker([cp.lat, cp.lng], {
          icon: L.divIcon({
            html: iconHtml,
            className: "",
            iconSize: [26, 26],
            iconAnchor: [13, 13],
          }),
          title: cp.name,
        })
          .addTo(detailLayer)
          .bindPopup(
            `<b>${cp.name}</b><br>${cp.avail ?? 0} lot(s) available${
              cp.total ? ` / ${cp.total}` : ""
            }`
          );
      });

    const enrichedMrt = mrt
      .map((m) => {
        const lat =
          m.latitude ?? m.lat ?? m.coordinates?.latitude ?? m.Latitude;
        const lng =
          m.longitude ?? m.lng ?? m.coordinates?.longitude ?? m.Longitude;
        if (lat == null || lng == null) return null;
        const distance =
          eventLat != null && eventLng != null
            ? distanceMeters(eventLat, eventLng, lat, lng)
            : null;
        return {
          name: m.name || m.hubId || "MRT station",
          distance,
        };
      })
      .filter(Boolean)
      .sort(
        (a, b) =>
          (a.distance ?? Number.POSITIVE_INFINITY) -
          (b.distance ?? Number.POSITIVE_INFINITY)
      )
      .slice(0, 5);

    const enrichedBus = bus
      .map((b) => {
        const lat =
          b.latitude ?? b.lat ?? b.coordinates?.latitude ?? b.Latitude;
        const lng =
          b.longitude ?? b.lng ?? b.coordinates?.longitude ?? b.Longitude;
        if (lat == null || lng == null) return null;
        const distance =
          eventLat != null && eventLng != null
            ? distanceMeters(eventLat, eventLng, lat, lng)
            : null;
        return {
          name: b.name || b.hubId || "Bus stop",
          distance,
        };
      })
      .filter(Boolean)
      .sort(
        (a, b) =>
          (a.distance ?? Number.POSITIVE_INFINITY) -
          (b.distance ?? Number.POSITIVE_INFINITY)
      )
      .slice(0, 6);

    const carparkLegendHtml = [
      { avail: 0, title: "Full", note: "0 lots left" },
      { avail: 30, title: "Busy", note: "< 50 lots" },
      { avail: 120, title: "Open", note: "50+ lots" },
    ]
      .map(({ avail, title, note }) => {
        const visuals = carparkVisuals(avail);
        return `<span style="display:flex;align-items:center;gap:10px;padding:6px 10px;border-radius:12px;background:${visuals.badgeBg};">
          ${renderCarparkIcon({
            stroke: visuals.stroke,
            fill: visuals.fill,
            glyph: visuals.glyph,
            glyphColor: visuals.glyphColor,
            size: 26,
            strokeWidth: 2.4,
          })}
          <span style="display:flex;flex-direction:column;line-height:1.25;">
            <span style="color:#f8fafc;font-weight:600;font-size:12px;">${title}</span>
            <span style="color:#cbd5f5;font-size:11px;">${note}</span>
          </span>
        </span>`;
      })
      .join("");

    const carparkHtml = enrichedCarparks.length
      ? enrichedCarparks
          .map(
            (cp) => `
        <div class="carpark">
          <div style="flex:0 0 auto;margin-right:12px;filter:drop-shadow(0 2px 4px rgba(15,23,42,0.2));">
            ${renderCarparkIcon({
              stroke: cp.color,
              fill: cp.fill,
              glyph: cp.glyph,
              glyphColor: cp.glyphColor,
              size: 44,
              strokeWidth: 3.2,
            })}
          </div>
          <div class="label">
            <div class="name" style="display:flex;align-items:center;gap:8px;">
              <span style="font-weight:600;color:#f8fafc;">${cp.name}</span>
              <span style="background:${cp.badgeBg};color:${cp.color};font-size:12px;font-weight:500;padding:2px 10px;border-radius:999px;">${cp.label}</span>
            </div>
            <div class="pct" style="color:#cbd5f5;font-weight:500;">
              <span style="color:#f1f5f9;font-weight:600;">${cp.avail} lot${cp.avail === 1 ? "" : "s"} available${cp.total ? ` / ${cp.total}` : ""}</span><span style="color:#a5adc4;font-weight:400;margin-left:6px;">• ${formatDistance(cp.distance)}</span>
            </div>
          </div>
        </div>`
          )
          .join("")
      : `<p class="transport-empty">Carparks will appear here as soon as we find some nearby.</p>`;
    const carparkNote =
      enrichedCarparks.length && carparkCount > enrichedCarparks.length
        ? `<p class="transport-note">Showing closest ${enrichedCarparks.length} of ${carparkCount} carparks.</p>`
        : "";

    const mrtHtml = enrichedMrt.length
      ? `<ul class="transport-list">
        ${enrichedMrt
          .map(
            (item) => `
            <li class="transport-item">
              <span>🚇 ${item.name}</span>
              <span>${formatDistance(item.distance)}</span>
            </li>`
          )
          .join("")}
      </ul>`
      : `<p class="transport-empty">No MRT stations detected within the current radius.</p>`;
    const mrtNote =
      enrichedMrt.length && mrtCount > enrichedMrt.length
        ? `<p class="transport-note">Showing closest ${enrichedMrt.length} of ${mrtCount} stations.</p>`
        : "";

    const busHtml = enrichedBus.length
      ? `<ul class="transport-list transport-list--wrap">
        ${enrichedBus
          .map(
            (item) => `
            <li class="transport-item">
              <span>🚌 ${item.name}</span>
              <span>${formatDistance(item.distance)}</span>
            </li>`
          )
          .join("")}
      </ul>`
      : `<p class="transport-empty">No bus stops detected yet – try zooming out or selecting another event.</p>`;
    const busNote =
      enrichedBus.length && busCount > enrichedBus.length
        ? `<p class="transport-note">Showing closest ${enrichedBus.length} of ${busCount} bus stops.</p>`
        : "";

    const mapsUrl =
      eventLat != null && eventLng != null
        ? `https://www.google.com/maps/dir/?api=1&destination=${eventLat},${eventLng}&travelmode=transit`
        : "";
    const isSaved = getMyEventsCache().some(
      (x) => String(x.id) === String(ev.id)
    );
    const eventTypeLabel = ev.type || "Event";
    const venueLabel = ev.venue?.name || "Venue TBC";
    const hasCoords = eventLat != null && eventLng != null;
    const addressDisplay = ev.location?.address
      ? ev.location.address
      : hasCoords
      ? "Resolving address…"
      : "Address unavailable";
    const eventIdString = ev.id != null ? String(ev.id) : "";
    const descriptionText =
      ev.description?.trim() || "No description provided yet.";

    const parseTimestamp = (value) => {
      if (!value) return null;
      if (value instanceof Date && !Number.isNaN(value.valueOf())) return value;
      if (typeof value === "number") {
        const d = new Date(value);
        return Number.isNaN(d.valueOf()) ? null : d;
      }
      if (typeof value === "string") {
        const normalized = value.includes("T") ? value : value.replace(" ", "T");
        const d = new Date(normalized);
        return Number.isNaN(d.valueOf()) ? null : d;
      }
      return null;
    };

    const latestCarparkUpdate = cps
      .map(
        (cp) =>
          parseTimestamp(
            cp.lastUpdated ??
              cp.last_updated ??
              cp.updatedAt ??
              cp.updated_at ??
              cp.timestamp
          )
      )
      .filter(Boolean)
      .reduce(
        (latest, current) => (!latest || current > latest ? current : latest),
        null
      );

    const carparkLastUpdatedLabel = latestCarparkUpdate
      ? latestCarparkUpdate.toLocaleString()
      : null;
    const carparkLastUpdatedHtml = carparkLastUpdatedLabel
      ? `<p class="meta meta--hint" role="note">Carpark availability updated ${carparkLastUpdatedLabel}</p>`
      : "";

    // Build info panel with segregated sections
    infoPanel.classList.add("visible");
    infoPanel.dataset.eventId = eventIdString;
    infoBody.innerHTML = `
      <div class="panel-header">
        <div>
          <h2 id="infoTitle">${ev.name}</h2>
          <p class="detail-location">${venueLabel} • ${addressDisplay}</p>
        </div>
        <button
          class="detail-save"
          type="button"
          data-id="${ev.id}"
          aria-pressed="${isSaved}"
        >${isSaved ? "★ Saved" : "☆ Save"}</button>
      </div>
      <div class="detail-section">
        <div class="detail-pills">
          <span class="detail-pill">${eventTypeLabel}</span>
        </div>
        <p class="detail-description">${descriptionText}</p>
        ${
          mapsUrl
            ? `<div class="detail-actions">
              <a class="detail-directions" href="${mapsUrl}" target="_blank" rel="noopener">Transit directions ↗</a>
            </div>`
            : ""
        }
        <div class="detail-summary">
          <div><strong>${carparkCount}</strong><span>Carparks</span></div>
          <div><strong>${mrtCount}</strong><span>MRT stations</span></div>
          <div><strong>${busCount}</strong><span>Bus stops</span></div>
        </div>
      </div>
      <div class="detail-section">
        <h3>Carparks</h3>
        ${carparkLastUpdatedHtml}
        <div style="display:flex;flex-wrap:wrap;gap:14px;margin:10px 0 14px;">
          ${carparkLegendHtml}
        </div>
        ${carparkHtml}
        ${carparkNote}
      </div>
      <div class="detail-section">
        <h3>MRT Stations</h3>
        ${mrtHtml}
        ${mrtNote}
      </div>
      <div class="detail-section">
        <h3>Bus Stops</h3>
        ${busHtml}
        ${busNote}
      </div>
    `;

    const saveBtn = infoBody.querySelector(".detail-save");
    saveBtn?.addEventListener("click", () => {
      toggleMyEventCache(ev);
      const saved = getMyEventsCache().some(
        (x) => String(x.id) === String(ev.id)
      );
      saveBtn.textContent = saved ? "★ Saved" : "☆ Save";
      saveBtn.setAttribute("aria-pressed", saved);
    });

    // Add working close button each time
    const header = infoPanel.querySelector(".panel-header");
    if (header) {
      const old = header.querySelector(".panel-close");
      if (old) old.remove();

      const btn = document.createElement("button");
      btn.className = "panel-close";
      btn.textContent = "×";
      btn.addEventListener("click", () => {
        detailLayer.clearLayers();
        infoPanel.classList.remove("visible");
        infoBody.innerHTML = "Click an event marker to view details…";
        map.flyTo([1.3521, 103.8198], 12, { duration: 0.6 });
      });
      header.appendChild(btn);
    }

    const locationLineEl = infoBody.querySelector(".detail-location");
    if (!ev.location?.address && hasCoords && locationLineEl) {
      reverseGeocode(eventLat, eventLng).then((resolved) => {
        if (infoPanel.dataset.eventId !== eventIdString) return;
        if (!locationLineEl.isConnected) return;
        if (resolved) {
          ev.location = ev.location || {};
          ev.location.address = resolved;
          locationLineEl.textContent = `${venueLabel} • ${resolved}`;
        } else {
          locationLineEl.textContent = `${venueLabel} • Address unavailable`;
        }
      });
    }
  }
}
/* ============================================================================
   LOGIN - Call backend API for authentication
============================================================================ */
function initLogin() {
  const form = document.getElementById("loginForm");
  const msg = document.getElementById("loginMsg");
  if (!form) return;

  form.addEventListener("submit", async (e) => {
    e.preventDefault();
    const username = document.getElementById("loginUser").value.trim();
    const password = document.getElementById("loginPass").value.trim();

    // Validate input
    if (!username || !password) {
      msg.style.color = "crimson";
      msg.textContent = "❌ Please enter username and password.";
      return;
    }

    try {
      // Call backend API to authenticate
      const res = await fetch(API_BASE + "/api/auth/login", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ username, password })
      });

      const data = await res.json();

      if (res.ok && data.token) {
        localStorage.setItem(LS.TOKEN, data.token);
        localStorage.setItem(LS.USERNAME, data.username);
        localStorage.setItem(LS.USER_ID, data.userId);
        msg.style.color = "green";
        msg.textContent = "✅ Login successful!";
        setTimeout(() => (location.href = "index.html"), 600);
      } else {
        msg.style.color = "crimson";
        msg.textContent = "❌ " + (data.error || "Invalid credentials");
      }
    } catch (err) {
      msg.style.color = "crimson";
      msg.textContent = "❌ Error connecting to server.";
      console.error("Login error:", err);
    }
  });
}
/* ============================================================================
   SIGNUP - Account Creation  
============================================================================ */
function initSignup() {
  const form = document.getElementById("signupForm");
  const msg = document.getElementById("signupMsg");
  if (!form) return;

  form.addEventListener("submit", async (e) => {
    e.preventDefault();
    const username = document.getElementById("suUser").value.trim();
    const email = document.getElementById("suEmail").value.trim();
    const password = document.getElementById("suPass").value.trim();

    // Basic validation
    if (!username || !email || !password) {
      msg.style.color = "crimson";
      msg.textContent = "❌ All fields are required.";
      return;
    }

    try {
      // Call backend API to create account
      const res = await fetch(API_BASE + "/api/auth/register", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ username, email, password })
      });

      const data = await res.json();

      if (res.ok) {
        msg.style.color = "green";
        msg.textContent = "✅ " + data.message;
        setTimeout(() => (location.href = "login.html"), 1000);
      } else {
        msg.style.color = "crimson";
        msg.textContent = "❌ " + (data.error || "Registration failed");
      }
    } catch (err) {
      msg.style.color = "crimson";
      msg.textContent = "❌ Error connecting to server.";
      console.error("Signup error:", err);
    }
  });
}

/* ============================================================================
   MY EVENTS (simplified)
============================================================================ */
async function initMyEvents() {
  const grid = document.getElementById("myEventsGrid");
  if (!grid) return;

  let myEvents = [];
  try {
    const res = await apiGet("/api/user/me/events");
    if (Array.isArray(res) && res.length) {
      myEvents = res.map(normalizeEvent);
    } else {
      myEvents = getMyEventsCache();
    }
  } catch {
    myEvents = getMyEventsCache();
  }

  //Remove demo-only Marina Bay Music Fest or bad entries
  myEvents = myEvents.filter(ev =>
    ev && ev.id && !/Marina Bay Music Fest/i.test(ev.name)
  );

  //Remove duplicates
  const seen = new Set();
  myEvents = myEvents.filter(e => !seen.has(e.id) && seen.add(e.id));

  if (!myEvents.length) {
    grid.innerHTML = `<p class="meta">No events saved yet. ⭐ Add some from Dashboard!</p>`;
    return;
  }

  //Render event blocks
  grid.innerHTML = myEvents.map(ev => {
    const typeClass = ev.type?.toLowerCase().replace(/\s+/g, "-") || "default";
    return `
      <div class="event-block ${typeClass}" data-id="${ev.id}">
        <h3>${ev.name}</h3>
        <div class="event-meta"><strong>Venue:</strong> ${ev.venue?.name || "—"}</div>
        <div class="event-meta"><strong>Type:</strong> ${ev.type || "—"}</div>
        <div class="event-meta"><strong>Start:</strong> ${new Date(ev.start).toLocaleString()}</div>
        <div class="event-meta"><strong>End:</strong> ${new Date(ev.end).toLocaleString()}</div>
        <p class="event-description">${ev.description || "No description available."}</p>
        <div class="event-actions">
          <button class="button" data-id="${ev.id}">Open on Map</button>
        </div>
      </div>
    `;
  }).join("");

  //Click event → go to map
  grid.addEventListener("click", e => {
    const id = e.target?.dataset?.id;
    if (!id) return;
    localStorage.setItem(LS.FOCUS_EVENT, String(id));
    location.href = "map.html";
  });
}

/* ============================================================================
  LOCAL CACHE HELPERS (My Events) - USER-SPECIFIC
  - Each user has their own saved events
  - Guest users (not logged in) have their own separate cache
============================================================================ */
function getMyEventsCache() {
  try {
    const userId = localStorage.getItem(LS.USER_ID) || 'guest';
    const key = `${LS.MY_EVENTS}_${userId}`; // e.g., "vv_my_events_user123"
    return JSON.parse(localStorage.getItem(key) || "[]");
  } catch {
    return [];
  }
}

function setMyEventsCache(arr) {
  const userId = localStorage.getItem(LS.USER_ID) || 'guest';
  const key = `${LS.MY_EVENTS}_${userId}`;
  localStorage.setItem(key, JSON.stringify(arr || []));
}

function toggleMyEventCache(ev) {
  const mine = getMyEventsCache();
  const idx = mine.findIndex(x => String(x.id) === String(ev.id));
  if (idx >= 0) {
    mine.splice(idx, 1);  // remove if exists
  } else {
    mine.push(ev);        // add if not exists
  }
  setMyEventsCache(mine);
}

/* ============================================================================
  SETTINGS (settings.html)
  - Manages Dark Mode & Particles Visuals
  - Applies instantly and persists via localStorage
============================================================================ */
function initSettings() {
  const toggleDark = document.getElementById("toggleDark");
  const pCount     = document.getElementById("pCount");
  const pSize      = document.getElementById("pSize");
  const pSpeed     = document.getElementById("pSpeed");
  const applyBtn   = document.getElementById("applyVisuals");

  // Restore saved values
  const dark = localStorage.getItem(LS.DARK) === "1";
  toggleDark.checked = dark;
  pCount.value = localStorage.getItem(LS.P_COUNT) || 120;
  pSize.value  = localStorage.getItem(LS.P_SIZE)  || 4.5;
  pSpeed.value = localStorage.getItem(LS.P_SPEED) || 0.9;

  // Apply visual theme immediately
  document.documentElement.classList.toggle("dark", dark);

  // Save and apply visuals
  applyBtn?.addEventListener("click", () => {
    localStorage.setItem(LS.DARK, toggleDark.checked ? "1" : "0");
    localStorage.setItem(LS.P_COUNT, pCount.value);
    localStorage.setItem(LS.P_SIZE,  pSize.value);
    localStorage.setItem(LS.P_SPEED, pSpeed.value);

    // Apply dark mode instantly
    document.documentElement.classList.toggle("dark", toggleDark.checked);

    // Reload particles background for immediate effect
    setTimeout(() => {
      location.reload();
    }, 350);
  });
}
