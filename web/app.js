(function () {
  "use strict";

  var CHANNELS = [
    { id: "c01", number: 1, name: "Globo", category: "Abertos", accent: "#2563EB", program: "Novela das Sete", schedule: "18:00 – 19:00" },
    { id: "c02", number: 2, name: "SBT", category: "Abertos", accent: "#E11D48", program: "Programa da Tarde", schedule: "16:00 – 17:30" },
    { id: "c03", number: 3, name: "Record", category: "Abertos", accent: "#7C3AED", program: "Cidade Alerta", schedule: "16:30 – 17:25" },
    { id: "c04", number: 4, name: "Band", category: "Abertos", accent: "#DB2777", program: "Brasil Urgente", schedule: "16:00 – 18:00" },
    { id: "c05", number: 5, name: "RedeTV", category: "Abertos", accent: "#DC2626", program: "RedeTV News", schedule: "17:00 – 18:00" },
    { id: "c06", number: 6, name: "Cultura", category: "Abertos", accent: "#0D9488", program: "Metrópolis", schedule: "17:00 – 18:00" },
    { id: "c07", number: 10, name: "SporTV", category: "Esportes", accent: "#16A34A", program: "Campeonato Brasileiro", schedule: "16:30 – 18:00" },
    { id: "c08", number: 11, name: "ESPN", category: "Esportes", accent: "#B91C1C", program: "Mesa Redonda", schedule: "16:00 – 17:30" },
    { id: "c09", number: 12, name: "FOX Sports", category: "Esportes", accent: "#1D4ED8", program: "Central Fox", schedule: "17:00 – 18:00" },
    { id: "c10", number: 13, name: "BandSports", category: "Esportes", accent: "#EA580C", program: "Esporte Total", schedule: "16:30 – 17:25" },
    { id: "c11", number: 20, name: "Telecine Premium", category: "Filmes", accent: "#9333EA", program: "Criminal Minds", schedule: "16:30 – 17:25" },
    { id: "c12", number: 21, name: "Megapix", category: "Filmes", accent: "#0891B2", program: "Sessão da Tarde", schedule: "15:00 – 17:00" },
    { id: "c13", number: 22, name: "Cinema", category: "Filmes", accent: "#BE185D", program: "Grandes Clássicos", schedule: "16:00 – 18:00" },
    { id: "c14", number: 30, name: "HBO", category: "Séries", accent: "#334155", program: "Sobrenatural", schedule: "16:30 – 17:25" },
    { id: "c15", number: 31, name: "Warner", category: "Séries", accent: "#1E40AF", program: "The Big Bang Theory", schedule: "16:00 – 16:30" },
    { id: "c16", number: 40, name: "GloboNews", category: "Notícias", accent: "#0E7490", program: "Edição da Tarde", schedule: "16:00 – 18:00" },
    { id: "c17", number: 41, name: "CNN Brasil", category: "Notícias", accent: "#B91C1C", program: "CNN Prime", schedule: "17:00 – 18:00" },
    { id: "c18", number: 42, name: "BandNews", category: "Notícias", accent: "#C2410C", program: "BandNews em Foco", schedule: "16:30 – 17:25" },
    { id: "c19", number: 50, name: "Cartoon", category: "Infantil", accent: "#F59E0B", program: "Desenhos Animados", schedule: "16:00 – 17:30" },
    { id: "c20", number: 51, name: "Discovery Kids", category: "Infantil", accent: "#10B981", program: "Crianças Curiosas", schedule: "16:30 – 17:00" },
    { id: "c21", number: 60, name: "Discovery", category: "Documentário", accent: "#1E3A8A", program: "Ouro Selvagem", schedule: "16:00 – 17:00" },
    { id: "c22", number: 61, name: "NatGeo", category: "Documentário", accent: "#EAB308", program: "Segredos do Mar", schedule: "16:30 – 17:25" },
    { id: "c23", number: 62, name: "History", category: "Documentário", accent: "#78350F", program: "Trato Feito", schedule: "17:00 – 17:30" },
    { id: "c24", number: 70, name: "Anime FHD", category: "Anime", accent: "#F97316", program: "One Piece", schedule: "16:30 – 17:00" },
    { id: "c25", number: 71, name: "Anime HD", category: "Anime", accent: "#E11D48", program: "Naruto", schedule: "17:00 – 17:30" },
    { id: "c26", number: 72, name: "Anime SD", category: "Anime", accent: "#8B5CF6", program: "Cavaleiros do Zodíaco", schedule: "16:00 – 16:30" }
  ];

  var TABS = [
    { id: "tv", label: "TV" },
    { id: "jogos", label: "JOGOS" },
    { id: "destaques", label: "DESTAQUES" },
    { id: "filmes", label: "FILMES" },
    { id: "series", label: "SÉRIES" },
    { id: "kids", label: "KIDS", colorful: true },
    { id: "anime", label: "ANIME" },
    { id: "explorar", label: "EXPLORAR" }
  ];

  var DESTAQUE_IDS = ["c01", "c07", "c11", "c14", "c19", "c22"];

  var state = {
    tab: "tv",
    favorites: new Set(),
    previewId: null,
    playingId: null,
    lastOpenedId: null
  };

  var homeEl = document.getElementById("home");
  var tabsEl = document.getElementById("tabs");
  var listEl = document.getElementById("channelList");
  var videoBoxEl = document.getElementById("videoBox");
  var previewChannelEl = document.getElementById("previewChannel");
  var previewProgramEl = document.getElementById("previewProgram");
  var playerEl = document.getElementById("player");

  function initialsOf(name) {
    var words = name.split(" ").filter(Boolean);
    if (!words.length) return "TV";
    if (words.length === 1) return words[0].slice(0, 2).toUpperCase();
    return (words[0][0] + words[1][0]).toUpperCase();
  }

  function hexToRgba(hex, alpha) {
    var h = hex.replace("#", "");
    var r = parseInt(h.slice(0, 2), 16);
    var g = parseInt(h.slice(2, 4), 16);
    var b = parseInt(h.slice(4, 6), 16);
    return "rgba(" + r + ", " + g + ", " + b + ", " + alpha + ")";
  }

  function logoHtml(channel, size, fontSize) {
    return (
      '<span class="logo" style="width:' + size + "px;height:" + size + "px;font-size:" + fontSize +
      "px;background:linear-gradient(135deg," + channel.accent + "," + hexToRgba(channel.accent, 0.55) + ')">' +
      initialsOf(channel.name) +
      "</span>"
    );
  }

  function visibleChannels() {
    switch (state.tab) {
      case "tv": return CHANNELS;
      case "jogos": return CHANNELS.filter(function (c) { return c.category === "Esportes"; });
      case "destaques": return CHANNELS.filter(function (c) { return DESTAQUE_IDS.indexOf(c.id) !== -1; });
      case "filmes": return CHANNELS.filter(function (c) { return c.category === "Filmes"; });
      case "series": return CHANNELS.filter(function (c) { return c.category === "Séries"; });
      case "kids": return CHANNELS.filter(function (c) { return c.category === "Infantil"; });
      case "anime": return CHANNELS.filter(function (c) { return c.category === "Anime"; });
      case "explorar":
        return CHANNELS.filter(function (c) { return c.category === "Notícias" || c.category === "Documentário"; });
      default: return CHANNELS;
    }
  }

  function channelById(id) {
    for (var i = 0; i < CHANNELS.length; i++) {
      if (CHANNELS[i].id === id) return CHANNELS[i];
    }
    return null;
  }

  /* ---------- Render ---------- */
  function renderTabs() {
    tabsEl.innerHTML = "";
    TABS.forEach(function (tab) {
      var btn = document.createElement("button");
      btn.className = "tab focusable" + (state.tab === tab.id ? " selected" : "");
      btn.setAttribute("role", "tab");
      btn.setAttribute("aria-selected", state.tab === tab.id ? "true" : "false");
      if (tab.colorful) {
        btn.setAttribute("aria-label", tab.label);
        var colors = ["#FF5FA2", "#FFD166", "#4ADE80", "#38BDF8"];
        tab.label.split("").forEach(function (letter, i) {
          var span = document.createElement("span");
          span.className = "kids-letter";
          span.style.color = colors[i % colors.length];
          span.textContent = letter;
          btn.appendChild(span);
        });
      } else {
        btn.textContent = tab.label;
      }
      btn.addEventListener("click", function () {
        if (state.tab === tab.id) return;
        state.tab = tab.id;
        state.previewId = null;
        renderTabs();
        renderList();
        renderPreview();
        focusFirstRow();
      });
      tabsEl.appendChild(btn);
    });
  }

  function renderList() {
    var visible = visibleChannels();
    listEl.innerHTML = "";
    visible.forEach(function (channel, index) {
      var row = document.createElement("button");
      row.className = "channel-row focusable";
      row.type = "button";
      row.setAttribute("role", "option");
      row.dataset.channelId = channel.id;
      row.setAttribute("aria-label", channel.number + " " + channel.name);
      row.innerHTML =
        logoHtml(channel, 34, 12) +
        '<span class="channel-name">' + channel.number + " " + channel.name + "</span>" +
        (state.favorites.has(channel.id) ? '<span class="row-star" aria-label="Favorito">★</span>' : "");

      row.addEventListener("focus", function () {
        state.previewId = channel.id;
        renderPreview();
      });

      var pressTimer = null;
      var longPressed = false;

      function startPress() {
        longPressed = false;
        pressTimer = window.setTimeout(function () {
          longPressed = true;
          toggleFavorite(channel.id);
        }, 550);
      }
      function cancelPress() {
        if (pressTimer) {
          window.clearTimeout(pressTimer);
          pressTimer = null;
        }
      }

      row.addEventListener("pointerdown", startPress);
      row.addEventListener("pointerup", cancelPress);
      row.addEventListener("pointerleave", cancelPress);
      row.addEventListener("pointercancel", cancelPress);

      row.addEventListener("keydown", function (e) {
        if ((e.key === "Enter" || e.key === " ") && !e.repeat) {
          e.preventDefault();
          startPress();
        }
      });
      row.addEventListener("keyup", function (e) {
        if (e.key === "Enter" || e.key === " ") {
          cancelPress();
          if (!longPressed) openPlayer(channel.id);
          longPressed = false;
        }
      });

      row.addEventListener("click", function () {
        if (longPressed) {
          longPressed = false;
          return;
        }
        openPlayer(channel.id);
      });

      row.addEventListener("contextmenu", function (e) {
        e.preventDefault();
        toggleFavorite(channel.id);
      });

      if (index === 0) row.dataset.first = "true";
      listEl.appendChild(row);
    });
  }

  function currentPreviewChannel() {
    var visible = visibleChannels();
    var found = null;
    for (var i = 0; i < visible.length; i++) {
      if (visible[i].id === state.previewId) found = visible[i];
    }
    return found || visible[0] || CHANNELS[0];
  }

  function renderPreview() {
    var channel = currentPreviewChannel();
    if (!channel) return;
    videoBoxEl.style.background =
      "radial-gradient(circle 900px at 50% 45%," + hexToRgba(channel.accent, 0.55) + ", #050B14)";
    videoBoxEl.innerHTML =
      '<div class="video-center">' +
        logoHtml(channel, 86, 29) +
        '<div class="video-name">' + channel.name + "</div>" +
        '<div class="video-note">Prévia do canal — pressione OK na lista para assistir</div>' +
      "</div>" +
      '<span class="video-logo-tr">' + logoHtml(channel, 36, 12) + "</span>" +
      '<span class="video-grid-btn" aria-hidden="true">' +
        '<svg viewBox="0 0 24 24" width="16" height="16" fill="currentColor"><path d="M3 3h8v8H3V3zm10 0h8v8h-8V3zM3 13h8v8H3v-8zm10 0h8v8h-8v-8z"/></svg>' +
      "</span>" +
      '<div class="video-progress"><span></span></div>';

    previewChannelEl.textContent = channel.name;
    previewProgramEl.textContent = channel.program + " · " + channel.schedule;
  }

  function renderPlayer() {
    var channel = state.playingId ? channelById(state.playingId) : null;
    if (!channel) {
      playerEl.hidden = true;
      playerEl.innerHTML = "";
      return;
    }
    var isFav = state.favorites.has(channel.id);
    playerEl.hidden = false;
    playerEl.innerHTML =
      '<div class="player-bg" style="background:radial-gradient(circle 900px at 50% 45%,' +
        hexToRgba(channel.accent, 0.5) + ',#05070B)"></div>' +
      '<div class="player-top">' +
        '<span class="live-badge">AO VIVO</span>' +
        '<span class="player-channel">' + channel.name + "</span>" +
        '<span class="player-number">#' + channel.number + "</span>" +
      "</div>" +
      '<div class="player-center">' +
        logoHtml(channel, 116, 40) +
        '<div class="player-name">' + channel.name + "</div>" +
        '<div class="player-meta">#' + channel.number + "  •  " + channel.category + "  •  " + channel.program + " · " + channel.schedule + "</div>" +
        '<div class="player-note">Prévia da interface — o vídeo será conectado depois</div>' +
      "</div>" +
      '<div class="player-bottom">' +
        '<button class="control focusable" data-action="back">Voltar</button>' +
        '<button class="control focusable" data-action="prev">‹  Canal anterior</button>' +
        '<button class="control focusable' + (isFav ? " highlighted" : "") + '" data-action="fav">' +
          (isFav ? "★  Favorito" : "☆  Favoritar") + "</button>" +
        '<button class="control focusable" data-action="next">Canal seguinte  ›</button>' +
      "</div>";

    playerEl.querySelector('[data-action="back"]').addEventListener("click", closePlayer);
    playerEl.querySelector('[data-action="prev"]').addEventListener("click", function () { stepChannel(-1); });
    playerEl.querySelector('[data-action="next"]').addEventListener("click", function () { stepChannel(1); });
    playerEl.querySelector('[data-action="fav"]').addEventListener("click", function () {
      if (state.playingId) toggleFavorite(state.playingId);
    });
  }

  /* ---------- Actions ---------- */
  function focusFirstRow() {
    var first = listEl.querySelector('[data-first="true"]');
    if (first) first.focus();
  }

  function focusPlayerFirst() {
    var first = playerEl.querySelector(".control");
    if (first) first.focus();
  }

  function toggleFavorite(id) {
    if (state.favorites.has(id)) state.favorites.delete(id);
    else state.favorites.add(id);

    if (state.playingId) {
      renderPlayer();
      focusPlayerFirst();
    } else {
      var activeId = document.activeElement && document.activeElement.dataset
        ? document.activeElement.dataset.channelId
        : null;
      renderList();
      if (activeId) {
        var row = listEl.querySelector('[data-channel-id="' + activeId + '"]');
        if (row) row.focus();
      }
    }
  }

  function openPlayer(id) {
    state.playingId = id;
    state.lastOpenedId = id;
    homeEl.hidden = true;
    renderPlayer();
    focusPlayerFirst();
  }

  function closePlayer() {
    state.playingId = null;
    homeEl.hidden = false;
    renderPlayer();
    var target = state.lastOpenedId
      ? listEl.querySelector('[data-channel-id="' + state.lastOpenedId + '"]')
      : null;
    if (target) target.focus();
    else focusFirstRow();
  }

  function stepChannel(delta) {
    var idx = -1;
    for (var i = 0; i < CHANNELS.length; i++) {
      if (CHANNELS[i].id === state.playingId) {
        idx = i;
        break;
      }
    }
    if (idx === -1) return;
    var next = (idx + delta + CHANNELS.length) % CHANNELS.length;
    state.playingId = CHANNELS[next].id;
    state.lastOpenedId = state.playingId;
    renderPlayer();
    focusPlayerFirst();
  }

  /* ---------- Navegação por setas ---------- */
  function focusables() {
    var list = Array.prototype.slice.call(document.querySelectorAll(".focusable"));
    return list.filter(function (el) {
      return !el.hidden && el.offsetParent !== null && el.getClientRects().length > 0;
    });
  }

  function moveFocus(key) {
    var items = focusables();
    if (!items.length) return;
    var current = document.activeElement;
    if (!current || items.indexOf(current) === -1) {
      items[0].focus();
      return;
    }
    var rects = items.map(function (el) { return el.getBoundingClientRect(); });
    var curRect = current.getBoundingClientRect();
    var cx = curRect.left + curRect.width / 2;
    var cy = curRect.top + curRect.height / 2;

    var best = null;
    var bestScore = Infinity;

    items.forEach(function (el, i) {
      if (el === current) return;
      var r = rects[i];
      var x = r.left + r.width / 2;
      var y = r.top + r.height / 2;
      var dx = x - cx;
      var dy = y - cy;
      var main, cross;
      if (key === "ArrowRight") { if (dx <= 4) return; main = dx; cross = Math.abs(dy); }
      else if (key === "ArrowLeft") { if (dx >= -4) return; main = -dx; cross = Math.abs(dy); }
      else if (key === "ArrowDown") { if (dy <= 4) return; main = dy; cross = Math.abs(dx); }
      else { if (dy >= -4) return; main = -dy; cross = Math.abs(dx); }
      var score = main + cross * 2;
      if (score < bestScore) {
        bestScore = score;
        best = el;
      }
    });

    if (best) {
      best.focus();
      best.scrollIntoView({ block: "nearest", inline: "nearest", behavior: "smooth" });
    }
  }

  document.addEventListener("keydown", function (e) {
    if (e.key === "ArrowUp" || e.key === "ArrowDown" || e.key === "ArrowLeft" || e.key === "ArrowRight") {
      e.preventDefault();
      moveFocus(e.key);
      return;
    }
    if (e.key === "Escape" || e.key === "Backspace") {
      if (state.playingId) {
        e.preventDefault();
        closePlayer();
      }
    }
  });

  /* ---------- Relógio e status da rede ---------- */
  function updateClock() {
    var el = document.getElementById("clock");
    if (!el) return;
    var now = new Date();
    var hh = String(now.getHours()).padStart(2, "0");
    var mm = String(now.getMinutes()).padStart(2, "0");
    el.textContent = hh + ":" + mm;
  }

  var ICON_WIFI =
    '<svg viewBox="0 0 24 24" width="16" height="16" fill="currentColor"><path d="M1 9l2 2c4.97-4.97 13.03-4.97 18 0l2-2C16.93 2.93 7.08 2.93 1 9zm8 8l3 3 3-3a4.237 4.237 0 0 0-6 0zm-4-4l2 2a7.074 7.074 0 0 1 10 0l2-2C15.14 9.14 8.87 9.14 5 13z"/></svg>';
  var ICON_ETHERNET =
    '<svg viewBox="0 0 24 24" width="16" height="16" fill="currentColor"><path d="M7 3h10v7h3v11H4V10h3V3zm2 2v7H6v7h2v-4h8v4h2v-7h-3V5H9zm2 2h2v2h-2V7z"/></svg>';
  var ICON_OFFLINE =
    '<svg viewBox="0 0 24 24" width="16" height="16" fill="currentColor"><path d="M2.27 2.27 1 3.55l2.1 2.1A16.03 16.03 0 0 0 1 9l2 2c1.24-1.24 2.7-2.12 4.24-2.65L9 10.11A7.11 7.11 0 0 0 5 13l2 2c.9-.9 2-1.5 3.17-1.78L20.45 23 22 21.45 2.27 2.27zM9 17l3 3 3-3a4.24 4.24 0 0 0-6 0zM12 6c3.35 0 6.53 1.28 8.94 3.66l2-2A15.96 15.96 0 0 0 12 3c-.71 0-1.4.05-2.09.14L12 5.23V6z"/></svg>';

  function updateNetwork() {
    var el = document.getElementById("netStatus");
    if (!el) return;
    var type = navigator.connection && navigator.connection.type;
    var online = navigator.onLine;
    var html, label, isOffline = !online;
    if (!online) {
      html = ICON_OFFLINE;
      label = "Sem conexão";
    } else if (type === "ethernet") {
      html = ICON_ETHERNET;
      label = "Conectado no cabo de rede";
    } else {
      html = ICON_WIFI;
      label = "Conectado no Wi-Fi";
    }
    el.innerHTML = html;
    el.setAttribute("aria-label", label);
    el.title = label;
    el.classList.toggle("offline", isOffline);
  }

  function setupStatus() {
    updateClock();
    window.setInterval(updateClock, 1000);
    updateNetwork();
    window.addEventListener("online", updateNetwork);
    window.addEventListener("offline", updateNetwork);
  }

  setupStatus();
  renderTabs();
  renderList();
  renderPreview();
  focusFirstRow();
})();
