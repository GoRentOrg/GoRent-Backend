/* Faunalytics – vanilla JS. All figures are illustrative sample data. */
(function () {
  "use strict";

  // ---------- Data ----------
  const STATUS = {
    LC: { label: "Least Concern", color: "#16a34a", rank: 1 },
    NT: { label: "Near Threatened", color: "#65a30d", rank: 2 },
    VU: { label: "Vulnerable", color: "#d97706", rank: 3 },
    EN: { label: "Endangered", color: "#ea580c", rank: 4 },
    CR: { label: "Critically Endangered", color: "#dc2626", rank: 5 }
  };

  const ANIMALS = [
    { name: "African Elephant", latin: "Loxodonta africana", emoji: "🐘", cls: "Mammal", status: "EN", population: 415000, region: "Sub-Saharan Africa", habitat: "Savanna & forest", diet: "Herbivore" },
    { name: "Giant Panda", latin: "Ailuropoda melanoleuca", emoji: "🐼", cls: "Mammal", status: "VU", population: 1864, region: "Central China", habitat: "Bamboo forest", diet: "Herbivore" },
    { name: "Snow Leopard", latin: "Panthera uncia", emoji: "🐆", cls: "Mammal", status: "VU", population: 4000, region: "Central Asia", habitat: "Alpine mountains", diet: "Carnivore" },
    { name: "Blue Whale", latin: "Balaenoptera musculus", emoji: "🐋", cls: "Mammal", status: "EN", population: 15000, region: "Global oceans", habitat: "Open ocean", diet: "Filter feeder" },
    { name: "Gray Wolf", latin: "Canis lupus", emoji: "🐺", cls: "Mammal", status: "LC", population: 300000, region: "Northern Hemisphere", habitat: "Forest & tundra", diet: "Carnivore" },
    { name: "Bengal Tiger", latin: "Panthera tigris tigris", emoji: "🐅", cls: "Mammal", status: "EN", population: 2500, region: "South Asia", habitat: "Tropical forest", diet: "Carnivore" },
    { name: "Polar Bear", latin: "Ursus maritimus", emoji: "🐻‍❄️", cls: "Mammal", status: "VU", population: 26000, region: "Arctic", habitat: "Sea ice", diet: "Carnivore" },
    { name: "Cheetah", latin: "Acinonyx jubatus", emoji: "🐆", cls: "Mammal", status: "VU", population: 6500, region: "Africa & Iran", habitat: "Grassland", diet: "Carnivore" },
    { name: "Bornean Orangutan", latin: "Pongo pygmaeus", emoji: "🦧", cls: "Mammal", status: "CR", population: 104000, region: "Borneo", habitat: "Rainforest", diet: "Omnivore" },
    { name: "Red Fox", latin: "Vulpes vulpes", emoji: "🦊", cls: "Mammal", status: "LC", population: 2000000, region: "Northern Hemisphere", habitat: "Mixed woodland", diet: "Omnivore" },
    { name: "Bald Eagle", latin: "Haliaeetus leucocephalus", emoji: "🦅", cls: "Bird", status: "LC", population: 316700, region: "North America", habitat: "Lakes & coasts", diet: "Carnivore" },
    { name: "Emperor Penguin", latin: "Aptenodytes forsteri", emoji: "🐧", cls: "Bird", status: "NT", population: 595000, region: "Antarctica", habitat: "Sea ice", diet: "Piscivore" },
    { name: "Green Sea Turtle", latin: "Chelonia mydas", emoji: "🐢", cls: "Reptile", status: "EN", population: 85000, region: "Tropical oceans", habitat: "Coastal waters", diet: "Herbivore" },
    { name: "Axolotl", latin: "Ambystoma mexicanum", emoji: "🦎", cls: "Amphibian", status: "CR", population: 1000, region: "Mexico City lakes", habitat: "Freshwater canals", diet: "Carnivore" },
    { name: "Monarch Butterfly", latin: "Danaus plexippus", emoji: "🦋", cls: "Insect", status: "EN", population: 10000000, region: "North America", habitat: "Meadows", diet: "Nectar & milkweed" },
    { name: "Great White Shark", latin: "Carcharodon carcharias", emoji: "🦈", cls: "Fish", status: "VU", population: 3500, region: "Temperate oceans", habitat: "Coastal & open sea", diet: "Carnivore" }
  ];

  // ---------- Helpers ----------
  const $ = (sel, ctx = document) => ctx.querySelector(sel);
  const $$ = (sel, ctx = document) => Array.from(ctx.querySelectorAll(sel));
  const fmt = n => n.toLocaleString("en-US");
  const esc = s => String(s).replace(/[&<>"']/g, c => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
  const safe = fn => { try { return fn(); } catch (e) { return null; } };

  // ---------- Theme ----------
  const root = document.documentElement;
  const savedTheme = safe(() => localStorage.getItem("fa-theme"));
  if (savedTheme) root.setAttribute("data-theme", savedTheme);
  $("#themeToggle").addEventListener("click", () => {
    const next = root.getAttribute("data-theme") === "dark" ? "light" : "dark";
    root.setAttribute("data-theme", next);
    safe(() => localStorage.setItem("fa-theme", next));
  });

  // ---------- Mobile menu ----------
  const menuBtn = $("#menuBtn");
  const navLinks = $("#navLinks");
  menuBtn.addEventListener("click", () => {
    const open = navLinks.classList.toggle("open");
    menuBtn.setAttribute("aria-expanded", String(open));
  });
  $$("a", navLinks).forEach(a => a.addEventListener("click", () => {
    navLinks.classList.remove("open");
    menuBtn.setAttribute("aria-expanded", "false");
  }));

  // ---------- Hero stats ----------
  const atRisk = ANIMALS.filter(a => STATUS[a.status].rank >= 3).length;
  const regions = new Set(ANIMALS.map(a => a.region)).size;
  const classes = new Set(ANIMALS.map(a => a.cls)).size;

  function countUp(el, target, suffix = "", duration = 1200) {
    const start = performance.now();
    const reduce = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
    if (reduce) { el.textContent = fmt(target) + suffix; return; }
    (function tick(now) {
      const p = Math.min((now - start) / duration, 1);
      const eased = 1 - Math.pow(1 - p, 3);
      el.textContent = fmt(Math.round(target * eased)) + suffix;
      if (p < 1) requestAnimationFrame(tick);
    })(start);
  }

  countUp($("#heroTotal"), ANIMALS.length);
  countUp($("#heroRisk"), atRisk);
  countUp($("#heroRegions"), regions);
  countUp($("#heroClasses"), classes);

  // Sparkline bars
  const spark = $("#spark");
  const sparkVals = [38, 52, 46, 64, 58, 72, 66, 84, 78, 92];
  sparkVals.forEach(() => spark.appendChild(document.createElement("span")));
  requestAnimationFrame(() => setTimeout(() => {
    $$("span", spark).forEach((s, i) => (s.style.height = sparkVals[i] + "%"));
  }, 150));

  // KPI counters on scroll
  const kpiObserver = new IntersectionObserver(entries => {
    entries.forEach(entry => {
      if (!entry.isIntersecting) return;
      const el = entry.target;
      countUp(el, Number(el.dataset.target), el.dataset.suffix || "");
      kpiObserver.unobserve(el);
    });
  }, { threshold: 0.6 });
  $$(".kpi-num").forEach(el => kpiObserver.observe(el));

  // ---------- Registry ----------
  const grid = $("#animalGrid");
  const emptyState = $("#emptyState");
  const searchEl = $("#search");
  const classEl = $("#classFilter");
  const statusEl = $("#statusFilter");
  const sortEl = $("#sortBy");

  classEl.innerHTML = '<option value="all">All classes</option>' +
    [...new Set(ANIMALS.map(a => a.cls))].sort().map(c => `<option>${esc(c)}</option>`).join("");
  statusEl.innerHTML = '<option value="all">All statuses</option>' +
    Object.entries(STATUS).map(([k, v]) => `<option value="${k}">${v.label}</option>`).join("");

  function cardHTML(a, i) {
    return `
      <button class="animal reveal" type="button" data-index="${i}" aria-label="View details for ${esc(a.name)}">
        <div class="animal-top">
          <div class="avatar" aria-hidden="true">${a.emoji}</div>
          <div>
            <h3>${esc(a.name)}</h3>
            <div class="latin">${esc(a.latin)}</div>
          </div>
        </div>
        <div class="animal-meta">
          <span>${esc(a.cls)} · ${esc(a.region)}</span>
        </div>
        <div class="animal-meta">
          <span class="badge ${a.status}">${STATUS[a.status].label}</span>
          <span>Pop. <strong>${fmt(a.population)}</strong></span>
        </div>
      </button>`;
  }

  function getFiltered() {
    const q = searchEl.value.trim().toLowerCase();
    const cls = classEl.value;
    const st = statusEl.value;
    let list = ANIMALS.filter(a => {
      const hay = `${a.name} ${a.latin} ${a.habitat} ${a.region} ${a.cls}`.toLowerCase();
      return (!q || hay.includes(q)) && (cls === "all" || a.cls === cls) && (st === "all" || a.status === st);
    });
    switch (sortEl.value) {
      case "population-desc": list.sort((a, b) => b.population - a.population); break;
      case "population-asc": list.sort((a, b) => a.population - b.population); break;
      case "risk": list.sort((a, b) => STATUS[b.status].rank - STATUS[a.status].rank || a.name.localeCompare(b.name)); break;
      default: list.sort((a, b) => a.name.localeCompare(b.name));
    }
    return list;
  }

  let current = [];
  function renderRegistry() {
    current = getFiltered();
    grid.innerHTML = current.map(cardHTML).join("");
    $("#resultCount").textContent = current.length;
    emptyState.hidden = current.length > 0;
    $$(".reveal", grid).forEach((el, i) => setTimeout(() => el.classList.add("in"), 25 * i));
  }

  [searchEl, classEl, statusEl, sortEl].forEach(el => el.addEventListener("input", renderRegistry));
  $("#resetBtn").addEventListener("click", () => {
    searchEl.value = "";
    classEl.value = statusEl.value = "all";
    sortEl.value = "name";
    renderRegistry();
  });

  // ---------- Modal ----------
  const modal = $("#modal");
  const modalBody = $("#modalBody");
  let lastFocus = null;

  function openModal(a) {
    lastFocus = document.activeElement;
    modalBody.innerHTML = `
      <div class="modal-head">
        <div class="avatar" aria-hidden="true">${a.emoji}</div>
        <div>
          <h3 id="modalTitle">${esc(a.name)}</h3>
          <div class="latin">${esc(a.latin)}</div>
        </div>
      </div>
      <span class="badge ${a.status}">${STATUS[a.status].label}</span>
      <div class="detail-grid">
        <div><span>Estimated population</span><strong>${fmt(a.population)}</strong></div>
        <div><span>Class</span><strong>${esc(a.cls)}</strong></div>
        <div><span>Region</span><strong>${esc(a.region)}</strong></div>
        <div><span>Habitat</span><strong>${esc(a.habitat)}</strong></div>
        <div><span>Diet</span><strong>${esc(a.diet)}</strong></div>
        <div><span>Risk level</span><strong>${STATUS[a.status].rank} / 5</strong></div>
      </div>
      <p class="muted" style="margin:0;font-size:.85rem">Illustrative sample data for demonstration purposes only.</p>`;
    modal.hidden = false;
    document.body.style.overflow = "hidden";
    $(".modal-close").focus();
  }
  function closeModal() {
    modal.hidden = true;
    document.body.style.overflow = "";
    if (lastFocus) lastFocus.focus();
  }
  grid.addEventListener("click", e => {
    const card = e.target.closest(".animal");
    if (card) openModal(current[Number(card.dataset.index)]);
  });
  modal.addEventListener("click", e => { if (e.target.hasAttribute("data-close")) closeModal(); });
  document.addEventListener("keydown", e => { if (e.key === "Escape" && !modal.hidden) closeModal(); });

  // ---------- Chart ----------
  function renderChart() {
    const chart = $("#chart");
    const legend = $("#legend");
    const counts = Object.keys(STATUS).map(k => ({ key: k, ...STATUS[k], count: ANIMALS.filter(a => a.status === k).length }));
    const max = Math.max(...counts.map(c => c.count));

    chart.innerHTML = counts.map(c => `
      <div class="bar-col">
        <span class="bar-val">${c.count}</span>
        <div class="bar" data-h="${(c.count / max) * 82}" style="background:${c.color}" title="${c.label}: ${c.count}"></div>
      </div>`).join("");
    chart.insertAdjacentHTML("afterend",
      `<div class="chart-labels">${counts.map(c => `<span>${c.key}</span>`).join("")}</div>`);
    legend.innerHTML = counts.map(c =>
      `<li><span class="dot" style="background:${c.color}"></span>${c.label} <span class="muted">(${c.key}) · ${c.count}</span></li>`).join("");

    const obs = new IntersectionObserver(entries => {
      if (entries[0].isIntersecting) {
        $$(".bar", chart).forEach(b => (b.style.height = b.dataset.h + "%"));
        obs.disconnect();
      }
    }, { threshold: 0.4 });
    obs.observe(chart);
  }

  // ---------- Contact form ----------
  const form = $("#contactForm");
  const success = $("#formSuccess");
  const rules = {
    name: v => (v.trim().length >= 2 ? "" : "Please enter your full name."),
    email: v => (/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(v) ? "" : "Please enter a valid email address."),
    message: v => (v.trim().length >= 10 ? "" : "Please add a few more details (10+ characters).")
  };
  function validateField(name) {
    const input = form.elements[name];
    const msg = rules[name](input.value);
    $(`.error[data-for="${name}"]`).textContent = msg;
    input.classList.toggle("invalid", Boolean(msg));
    return !msg;
  }
  Object.keys(rules).forEach(n => form.elements[n].addEventListener("blur", () => validateField(n)));
  form.addEventListener("submit", e => {
    e.preventDefault();
    success.hidden = true;
    const ok = Object.keys(rules).map(validateField).every(Boolean);
    if (!ok) return;
    const first = form.elements.name.value.trim().split(" ")[0];
    success.textContent = `Thanks, ${first}! Your request has been received (demo only, nothing was sent).`;
    success.hidden = false;
    form.reset();
  });

  // ---------- Scroll reveal for static sections ----------
  $$(".feature, .chart-card, .form").forEach(el => el.classList.add("reveal"));
  const revealObs = new IntersectionObserver(entries => {
    entries.forEach(en => { if (en.isIntersecting) { en.target.classList.add("in"); revealObs.unobserve(en.target); } });
  }, { threshold: 0.15 });
  $$(".feature, .chart-card, .form").forEach(el => revealObs.observe(el));

  // ---------- Init ----------
  $("#year").textContent = new Date().getFullYear();
  renderRegistry();
  renderChart();
})();
