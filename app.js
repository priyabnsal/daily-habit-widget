"use strict";

/*
  Habit Wizard — Daily Tracking Dashboard
  Vanilla JS, no dependencies. All data lives in localStorage on this device.
  In the Android app it lives in the app's own storage, so the widget can read it.
*/

const STORAGE_KEY = "habit-wizard-v1";
const app = window.HabitWizardApp;

const DEFAULT_HABITS = [
  { id: "workout", name: "Workout", detail: "Any session counts — strength, yoga, sport, a long walk", icon: "🏋️", color: "#f472b6", kind: "check", section: "move", target: 1, unit: "", step: 1 },
  { id: "steps", name: "Steps", detail: "Daily step goal", icon: "👟", color: "#34d399", kind: "counter", section: "move", target: 8000, unit: "steps", step: 500 },
  { id: "water", name: "Water", detail: "Glasses / cups today", icon: "💧", color: "#38bdf8", kind: "counter", section: "basics", target: 8, unit: "cups", step: 1 },
  { id: "morning-walk", name: "Morning walk", detail: "Start the day moving", icon: "🌅", color: "#facc15", kind: "check", section: "basics", target: 1, unit: "", step: 1 },
  { id: "sleep", name: "Sleep", detail: "Hours last night", icon: "🌙", color: "#a78bfa", kind: "counter", section: "basics", target: 7, unit: "h", step: 0.5 },
  { id: "read", name: "Read 15 min", detail: "Any book, any format", icon: "📚", color: "#60a5fa", kind: "check", section: "basics", target: 1, unit: "", step: 1 },
  { id: "calories", name: "Calories", detail: "Daily total vs your budget", icon: "🔥", color: "#fb923c", kind: "counter", section: "food", target: 2000, unit: "kcal", step: 50 },
  { id: "protein", name: "Protein", detail: "Grams today", icon: "🥗", color: "#a3e635", kind: "counter", section: "food", target: 100, unit: "g", step: 5 },
];

let selectedDate = toKey(new Date());
let lastToday = selectedDate;
let state = loadState();

const $ = (id) => document.getElementById(id);
const els = {
  demoBanner: $("demoBanner"),
  dateTitle: $("dateTitle"),
  dateSubtitle: $("dateSubtitle"),
  ringProgress: $("ringProgress"),
  ringCount: $("ringCount"),
  perfectDays: $("perfectDays"),
  bestStreak: $("bestStreak"),
  weekBars: $("weekBars"),
  moveGrid: $("moveGrid"),
  basicsGrid: $("basicsGrid"),
  foodGrid: $("foodGrid"),
  customSection: $("customSection"),
  customGrid: $("customGrid"),
  journalInput: $("journalInput"),
  journalTick: $("journalTick"),
  journalHint: $("journalHint"),
  weightSummary: $("weightSummary"),
  weightGraph: $("weightGraph"),
  weightForm: $("weightForm"),
  weightInput: $("weightInput"),
  dialog: $("customiseDialog"),
  targetList: $("targetList"),
  widgetTip: $("widgetTip"),
};

/* ---------- dates ---------- */
function toKey(date) {
  // Local date parts: toISOString() would give yesterday east of UTC.
  const pad = (n) => String(n).padStart(2, "0");
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`;
}
function fromKey(key) {
  const [y, m, d] = key.split("-").map(Number);
  return new Date(y, m - 1, d);
}
function addDays(key, days) {
  const d = fromKey(key);
  d.setDate(d.getDate() + days);
  return toKey(d);
}
function todayKey() { return toKey(new Date()); }
function prettyDate(key) {
  return fromKey(key).toLocaleDateString(undefined, { weekday: "long", day: "numeric", month: "long", year: "numeric" });
}
function dayLabel(key) {
  if (key === todayKey()) return "Today";
  if (key === addDays(todayKey(), -1)) return "Yesterday";
  if (key === addDays(todayKey(), 1)) return "Tomorrow";
  return fromKey(key).toLocaleDateString(undefined, { weekday: "long" });
}

/* ---------- state & demo data ---------- */
function seedDemo() {
  const today = todayKey();
  const entries = {};
  const journal = {};
  // Sample patterns for the last 6 days + a partial today. Clearly demo data.
  const demo = [
    { workout: 1, steps: 9200, water: 8, "morning-walk": 1, sleep: 7.5, read: 1, calories: 1920, protein: 104 },
    { workout: 0, steps: 6400, water: 6, "morning-walk": 1, sleep: 6.5, read: 1, calories: 2140, protein: 82 },
    { workout: 1, steps: 8100, water: 8, "morning-walk": 0, sleep: 7, read: 0, calories: 1985, protein: 97 },
    { workout: 1, steps: 10400, water: 9, "morning-walk": 1, sleep: 8, read: 1, calories: 1875, protein: 112 },
    { workout: 0, steps: 5200, water: 5, "morning-walk": 0, sleep: 6, read: 1, calories: 2260, protein: 74 },
    { workout: 1, steps: 8600, water: 8, "morning-walk": 1, sleep: 7.5, read: 1, calories: 1940, protein: 101 },
    { workout: 0, steps: 3200, water: 3, "morning-walk": 1, sleep: 7, read: 0, calories: 640, protein: 38 },
  ];
  const lines = [
    "Demo line: morning walk and a good workout.",
    "Demo line: busy day, still read before bed.",
    "Demo line: steps done, sleep could be better.",
    "Demo line: everything clicked today.",
    "Demo line: rest day, kept it light.",
    "Demo line: strong session, protein on target.",
    "",
  ];
  demo.forEach((values, i) => {
    const key = addDays(today, i - 6);
    entries[key] = { ...values };
    if (lines[i]) journal[key] = lines[i];
  });
  const weights = [70.4, 70.1, 70.3, 69.8, 69.9, 69.6, 69.7].map((kg, i) => ({
    date: addDays(today, i - 6),
    kg,
  }));
  return {
    version: 1,
    demo: true,
    demoDismissed: false,
    habits: structuredClone(DEFAULT_HABITS),
    entries,
    journal,
    weights,
  };
}

function emptyState() {
  return { version: 1, demo: false, demoDismissed: true, habits: structuredClone(DEFAULT_HABITS), entries: {}, journal: {}, weights: [] };
}
// The app starts empty: sample data on a home screen widget would be confusing.
function firstState() { return app ? emptyState() : seedDemo(); }

function loadState() {
  try {
    const raw = app ? app.load() : localStorage.getItem(STORAGE_KEY);
    if (!raw) {
      const first = firstState();
      store(first);
      return first;
    }
    const parsed = JSON.parse(raw);
    if (!parsed || !Array.isArray(parsed.habits)) throw new Error("bad state");
    parsed.entries ||= {};
    parsed.journal ||= {};
    parsed.weights ||= [];
    return parsed;
  } catch {
    return firstState();
  }
}
function store(data) {
  if (app) app.save(JSON.stringify(data));
  else localStorage.setItem(STORAGE_KEY, JSON.stringify(data));
}
function save() { store(state); }

/** Keeps only what the dashboard understands, because a file can contain anything. */
function readExport(text) {
  const data = JSON.parse(text);
  if (!Array.isArray(data?.habits)) throw new Error("not an export");
  const isId = (id) => /^[\w-]{1,64}$/.test(id) && id !== "write";
  const isDay = (day) => /^\d{4}-\d{2}-\d{2}$/.test(day) && toKey(fromKey(day)) === day;
  const amount = (value, fallback) => (Number.isFinite(value) && value > 0 ? value : fallback);
  const days = (values) => Object.entries(values ?? {}).filter(([day]) => isDay(day));
  const ids = new Set();
  const habits = data.habits.filter((h) => h && typeof h.name === "string" && h.name.trim() && isId(h.id) && !ids.has(h.id) && ids.add(h.id)).map((h) => {
    const section = ["move", "basics", "food"].includes(h.section) ? h.section : "custom";
    return {
      id: h.id,
      name: h.name.slice(0, 32),
      detail: String(h.detail ?? "").slice(0, 120),
      icon: String(h.icon || "✨").slice(0, 16),
      color: /^#[\da-f]{6}$/i.test(h.color) ? h.color : "#a3e635",
      kind: h.kind === "counter" ? "counter" : "check",
      section,
      target: amount(h.target, 1),
      unit: String(h.unit ?? "").slice(0, 12),
      step: amount(h.step, 1),
      ...(section === "custom" && { custom: true }),
    };
  });
  if (!habits.length) throw new Error("no habits");
  return {
    version: 1,
    demo: data.demo === true,
    demoDismissed: data.demoDismissed === true,
    habits,
    entries: Object.fromEntries(days(data.entries).map(([day, values]) => [day,
      Object.fromEntries(Object.entries(values ?? {}).filter(([id, value]) => isId(id) && Number.isFinite(value) && value >= 0))])),
    journal: Object.fromEntries(days(data.journal).filter(([, line]) => typeof line === "string" && line.trim()).map(([day, line]) => [day, line.slice(0, 240)])),
    weights: (Array.isArray(data.weights) ? data.weights : [])
      .filter((w) => isDay(w?.date) && Number.isFinite(w.kg) && w.kg >= 20 && w.kg <= 400).map(({ date, kg }) => ({ date, kg })),
  };
}

/* ---------- habit logic ---------- */
function valueFor(date, habitId) {
  return Number(state.entries[date]?.[habitId] || 0);
}
function setValue(date, habitId, value) {
  state.entries[date] ||= {};
  state.entries[date][habitId] = Math.max(0, Math.round(value * 100) / 100);
  save();
}
function isDone(habit, value, date) {
  if (habit.id === "write") return Boolean(state.journal[date]?.trim());
  if (habit.kind === "check") return value >= 1;
  if (habit.id === "calories") return value >= habit.target * 0.7 && value <= habit.target;
  return value >= habit.target;
}
function habitDoneOn(habit, date) {
  return isDone(habit, valueFor(date, habit.id), date);
}
function allHabits() {
  // "Write one line" is tracked through the journal box, counted in the ring.
  return [...state.habits, { id: "write", name: "Write one line", kind: "check", target: 1 }];
}
function doneCount(date) {
  return allHabits().filter((h) => habitDoneOn(h, date)).length;
}
function perfectDayCount() {
  const dates = new Set([...Object.keys(state.entries), ...Object.keys(state.journal)]);
  let count = 0;
  dates.forEach((date) => {
    if (date <= todayKey() && doneCount(date) === allHabits().length) count += 1;
  });
  return count;
}
function streakFor(habit) {
  let date = todayKey();
  if (!habitDoneOn(habit, date)) date = addDays(date, -1);
  let streak = 0;
  while (habitDoneOn(habit, date) && streak < 3650) {
    streak += 1;
    date = addDays(date, -1);
  }
  return streak;
}
function formatValue(habit, value) {
  if (habit.unit === "steps" || habit.unit === "kcal") return Math.round(value).toLocaleString();
  return Number.isInteger(value) ? String(value) : value.toFixed(1);
}

/* ---------- rendering ---------- */
function habitCard(habit) {
  const value = valueFor(selectedDate, habit.id);
  const done = isDone(habit, value, selectedDate);
  const streak = streakFor(habit);
  const card = document.createElement("article");
  card.className = `card habit-card${done ? " done" : ""}`;
  card.style.setProperty("--accent", habit.color || "#a3e635");

  const removeBtn = habit.custom
    ? `<button class="remove-habit" type="button" data-remove="${habit.id}" aria-label="Remove ${escapeHtml(habit.name)}">✕</button>`
    : "";

  let body = "";
  if (habit.kind === "check") {
    body = `<button class="check-btn${done ? " on" : ""}" type="button" data-toggle="${habit.id}" aria-pressed="${done}">
      ${done ? "✓ Done — nice work" : "Mark done"}
    </button>`;
  } else {
    const pct = habit.id === "calories"
      ? Math.min(100, (value / habit.target) * 100)
      : Math.min(100, (value / habit.target) * 100);
    const remaining = habit.id === "calories"
      ? (value > habit.target ? `${formatValue(habit, value - habit.target)} ${habit.unit} over budget` : `${formatValue(habit, habit.target - value)} ${habit.unit} left`)
      : (done ? "Target reached 🎉" : `${formatValue(habit, habit.target - value)} ${habit.unit} to go`);
    body = `
      <div class="habit-value"><strong>${formatValue(habit, value)}</strong><span>/ ${formatValue(habit, habit.target)} ${escapeHtml(habit.unit)} · ${remaining}</span></div>
      <div class="progress" aria-hidden="true"><div style="width:${pct}%"></div></div>
      <div class="controls">
        <button class="step-btn" type="button" data-step="${habit.id}" data-delta="${-habit.step}">− ${formatValue(habit, habit.step)}</button>
        <button class="step-btn" type="button" data-step="${habit.id}" data-delta="${habit.step}">+ ${formatValue(habit, habit.step)}</button>
        <button class="step-btn" type="button" data-step="${habit.id}" data-delta="${habit.step * 4}">+ ${formatValue(habit, habit.step * 4)}</button>
      </div>`;
  }

  card.innerHTML = `
    ${removeBtn}
    <div class="card-head">
      <span class="habit-icon" aria-hidden="true">${escapeHtml(habit.icon || "✨")}</span>
      <div><h3>${escapeHtml(habit.name)}</h3><p class="muted">${escapeHtml(habit.detail || "")}</p></div>
      ${streak > 1 ? `<span class="streak" title="Current streak">🔥 ${streak}</span>` : ""}
    </div>
    ${body}`;
  return card;
}

function renderGrid(el, habits) {
  el.replaceChildren(...habits.map(habitCard));
}

function renderWeek() {
  const total = allHabits().length;
  els.weekBars.replaceChildren();
  for (let i = 6; i >= 0; i -= 1) {
    const date = addDays(selectedDate, -i);
    const done = doneCount(date);
    const pct = total ? Math.round((done / total) * 100) : 0;
    const wrap = document.createElement("div");
    wrap.className = `week-day${done === total && total ? " perfect" : ""}${date === selectedDate ? " selected" : ""}`;
    wrap.title = `${prettyDate(date)}: ${done}/${total} habits done`;
    wrap.innerHTML = `
      <div class="week-bar-track"><div class="week-bar" style="height:${Math.max(pct, done ? 8 : 0)}%"></div></div>
      <span>${fromKey(date).toLocaleDateString(undefined, { weekday: "narrow" })}</span>
      <span>${done}/${total}</span>`;
    els.weekBars.append(wrap);
  }
}

function renderWeight() {
  const weights = [...state.weights].sort((a, b) => a.date.localeCompare(b.date));
  if (!weights.length) {
    els.weightSummary.textContent = "Log your weight to see the trend. Judge the line, not a single day.";
    els.weightGraph.innerHTML = `<div class="weight-empty">No weight logged yet.<br />Add today's weight above to start your graph.</div>`;
    return;
  }
  const latest = weights[weights.length - 1];
  const first = weights[0];
  const change = latest.kg - first.kg;
  const changeText = weights.length > 1
    ? ` · ${change > 0 ? "+" : ""}${change.toFixed(1)} kg since ${prettyDate(first.date)}`
    : "";
  els.weightSummary.textContent = `Latest: ${latest.kg.toFixed(1)} kg on ${prettyDate(latest.date)}${changeText}`;

  const w = 900, h = 170, pad = 34;
  const kgs = weights.map((x) => x.kg);
  let min = Math.min(...kgs), max = Math.max(...kgs);
  if (min === max) { min -= 0.5; max += 0.5; }
  const span = max - min;
  min -= span * 0.15; max += span * 0.15;
  const x = (i) => pad + (weights.length === 1 ? (w - pad * 2) / 2 : (i / (weights.length - 1)) * (w - pad * 2));
  const y = (kg) => h - pad - ((kg - min) / (max - min)) * (h - pad * 2);
  const points = weights.map((p, i) => `${x(i)},${y(p.kg)}`).join(" ");
  const area = `${pad},${h - pad} ${points} ${x(weights.length - 1)},${h - pad}`;
  const dots = weights.map((p, i) =>
    `<circle cx="${x(i)}" cy="${y(p.kg)}" r="5" fill="#38bdf8" stroke="#0b1020" stroke-width="2"><title>${prettyDate(p.date)}: ${p.kg.toFixed(1)} kg</title></circle>`
  ).join("");
  els.weightGraph.innerHTML = `
    <svg viewBox="0 0 ${w} ${h}" preserveAspectRatio="none" aria-hidden="true">
      <polygon points="${area}" fill="rgba(56,189,248,.16)" />
      <polyline points="${points}" fill="none" stroke="#38bdf8" stroke-width="3.5" stroke-linecap="round" stroke-linejoin="round" />
      ${dots}
      <text x="${pad}" y="20" fill="#a7b0cc" font-size="15">${max.toFixed(1)} kg</text>
      <text x="${pad}" y="${h - 8}" fill="#a7b0cc" font-size="15">${min.toFixed(1)} kg</text>
      <text x="${w - pad}" y="20" fill="#f4f6ff" font-size="17" font-weight="700" text-anchor="end">${latest.kg.toFixed(1)} kg</text>
    </svg>`;
}

function render() {
  els.demoBanner.hidden = !(state.demo && !state.demoDismissed);
  els.dateTitle.textContent = dayLabel(selectedDate);
  els.dateSubtitle.textContent = prettyDate(selectedDate);
  $("nextDay").disabled = selectedDate >= todayKey();
  $("nextDay").style.opacity = selectedDate >= todayKey() ? ".35" : "1";

  const total = allHabits().length;
  const done = doneCount(selectedDate);
  const circumference = 490;
  els.ringProgress.style.strokeDashoffset = String(circumference * (1 - (total ? done / total : 0)));
  els.ringCount.textContent = `${done}/${total}`;
  els.perfectDays.textContent = String(perfectDayCount());
  els.bestStreak.textContent = String(Math.max(0, ...allHabits().map(streakFor)));

  renderWeek();
  renderGrid(els.moveGrid, state.habits.filter((h) => h.section === "move"));
  renderGrid(els.basicsGrid, state.habits.filter((h) => h.section === "basics"));
  renderGrid(els.foodGrid, state.habits.filter((h) => h.section === "food"));
  const custom = state.habits.filter((h) => h.section === "custom");
  els.customSection.hidden = custom.length === 0;
  renderGrid(els.customGrid, custom);

  const journal = state.journal[selectedDate] || "";
  if (document.activeElement !== els.journalInput) els.journalInput.value = journal;
  els.journalTick.classList.toggle("on", Boolean(journal.trim()));
  els.journalHint.textContent = journal.trim()
    ? "Saved on this device. That counts toward today's ring ✓"
    : "Saved automatically on this device.";

  renderWeight();
  renderTargets();
}

function renderTargets() {
  els.targetList.replaceChildren();
  state.habits.filter((h) => h.kind === "counter").forEach((habit) => {
    const row = document.createElement("label");
    row.className = "target-row";
    row.innerHTML = `<span>${escapeHtml(habit.icon || "")} ${escapeHtml(habit.name)}</span>
      <input type="number" min="0.1" step="any" value="${habit.target}" data-target="${habit.id}" aria-label="${escapeHtml(habit.name)} target" />
      <span class="muted">${escapeHtml(habit.unit)}</span>`;
    els.targetList.append(row);
  });
}

function escapeHtml(text) {
  return String(text).replace(/[&<>"']/g, (c) => ({
    "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;",
  }[c]));
}

/* ---------- events ---------- */
document.addEventListener("click", (event) => {
  const toggle = event.target.closest("[data-toggle]");
  if (toggle) {
    const id = toggle.dataset.toggle;
    setValue(selectedDate, id, valueFor(selectedDate, id) >= 1 ? 0 : 1);
    render();
    return;
  }
  const step = event.target.closest("[data-step]");
  if (step) {
    const id = step.dataset.step;
    setValue(selectedDate, id, valueFor(selectedDate, id) + Number(step.dataset.delta));
    render();
    return;
  }
  const remove = event.target.closest("[data-remove]");
  if (remove) {
    const habit = state.habits.find((h) => h.id === remove.dataset.remove);
    if (habit && confirm(`Remove “${habit.name}”? Its past entries will be kept in storage.`)) {
      state.habits = state.habits.filter((h) => h.id !== habit.id);
      save();
      render();
    }
  }
});

$("prevDay").addEventListener("click", () => { selectedDate = addDays(selectedDate, -1); render(); });
$("nextDay").addEventListener("click", () => {
  if (selectedDate < todayKey()) selectedDate = addDays(selectedDate, 1);
  render();
});
$("todayBtn").addEventListener("click", () => { selectedDate = todayKey(); render(); });

els.journalInput.addEventListener("input", () => {
  state.journal[selectedDate] = els.journalInput.value;
  if (!els.journalInput.value.trim()) delete state.journal[selectedDate];
  save();
  // Update ring/tick without stealing focus or re-rendering the textarea.
  const total = allHabits().length;
  const done = doneCount(selectedDate);
  els.ringCount.textContent = `${done}/${total}`;
  els.ringProgress.style.strokeDashoffset = String(490 * (1 - (total ? done / total : 0)));
  els.journalTick.classList.toggle("on", Boolean(els.journalInput.value.trim()));
  renderWeek();
});

els.weightForm.addEventListener("submit", (event) => {
  event.preventDefault();
  const kg = Number(els.weightInput.value);
  if (!kg || kg < 20 || kg > 400) return;
  const existing = state.weights.find((w) => w.date === selectedDate);
  if (existing) existing.kg = Math.round(kg * 10) / 10;
  else state.weights.push({ date: selectedDate, kg: Math.round(kg * 10) / 10 });
  state.weights.sort((a, b) => a.date.localeCompare(b.date));
  els.weightInput.value = "";
  save();
  render();
});

$("clearDemoBtn").addEventListener("click", () => {
  state.entries = {};
  state.journal = {};
  state.weights = [];
  state.demo = false;
  save();
  render();
});
$("dismissDemoBtn").addEventListener("click", () => {
  state.demoDismissed = true;
  save();
  render();
});

$("customiseBtn").addEventListener("click", () => {
  renderTargets();
  els.dialog.showModal();
});

els.targetList.addEventListener("change", (event) => {
  const input = event.target.closest("[data-target]");
  if (!input) return;
  const habit = state.habits.find((h) => h.id === input.dataset.target);
  const value = Number(input.value);
  if (habit && value > 0) {
    habit.target = value;
    save();
    render();
  }
});

$("addHabitForm").addEventListener("submit", (event) => {
  event.preventDefault();
  const form = new FormData(event.target);
  const name = String(form.get("name") || "").trim();
  if (!name) return;
  const kind = String(form.get("kind") || "check");
  const target = Math.max(0.1, Number(form.get("target")) || 1);
  state.habits.push({
    id: `custom-${Date.now()}`,
    name,
    detail: kind === "check" ? "Your custom habit" : "Your custom counter",
    icon: String(form.get("icon") || "✨").trim() || "✨",
    color: String(form.get("color") || "#a3e635"),
    kind,
    section: "custom",
    target: kind === "check" ? 1 : target,
    unit: kind === "check" ? "" : String(form.get("unit") || "").trim(),
    step: kind === "check" ? 1 : Math.max(0.1, Math.round((target / 10) * 10) / 10),
    custom: true,
  });
  event.target.reset();
  save();
  render();
});

$("exportBtn").addEventListener("click", () => {
  if (app) { app.export(JSON.stringify(state, null, 2), "habit-wizard-data.json"); return; }
  const blob = new Blob([JSON.stringify(state, null, 2)], { type: "application/json" });
  const url = URL.createObjectURL(blob);
  const a = document.createElement("a");
  a.href = url;
  a.download = "habit-wizard-data.json";
  a.click();
  URL.revokeObjectURL(url);
});
$("importBtn").addEventListener("click", () => $("importFile").click());
$("importFile").addEventListener("change", async (event) => {
  const file = event.target.files[0];
  if (!file) return;
  let imported;
  try {
    imported = readExport(await file.text());
  } catch {
    alert("This file can't be imported. Choose a file made with Export JSON.");
  }
  event.target.value = "";
  if (!imported || !confirm("Replace everything on this device with the data in this file?")) return;
  state = imported;
  save();
  render();
  els.dialog.close();
});
$("restoreDemoBtn").addEventListener("click", () => {
  if (!confirm("Replace current data with the sample demo data?")) return;
  state = seedDemo();
  save();
  render();
});
$("resetBtn").addEventListener("click", () => {
  if (!confirm("Reset everything? All entries, journal lines and weights on this device will be deleted.")) return;
  state = emptyState();
  save();
  render();
});

render();

/* ---------- coming back, and the Android app ---------- */
/** Shows changes made in the widget or another tab, and moves on to a new day. */
function refreshHabits() {
  state = loadState();
  if (lastToday !== todayKey()) {
    if (selectedDate === lastToday) {
      els.journalInput.blur();
      selectedDate = todayKey();
    }
    lastToday = todayKey();
  }
  render();
  if (app) els.widgetTip.hidden = !app.canAddWidget() || app.hasWidget() || Boolean(state.widgetTipDismissed);
}
document.addEventListener("visibilitychange", () => { if (!document.hidden) refreshHabits(); });

// The Android app calls these two.
function writeToday() {
  els.dialog.close();
  selectedDate = todayKey();
  render();
  els.journalInput.scrollIntoView({ block: "center", behavior: "instant" });
  els.journalInput.focus();
}
function closeDialog() {
  const open = els.dialog.open;
  els.dialog.close();
  return open;
}

if (app) {
  document.documentElement.classList.add("in-app");
  $("widgetSettings").hidden = !app.canAddWidget();
  document.querySelectorAll("[data-add-widget]").forEach((button) => button.addEventListener("click", () => app.addWidget()));
  $("dismissWidgetTip").addEventListener("click", () => {
    state.widgetTipDismissed = true;
    save();
    els.widgetTip.hidden = true;
  });
}
