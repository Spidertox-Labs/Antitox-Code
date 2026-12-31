#!/usr/bin/env python3
"""Generate self-hosted, GitHub-safe cyber-HUD SVG assets for README.md:
- docs/readme/hud-pills.svg (5-pod telemetry KPI strip under the hero)
- docs/readme/dividers/div-*.svg (chamfered section headers)
"""
import os

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT_DIR = os.path.join(ROOT, "docs/readme")
DIV_DIR = os.path.join(OUT_DIR, "dividers")


def chamfer(x, y, w, h, c=10, corners="tr,bl"):
    cs = set(corners.split(","))
    tl = c if "tl" in cs else 0
    tr = c if "tr" in cs else 0
    br = c if "br" in cs else 0
    bl = c if "bl" in cs else 0
    pts = [f"M{x + tl:.1f},{y:.1f}", f"L{x + w - tr:.1f},{y:.1f}"]
    if tr:
        pts.append(f"L{x + w:.1f},{y + tr:.1f}")
    pts.append(f"L{x + w:.1f},{y + h - br:.1f}")
    if br:
        pts.append(f"L{x + w - br:.1f},{y + h:.1f}")
    pts.append(f"L{x + bl:.1f},{y + h:.1f}")
    if bl:
        pts.append(f"L{x:.1f},{y + h - bl:.1f}")
    pts.append(f"L{x:.1f},{y + tl:.1f}")
    return " ".join(pts) + " Z"


def make_hud_pills():
    width, height = 1000, 92
    pods = [
        ("AI AGENTS", "5 BUILT-IN", "agy · claude · codex · dsh +more", "#22D3EE", "#083344"),
        ("ENVIRONMENT", "NATIVE LINUX", "No root · No proot · pkg/apt", "#B6FF3B", "#1A2E05"),
        ("AUTOMATION", "10 MCP SERVERS", "Browser · Android · Edith · REA", "#C084FC", "#2E1065"),
        ("LANGUAGES", "20 PACKS", "EN + ta/te/ru 97% &amp; more", "#38BDF8", "#0C2D48"),
        ("PACKAGE ID", "ai.intelli", "GPLv3 · Open Source · v2.0.18", "#A78BFA", "#1E1B4B"),
    ]
    gap = 10
    pad_x = 8
    pw = (width - pad_x * 2 - gap * (len(pods) - 1)) / len(pods)

    parts = [
        f'<svg xmlns="http://www.w3.org/2000/svg" width="{width}" height="{height}" '
        f'viewBox="0 0 {width} {height}" role="img" '
        'aria-label="AntiTox Code highlights: 5 built-in AI agents, native Linux, 10 MCP servers, 20 language packs, open source GPLv3 v2.0.18">',
        '<defs>',
        '  <linearGradient id="bg" x1="0" y1="0" x2="0" y2="1">'
        '<stop offset="0%" stop-color="#0B1024"/><stop offset="100%" stop-color="#060914"/></linearGradient>',
        '  <linearGradient id="rail" x1="0" y1="0" x2="1" y2="0">'
        '<stop offset="0%" stop-color="#22D3EE"/><stop offset="50%" stop-color="#A855F7"/><stop offset="100%" stop-color="#B6FF3B"/></linearGradient>',
        '</defs>',
        '<style>'
        '.m{font-family:"JetBrains Mono","SFMono-Regular",ui-monospace,Menlo,Consolas,monospace}'
        '.s{font-family:Inter,"Segoe UI",ui-sans-serif,system-ui,-apple-system,sans-serif}'
        '.k{font-size:8.4px;font-weight:700;letter-spacing:1.3px;fill:#8EA0BF}'
        '.v{font-size:15px;font-weight:800;letter-spacing:-0.2px}'
        '.d{font-size:8.1px;font-weight:500;fill:#7C8AA8}'
        '</style>',
    ]

    for i, (label, val, desc, accent, tint) in enumerate(pods):
        x = pad_x + i * (pw + gap)
        p = chamfer(x, 8, pw, 76, c=10, corners="tr,bl")
        parts += [
            f'<path d="{p}" fill="url(#bg)" stroke="{accent}" stroke-opacity="0.55" stroke-width="1.1"/>',
            f'<line x1="{x + 12:.1f}" y1="8" x2="{x + pw - 16:.1f}" y2="8" stroke="{accent}" stroke-width="2.2"/>',
            f'<circle cx="{x + 17:.1f}" cy="26" r="4" fill="{tint}" stroke="{accent}" stroke-width="1"/>',
            f'<circle cx="{x + 17:.1f}" cy="26" r="1.6" fill="{accent}"/>',
            f'<text x="{x + 27:.1f}" y="29" class="m k">{label}</text>',
            f'<text x="{x + 14:.1f}" y="53" class="s v" fill="#F8FAFC">{val}</text>',
            f'<text x="{x + 14:.1f}" y="70" class="m d">{desc}</text>',
        ]

    parts.append(f'<rect x="{pad_x}" y="89" width="{width - pad_x * 2}" height="1.5" fill="url(#rail)" opacity="0.5"/>')
    parts.append('</svg>')
    return "\n".join(parts) + "\n"


def make_divider(index, title, subtitle, accent_left="#22D3EE", accent_right="#B6FF3B"):
    width, height = 1000, 56
    badge_w = 56
    outer = chamfer(1, 5, width - 2, 46, c=12, corners="tr,bl")
    tag_poly = chamfer(10, 12, badge_w, 32, c=7, corners="tr,bl")
    return f"""<svg xmlns="http://www.w3.org/2000/svg" width="{width}" height="{height}" viewBox="0 0 {width} {height}" role="img" aria-label="{title} — {subtitle}">
<defs>
  <linearGradient id="dBg" x1="0" y1="0" x2="1" y2="0">
    <stop offset="0%" stop-color="#070B1A"/>
    <stop offset="55%" stop-color="#0B0E20"/>
    <stop offset="100%" stop-color="#080614"/>
  </linearGradient>
  <linearGradient id="dLine" x1="0" y1="0" x2="1" y2="0">
    <stop offset="0%" stop-color="{accent_left}"/>
    <stop offset="55%" stop-color="#8B5CF6"/>
    <stop offset="100%" stop-color="{accent_right}"/>
  </linearGradient>
  <pattern id="dScan" width="4" height="4" patternUnits="userSpaceOnUse">
    <line x1="0" y1="0" x2="4" y2="0" stroke="#94A3B8" stroke-width="0.6" stroke-opacity="0.06"/>
  </pattern>
</defs>
<style>
  .m{{font-family:"JetBrains Mono","SFMono-Regular",ui-monospace,Menlo,Consolas,monospace}}
  .s{{font-family:Inter,"Segoe UI",ui-sans-serif,system-ui,-apple-system,sans-serif}}
</style>
<path d="{outer}" fill="url(#dBg)" stroke="url(#dLine)" stroke-opacity="0.58" stroke-width="1.2"/>
<path d="{outer}" fill="url(#dScan)"/>
<path d="{tag_poly}" fill="#0F172A" stroke="{accent_left}" stroke-opacity="0.85" stroke-width="1"/>
<text x="{10 + badge_w / 2:.1f}" y="32.5" text-anchor="middle" class="m" font-size="13" font-weight="800" fill="{accent_left}" letter-spacing="1.2">{index}</text>
<text x="80" y="29" class="s" font-size="16" font-weight="800" fill="#F8FAFC" letter-spacing="0.8">{title}</text>
<text x="80" y="43" class="m" font-size="8.6" font-weight="600" fill="#7C8AA8" letter-spacing="1.3">{subtitle}</text>
<line x1="560" y1="28" x2="950" y2="28" stroke="url(#dLine)" stroke-opacity="0.45" stroke-width="1.2" stroke-dasharray="4 5"/>
<circle cx="964" cy="28" r="4.5" fill="{accent_right}" fill-opacity="0.22"/>
<circle cx="964" cy="28" r="2.2" fill="{accent_right}"/>
<path d="M1,4 L1,18" fill="none" stroke="{accent_left}" stroke-width="2.4"/>
<path d="M{width - 1},{height - 18} L{width - 1},{height - 4}" fill="none" stroke="{accent_right}" stroke-width="2.4"/>
</svg>
"""


def main():
    os.makedirs(DIV_DIR, exist_ok=True)
    pills_path = os.path.join(OUT_DIR, "hud-pills.svg")
    with open(pills_path, "w", encoding="utf-8") as f:
        f.write(make_hud_pills())
    print("Wrote", pills_path)

    dividers = [
        ("div-download.svg", "01", "DOWNLOAD &amp; TELEMETRY", "STABLE V2.0.18 // DUAL APK + LIVE GITHUB STATS", "#B6FF3B", "#22D3EE"),
        ("div-showcase.svg", "02", "PROMO &amp; POCKET LAB", "OFFICIAL 1:00 VIDEO // REAL APP CAPABILITIES", "#22D3EE", "#C084FC"),
        ("div-capabilities.svg", "03", "CAPABILITIES &amp; AGENTS", "5 CODING AGENTS // NATIVE LINUX // 10 MCPS // SOCA", "#A855F7", "#22D3EE"),
        ("div-quickstart.svg", "04", "QUICKSTART &amp; MORE INSIDE", "3-STEP SETUP // PLUGINS // CHROOT // TERMUX API", "#38BDF8", "#B6FF3B"),
        ("div-architecture.svg", "05", "ARCHITECTURE &amp; SERVER MODE", "COMPOSE UI // GO BRIDGE // LOCAL + REMOTE VPS", "#22D3EE", "#A855F7"),
        ("div-ecosystem.svg", "06", "SPIDERTOX LABS ECOSYSTEM", "COMPANION APPS // COMMUNITY // OPEN SOURCE GPLV3", "#B6FF3B", "#A855F7"),
    ]
    for fname, idx, title, sub, al, ar in dividers:
        p = os.path.join(DIV_DIR, fname)
        with open(p, "w", encoding="utf-8") as f:
            f.write(make_divider(idx, title, sub, al, ar))
        print("Wrote", p)


if __name__ == "__main__":
    main()
