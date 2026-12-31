<div align="center">

<img src="docs/readme/hero-poster.svg" alt="AntiTox Code (formerly Intelli AI) by SpiderTox Labs — Code anywhere. Even on a phone." width="100%">

# AntiTox Code

### *Formerly **Intelli AI** — Code anywhere. Even on a phone.*

**Your laptop stayed home. Your agents didn't.**

Chat with coding agents, edit projects, run real Linux commands and preview live web servers — all directly on your Android phone. No cloud IDE. No borrowed computer.

<br>

[![Latest release](https://img.shields.io/github/v/release/Spidertox-Labs/Antitox-Code?label=Release&color=B6FF3B&style=flat-square&logo=github&logoColor=black)](https://github.com/Spidertox-Labs/Antitox-Code/releases)
[![Android](https://img.shields.io/badge/Android-ARM64-3DDC84?style=flat-square&logo=android&logoColor=white)](#download)
[![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Go bridge](https://img.shields.io/badge/Bridge-Go-00ADD8?style=flat-square&logo=go&logoColor=white)](https://go.dev)
[![License](https://img.shields.io/badge/License-GPLv3-5B21B6?style=flat-square)](LICENSE)

<br>

[**Download APK**](https://github.com/Spidertox-Labs/Antitox-Code/releases) &nbsp;•&nbsp;
[**▶ Watch promo**](https://youtu.be/Wo-0vRtxyv0) &nbsp;•&nbsp;
[**Website**](https://antitox-code.pages.dev/) &nbsp;•&nbsp;
[**Quickstart**](#quickstart) &nbsp;•&nbsp;
[**Capabilities**](#capabilities) &nbsp;•&nbsp;
[**Architecture**](#architecture) &nbsp;•&nbsp;
[**Build from Source**](#building-from-source)

<br>

[![SpiderTox Labs](https://img.shields.io/badge/SpiderTox%20Labs-Website-7C3AED?style=for-the-badge&logo=googlechrome&logoColor=white)](https://spidertox-labs.pages.dev/)
[![YouTube](https://img.shields.io/badge/YouTube-Watch%20Promo-FF0000?style=for-the-badge&logo=youtube&logoColor=white)](https://youtu.be/Wo-0vRtxyv0)
[![Hacker News](https://img.shields.io/badge/Hacker%20News-Show%20HN-FF6600?style=for-the-badge&logo=ycombinator&logoColor=white)](https://news.ycombinator.com/item?id=51098777)
[![Discord](https://img.shields.io/badge/Discord-Join%20Community-5865F2?style=for-the-badge&logo=discord&logoColor=white)](https://discord.gg/TvtxRqtPv)
[![Telegram](https://img.shields.io/badge/Telegram-Announcements-2CA5E0?style=for-the-badge&logo=telegram&logoColor=white)](https://t.me/spidertoxlabs)

</div>

<br>

---

> **We don't chase the future. We spin it.** — SpiderTox Labs
>
> Most "mobile coding" means a text editor and a prayer. **AntiTox Code** *(formerly Intelli AI)* is the opposite bet: real agents, a real Linux environment, real builds — on the phone you already own. Built in India, used wherever a laptop isn't.

> [!NOTE]
> **Intelli AI is now AntiTox Code.**
> This is the exact same app and repository (`spidertox/Intelli` → `Spidertox-Labs/Antitox-Code`). The Android package name stays **`ai.intelli`**, so existing installs, chats, backups, and companion repos continue working seamlessly.

> [!IMPORTANT]
> **AntiTox Code's package name is `ai.intelli`** (from v2.0.0). The old `com.termux` build (last version v1.2.1) keeps working but gets no more updates, and the new app installs next to it. Moving your setup across takes one backup — see [Migrating from the old build](#migrating-from-the-old-build).

<br>

## Download

<div align="center">

<a href="https://github.com/Spidertox-Labs/Antitox-Code/releases/latest">
  <img src="https://img.shields.io/badge/Download-Latest_APK-B6FF3B?style=for-the-badge&logo=android&logoColor=black" alt="Download Latest APK">
</a>
<a href="https://github.com/Spidertox-Labs/Antitox-Code/releases">
  <img src="https://img.shields.io/badge/All_Releases-Stable_%26_Beta-5B21B6?style=for-the-badge&logo=github&logoColor=white" alt="All Releases">
</a>

<br>

[![Downloads](https://img.shields.io/github/downloads/Spidertox-Labs/Antitox-Code/total?style=flat-square&label=Downloads&color=B6FF3B&logo=github&logoColor=black)](https://github.com/Spidertox-Labs/Antitox-Code/releases)
[![Stable](https://img.shields.io/github/v/release/Spidertox-Labs/Antitox-Code?style=flat-square&label=Stable&color=7C3AED&logo=android&logoColor=white)](https://github.com/Spidertox-Labs/Antitox-Code/releases/latest)
[![Latest Beta](https://img.shields.io/github/v/release/Spidertox-Labs/Antitox-Code?include_prereleases&style=flat-square&label=Latest%20Beta&color=38BDF8&logo=github&logoColor=white)](https://github.com/Spidertox-Labs/Antitox-Code/releases)
[![Package](https://img.shields.io/badge/Package-ai.intelli-5B21B6?style=flat-square)](#download)

<p><strong><!-- downloads-total -->1,207<!-- /downloads-total --> total downloads · Package <code>ai.intelli</code></strong><br>
<sub>Sets up its own Linux environment · No root required · Installs next to the real Termux app</sub></p>

![Antitox Code (formerly Intelli AI) APK downloads by version](docs/readme/downloads.svg)

</div>

The total includes all release files. The bars count APK downloads across all builds of each version (ARM64, Ubuntu Chroot and x86_64), including updates and repeat downloads.

<br>

## Watch the promo

<div align="center">

<a href="https://youtu.be/Wo-0vRtxyv0">
  <img src="docs/readme/promo-youtube-thumb.jpg" alt="Watch the AntiTox Code (Intelli) promo on YouTube (1:00)" width="720">
</a>

<p><strong><a href="https://youtu.be/Wo-0vRtxyv0">▶ Watch the AntiTox Code promo on YouTube</a></strong><br>
<sub>See AntiTox Code (formerly Intelli) running on a phone — agents, editor, terminal and download.</sub></p>

</div>

<br>

## Capabilities

AntiTox Code *(formerly Intelli)* unites a native **Jetpack Compose UI** with a real **Linux environment** and **five coding agents** you already use. Everything runs on the phone — or, when you want more power, on your PC or your own server, with the phone as the screen.

### Agents

| Agent | In short |
| :--- | :--- |
| [**Antigravity**](user_docs/03-agents-and-models.md) | Google's official `agy` CLI on your Google plan: live quota, security presets and cloud agents. |
| [**Claude Code**](user_docs/03-agents-and-models.md) | Anthropic's official `claude` CLI: your Claude plan or Console account, or OpenRouter, Kimi, DeepSeek and GLM with your own key. |
| [**OpenCode**](user_docs/03-agents-and-models.md) | The open-source agent: 200+ providers, local models with Ollama or LM Studio, and free models with no account. |
| [**Codex**](user_docs/03-agents-and-models.md) | OpenAI's official `codex` CLI with your ChatGPT account: plan mode, `/review`, subagents and queued messages. |
| [**DeepSeek Harness**](user_docs/03-agents-and-models.md) | DeepSeek's `dsh`: 24 built-in providers or your own OpenAI, Anthropic or Gemini endpoint. In the normal (arm64) app for now. |

Plus any **ACP agent** you add in **Settings → Agents** (each agent stays off until you turn it on).

### Chat and voice

- [**Chat**](user_docs/02-chat-and-ai-conversations.md): streaming replies, collapsible thinking with text selection, tool cards, diffs, `/btw` side questions, approvals, custom folders, offline queue and slash commands.
- [**Edith**](user_docs/11-edith-voice-assistant.md): use the whole app hands-free by voice and hand over long tasks, even with the screen off ([docs/edith.md](docs/edith.md)).
- [**Teams**](user_docs/03-agents-and-models.md): AI members you work with like colleagues, each with a role, a memory and their own agent.
- **Global context and agent memory**: standing instructions and shared memory across every agent.

### Build on the phone

- [**Linux terminal**](user_docs/05-terminal-and-shell.md): Termux packages with `pkg`/`apt`, Python, Node.js, Git and Go. No root and no proot.
- [**Code editor and Git**](user_docs/04-projects-and-ide.md): multi-tab touch-friendly editor, diffs, commit, pull and push, plus [GitHub](user_docs/08-github-integration.md) sign-in.
- [**Browser**](user_docs/06-browser-and-web-preview.md): preview local dev servers, let the agent drive tabs/pages via MCP, or connect Playwright/Puppeteer.
- [**Build Android apps**](user_docs/17-android-development.md): Kotlin / Jetpack Compose, Flutter and React Native builds on the phone (arm64).
- [**Ubuntu chroot**](docs/chroot.md): on rooted phones, a real Ubuntu with `apt`, `glibc` and `sudo` at full speed.
- **Linux desktop**: XFCE or LXQt and Linux GUI apps through Termux:X11.
- **Checkpoints**: hidden snapshots before messages so you can undo what an agent changed.

### Tools for your agents

- [**Built-in MCP servers**](user_docs/09-mcp-servers-and-tools.md): one-tap presets for Browser, Terminal, Android, Notes, Edith, Theme, Plugins, Stitch and REA.
- [**Plugins and skills**](user_docs/10-plugins-and-skills.md): extend agents from a ZIP or GitHub repository ([Plugin SDK](extension_docs/README.md)).
- [**Mini apps**](user_docs/18-mini-apps.md): small apps built by an agent or installed from the store, running like native Android apps.
- [**Reverse engineering (REA)**](user_docs/16-reverse-engineering-rea.md): unpack and inspect APKs, Flutter, React Native and native code.
- **Android automation**: agents tap, type and read the phone, or use apps on a hidden virtual screen (beta).
- **Network Interceptor**: inspect, edit and replay app traffic, and let agents read it.
- [**SOCA (Open Computer Agent)**](https://github.com/spidertox/SOCA): std-only Rust + KSHANA computer-use runtime & policy engine targeting AntiTox Code's `/android` and `/browser` MCP bridge (in-app UI integration planned after the next stable release).

### Your phone, your way

- [**Files, notes & PDF reader**](user_docs/07-files-and-notes.md): share to chat, voice notes with background recording, PDF preview/region crop, and notes/to-dos.
- **Connect to PC and [Server mode](#server-mode)**: pair with [AntiTox Code for VS Code](https://github.com/Spidertox-Labs/Antitox-vscode-extension) ([VS Code Marketplace](https://marketplace.visualstudio.com/items?itemName=spidertox.antitox-vscode-extension)) or run the bridge on your own VPS.
- **Themes, pets & widgets**: light/dark/custom themes, floating pets, quick-action widgets, chat presets and **Private Space** kept out of agents' reach.

<br>

## Screenshots

> Fresh **AntiTox Code** screenshots will be added here soon.

<!-- SCREENSHOT-SLOT: replace these placeholders with real AntiTox Code phone screenshots -->
<!--
| Chat & Thinking | Agents & Quota | Code Editor | Linux Terminal |
| :---: | :---: | :---: | :---: |
| ![Chat](docs/readme/screens/antitox-chat.webp) | ![Agents](docs/readme/screens/antitox-agents.webp) | ![Editor](docs/readme/screens/antitox-editor.webp) | ![Terminal](docs/readme/screens/antitox-terminal.webp) |

| Browser & MCP | Settings & Themes | PDF & Share | Edith Voice |
| :---: | :---: | :---: | :---: |
| ![Browser](docs/readme/screens/antitox-browser.webp) | ![Settings](docs/readme/screens/antitox-settings.webp) | ![PDF](docs/readme/screens/antitox-pdf.webp) | ![Edith](docs/readme/screens/antitox-edith.webp) |
-->

<br>

## Inside the Pocket Lab

<table>
  <tr>
    <td width="50%" align="center"><img src="docs/readme/banners/4-agents.svg" alt="Intelli AI with four coding agents: Claude Code, OpenCode, Codex and ACP Agents" width="100%"></td>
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

## Quickstart

Get up and running in three steps:

### 1. Download and Install

Download the latest APK from [GitHub Releases](https://github.com/Spidertox-Labs/Antitox-Code/releases). Coming from the old `com.termux` build? See [Migrating from the Old Build](#migrating-from-the-old-build). For full setup steps, see the [Getting Started guide](user_docs/01-getting-started-and-onboarding.md) and [Website docs](https://antitox-code.pages.dev/guide).

**Termux inside, not a Termux fork.** The app is written from scratch and uses Termux's terminal libraries, bootstrap and packages. It installs as `ai.intelli` next to the Termux app, and rewrites each package for its own path instead of using proot, so everything runs at full speed.

**How it works:** the app talks to a local Go server ([`agy_ide_bridge`](agy_ide_bridge/)), which starts the agents and relays their work — see [Architecture](#architecture).

<details>
<summary><b>"App not installed" / "package appears to be invalid"?</b></summary>

- Download the APK again and wait for the download to finish completely — a partial file fails to install.
- Take the normal APK, not the `x86_64` or `chroot` variant, unless you know you need one of those.
- If an older AntiTox Code / Intelli build signed with a different key is installed, uninstall it first; Android refuses to update an app signed by a different key.

</details>

### 2. Pick an Agent

On first launch, turn on the agents you want in **Settings → Agents** and sign in with each tool's own login:

| Agent | What runs | Sign-in |
| :--- | :--- | :--- |
| **Antigravity** | Google's official `agy` CLI, installed with Google's own installer | Google account |
| **Claude Code** | Anthropic's official `claude` CLI, one process per chat over stream-json | Claude subscription or Anthropic Console |
| **OpenCode** | The open-source agent, through the bridge, with its own providers | API key, device-code sign-in, or free models |
| **Codex** | OpenAI's official `codex` CLI over its `app-server` protocol | ChatGPT account |
| **DeepSeek Harness** | DeepSeek's `dsh` (24 built-in providers or custom OpenAI/Anthropic/Gemini endpoints, arm64) | Provider API key |

AntiTox Code does not include these tools — you install each one from its official source, and your use is covered by that provider's own terms, the same as in a terminal.

### 3. Describe the App

Open a project, describe what you want, and watch every diff as AntiTox Code writes, runs and fixes it. Switch model, effort and permission mode mid-chat; attach images and files; fork, export or share chats; and give every chat standing instructions with **Global context**.

<br>

## More Inside

<details>
<summary><b>Built-in MCP servers</b> — one-tap presets in Settings → MCP Servers, for every agent</summary>

| MCP | What the agent can do |
| :--- | :--- |
| **Browser** | Open, switch and close tabs, click and type on pages, run JavaScript, inspect the DOM, read console logs, take screenshots, upload files, download URLs and control media. |
| **Terminal** | Create terminal sessions, send commands, read output, kill processes, and change the terminal's theme and font. |
| **Android** | Read the screen's UI tree, tap, swipe, scroll, type, press keys, take screenshots, launch and list apps, open intents, and (with ADB) install, uninstall or force-stop apps and run `adb shell`. |
| **Notes & To-dos** | List, read, create, edit and delete your notes and to-do items. |
| **Custom Plugin** | Use the tools of any installed Intelli plugin. |
| **Plugin Developer** | Create, install, test and debug Intelli plugins from the chat. |
| **Edith** | Control the app for the Edith voice mode: speak and ask, run and watch tasks, chats, models, settings, approvals, the IDE and more ([docs/edith.md](docs/edith.md)). |
| **Theme** | List, switch, create, edit, import and export the app's color themes. |
| **Stitch** | Google Stitch UI design, with your own API key. |
| **REA** | Reverse engineering: analyze APKs, Flutter, React Native and native code. Set it up first in **Settings → REA**. |

</details>

<details>
<summary><b>Reverse engineering (REA)</b></summary>

- **Settings → REA** installs [REA](https://github.com/morluto/rea) in an Ubuntu environment inside the app, then any agent can use it through the REA MCP preset.
- The agent can unpack and decompile APKs, and dig into Flutter, React Native and native libraries.
- Two modes: **on demand** (recommended: the agent gets 4 small tools and looks up only the REA tools it needs) or **direct** (every tool listed up front).

</details>

<details>
<summary><b>Custom Intelli plugins</b></summary>

- Plugins are small packages with a `manifest.json` and a JavaScript worker that add MCP tools, and can include Markdown **skills** that teach the agent how to use them.
- They run in the app's own extension host, which implements a large part of the Chrome extension API (`tabs`, `scripting`, `storage`, `debugger` and more), so many Chrome extension workers can be ported.
- Install from a ZIP or a plugin repository on GitHub; enable, disable, reload and update without restarting the app.
- Full SDK, API reference and an example: [extension_docs/](extension_docs/README.md).

</details>

<details>
<summary><b>Ubuntu chroot (rooted phones)</b></summary>

On a rooted phone (Magisk, KernelSU or APatch), the agents and terminal can run in a **real Ubuntu** instead of the built-in environment: `apt`, `glibc` and `sudo`, at full speed, with no proot. Switch any time between **Intelli**, **Ubuntu chroot** and **your server** in **Settings → Where agents run**. Root inside the chroot is root of the phone, so read the risks first. Full guide: **[docs/chroot.md](docs/chroot.md)**.

</details>

<details>
<summary><b>Termux compatibility, X11 desktop and companion apps</b></summary>

Packages, `apt`/`pkg`, the shell and almost everything else work as in Termux, and the common Termux:API commands (`termux-toast`, `termux-clipboard-get`, `termux-notification`, `termux-battery-status`, and more) are built in. For advanced hardware APIs, install Intelli's signed companion app: **[Intelli Termux:API Companion](https://github.com/Spidertox-Labs/Termux-api/releases)** — it must be Intelli's build for `ai.intelli`, because it shares Intelli's Linux user (`sharedUserId ai.intelli`).

Intelli can also run a Linux desktop (XFCE or LXQt) through its own build of Termux:X11: **Settings → Termux Support → X11 Desktop**, or by hand from the [Intelli Termux:X11 releases](https://github.com/Spidertox-Labs/Termux-x12/releases/latest).

**How it works without being `com.termux`:** Termux packages are compiled for the fixed path `/data/data/com.termux/files/usr`. Instead of faking that path with proot (which slows down every program), Intelli rewrites `com.termux` to `ai.intelli` in each package as it installs — both names are 10 characters, so binaries keep their layout and everything runs at full native speed from the official Termux repositories.

**This is not a Termux fork.** The app was written from scratch; it uses only Termux's open-source terminal-emulator and terminal-view libraries, plus the Termux bootstrap and package repositories for the Linux environment. The UI, agent integrations, Go bridge, MCP servers and plugin system are Intelli's own code.

</details>

<details>
<summary><b>Notes, languages, backups and updates</b></summary>

- Notes and to-do lists inside the app and in the floating bubble; agents can read and update them through the Notes MCP.
- Every text in the app can be translated. The app ships only English; other languages are community-made and downloaded in **Settings → Language → Get more languages** from [Antitox Languages](https://github.com/Spidertox-Labs/Antitox-languages).
- Back up and restore the Linux rootfs, projects and chat history to phone storage, with an optional uninstall shield and a guard against **Clear data**.
- In-app update checks, APK updates, and diagnostics: a network inspector, live stream counts and daemon logs.

</details>

<br>

## Architecture

```
┌──────────────────────────────────────────────────────────────────────────┐
│                      AntiTox Code (Intelli) app                          │
│         Compose UI · terminal · editor · browser · MCPs · Edith         │
└───────────────────────┬─────────────────────────────────┬────────────────┘
                        │ HTTP / WebSocket                │ HTTP / WS
                        │ localhost:1234                  │ localhost:1235
┌───────────────────────┴────────────────────────┐   ┌────┴────────────────┐
│              agy_ide_bridge (Go)               │   │   Antigravity hub   │
│      Git · files · plugins · agent relays      ├──►│      agy --hub      │
│       starts and supervises every agent        │   │  (Google's agy CLI) │
└───────┬──────────────────┬──────────────────┬──┘   └─────────────────────┘
        │ stream-json      │ HTTP + SSE       │ JSON-RPC (stdio)
        │                  │                  │
┌───────┴────────┐ ┌───────┴────────┐ ┌───────┴────────┐
│  Claude Code   │ │    OpenCode    │ │     Codex      │
│  one process   │ │   one shared   │ │   one shared   │
│    per chat    │ │ opencode serve │ │codex app-server│
└────────────────┘ └────────────────┘ └────────────────┘
```

<br>

## Server Mode

By default everything runs on the phone. In **Server mode** the heavy part — the IDE bridge, the agents, your projects, git and the shell — moves to a Linux server you own (a VPS, a home server, a spare PC), and the phone is only the screen. It is **not a separate APK**: open **Settings → Where agents run** and pick **SSH tunnel** (recommended: nothing but SSH is open to the internet) or **Server** (domain with TLS, full speed, access from other devices).

> [!CAUTION]
> **A server on the internet is a target, and nothing here is guaranteed to be secure.** The bridge gives whoever controls it the power of the server user. This software is young and has **not been independently audited**. Use a dedicated VPS and an unprivileged user, prefer the SSH tunnel, and test your protections yourself.

The full step-by-step guide — both connection modes compared, ready-to-paste nginx, Caddy and Apache configurations, updating and debugging — is here: **[docs/remote-server.md](docs/remote-server.md)**.

<br>

## Migrating from the Old Build

Android treats `ai.intelli` as a different app from the old `com.termux` build, so your files do not move over by themselves:

1. In the old app, open **Settings → Backups & Restore → Back up environment**. Tick *Include SSH keys and sign-ins* to keep your logins (never share that file with anyone). The backup is saved to `Download/Intelli/backups`.
2. Install `ai.intelli` from [Releases](https://github.com/Spidertox-Labs/Antitox-Code/releases) (v2.0.0 or newer). On its setup screen, choose **From a ZIP file** and pick that backup — every `com.termux` path is rewritten for `ai.intelli` while it restores.
3. Once everything works, uninstall the old app, and delete the backup if it has your sign-ins.

The new app is brand new: a few packages, the Linux desktop (X11) and some `termux-*` commands are still being tested. If something breaks, please [open an issue](https://github.com/Spidertox-Labs/Antitox-Code/issues).

<br>

## Building from Source

**Requirements:** JDK 17+, Android SDK (API 35, Build Tools 35+) and Go 1.23+ for the bridge.

```bash
git clone https://github.com/Spidertox-Labs/Antitox-Code.git
cd AntiTox-Code

# Build the termux variant
./gradlew assembleTermuxDebug

# Or build every variant
./scripts/build_all_apks.sh
```

APKs are written to `app/build/outputs/apk/<variant>/<buildType>/` and `build/outputs/apk_all/`.

<details>
<summary><b>Project structure</b></summary>

```text
intelli/
├── app/src/main/
│   ├── java/ai/intelli/
│   │   ├── data/          # Agent backends (agy, claude, opencode, codex), terminal, ADB, automation, notes, updater
│   │   ├── domain/        # Chat models and parsing
│   │   └── ui/            # Compose screens: chat, IDE, browser, notes, settings
│   ├── java/com/termux/   # Termux terminal-view widget
│   ├── java/ai/intelli/app/  # entry points the Termux tools call (termux-open, termux-wake-lock, …)
│   └── assets/browser-runtime/  # Extension host and Chrome API for plugins
├── agy_ide_bridge/        # Go bridge: agy hub, Claude Code relay, Git, plugins
├── extensions/            # Bundled plugins
├── extension_docs/        # Plugin SDK documentation and examples
├── scripts/               # Build, backup and restore scripts
└── version.json           # Version and changelog used by the in-app updater
```

</details>

<br>

## The SpiderTox Family

AntiTox Code *(formerly Intelli)* comes in parts that link to each other:

| Project | What it is | Repository |
| :--- | :--- | :--- |
| **AntiTox Code** *(formerly Intelli)* | The coding agents, a Linux terminal, an editor and a browser on your phone. With **Connect to PC** it also uses the agents of a PC that runs AntiTox Code for VS Code. | [Spidertox-Labs/Antitox-Code](https://github.com/Spidertox-Labs/Antitox-Code) |
| **AntiTox Code for VS Code** | The same agents and chat in a VS Code sidebar. Its **Connect phone** lets the app on your phone use them. | [Spidertox-Labs/Antitox-vscode-extension](https://github.com/Spidertox-Labs/Antitox-vscode-extension) · install: [VS Code Marketplace](https://marketplace.visualstudio.com/items?itemName=spidertox.antitox-vscode-extension), [Open VSX](https://open-vsx.org/extension/spidertox/antitox-vscode-extension) |
| **Antitox Browser Bridge** (Chrome extension) | Lets agents in AntiTox Code for VS Code use your real Chrome. Not needed by the Android app, which has its own browser. | [Spidertox-Labs/Antitox-browser-extension](https://github.com/Spidertox-Labs/Antitox-browser-extension) · not in the Chrome Web Store yet: installed with *Load unpacked* from AntiTox Code for VS Code |
| **Antitox Languages** | The app's translations, made by the people who use it and downloaded from **Settings → Language → Get more languages** (the app ships only English). | [Spidertox-Labs/Antitox-languages](https://github.com/Spidertox-Labs/Antitox-languages) |
| **Antitox mini apps** | The official mini apps (Habits, Pocket Notes, Sky, Gallery, Focus, Dev Toolbox, Explorer, Showcase), installed from **Mini Apps → Get apps**, plus the guide to building and publishing your own. These are for showcase only, not for use, and will be removed in future. | [Spidertox-Labs/Antitox-mini-apps](https://github.com/Spidertox-Labs/Antitox-mini-apps) |
| **SOCA** | SpiderTox Labs Open Computer Agent: std-only Rust + KSHANA computer-use runtime, policy engine, and localhost HTTPS model proxy for Android. | [spidertox/SOCA](https://github.com/spidertox/SOCA) |

**Other similar apps:** AntiTox Code not the right fit? [**Mobile Harness**](https://github.com/techjarves/Mobile-Harness) runs Claude Code, DeepSeek and Antigravity agents in an Ubuntu (PRoot) workspace, and [**AndroidHarness**](https://github.com/Sanuu7/AndroidHarness) is a native app with its own coding agent, free built-in models and offline models.

<br>

## Community

Issues, ideas and pull requests are welcome. **Translations** go to [Antitox Languages](https://github.com/Spidertox-Labs/Antitox-languages). For help or bug reports, open a thread in [GitHub Issues](https://github.com/Spidertox-Labs/Antitox-Code/issues), join the [Discord](https://discord.gg/TvtxRqtPv), or hear about new releases first on [Telegram](https://t.me/spidertoxlabs).

**Docs and guides:** the user guide lives on the [website](https://antitox-code.pages.dev/) — how to install and set up AntiTox Code (formerly Intelli), every screen and setting, the agents, MCP, plugins, mini apps, how-to guides and troubleshooting. Its source is [Spidertox-Labs/Antitox-Code-website](https://github.com/Spidertox-Labs/Antitox-Code-website), and every docs page has an **Edit this page on GitHub** link. There is also a [promo page](https://antitox-code.pages.dev/promo), a [Dev.to story](https://dev.to/spidertox/how-i-built-a-mobile-workspace-to-run-claude-code-and-ai-agents-on-android-4p14) about building Intelli / AntiTox Code, the [Plugin SDK](extension_docs/README.md) and the [User Guide](user_docs/README.md).

<details>
<summary><b>Analytics</b></summary>

Official release builds of AntiTox Code *(formerly Intelli)* use [PostHog](https://posthog.com) (US Cloud) for anonymous product analytics, feature flags, scrubbed error tracking, and masked mobile session replay. It uses an anonymous deterministic install UUID (never your raw Android ID, account email, or name) and strips API keys, tokens, URL query parameters, IP addresses, and local file paths before upload.

Session Replay masks all text inputs, images, Private Space (`FLAG_SECURE`), credentials/SSH forms, chat messages/composers, and terminal views by default, with Logcat capture disabled (`captureLogcat = false`). Debug builds without an explicit developer token and unofficial/repacked builds do not send telemetry. You can opt out anytime in **Settings → About → Telemetry & Crash Diagnostics**; see the [Privacy Policy](https://antitox-code.pages.dev/privacy#telemetry) for details.

</details>

<details>
<summary><b>Disclaimer</b></summary>

AntiTox Code *(formerly Intelli)* is an independent project. It is not affiliated with, endorsed by or sponsored by Google, Anthropic, OpenAI, OpenCode or any other AI provider. Antigravity, Claude, Claude Code, Codex and other product names are trademarks of their owners and are used here only to say which tools the app works with.

AntiTox Code does not include these tools. You install each one from its official source and sign in with that tool's own login, and the app gives you an interface on top of it. Your use of each tool and account is covered by that provider's own terms, the same as when you use the tool from a terminal.

AntiTox Code is free software, provided as is, without warranty, as described in the [license](LICENSE).

</details>

<br>

---

<div align="center">

**AntiTox Code** *(formerly Intelli AI)* — spun by [SpiderTox Labs](https://spidertox-labs.pages.dev/)

*Code anywhere. Even on a phone.*

</div>

## License

Copyright (C) 2026–2027 [SpiderTox Labs](https://spidertox-labs.pages.dev/) ([GitHub](https://github.com/Spidertox-Labs/spidertox-labs)) · spidertox. Licensed under the [GNU General Public License v3.0](LICENSE) or any later version.
