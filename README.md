# 🧙 Habit Wizard — Daily Tracking Dashboard

**A colourful, private, self-hostable habit dashboard that makes daily tracking feel like a game — not a chore.**

No account. No tracking. No backend. Fork it, open it, and start stacking small wins today.

> 📸 **Screenshot placeholder:** add a screenshot or GIF of your dashboard here (for example `docs/screenshot.png`) and replace this note with:
> `![Habit Wizard dashboard](docs/screenshot.png)`

---

## ✨ Why you'll like it

Most habit trackers are either grey spreadsheets or subscription apps that own your data. Habit Wizard is the opposite:

- 🌈 **Colourful dark-mode design** — neon accents, a big progress ring, and week bars you can read at a glance
- 🔒 **Private by design** — everything lives in your browser's `localStorage`; nothing leaves your device
- 🪶 **Zero dependencies** — plain HTML, CSS and JavaScript; no build step, no npm install
- 🍴 **Fork-and-own** — change the habits, targets, colours and sections to match *your* life
- 📱 **Works anywhere** — responsive layout for phone, tablet and desktop; host it free on GitHub Pages

## 🎯 Features

- **Progress ring** — see today's habits done at a glance (`7/9`)
- **🔥 All-done days** — counts the days you completed *every* habit, with per-habit streak flames
- **Week bars** — your last 7 days as a mini bar chart; perfect days glow gold
- **🏃 Move** — workout tick + steps counter
- **🌿 Daily basics** — water, morning walk, sleep, read 15 minutes, and a **“write one line”** journal (one honest line about today — it counts toward the ring)
- **🥗 Food** — calories vs your budget (counts as done when you land close without going over) and protein grams
- **⚖️ Weight trend graph** — log your weight and judge the line, not a single day
- **⚙️ Customise** — edit any target, add your own habits (tick or counter, with icon, unit and colour), remove custom habits
- **🗓️ Day navigation** — step back through previous days to backfill or review
- **⬇ Export** — download all your data as JSON any time
- **✨ Demo data** — ships with clearly labelled sample data so you can explore, then clear it in one click

## 🚀 Quick start

### Option 1 — just open it

```bash
git clone https://github.com/<your-username>/daily-habit-wizard.git
cd daily-habit-wizard
open index.html        # macOS — or double-click the file
```

That's it. No server needed.

### Option 2 — GitHub Pages (free hosting)

1. Fork this repository (or push your copy to GitHub).
2. Go to **Settings → Pages**.
3. Under **Build and deployment**, choose **Deploy from a branch**, select `main` and `/ (root)`, then **Save**.
4. Your dashboard will be live at `https://<your-username>.github.io/daily-habit-wizard/`.

> 💡 Tip: on your phone, open the Pages link and use **Add to Home Screen** for an app-like shortcut.

### Option 3 — any static host

Drop `index.html`, `styles.css` and `app.js` on Netlify, Vercel, Cloudflare Pages, Azure Static Web Apps, or your own server. It's three static files.

## 🎨 Customisation

**In the app:** tap **⚙️ Customise** to change targets (steps, water, sleep, calories, protein…), add habits, restore demo data, export, or reset.

**In the code:**

| Want to change… | Edit |
| --- | --- |
| Default habits, targets, icons, colours | `DEFAULT_HABITS` in `app.js` |
| Demo/sample data | `seedDemo()` in `app.js` |
| Colours, spacing, card style | CSS variables at the top of `styles.css` |
| Sections and headings | `index.html` |
| Storage key (run multiple copies) | `STORAGE_KEY` in `app.js` |

Ideas to make it yours: add a “meditate 10 min” counter, a “no sugar” tick, a reading-pages counter, or swap the food section for study hours.

## 🔒 Privacy

- All entries, journal lines and weights are stored **only** in your browser's local storage on your device.
- There is no account, no analytics, no cookies, and no network calls.
- Clearing your browser site data will delete your tracking — use **Customise → Export JSON** for backups.
- Each browser/device has its own copy; data does not sync between them.

## 🛠️ Tech

Vanilla HTML + CSS + JavaScript. No frameworks, no build tools, no dependencies. The weight graph and progress ring are hand-drawn SVG.

## 🤝 Contributing

Issues and pull requests are welcome! Ideas that would be great additions:

- Import JSON (restore from an export)
- Monthly calendar / heatmap view
- Optional reminders
- Light theme toggle
- PWA offline support

Please keep it dependency-free and privacy-first.

## 📄 Licence

[MIT](LICENSE) — free to use, copy, modify and share. If you build something cool with it, a ⭐ on the repo is always appreciated!
