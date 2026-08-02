# FPM — NHMP Swat Expressway (SEW) Fence Protection Model

Native Android implementation of the **Intelligence-Led Fence Protection System** described in
`FPM.md`, rebuilt from the original single-file React prototype into a modern
**Kotlin + Jetpack Compose** app with a Material 3 Expressive UI.

> **Organization:** National Highways & Motorway Police (NHMP) · **Sector:** Swat Expressway (SEW)
> **Purpose:** modernize reporting & prevention of Right-of-Way fence theft, identify high-risk
> “blind spots”, and generate legal documentation (Muraslas) instantly.

---

## ✅ Feature mapping (FPM.md → this app)

| FPM.md spec | Implementation |
|---|---|
| §2A Strategic Intelligence Dashboard | `DashboardScreen` — live KPIs (cumulative m stolen, active FIRs, incidents), KM-hotspot bars, recent incidents |
| §2A Gemini AI Strategy Engine | `StrategyScreen` — one-click deployment analysis (time-windowed foot/mobile patrols, SAU loop, prevention measures) |
| §2B Master Database | Room (`fpm.db`) — KM, Meters, Beat 1–3, NB/SB, Police Station, FIR status, notes; persists on-device |
| §2B ✨ AI Murasla Drafter | `MuraslaScreen` — formal SHO applications citing **PPC 379/427/431** (PS Babuzai, PS Alla Dhand, PS Kabal, …) |
| §2B Digital Reporting | `ReportScreen` — print-ready Sector Report + **PDF export & share** |
| §3 Workflow: Authentication | Local per-device Officer ID + Passcode (salted SHA-256, DataStore) |
| §2C AI Backend | Google **Gemini 2.5 Flash** via official Generative AI SDK |
| §2C Persistence | 100% on-device (Room + DataStore) — no central server required |

**Everything works without an API key.** If `GEMINI_API_KEY` is empty, the app transparently uses a
built-in deterministic intelligence engine (legal Murasla template + heuristic patrol planner), so it
is fully functional offline in the field.

## 🎨 UI trends applied (2026 baseline)

- **Compose-first / declarative** UI, MVVM with unidirectional data flow (StateFlow + `stateIn`)
- **Material 3 Expressive** direction: extra-bold display type for KPIs, 22–28dp corner radii, tonal surface layers instead of flat screens + heavy shadows
- **Material You dynamic color** on Android 12+ (NHMP green/navy/amber brand palette as fallback)
- **Edge-to-edge** drawing with predictive system bars; bottom `NavigationBar`
- **Adaptive-friendly data viz** (custom hotspot bar composables) and progress indicators as first-class feedback
- **AI-first UX**: ✨ badges clearly mark AI vs. offline-engine output (trust & transparency pattern)

## 🚀 Build & run

Requires **Android Studio Ladybug (2024.2.1)+** (bundles JDK 17).

1. `File → Open` → select this `fence-protection-app` folder. Let Gradle sync.
2. (Optional AI) Get a key at <https://aistudio.google.com/apikey> and put it in
   `gradle.properties`: `GEMINI_API_KEY=AIza...`
   — or run `./gradlew installDebug -PGEMINI_API_KEY=AIza...`
3. Run ▶ on a device/emulator (API 26+), or build an APK:
   `./gradlew assembleDebug` → `app/build/outputs/apk/debug/app-debug.apk`

On first launch, create your **Officer ID & Passcode** (stored locally only). Five demo incidents
are seeded so the dashboard is immediately meaningful — delete them in the Registry to start clean.

## 🛡 Brand assets (official NHMP crest)

The official NHMP emblem is placed where it matters:

| Spot | File | Usage |
|---|---|---|
| Login screen (96dp) + Top app bar (30dp) + **PDF report header** | `app/src/main/res/drawable/nhmp_crest.png` | transparent cutout loaded via `painterResource` |
| Master artwork (512px transparent) | `brand/nhmp_crest.png` | reuse for letters/posters |
| Store icon — official variant | `store_assets/app_icon_official_512.png` | crest on NHMP green |
| Feature graphic — official variant | `store_assets/feature_graphic_official_1024x500.png` | crest composited on SEW art |

> ⚠ The NHMP emblem is official insignia: use it only with NHMP authorization (as
> provided in this project context). The geometric shield icon variants
> (`app_icon_512.png`, launcher vector) remain as fallbacks.

## 🗂 Project structure

```
app/src/main/java/com/nhmp/fpm/
├── MainActivity.kt            # edge-to-edge host, theme, DI init
├── ServiceLocator.kt          # tiny manual DI (Room, DataStore, Gemini)
├── data/                      # Room DB (Incident/KmHotspot), AuthStore (local auth), repo
├── ai/                        # GeminiService, prompt builders, offline FallbackIntelligence
├── pdf/PdfExporter.kt         # multi-page A4 PDF writer + share
└── ui/
    ├── theme/                 # M3 Expressive theme, dynamic color, bold type scale
    ├── auth/                  # Officer ID + Passcode login/registration
    ├── dashboard/             # KPIs, hotspot chart, recent incidents
    ├── registry/              # incident ledger + bottom-sheet form
    ├── murasla/               # AI Murasla drafter (Gemini / template)
    ├── strategy/              # AI deployment planner
    ├── report/                # official Sector Report + PDF export
    └── nav/                   # root auth gate + bottom-nav host
```

## 🔒 Security & privacy notes

- Passcodes are salted SHA-256 hashes; registry data never leaves the device.
- Gemini prompts contain operational registry data — enable only with authorization for NHMP use.

## 📈 Suggested next steps

- Swap `ServiceLocator` for Hilt when moving to multi-module
- Optional central sync (Firebase/REST) once a server policy exists
- `uk.co.sentinelweb` photocapture / GPS auto-fill of KM markers
- Urdu locale (`values-ur`) for field officers
