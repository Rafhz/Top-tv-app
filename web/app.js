(function () {
  "use strict";

  var CHANNELS = [
    { id: "c01", number: 1, name: "Globo", category: "Abertos", accent: "#2563EB" },
    { id: "c02", number: 2, name: "SBT", category: "Abertos", accent: "#E11D48" },
    { id: "c03", number: 3, name: "Record", category: "Abertos", accent: "#7C3AED" },
    { id: "c04", number: 4, name: "Band", category: "Abertos", accent: "#DB2777" },
    { id: "c05", number: 5, name: "RedeTV", category: "Abertos", accent: "#DC2626" },
    { id: "c06", number: 6, name: "Cultura", category: "Abertos", accent: "#0D9488" },
    { id: "c07", number: 10, name: "SporTV", category: "Esportes", accent: "#16A34A" },
    { id: "c08", number: 11, name: "ESPN", category: "Esportes", accent: "#B91C1C" },
    { id: "c09", number: 12, name: "FOX Sports", category: "Esportes", accent: "#1D4ED8" },
    { id: "c10", number: 13, name: "BandSports", category: "Esportes", accent: "#EA580C" },
    { id: "c11", number: 20, name: "Telecine Premium", category: "Filmes", accent: "#9333EA" },
    { id: "c12", number: 21, name: "Megapix", category: "Filmes", accent: "#0891B2" },
    { id: "c13", number: 22, name: "Cinema", category: "Filmes", accent: "#BE185D" },
    { id: "c14", number: 30, name: "HBO", category: "Séries", accent: "#334155" },
    { id: "c15", number: 31, name: "Warner", category: "Séries", accent: "#1E40AF" },
    { id: "c16", number: 40, name: "GloboNews", category: "Notícias", accent: "#0E7490" },
    { id: "c17", number: 41, name: "CNN Brasil", category: "Notícias", accent: "#B91C1C" },
    { id: "c18", number: 42, name: "BandNews", category: "Notícias", accent: "#C2410C" },
    { id: "c19", number: 50, name: "Cartoon", category: "Infantil", accent: "#F59E0B" },
    { id: "c20", number: 51, name: "Discovery Kids", category: "Infantil", accent: "#10B981" },
    { id: "c21", number: 60, name: "Discovery", category: "Documentário", accent: "#1E3A8A" },
    { id: "c22", number: 61, name: "NatGeo", category: "Documentário", accent: "#EAB308" },
    { id: "c23", number: 62, name: "History", category: "Documentário", accent: "#78350F" }
  ];

  var state = {
    tab: "channels",
    category: "Todos",
    favorites: new Set(),
    playingId: null,
    lastOpenedId: null
  };

  var homeEl = document.getElementById("home");
  var tabsEl = document.getElementById("tabs");
  var categoriesEl = document.getElementById("categories");
  var gridEl = document.getElementById("grid");
  var emptyEl = document.getElementById("empty");
  var hintsEl = document.getElementById("hints");
  var gridWrapEl = document.getElementById("gridWrap");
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

  function categories() {
    var list = ["Todos"];
    CHANNELS.forEach(function (c) {
      if (list.indexOf(c.category) === -1) list.push(c.category);
    });
    return list;
  }

  function visibleChannels() {
    return CHANNELS.filter(function (channel) {
      var tabOk = state.tab === "channels" || state.favorites.has(channel.id);
      var categoryOk = state.category === "Todos" || channel.category === state.category;
      return tabOk && categoryOk;
    });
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
    [
      { id: "channels", label: "Canais" },
      { id: "favorites", label: state.favorites.size > 0 ? "Favoritos  " + state.favorites.size : "Favoritos" }
    ].forEach(function (tab) {
      var btn = document.createElement("button");
      btn.className = "tab focusable" + (state.tab === tab.id ? " selected" : "");
      btn.setAttribute("role", "tab");
      btn.setAttribute("aria-selected", state.tab === tab.id ? "true" : "false");
      btn.textContent = tab.label;
      btn.addEventListener("click", function () {
        if (state.tab === tab.id) return;
        state.tab = tab.id;
        render();
        focusFirstCard();
      });
      tabsEl.appendChild(btn);
    });
  }

  function renderCategories() {
    categoriesEl.innerHTML = "";
    categoriesEl.classList.toggle("hidden", state.tab !== "channels");
    if (state.tab !== "channels") return;
    categories().forEach(function (category) {
      var btn = document.createElement("button");
      btn.className = "chip focusable" + (state.category === category ? " selected" : "");
      btn.textContent = category;
      btn.addEventListener("click", function () {
        if (state.category === category) return;
        state.category = category;
        render();
        focusFirstCard();
      });
      categoriesEl.appendChild(btn);
    });
  }

  function renderGrid() {
    var visible = visibleChannels();
    gridEl.innerHTML = "";
    gridEl.hidden = visible.length === 0;
    emptyEl.hidden = visible.length !== 0;

    visible.forEach(function (channel, index) {
      var card = document.createElement("button");
      card.className = "card focusable";
      card.dataset.channelId = channel.id;
      card.setAttribute("aria-label", channel.name + ", " + channel.category + ", canal " + channel.number);

      var isFav = state.favorites.has(channel.id);
      card.innerHTML =
        '<span class="card-top">' +
          logoHtml(channel, 50, 17) +
          '<span class="card-number">' + (isFav ? '<span class="card-star" aria-label="Favorito">★</span>' : "") +
          "#" + channel.number + "</span>" +
        "</span>" +
        '<span class="card-bottom">' +
          '<span class="card-name">' + channel.name + "</span>" +
          '<span class="card-category">' + channel.category + "</span>" +
        "</span>";

      // Segurar OK (ou clique longo) marca/desmarca favorito.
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

      card.addEventListener("pointerdown", startPress);
      card.addEventListener("pointerup", cancelPress);
      card.addEventListener("pointerleave", cancelPress);
      card.addEventListener("pointercancel", cancelPress);

      card.addEventListener("keydown", function (e) {
        if ((e.key === "Enter" || e.key === " ") && !e.repeat) {
          e.preventDefault();
          startPress();
        }
      });
      card.addEventListener("keyup", function (e) {
        if (e.key === "Enter" || e.key === " ") {
          cancelPress();
          if (!longPressed) openPlayer(channel.id);
          longPressed = false;
        }
      });
      card.addEventListener("keydown", function (e) {
        if (e.key === " " && !e.repeat) e.preventDefault();
      });

      card.addEventListener("click", function () {
        if (longPressed) {
          longPressed = false;
          return;
        }
        openPlayer(channel.id);
      });

      card.addEventListener("contextmenu", function (e) {
        e.preventDefault();
        toggleFavorite(channel.id, card);
      });

      if (index === 0) card.dataset.first = "true";
      gridEl.appendChild(card);
    });
  }

  function renderHints() {
    var items = [
      { key: "▲▼◀▶", action: "Navegar" },
      { key: "OK / Enter", action: "Abrir canal" }
    ];
    if (state.tab === "channels") {
      items.push({ key: "Segure OK", action: "Favoritar" });
    }
    hintsEl.innerHTML = items
      .map(function (item) {
        return (
          '<span class="hint"><span class="hint-key">' + item.key +
          '</span><span class="hint-action">' + item.action + "</span></span>"
        );
      })
      .join("");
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
        '<div class="player-meta">#' + channel.number + "  •  " + channel.category + "</div>" +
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

  function render() {
    renderTabs();
    renderCategories();
    renderGrid();
    renderHints();
  }

  /* ---------- Actions ---------- */
  function focusFirstCard() {
    var first = gridEl.querySelector('[data-first="true"]');
    if (first) first.focus();
  }

  function focusPlayerFirst() {
    var first = playerEl.querySelector(".control");
    if (first) first.focus();
  }

  function toggleFavorite(id, fallbackEl) {
    if (state.favorites.has(id)) state.favorites.delete(id);
    else state.favorites.add(id);

    var activeId = document.activeElement && document.activeElement.dataset
      ? document.activeElement.dataset.channelId
      : null;

    render();
    renderPlayer();

    if (state.playingId) {
      focusPlayerFirst();
    } else if (activeId) {
      var card = gridEl.querySelector('[data-channel-id="' + activeId + '"]');
      if (card) card.focus();
      else if (fallbackEl && document.contains(fallbackEl)) fallbackEl.focus();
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
      ? gridEl.querySelector('[data-channel-id="' + state.lastOpenedId + '"]')
      : null;
    if (target) target.focus();
    else focusFirstCard();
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

  render();
  focusFirstCard();
})();
