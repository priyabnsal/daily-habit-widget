# 🧙 Habit Wizard — Daily Tracking Dashboard

**A colourful, private, self-hostable habit dashboard that makes daily tracking feel like a game — not a chore.**

No account. No tracking. No backend. Fork it, open it, and start stacking small wins today.

**[Try it now](https://priyabnsal.github.io/daily-habit-widget/)** · **[Get the Android app and widget](#-android-app-and-widget)**

![Habit Wizard dashboard with sample data](docs/screenshot.png)

---

## ✨ Why you'll like it

Most habit trackers are either grey spreadsheets or subscription apps that own your data. Habit Wizard is the opposite:

- 🌈 **Colourful dark-mode design** — neon accents, a big progress ring, and week bars you can read at a glance
- 🔒 **Private by design** — everything is stored on your own device; no account and no server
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
- **📱 Android widget** — tick habits from your home screen
- **⬇ Export and ⬆ Import** — save all your data as JSON, and bring it back or move it to another device
- **✨ Demo data** — ships with clearly labelled sample data so you can explore, then clear it in one click

## 📱 Android app and widget

<img src="docs/android-widget.png" alt="Habit Wizard widget with the day's progress ring and habits to tick" width="240" align="right" />

**[Download habit-wizard.apk](https://github.com/priyabnsal/daily-habit-widget/releases/latest/download/habit-wizard.apk)** — free, no ads, no account, Android 8 or newer.

**Install**

1. Open the link on your phone and download the file.
2. Open the file. If Android asks, allow your browser to install apps.
3. Tap **Install**. Google Play Protect may warn you, because the app is not on the Play Store.

**Add the widget**

1. Open Habit Wizard and tap **Add the widget**.
2. Or touch and hold an empty part of your home screen, tap **Widgets**, and pick **Habit Wizard**.

Tap a habit to tick it. Tap a counter to add one step, such as a cup of water. Tap the top to open the app. The widget starts fresh at midnight. It shows your habits, but never the line you write.

**Already using the website?** Choose **Customise → Export JSON** there, then **Customise → Import JSON** in the app. They do not sync after that.

**Update:** download the new file and install it over the old one. Your data stays. Uninstalling deletes it, so export first.

## 🚀 Quick start

### Option 1 — just open it

```bash
git clone https://github.com/<your-username>/daily-habit-widget.git
cd daily-habit-widget
open index.html        # macOS — or double-click the file
```

That's it. No server needed.

### Option 2 — GitHub Pages (free hosting)

1. Fork this repository (or push your copy to GitHub).
2. Go to **Settings → Pages**.
3. Under **Build and deployment**, choose **Deploy from a branch**, select `main` and `/ (root)`, then **Save**.
4. Your dashboard will be live at `https://<your-username>.github.io/daily-habit-widget/`.

> 💡 Tip: on your phone, open the Pages link and use **Add to Home Screen** for an app-like shortcut.

### Option 3 — any static host

Drop `index.html`, `styles.css` and `app.js` on Netlify, Vercel, Cloudflare Pages, Azure Static Web Apps, or your own server. It's three static files.

## 🎨 Customisation

**In the app:** tap **⚙️ Customise** to change targets (steps, water, sleep, calories, protein…), add habits, restore demo data, export, import, or reset.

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

- All entries, journal lines and weights are stored **only** on your device: in your browser's local storage, or inside the Android app.
- There is no account, no analytics, no cookies, and no network calls. The Android app does not even ask for internet access.
- If your phone's own backup is on (for example, Google backup), it can include the Android app's data.
- Clearing your browser site data, or uninstalling the Android app, will delete your tracking — use **Customise → Export JSON** for backups.
- Each browser/device has its own copy; data does not sync between them.

## 🛠️ Tech

Vanilla HTML + CSS + JavaScript. No frameworks, no build tools, no dependencies. The weight graph and progress ring are hand-drawn SVG.

The Android app in `android/` shows the same three files and adds the home screen widget in plain Java, with no libraries. To build it, install JDK 17 and the Android SDK, then run:

```bash
cd android
./gradlew testDebugUnitTest assembleDebug
```

## 🤝 Contributing

Issues and pull requests are welcome! Ideas that would be great additions:

- Monthly calendar / heatmap view
- Optional reminders
- Light theme toggle
- PWA offline support

Please keep it dependency-free and privacy-first.

## 📄 Licence

[MIT](LICENSE) — free to use, copy, modify and share. If you build something cool with it, a ⭐ on the repo is always appreciated!
