<div align="center">

<img src="docs/readme/hero-poster.svg" alt="AntiTox Code (formerly Intelli AI) by SpiderTox Labs — Code anywhere. Even on a phone." width="100%">

<br><br>

# AntiTox Code

### *Formerly **Intelli AI** — Code anywhere. Even on a phone.*

**Your laptop stayed home. Your agents didn't.**

Chat with **five coding agents**, edit multi-tab projects, run a real **native-speed Linux shell**, and preview live web servers — all directly on your Android phone. No cloud IDE. No root. No proot.

<br>

<img src="docs/readme/hud-pills.svg" alt="5 built-in AI agents, native Linux without root, 10 MCP servers, 20 language packs, open source GPLv3 v2.0.18" width="100%">

<br>

[![Latest Release](https://img.shields.io/github/v/release/Spidertox-Labs/Antitox-Code?label=Release&color=B6FF3B&style=flat-square&logo=github&logoColor=black)](https://github.com/Spidertox-Labs/Antitox-Code/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/Spidertox-Labs/Antitox-Code/total?style=flat-square&label=Downloads&color=22D3EE&logo=github&logoColor=black)](https://github.com/Spidertox-Labs/Antitox-Code/releases)
[![Android](https://img.shields.io/badge/Android-ARM64%20%7C%20x86__64-3DDC84?style=flat-square&logo=android&logoColor=white)](#download)
[![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Go Bridge](https://img.shields.io/badge/Bridge-Go-00ADD8?style=flat-square&logo=go&logoColor=white)](https://go.dev)
[![Languages](https://img.shields.io/badge/Languages-20%20Packs-38BDF8?style=flat-square&logo=googletranslate&logoColor=white)](https://github.com/Spidertox-Labs/Antitox-languages)
[![License](https://img.shields.io/badge/License-GPLv3-5B21B6?style=flat-square)](LICENSE)

<br>

[**Download APK**](#download) &nbsp;•&nbsp;
[**▶ Watch Promo**](https://youtu.be/Wo-0vRtxyv0) &nbsp;•&nbsp;
[**Website**](https://antitox-code.pages.dev/) &nbsp;•&nbsp;
[**Docs**](https://antitox-code.pages.dev/docs/) &nbsp;•&nbsp;
[**Capabilities**](#capabilities) &nbsp;•&nbsp;
[**Quickstart**](#quickstart) &nbsp;•&nbsp;
[**Architecture**](#architecture) &nbsp;•&nbsp;
[**Build**](#building-from-source)

<br>

[![SpiderTox Labs](https://img.shields.io/badge/SpiderTox%20Labs-Website-7C3AED?style=for-the-badge&logo=googlechrome&logoColor=white)](https://spidertox-labs.pages.dev/)
[![YouTube](https://img.shields.io/badge/YouTube-Watch%20Promo-FF0000?style=for-the-badge&logo=youtube&logoColor=white)](https://youtu.be/Wo-0vRtxyv0)
[![Hacker News](https://img.shields.io/badge/Hacker%20News-Show%20HN-FF6600?style=for-the-badge&logo=ycombinator&logoColor=white)](https://news.ycombinator.com/item?id=51098777)
[![Discord](https://img.shields.io/badge/Discord-Join%20Community-5865F2?style=for-the-badge&logo=discord&logoColor=white)](https://discord.gg/TvtxRqtPv)
[![Telegram](https://img.shields.io/badge/Telegram-Announcements-2CA5E0?style=for-the-badge&logo=telegram&logoColor=white)](https://t.me/spidertoxlabs)

</div>

<br>

> **We don't chase the future. We spin it.** — SpiderTox Labs
>
> Most "mobile coding" means a text editor and a prayer. **AntiTox Code** *(formerly Intelli AI)* is the opposite bet: real agents, a real Linux environment, real builds — on the phone you already own. Built in India, used wherever a laptop isn't.

> [!NOTE]
> **Intelli AI is now AntiTox Code.**
> Exact same app and repository (`spidertox/Intelli` → `Spidertox-Labs/Antitox-Code`). The Android package name stays **`ai.intelli`**, so existing installs, chats, backups, and companion repos keep working seamlessly.

> [!IMPORTANT]
> **AntiTox Code's package name is `ai.intelli`** (from v2.0.0). The old `com.termux` build (last version v1.2.1) keeps working without updates, and the new app installs alongside it. Moving across takes one backup — see [Migrating from the old build](#migrating-from-the-old-build).

<br>

<a id="download"></a>
<p align="center"><img src="docs/readme/dividers/div-download.svg" alt="01 — Download and Telemetry" width="100%"></p>

<div align="center">

<a href="https://github.com/Spidertox-Labs/Antitox-Code/releases/latest">
  <img src="https://img.shields.io/badge/Download-Latest_APK_(v2.0.18)-B6FF3B?style=for-the-badge&logo=android&logoColor=black" alt="Download Latest APK v2.0.18">
</a>
<a href="https://github.com/Spidertox-Labs/Antitox-Code/releases">
  <img src="https://img.shields.io/badge/All_Releases-Stable_%26_Beta-5B21B6?style=for-the-badge&logo=github&logoColor=white" alt="All Releases">
</a>

<br><br>

[![Downloads](https://img.shields.io/github/downloads/Spidertox-Labs/Antitox-Code/total?style=flat-square&label=Downloads&color=B6FF3B&logo=github&logoColor=black)](https://github.com/Spidertox-Labs/Antitox-Code/releases)
[![Stable](https://img.shields.io/github/v/release/Spidertox-Labs/Antitox-Code?style=flat-square&label=Stable&color=7C3AED&logo=android&logoColor=white)](https://github.com/Spidertox-Labs/Antitox-Code/releases/latest)
[![Latest Beta](https://img.shields.io/github/v/release/Spidertox-Labs/Antitox-Code?include_prereleases&style=flat-square&label=Latest%20Beta&color=38BDF8&logo=github&logoColor=white)](https://github.com/Spidertox-Labs/Antitox-Code/releases)
[![Package](https://img.shields.io/badge/Package-ai.intelli-5B21B6?style=flat-square)](#download)

<p><strong><!-- downloads-total -->1,207<!-- /downloads-total --> total downloads · Package <code>ai.intelli</code></strong><br>
<sub>Sets up its own Linux environment · No root required · Installs next to the real Termux app</sub></p>

![AntiTox Code (formerly Intelli AI) APK downloads by version](docs/readme/downloads.svg)

</div>

| Build Variant | File Name | Best For |
| :--- | :--- | :--- |
| **Standard (Recommended)** | `Antitox-Code-v2.0.18.apk` | Most Android phones (`arm64-v8a`) — no root required |
| **Ubuntu Chroot** | `Antitox-Code-v2.0.18-chroot.apk` | Rooted phones (Magisk / KernelSU / APatch) running native Ubuntu |
| **x86_64** | `Antitox-Code-v2.0.18-x86_64.apk` | Emulators and Intel / AMD Chromebooks |

<sub>The total includes all release files (including legacy <code>Intelli-v*</code> compatibility aliases). The bars count APK downloads across all builds of each version, including updates and repeat downloads.</sub>

<br>

<p align="center"><img src="docs/readme/dividers/div-showcase.svg" alt="02 — Promo and Pocket Lab" width="100%"></p>

<div align="center">

<a href="https://youtu.be/Wo-0vRtxyv0">
  <img src="docs/readme/promo-youtube-thumb.jpg" alt="Watch the AntiTox Code promo on YouTube (1:00)" width="780">
</a>

<p><strong><a href="https://youtu.be/Wo-0vRtxyv0">▶ Watch the AntiTox Code promo on YouTube (1:00)</a></strong><br>
<sub>See 5 coding agents, editor, native Linux terminal, browser preview, and download in action.</sub></p>

</div>

### Screenshots

> Fresh **AntiTox Code** phone screenshots will be added here soon.

<!-- SCREENSHOT-SLOT: replace these placeholders with real AntiTox Code phone screenshots -->
<!--
| Chat & Thinking | Agents & Quota | Code Editor | Linux Terminal |
| :---: | :---: | :---: | :---: |
| ![Chat](docs/readme/screens/antitox-chat.webp) | ![Agents](docs/readme/screens/antitox-agents.webp) | ![Editor](docs/readme/screens/antitox-editor.webp) | ![Terminal](docs/readme/screens/antitox-terminal.webp) |

| Browser & MCP | Settings & Themes | PDF & Share | Edith Voice |
| :---: | :---: | :---: | :---: |
| ![Browser](docs/readme/screens/antitox-browser.webp) | ![Settings](docs/readme/screens/antitox-settings.webp) | ![PDF](docs/readme/screens/antitox-pdf.webp) | ![Edith](docs/readme/screens/antitox-edith.webp) |
-->

### Inside the Pocket Lab

<table>
  <tr>
    <td width="50%" align="center"><img src="docs/readme/banners/4-agents.svg" alt="AntiTox Code with coding agents: Antigravity, Claude Code, OpenCode, Codex, DeepSeek Harness and ACP" width="100%"></td>
    <td width="50%" align="center"><img src="docs/readme/banners/live-reasoning.svg" alt="Live reasoning and to-dos while the agent works" width="100%"></td>
  </tr>
  <tr>
    <td width="50%" align="center"><img src="docs/readme/banners/agent-summary.svg" alt="Agent summary with tool cards and token usage" width="100%"></td>
    <td width="50%" align="center"><img src="docs/readme/banners/models-quota.svg" alt="Models and 5-hour / 7-day plan quota" width="100%"></td>
  </tr>
  <tr>
    <td width="50%" align="center"><img src="docs/readme/banners/code-editor.svg" alt="Multi-tab code editor with syntax highlighting" width="100%"></td>
    <td width="50%" align="center"><img src="docs/readme/banners/linux-terminal.svg" alt="Native Linux terminal with pkg, Python, Node, Go and Git" width="100%"></td>
  </tr>
  <tr>
    <td width="50%" align="center"><img src="docs/readme/banners/browser-mcp.svg" alt="Built-in browser and MCP automation" width="100%"></td>
    <td width="50%" align="center"><img src="docs/readme/banners/one-prompt.svg" alt="Build an app from one prompt" width="100%"></td>
  </tr>
</table>

<br>

<a id="capabilities"></a>
<p align="center"><img src="docs/readme/dividers/div-capabilities.svg" alt="03 — Capabilities and Agents" width="100%"></p>

AntiTox Code *(formerly Intelli AI)* unites a native **Jetpack Compose UI** with a real **Linux environment** and **five coding agents** you already use. Everything runs on the phone — or on your PC / own server, with the phone as the screen.

### Supported Agents

| Agent | CLI / Protocol | Highlights |
| :--- | :--- | :--- |
| [**Antigravity**](user_docs/03-agents-and-models.md) | Google's `agy` CLI | Live quota, security presets, cloud agents & background MCP approvals |
| [**Claude Code**](user_docs/03-agents-and-models.md) | Anthropic's `claude` CLI | Claude plan/Console, or OpenRouter, Kimi, DeepSeek & GLM with your own key |
| [**OpenCode**](user_docs/03-agents-and-models.md) | Open-source agent | 200+ providers, local Ollama / LM Studio, and free models with no account |
| [**Codex**](user_docs/03-agents-and-models.md) | OpenAI's `codex` CLI | Plan mode, `/review`, subagents, custom endpoints & queued messages |
| [**DeepSeek Harness**](user_docs/03-agents-and-models.md) | DeepSeek's `dsh` | 24 built-in providers or custom OpenAI/Anthropic/Gemini endpoint (`arm64`) |

Plus any **ACP agent** you add in **Settings → Agents** (every agent stays off until you enable it).

### Feature Overview

| Area | What's Built In |
| :--- | :--- |
| **💬 Chat & Voice** | Streaming replies, collapsible thinking with text selection, diffs, **`/btw` side questions** (with full Markdown), custom **folders + drag-to-folder**, offline queue, **[Edith](user_docs/11-edith-voice-assistant.md)** hands-free voice ([docs/edith.md](docs/edith.md)), **AI Teams**, and shared agent memory |
| **🐧 Build on Phone** | [**Linux terminal**](user_docs/05-terminal-and-shell.md) (`pkg`/`apt`, Python, Node.js, Go, Git — no root/proot), [**multi-tab code editor & Git**](user_docs/04-projects-and-ide.md) (+ [GitHub](user_docs/08-github-integration.md)), [**live Browser**](user_docs/06-browser-and-web-preview.md), [**Android app builds**](user_docs/17-android-development.md) (Compose / Flutter / RN), [**Ubuntu chroot**](docs/chroot.md), X11 desktop & checkpoints |
| **🧰 Agent Tools** | [**10 built-in MCP presets**](user_docs/09-mcp-servers-and-tools.md), [**Plugins & Skills**](user_docs/10-plugins-and-skills.md) ([SDK](extension_docs/README.md)), [**Mini Apps**](user_docs/18-mini-apps.md), [**REA reverse engineering**](user_docs/16-reverse-engineering-rea.md), Android UI automation / Virtual Screen (beta), Network Interceptor & [**SOCA**](https://github.com/spidertox/SOCA) (Rust runtime; Android UI planned) |
| **📱 Phone, Your Way** | [**Files, Notes & PDF Reader**](user_docs/07-files-and-notes.md) (continuous/single-page, Sepia/Night, search, crop/share), background voice notes, **Connect to PC** ([VS Code Marketplace](https://marketplace.visualstudio.com/items?itemName=spidertox.antitox-vscode-extension)), [Server Mode](#server-mode), themes & glass blur controls, pets, quick widgets & **Private Space** |

<br>

<a id="quickstart"></a>
<p align="center"><img src="docs/readme/dividers/div-quickstart.svg" alt="04 — Quickstart and More Inside" width="100%"></p>

Get up and running in three steps:

### 1. Download and Install

Grab the latest APK from [GitHub Releases](https://github.com/Spidertox-Labs/Antitox-Code/releases/latest). Coming from the old `com.termux` build? See [Migrating from the Old Build](#migrating-from-the-old-build). Full setup guides live in the [Getting Started guide](user_docs/01-getting-started-and-onboarding.md) and the [Website Docs Hub](https://antitox-code.pages.dev/docs/).

**Termux inside, not a Termux fork.** Written from scratch using Termux's terminal libraries, bootstrap and packages. Installs as `ai.intelli` next to Termux and rewrites each package for its own path instead of using proot — full native speed.

<details>
<summary><b>"App not installed" / "package appears to be invalid"?</b></summary>

- Download the APK again and wait until it finishes completely — a partial file fails to install.
- Pick `Antitox-Code-v2.0.18.apk` (normal `arm64`), not `-x86_64` or `-chroot`, unless you know you need one of those.
- If an older AntiTox Code / Intelli build signed with a different key is installed, uninstall it first.

</details>

### 2. Pick an Agent

Turn on the agents you want in **Settings → Agents** and sign in with each tool's own login:

| Agent | What runs | Sign-in |
| :--- | :--- | :--- |
| **Antigravity** | Google's official `agy` CLI (installed with Google's installer) | Google account |
| **Claude Code** | Anthropic's official `claude` CLI (one process per chat, stream-json) | Claude plan or Anthropic Console |
| **OpenCode** | Open-source agent through the bridge | API key, device-code, or free models |
| **Codex** | OpenAI's official `codex` CLI (`app-server` protocol) | ChatGPT account |
| **DeepSeek Harness** | DeepSeek's `dsh` (`arm64` build) | Provider API key |

AntiTox Code does not bundle these tools — you install each one from its official source under that provider's own terms.

### 3. Describe the App

Open a project, describe what you want, and watch every diff as AntiTox Code writes, runs and fixes it. Switch model, effort and permission mode mid-chat; fork, export or share chats; attach files or PDF crops; and give every chat standing instructions with **Global context**.

### More Inside

<details>
<summary><b>Built-in MCP servers (10 presets)</b> — one-tap setup in Settings → MCP Servers</summary>

| MCP | What the agent can do |
| :--- | :--- |
| **Browser** | Tabs, click/type, JS eval, DOM inspection, console logs, screenshots, uploads/downloads & media control. |
| **Terminal** | Terminal sessions, commands, output reading, process kill, theme & font control. |
| **Android** | UI tree read, tap, swipe, scroll, type, keys, screenshots, app launch, intents & ADB shell/install. |
| **Notes & To-dos** | List, read, create, edit and delete notes and to-do items. |
| **Custom Plugin** | Expose tools from any installed AntiTox Code plugin. |
| **Plugin Developer** | Create, install, test and debug plugins directly from chat. |
| **Edith** | Voice assistant control: speak/ask, tasks, chats, models, settings, approvals & IDE ([docs/edith.md](docs/edith.md)). |
| **Theme** | List, switch, create, edit, import and export app color themes. |
| **Stitch** | Google Stitch UI design with your own API key. |
| **REA** | Reverse engineering for APKs, Flutter, React Native and native code (set up in **Settings → REA**). |

</details>

<details>
<summary><b>Reverse engineering (REA)</b></summary>

- **Settings → REA** installs [REA](https://github.com/morluto/rea) in an Ubuntu environment inside the app for any agent via the REA MCP preset.
- Unpack and decompile APKs, and inspect Flutter, React Native and native libraries.
- Two modes: **on demand** (recommended: 4 compact tools that discover others as needed) or **direct** (every tool listed up front).

</details>

<details>
<summary><b>Custom AntiTox Code plugins</b></summary>

- Small packages with `manifest.json` and a JS worker adding MCP tools and optional Markdown **skills**.
- Runs inside the app's extension host implementing much of the Chrome extension API (`tabs`, `scripting`, `storage`, `debugger`, etc.).
- Install from a ZIP or GitHub repo; enable, disable, reload and update without restarting the app ([extension_docs/](extension_docs/README.md)).

</details>

<details>
<summary><b>Ubuntu chroot (rooted phones)</b></summary>

On rooted phones (Magisk, KernelSU or APatch), agents and terminal can run in a **real Ubuntu** (`apt`, `glibc`, `sudo`) at native speed without proot. Switch any time between **Local**, **Ubuntu chroot**, and **your server** in **Settings → Where agents run**. Read the risks first: **[docs/chroot.md](docs/chroot.md)**.

</details>

<details>
<summary><b>Termux compatibility, X11 desktop and companion apps</b></summary>

Common `termux-*` commands (`termux-toast`, `termux-clipboard-get`, `termux-notification`, `termux-battery-status`, etc.) are built in. For advanced hardware APIs, install AntiTox Code's signed companion: **[Termux:API Companion](https://github.com/Spidertox-Labs/Termux-api/releases)** (`sharedUserId ai.intelli`), and for XFCE / LXQt desktop use **[Termux:X11](https://github.com/Spidertox-Labs/Termux-x12/releases/latest)** (**Settings → Termux Support → X11 Desktop**).

**Why no proot:** `com.termux` and `ai.intelli` are both 10 ASCII characters, so AntiTox Code rewrites the prefix in each package during install — keeping binaries intact at full native speed using the official Termux repositories.

</details>

<details>
<summary><b>Languages (20 packs), notes, backups and updates</b></summary>

- **20 community language packs** downloadable from **Settings → Language → Get more languages** via [Antitox Languages](https://github.com/Spidertox-Labs/Antitox-languages) — including **Tamil (`ta`, 97%)**, **Telugu (`te`, 97%)**, **Russian (`ru`, 97%)**, **Chinese (`zh-Hans`, 96%)**, **Arabic (`ar`)**, **Indonesian (`id`)**, **Spanish (`es`)**, **Ukrainian (`uk`)**, **Hindi (`hi`)**, **Bengali (`bn`)**, **Nepali (`ne`)** and more.
- Notes, to-do lists & floating bubble accessible through the Notes MCP.
- Back up and restore Linux rootfs, projects and chat history to phone storage, with optional uninstall shield and **Clear data** guard.
- In-app update checks, SHA-verified APK updates, Network Interceptor & daemon diagnostics.

</details>

<br>

<a id="architecture"></a>
<p align="center"><img src="docs/readme/dividers/div-architecture.svg" alt="05 — Architecture and Server Mode" width="100%"></p>

```mermaid
flowchart TB
    APP["AntiTox Code App (Kotlin / Jetpack Compose)<br/>Chat · Editor · Terminal · Browser · PDF · MCPs · Edith"]
    BRIDGE["agy_ide_bridge (Go)<br/>Git · Files · Plugins · Agent Relays · Process Supervisor"]
    AGY["Antigravity Hub<br/>agy --hub"]
    CLAUDE["Claude Code<br/>claude CLI"]
    OPENCODE["OpenCode<br/>opencode serve"]
    CODEX["Codex<br/>codex app-server"]
    DSH["DeepSeek Harness<br/>dsh"]

    APP <-->|"HTTP / WS (localhost:1234)"| BRIDGE
    APP <-->|"HTTP / WS (localhost:1235)"| AGY
    BRIDGE <--> AGY
    BRIDGE <-->|"stream-json (per chat)"| CLAUDE
    BRIDGE <-->|"HTTP + SSE"| OPENCODE
    BRIDGE <-->|"JSON-RPC (stdio)"| CODEX
    BRIDGE <-->|"stdio / HTTP"| DSH
```

### Server Mode

By default everything runs on the phone. In **Server mode** the IDE bridge, agents, projects, git and shell move to a Linux server you own (VPS, home server, or spare PC), and the phone is only the screen — **no separate APK needed**. Open **Settings → Where agents run** and choose **SSH tunnel** (recommended) or **Server** (domain + TLS).

> [!CAUTION]
> **A server on the internet is a target, and nothing here is guaranteed to be secure.** The bridge grants the power of the server user and has **not been independently audited**. Use a dedicated VPS and unprivileged user, prefer SSH tunneling, and verify your protections yourself.

Full nginx, Caddy, Apache, update and debugging guide: **[docs/remote-server.md](docs/remote-server.md)**.

### Migrating from the Old Build

Android treats `ai.intelli` as a separate app from the legacy `com.termux` build:

1. In the old app: **Settings → Backups & Restore → Back up environment** (tick *Include SSH keys and sign-ins* if desired; never share that ZIP). Saved to `Download/Intelli/backups`.
2. Install `ai.intelli` from [Releases](https://github.com/Spidertox-Labs/Antitox-Code/releases/latest). On setup, choose **From a ZIP file** — paths rewrite automatically from `com.termux` to `ai.intelli`.
3. Once verified, uninstall the old app and delete any backup containing sign-ins.

### Building from Source

**Requirements:** JDK 21+, Android SDK (API 35, Build Tools 35+) and Go (`agy_ide_bridge/go.mod`).

```bash
git clone https://github.com/Spidertox-Labs/Antitox-Code.git
cd Antitox-Code
git submodule update --init --depth 1 termux-am termux-terminal-emulator

# Build the standard debug APK
./gradlew :app:assembleDebug

# Or package via build script (arm64 / --chroot / --x86_64)
./scripts/build_all_apks.sh
```

APKs are written to `app/build/outputs/apk/` and `output/`.

<details>
<summary><b>Project structure</b></summary>

```text
Antitox-Code/
├── app/src/main/
│   ├── java/ai/intelli/
│   │   ├── data/          # Agents (agy, claude, opencode, codex, dsh), folders, edith, audio, terminal, updater
│   │   ├── domain/        # Chat models, presets, folders and parsing
│   │   └── ui/            # Compose screens: chat, IDE, PDF reader, browser, notes, settings, widgets
│   ├── java/com/termux/   # Termux terminal-view widget
│   └── assets/            # browser-runtime extension host, i18n/en.json
├── agy_ide_bridge/        # Go bridge: agy hub, agent relays, Git, plugins
├── chat-models/           # Shared Kotlin chat/folder/preset models
├── extensions/            # Bundled plugins
├── extension_docs/        # Plugin SDK documentation and examples
├── user_docs/             # Complete user guide (synced to antitox-code.pages.dev/docs/)
├── scripts/               # Build, release, downloads graph & README asset scripts
└── version.json           # Version and changelog used by CI and the in-app updater
```

</details>

<br>

<p align="center"><img src="docs/readme/dividers/div-ecosystem.svg" alt="06 — SpiderTox Labs Ecosystem" width="100%"></p>

AntiTox Code *(formerly Intelli AI)* is part of the open-source **SpiderTox Labs** ecosystem:

| Project | What it is | Repository & Links |
| :--- | :--- | :--- |
| **AntiTox Code** | 5 coding agents, native Linux terminal, editor, PDF reader & browser on Android. | [Spidertox-Labs/Antitox-Code](https://github.com/Spidertox-Labs/Antitox-Code) · [Website](https://antitox-code.pages.dev/) |
| **AntiTox Code for VS Code** | Same agents & chat inside VS Code with **Connect phone** pairing. | [Antitox-vscode-extension](https://github.com/Spidertox-Labs/Antitox-vscode-extension) · [Marketplace](https://marketplace.visualstudio.com/items?itemName=spidertox.antitox-vscode-extension) · [Open VSX](https://open-vsx.org/extension/spidertox/antitox-vscode-extension) |
| **Antitox Browser Bridge** | Chrome extension letting VS Code agents control your real browser. | [Antitox-browser-extension](https://github.com/Spidertox-Labs/Antitox-browser-extension) |
| **Antitox Languages** | **20 community language packs** (incl. `ta`, `te`, `ru` 97%). | [Antitox-languages](https://github.com/Spidertox-Labs/Antitox-languages) |
| **Antitox Mini Apps** | Official showcase mini apps & guide for building your own. | [Antitox-mini-apps](https://github.com/Spidertox-Labs/Antitox-mini-apps) |
| **SOCA** | Open Computer Agent: std-only Rust + KSHANA runtime & policy engine for Android MCP automation. | [spidertox/SOCA](https://github.com/spidertox/SOCA) |

**Similar projects:** [**Mobile Harness**](https://github.com/techjarves/Mobile-Harness) (Ubuntu PRoot workspace) · [**AndroidHarness**](https://github.com/Sanuu7/AndroidHarness) (native agent app with offline/free models).

### Community & Docs

- **Help & bugs:** [GitHub Issues](https://github.com/Spidertox-Labs/Antitox-Code/issues) · **Chat:** [Discord](https://discord.gg/TvtxRqtPv) · **Updates:** [Telegram](https://t.me/spidertoxlabs)
- **Docs & reading:** [Docs Hub](https://antitox-code.pages.dev/docs/) · [SpiderTox Labs Wiki](https://spidertox-labs.pages.dev/wiki/antitox-code/) · [Promo Page](https://antitox-code.pages.dev/promo) · [All Links](https://linktr.ee/spidertox) · [Dev.to Story](https://dev.to/spidertox/how-i-built-a-mobile-workspace-to-run-claude-code-and-ai-agents-on-android-4p14) · [Plugin SDK](extension_docs/README.md) · [User Guide (Markdown)](user_docs/README.md)
- **Website source:** [Spidertox-Labs/Antitox-Code-website](https://github.com/Spidertox-Labs/Antitox-Code-website)

<details>
<summary><b>Analytics</b></summary>

Official release builds of AntiTox Code *(formerly Intelli)* use [PostHog](https://posthog.com) (US Cloud) for anonymous product analytics, feature flags, scrubbed error tracking, and masked mobile session replay. It uses an anonymous deterministic install UUID (never your raw Android ID, account email, or name) and strips API keys, tokens, URL query parameters, IP addresses, and local file paths before upload.

Session Replay masks all text inputs, images, Private Space (`FLAG_SECURE`), credentials/SSH forms, chat messages/composers, and terminal views by default, with Logcat capture disabled (`captureLogcat = false`). Debug builds without an explicit developer token and unofficial/repacked builds do not send telemetry. Opt out anytime in **Settings → About → Telemetry & Crash Diagnostics**; see the [Privacy Policy](https://antitox-code.pages.dev/privacy#telemetry).

</details>

<details>
<summary><b>Disclaimer</b></summary>

AntiTox Code *(formerly Intelli)* is an independent project. It is not affiliated with, endorsed by or sponsored by Google, Anthropic, OpenAI, DeepSeek, OpenCode or any other AI provider. Antigravity, Claude, Claude Code, Codex, DeepSeek and other product names are trademarks of their owners and are used only to identify compatible tools.

AntiTox Code does not include these tools. You install each one from its official source and sign in with your own account under that provider's terms. AntiTox Code is free software, provided as is, without warranty, under the [GPLv3 license](LICENSE).

</details>

<br>

---

<div align="center">

**AntiTox Code** *(formerly Intelli AI)* — spun by **[SpiderTox Labs](https://spidertox-labs.pages.dev/)**

*Code anywhere. Even on a phone.*

Copyright (C) 2026–2027 [SpiderTox Labs](https://spidertox-labs.pages.dev/) ([GitHub](https://github.com/Spidertox-Labs/spidertox-labs)) · spidertox · Licensed under [GNU GPLv3](LICENSE).

</div>
