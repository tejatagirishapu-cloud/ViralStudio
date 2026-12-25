# Viral Studio — Phase 0 (Foundation & UI Shell)

Official App Name: **Viral Studio**  
Package Name: `com.viralstudio.app`  
Tagline: **CREATE. ANIMATE. GO VIRAL.**  
Min SDK: **26** | Target SDK: **35** | Architecture: **MVVM + Clean Architecture**

## What Works vs. UI Prototypes (Phase 0)

- **Working Now:**
  - Futuristic dark theme UI (purple/blue/cyan) with VS app icon
  - 5-tab Bottom Navigation (`Home`, `Trends`, `Create`, `Projects`, `Settings`)
  - All 15 Video Categories (tapping selects category & opens Generator)
  - Real local project saving & deletion via **Room Database**
  - Real local preferences persistence via **DataStore** (language, local-only mode, backend URL)
- **UI Prototypes (Ready for Phase 1+ AI Wiring):**
  - Trend Finder feed (displays sample ideas; never guarantees virality)
  - Automated 10-step AI Video Generation pipeline checklist
  - Story Generator, Character Consistency Studio, Voice Studio, Auto Video Editor (FFmpeg)

## Build Installable APK on Your Realme GT 7T (₹0 — No PC Needed)

1. Extract `ViralStudio_Android_Phase0.zip` on your phone.
2. Create a free repository on **GitHub** (e.g. `ViralStudio`) in Chrome.
3. Upload all files inside `ViralStudio/` to the `main` branch (preserving folders, including `.github/workflows/android-build.yml`).
4. Open the **Actions** tab on GitHub → tap **Build Viral Studio APK** → wait ~3–4 minutes for the green checkmark.
5. Download the **ViralStudio-Debug-APK** artifact zip, extract `app-debug.apk`, and install it directly on your **Realme GT 7T**.

## Security & Budget Rules
- Starting budget: **₹0** (free & open-source dependencies only).
- Never hardcode secret API keys inside the Android app.
- Phase 1+ AI calls will connect through a separate free-tier Python FastAPI backend URL configured in **Settings**.
