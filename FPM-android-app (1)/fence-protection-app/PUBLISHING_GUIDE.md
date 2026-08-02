# FPM · NHMP SEW — Zero-Cost Publishing Guide

Publish the app **without spending a rupee**. Fastest free path: **GitHub Releases** (direct APK,
~30 min). Best free store: **Amazon Appstore** + **Samsung Galaxy Store**. Google Play costs a
one-time **$25** — only do it later if needed.

---

## Phase 1 — Install & build (free)

1. Download **Android Studio** (free): <https://developer.android.com/studio> — pick the default
   settings; it bundles JDK 17, Android SDK 35, emulator.
2. `File → Open` → the `fence-protection-app` folder → wait for Gradle sync (first sync downloads
   ~1.5 GB of dependencies — needs internet once).
3. (Optional AI) paste your key in `gradle.properties`: `GEMINI_API_KEY=AIza...`
   (free key from <https://aistudio.google.com/apikey>, free tier available).
4. Run on a real phone: enable **Developer options → USB debugging** on the device, plug it in,
   press ▶. Or use the built-in emulator (API 26+).

### Test checklist before releasing
- [ ] Create Officer ID + Passcode → app unlocks
- [ ] Log an incident → appears on Dashboard + Registry after relaunch (Room persistence works)
- [ ] Draft a Murasla (works with and without API key)
- [ ] Run Strategic Deployment → plan shows, Copy/Share work
- [ ] Generate Sector Report → **Export PDF** opens the share sheet
- [ ] Rotate phone / dark theme → UI still intact

---

## Phase 2 — Sign the release (free, one-time ~5 min)

Stores and sideloading require a signed release build.

1. `Build → Generate Signed App Bundle / APK…`
2. Choose **APK** (choose **Android App Bundle (.aab)** only for Google Play later).
3. **Create new keystore:**
   - Path: `~/fpm-release.keystore` — **back it up somewhere permanent** (losing it = you can
     never update the app again)
   - Two strong passwords → store them in a password manager
   - Alias: `fpm`, validity: 25+ years
4. Select **release** → ✔ both signature versions (V1 + V2) → Create.
5. Output: `app/build/outputs/apk/release/app-release.apk`

> Release builds already have minification + ProGuard rules configured
> (`proguard-rules.pro`); don't disable them.

Version name/code live in `app/build.gradle.kts` (`versionName = "1.0.0-sew"`, `versionCode = 1`).
Every future update must increment `versionCode`.

---

## Phase 3 — Free publishing lanes

### 🥇 Lane A — GitHub Releases (free, direct download, ~30 min)

No store, no fee, you control everything. Ideal for distributing to NHMP officers directly.

1. Create a GitHub account → **New repository** `fpm-sew` (public) → upload the project (or use
   GitHub Desktop).
2. `Releases → Draft a new release → Tag: v1.0.0` → attach **`app-release.apk`** → Publish.
3. Share the direct link, e.g.:
   `https://github.com/<you>/fpm-sew/releases/download/v1.0.0/app-release.apk`
4. Make a QR code (free e.g. qr-code-generator / any site) pointing to that link and print it on
   the instruction letter.
5. **Landing page + privacy policy (free):** `Settings → Pages` → publish from `main /docs` —
   gives you a free site like `https://<you>.github.io/fpm-sew` (other stores will ask for a
   privacy-policy URL; host it here — sample policy below).

### 🥈 Lane B — Amazon Appstore (free developer account)

Works on any Android phone via the Amazon Appstore app; no registration fee.

1. Sign up: <https://developer.amazon.com/apps-and-games> (free).
2. Apps & Services → Add new app → Android.
3. Upload the **APK** (target SDK 35 ✔), fill the listing with the copy-paste kit in Phase 4.
4. Assets needed (already in `store_assets/`): icon 512×512 ✅, feature graphic 1024×500 ✅.
5. Screenshots: capture from the emulator (👉 use `preview.png`/`preview2.png` crops if you must,
   but real screenshots are better) — 3–8 images, min 1080px long side.
6. Content rating questionnaire (no violence/gambling → Everyone/12+), privacy policy URL from
   your GitHub Pages site, countries = Pakistan (or All).
7. Submit → typically reviewed in a few days → free listing.

### 🥉 Lane C — Samsung Galaxy Store (free)

1. Free seller account: <https://seller.samsungapps.com>.
2. Register application → Android → upload APK → same listing kit + screenshots.
3. Huge reach in Pakistan (Samsung share is high) — worth the extra 20 minutes.

### 🆓 Lane D — F-Droid (free, fully open-source path)

If NHMP is fine with open-sourcing the code, F-Droid builds & distributes for free and is respected
by security-conscious users:

1. Push the repo public on GitHub, add `LICENSE` (e.g. MIT or PSF).
2. Request packaging: <https://gitlab.com/fdroid/fdroiddata/-/issues> ("RFP" template).
3. F-Droid builds from source — remove the pre-made keystore step; no fees ever.

### 💰 Lane E — Google Play (NOT free — $25 one-time)

Skip for now. If you later enroll: Play Console → Create app → upload **AAB** → listing kit below
→ internal test → production. The keystore from Phase 2 remains the upload key.

---

## Phase 4 — Copy-paste store listing kit

**App title:** `FPM — NHMP Fence Protection (SEW)`

**Short description (80 chars):**
```
Intelligence-led fence theft registry, AI patrol plans & instant Murasla drafting
```

**Full description:**
```
FPM (Fence Protection Model) is the official field app for the National Highways &
Motorway Police — Swat Expressway (SEW) Sector. It replaces manual logs with an
AI-augmented registry for Right-of-Way fence theft.

KEY FEATURES
• Intelligence Dashboard — cumulative fence loss (meters), active FIR counts and
  KM-based risk hotspots at a glance
• Incident Registry — persistent on-device master database: KM marker, meters lost,
  Beat 1–3, NB/SB direction, police-station jurisdiction, FIR status
• AI Murasla Drafter — one-tap formal applications to the SHO citing PPC 379, 427
  and 431, ready to copy or share
• Gemini AI Strategy Engine — tactical 14-day patrol deployment plans for high-risk
  blind spots (works offline with a built-in heuristic engine)
• Sector Reports — print-ready official documents with multi-page PDF export
• Local officer authentication — salted credentials that never leave the device

OFFLINE-FIRST & PRIVATE
All registry data stays on-device (Room database). The optional Gemini features use a
user-provided key; without one, every feature still works offline.

Stay ahead of fence theft. Protect the RoW. 🇵🇰
```

**Category:** Productivity (Amazon) / Business (Play) &nbsp; **Tags:** police, highway, registry,
report, patrol, pakistan **Content rating:** Everyone &nbsp; **Price:** Free, no ads, no IAP

**Privacy policy (host on GitHub Pages — free):**
```
FPM does not collect, transmit or sell any personal data. Officer credentials are stored
locally (salted SHA-256). Incident records remain on the device in a local database.
Internet access is used only if the officer configures a Gemini AI key for drafting.
Camera/location are never accessed. Contact: <your-NHMP-email>.
```

---

## Phase 5 — After publishing

- **Updates:** bump `versionCode`/`versionName`, rebuild signed APK, attach to a new GitHub
  Release / upload new binary to stores (same keystore!).
- **Feedback:** add `Issues` link of your GitHub repo inside the next release's README.
- **Distribution inside NHMP:** use the ready-made official letter —
  `distribution_letter.html` (editable) → `distribution_letter.pdf` (print-ready).
  Fill the amber placeholders: release URL, SHA-256 of the APK
  (`sha256sum app-release.apk`), contact, signatory. Regenerate the QR for your real
  release URL (`brand/download_qr.png` is a placeholder).

## One-time enrollment summary

| Channel | Cost | Good for |
|---|---|---|
| GitHub Releases | **Free** | Instant internal distribution (recommended first) |
| Amazon Appstore | **Free** | Public discovery, real store listing |
| Samsung Galaxy Store | **Free** | High Samsung share in PK |
| F-Droid | **Free** | Open-source credibility |
| Google Play | $25 once | Only when NHMP wants the mainstream store |
