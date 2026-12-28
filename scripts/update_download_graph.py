#!/usr/bin/env python3
"""Regenerate docs/readme/downloads.svg and the README download total.

Counts come from the GitHub Releases API. The total includes every
release asset; each bar counts APK downloads across all builds
(stable + beta, all variants) of one version.
"""
import datetime as dt
import json
import math
import os
import re
import urllib.request
from collections import OrderedDict

REPO = os.environ.get("GITHUB_REPOSITORY", "Spidertox-Labs/Antitox-Code")
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))


def fetch_releases():
    releases, page = [], 1
    while True:
        req = urllib.request.Request(
            f"https://api.github.com/repos/{REPO}/releases?per_page=100&page={page}",
            headers={
                "Accept": "application/vnd.github+json",
                "User-Agent": "Antitox-Code-Download-Graph/2.0",
                **({"Authorization": f"Bearer {os.environ['GITHUB_TOKEN']}"}
                   if os.environ.get("GITHUB_TOKEN") else {}),
            },
        )
        batch = json.load(urllib.request.urlopen(req))
        releases += batch
        if len(batch) < 100:
            return releases
        page += 1


def version_key(tag):
    m = re.match(r"v(\d+)\.(\d+)\.(\d+)", tag)
    return tuple(int(x) for x in m.groups()) if m else None


def collect(releases):
    total, per_version, has_stable = 0, {}, {}
    for rel in releases:
        tag = rel["tag_name"]
        key = version_key(tag)
        is_pre = bool(rel.get("prerelease"))
        if key and not is_pre:
            has_stable[key] = True
        for asset in rel.get("assets", []):
            count = int(asset.get("download_count") or 0)
            total += count
            if key and asset.get("name", "").lower().endswith(".apk"):
                per_version[key] = per_version.get(key, 0) + count
    ordered = OrderedDict(sorted(per_version.items()))
    beta_only = {k for k in ordered if not has_stable.get(k, False)}
    return total, ordered, beta_only


def _nice_ceiling(value):
    if value <= 20:
        return 20
    if value <= 50:
        return int(math.ceil(value / 10) * 10)
    if value <= 200:
        return int(math.ceil(value / 40) * 40)
    step = 10 ** (len(str(value)) - 2) * 5
    return int(math.ceil(value / step) * step)


def _bar_path(x, y, w, h, r=6):
    r = min(r, w / 2, h)
    bottom = y + h
    return (
        f"M{x:.1f},{bottom:.1f} L{x:.1f},{y + r:.1f} "
        f"Q{x:.1f},{y:.1f} {x + r:.1f},{y:.1f} "
        f"L{x + w - r:.1f},{y:.1f} "
        f"Q{x + w:.1f},{y:.1f} {x + w:.1f},{y + r:.1f} "
        f"L{x + w:.1f},{bottom:.1f} Z"
    )


def _smooth_path(pts):
    if len(pts) < 2:
        return ""
    d = [f"M{pts[0][0]:.1f},{pts[0][1]:.1f}"]
    for i in range(1, len(pts)):
        x0, y0 = pts[i - 1]
        x1, y1 = pts[i]
        cx = (x0 + x1) / 2
        d.append(f"C{cx:.1f},{y0:.1f} {cx:.1f},{y1:.1f} {x1:.1f},{y1:.1f}")
    return " ".join(d)


def svg(total, per_version, beta_only=None):
    beta_only = beta_only or set()
    items = list(per_version.items())
    if not items:
        items = [((0, 0, 0), 0)]
    apk_total = sum(v for _, v in items)
    peak_key, peak_val = max(items, key=lambda kv: kv[1])
    latest_key, latest_val = items[-1]
    ceil_val = _nice_ceiling(peak_val or 1)
    updated = dt.datetime.now(dt.timezone.utc).strftime("%Y-%m-%d")

    left, right, top, chart_h = 56, 28, 134, 174
    bw, gap = 44, 14
    plot_w = len(items) * bw + (len(items) - 1) * gap
    width = max(940, left + right + plot_w)
    # Center plot horizontally if min width kicked in
    extra = width - (left + right + plot_w)
    plot_left = left + extra / 2
    base_y = top + chart_h
    height = 398

    def fmt_ver(k):
        return f"{k[0]}.{k[1]}.{k[2]}"

    latest_is_beta = latest_key in beta_only
    latest_color = "#7DD3FC" if latest_is_beta else "#C4B5FD"
    latest_label = "LATEST BETA" if latest_is_beta else "LATEST STABLE"

    # KPI card positions anchored from right edge
    card_h, card_y = 56, 26
    c3_w, c2_w, c1_w, c_gap = 132, 144, 122, 10
    c3_x = width - right - c3_w
    c2_x = c3_x - c_gap - c2_w
    c1_x = c2_x - c_gap - c1_w

    # Bar geometry + trend points
    bars = []
    trend_pts = []
    for i, (key, value) in enumerate(items):
        x = plot_left + i * (bw + gap)
        h = max(4.0, chart_h * value / ceil_val)
        y = base_y - h
        cx = x + bw / 2
        bars.append((key, value, x, y, h, cx))
        trend_pts.append((cx, y))

    trend_line = _smooth_path(trend_pts)
    area_line = (
        f"M{trend_pts[0][0]:.1f},{base_y:.1f} "
        f"L{trend_pts[0][0]:.1f},{trend_pts[0][1]:.1f} "
        + trend_line.split(" ", 1)[1]
        + f" L{trend_pts[-1][0]:.1f},{base_y:.1f} Z"
    ) if len(trend_pts) >= 2 else ""

    parts = [
        f'<svg xmlns="http://www.w3.org/2000/svg" width="{width}" height="{height}" '
        f'viewBox="0 0 {width} {height}" role="img" '
        f'aria-label="Antitox Code APK downloads by version, {total:,} total downloads, {apk_total:,} APK downloads">',
        '<defs>',
        '  <clipPath id="cardClip">'
        f'<rect width="{width}" height="{height}" rx="18"/></clipPath>',
        '  <linearGradient id="accentTop" x1="0" y1="0" x2="1" y2="0">'
        '<stop offset="0%" stop-color="#7C3AED"/>'
        '<stop offset="52%" stop-color="#A855F7"/>'
        '<stop offset="100%" stop-color="#B6FF3B"/></linearGradient>',
        '  <radialGradient id="glowViolet" cx="84%" cy="10%" r="48%">'
        '<stop offset="0%" stop-color="#7C3AED" stop-opacity="0.28"/>'
        '<stop offset="100%" stop-color="#0A0810" stop-opacity="0"/></radialGradient>',
        '  <radialGradient id="glowVenom" cx="12%" cy="94%" r="44%">'
        '<stop offset="0%" stop-color="#B6FF3B" stop-opacity="0.11"/>'
        '<stop offset="100%" stop-color="#0A0810" stop-opacity="0"/></radialGradient>',
        '  <linearGradient id="barStable" x1="0" y1="0" x2="0" y2="1">'
        '<stop offset="0%" stop-color="#8B5CF6"/>'
        '<stop offset="55%" stop-color="#5B21B6"/>'
        '<stop offset="100%" stop-color="#2E1065" stop-opacity="0.88"/></linearGradient>',
        '  <linearGradient id="barPeak" x1="0" y1="0" x2="0" y2="1">'
        '<stop offset="0%" stop-color="#B6FF3B"/>'
        '<stop offset="38%" stop-color="#22C55E"/>'
        '<stop offset="100%" stop-color="#4C1D95"/></linearGradient>',
        '  <linearGradient id="barBeta" x1="0" y1="0" x2="0" y2="1">'
        '<stop offset="0%" stop-color="#38BDF8"/>'
        '<stop offset="55%" stop-color="#6366F1"/>'
        '<stop offset="100%" stop-color="#312E81" stop-opacity="0.9"/></linearGradient>',
        '  <linearGradient id="areaFill" x1="0" y1="0" x2="0" y2="1">'
        '<stop offset="0%" stop-color="#A855F7" stop-opacity="0.16"/>'
        '<stop offset="100%" stop-color="#A855F7" stop-opacity="0"/></linearGradient>',
        '  <pattern id="betaHatch" width="8" height="8" patternUnits="userSpaceOnUse" patternTransform="rotate(45)">'
        '<line x1="0" y1="0" x2="0" y2="8" stroke="#E0F2FE" stroke-width="1.4" stroke-opacity="0.22"/></pattern>',
        '  <pattern id="dotGrid" width="18" height="18" patternUnits="userSpaceOnUse">'
        '<circle cx="1.5" cy="1.5" r="0.9" fill="#9A94B8" fill-opacity="0.13"/></pattern>',
        '  <filter id="peakGlow" x="-40%" y="-25%" width="180%" height="150%">'
        '<feGaussianBlur stdDeviation="8"/></filter>',
        '</defs>',
        '<style>'
        'text{font-family:Inter,ui-sans-serif,system-ui,-apple-system,sans-serif}'
        '.eyebrow{font-size:9.5px;font-weight:700;letter-spacing:1.4px;fill:#9A94B8}'
        '.hero{font-size:35px;font-weight:800;fill:#F5F3FF;letter-spacing:-0.8px}'
        '.heroSub{font-size:13.5px;font-weight:500;fill:#9A94B8;letter-spacing:0}'
        '.sub{font-size:11px;fill:#827BA3}'
        '.kpiLbl{font-size:8.5px;font-weight:700;letter-spacing:1.1px;fill:#8C85AA}'
        '.kpiVal{font-size:15.5px;font-weight:800}'
        '.tick{font-size:9.5px;fill:#6E678C;font-variant-numeric:tabular-nums}'
        '.val{font-size:10.5px;font-weight:700;fill:#EDE9FE}'
        '.valPeak{font-size:11.5px;font-weight:800;fill:#B6FF3B}'
        '.valBeta{font-size:10.5px;font-weight:700;fill:#7DD3FC}'
        '.ver{font-size:9.8px;font-weight:600;fill:#9A94B8}'
        '.verPeak{font-size:9.8px;font-weight:800;fill:#B6FF3B}'
        '.verBeta{font-size:9.8px;font-weight:700;fill:#7DD3FC}'
        '.badgeTxt{font-size:7.6px;font-weight:800;letter-spacing:0.6px}'
        '.leg{font-size:10px;fill:#9A94B8}'
        '.foot{font-size:9.8px;fill:#6E678C}'
        '</style>',
        '<g clip-path="url(#cardClip)">',
        f'  <rect width="{width}" height="{height}" fill="#0A0810"/>',
        f'  <rect width="{width}" height="{height}" fill="url(#glowViolet)"/>',
        f'  <rect width="{width}" height="{height}" fill="url(#glowVenom)"/>',
        f'  <rect x="{plot_left - 8:.1f}" y="{top}" width="{plot_w + 16:.1f}" height="{chart_h}" fill="url(#dotGrid)"/>',
        f'  <rect width="{width}" height="3" fill="url(#accentTop)"/>',
        '</g>',
        f'<rect x="0.75" y="0.75" width="{width - 1.5}" height="{height - 1.5}" rx="17.25" fill="none" stroke="#2D224E" stroke-width="1.2"/>',
        # Header left
        f'<circle cx="31" cy="27" r="3.4" fill="#B6FF3B"/>',
        f'<text x="41" y="30" class="eyebrow">ANTITOX CODE · FORMERLY INTELLI AI · RELEASE TELEMETRY</text>',
        f'<text x="27" y="69" class="hero">{total:,}<tspan class="heroSub" dx="10">total downloads</tspan></text>',
        f'<text x="28" y="88" class="sub">APK downloads across {len(items)} versions · ARM64, Ubuntu Chroot &amp; x86_64 builds</text>',
        # KPI Cards
        f'<rect x="{c1_x}" y="{card_y}" width="{c1_w}" height="{card_h}" rx="11" fill="#141024" fill-opacity="0.9" stroke="#2F2452" stroke-width="1"/>',
        f'<text x="{c1_x + 14}" y="{card_y + 20}" class="kpiLbl">APK DOWNLOADS</text>',
        f'<text x="{c1_x + 14}" y="{card_y + 42}" class="kpiVal" fill="#F5F3FF">{apk_total:,}</text>',
        f'<rect x="{c2_x}" y="{card_y}" width="{c2_w}" height="{card_h}" rx="11" fill="#141820" fill-opacity="0.92" stroke="#3F5A2B" stroke-width="1"/>',
        f'<text x="{c2_x + 14}" y="{card_y + 20}" class="kpiLbl" fill="#A3C76B">PEAK RELEASE</text>',
        f'<text x="{c2_x + 14}" y="{card_y + 42}" class="kpiVal" fill="#B6FF3B">v{fmt_ver(peak_key)} · {peak_val}</text>',
        f'<rect x="{c3_x}" y="{card_y}" width="{c3_w}" height="{card_h}" rx="11" fill="#121629" fill-opacity="0.92" stroke="#2C426B" stroke-width="1"/>',
        f'<text x="{c3_x + 14}" y="{card_y + 20}" class="kpiLbl" fill="#7FB4D9">{latest_label}</text>',
        f'<text x="{c3_x + 14}" y="{card_y + 42}" class="kpiVal" fill="{latest_color}">v{fmt_ver(latest_key)} · {latest_val}</text>',
        # Subtle divider under header
        f'<line x1="28" y1="100" x2="{width - 28}" y2="100" stroke="#1E1734" stroke-width="1"/>',
    ]

    # Gridlines + Y-axis labels (4 intervals)
    for step in range(5):
        frac = step / 4
        gy = base_y - chart_h * frac
        gval = round(ceil_val * frac)
        if step == 0:
            parts.append(
                f'<line x1="{plot_left - 8:.1f}" y1="{gy:.1f}" x2="{plot_left + plot_w + 8:.1f}" y2="{gy:.1f}" '
                f'stroke="#3B2E63" stroke-width="1.2"/>'
            )
        else:
            parts.append(
                f'<line x1="{plot_left - 8:.1f}" y1="{gy:.1f}" x2="{plot_left + plot_w + 8:.1f}" y2="{gy:.1f}" '
                f'stroke="#241B3E" stroke-width="1" stroke-dasharray="4 5"/>'
            )
        parts.append(
            f'<text x="{plot_left - 15:.1f}" y="{gy + 3.5:.1f}" text-anchor="end" class="tick">{gval}</text>'
        )

    # Soft trend area behind bars
    if area_line:
        parts.append(f'<path d="{area_line}" fill="url(#areaFill)"/>')

    # Peak aura glow behind peak bar
    for key, value, x, y, h, cx in bars:
        if key == peak_key and value > 0:
            parts.append(
                f'<rect x="{x - 2:.1f}" y="{y + 4:.1f}" width="{bw + 4}" height="{max(8, h - 4):.1f}" '
                f'rx="8" fill="#B6FF3B" opacity="0.20" filter="url(#peakGlow)"/>'
            )

    # Bars + labels
    for key, value, x, y, h, cx in bars:
        is_peak = key == peak_key and value > 0
        is_beta = key in beta_only
        path_d = _bar_path(x, y, bw, h, r=6)
        if is_peak:
            fill = "url(#barPeak)"
            val_cls, ver_cls = "valPeak", "verPeak"
        elif is_beta:
            fill = "url(#barBeta)"
            val_cls, ver_cls = "valBeta", "verBeta"
        else:
            fill = "url(#barStable)"
            val_cls, ver_cls = "val", "ver"

        parts.append(f'<path d="{path_d}" fill="{fill}"/>')
        if is_beta:
            parts.append(f'<path d="{path_d}" fill="url(#betaHatch)"/>')
            parts.append(
                f'<line x1="{x + 5:.1f}" y1="{y + 1.5:.1f}" x2="{x + bw - 5:.1f}" y2="{y + 1.5:.1f}" '
                f'stroke="#BAE6FD" stroke-width="2" stroke-dasharray="4 3" stroke-linecap="round"/>'
            )
        elif is_peak:
            parts.append(
                f'<rect x="{x + 4:.1f}" y="{y:.1f}" width="{bw - 8}" height="3.2" rx="1.6" fill="#E9FFB3"/>'
            )
        else:
            parts.append(
                f'<rect x="{x + 6:.1f}" y="{y:.1f}" width="{bw - 12}" height="2.6" rx="1.3" fill="#B6FF3B" opacity="0.9"/>'
            )

        parts.append(f'<text x="{cx:.1f}" y="{y - 7:.1f}" text-anchor="middle" class="{val_cls}">{value}</text>')
        if is_peak:
            pill_w, pill_h = 44, 14
            pill_x, pill_y = cx - pill_w / 2, y - 36
            parts.append(
                f'<rect x="{pill_x:.1f}" y="{pill_y:.1f}" width="{pill_w}" height="{pill_h}" '
                f'rx="7" fill="#1C2912" stroke="#B6FF3B" stroke-opacity="0.7" stroke-width="0.9"/>'
            )
            parts.append(
                f'<text x="{cx:.1f}" y="{pill_y + 9.7:.1f}" text-anchor="middle" class="badgeTxt" fill="#B6FF3B">★ PEAK</text>'
            )

        parts.append(f'<text x="{cx:.1f}" y="{base_y + 18}" text-anchor="middle" class="{ver_cls}">{fmt_ver(key)}</text>')
        if is_beta:
            bw_p, bh_p = 32, 12
            parts.append(
                f'<rect x="{cx - bw_p / 2:.1f}" y="{base_y + 24}" width="{bw_p}" height="{bh_p}" '
                f'rx="6" fill="#0F2537" stroke="#38BDF8" stroke-opacity="0.6" stroke-width="0.8"/>'
            )
            parts.append(
                f'<text x="{cx:.1f}" y="{base_y + 32.8}" text-anchor="middle" class="badgeTxt" fill="#7DD3FC">BETA</text>'
            )

    # Trend line + subtle nodes along bar tops
    if trend_line:
        parts.append(
            f'<path d="{trend_line}" fill="none" stroke="#B6FF3B" stroke-width="1.6" stroke-opacity="0.38" stroke-linecap="round"/>'
        )
        for cx, y in trend_pts:
            parts.append(
                f'<circle cx="{cx:.1f}" cy="{y:.1f}" r="2.2" fill="#0A0810" stroke="#B6FF3B" stroke-opacity="0.7" stroke-width="1.2"/>'
            )

    # Footer legend bar
    parts += [
        f'<line x1="28" y1="357" x2="{width - 28}" y2="357" stroke="#1E1734" stroke-width="1"/>',
        '<rect x="28" y="372" width="10" height="10" rx="3" fill="#7C3AED"/>',
        '<text x="43" y="380.5" class="leg">Stable</text>',
        '<rect x="92" y="372" width="10" height="10" rx="3" fill="#B6FF3B"/>',
        '<text x="107" y="380.5" class="leg">Peak release</text>',
        '<rect x="190" y="372" width="10" height="10" rx="3" fill="#38BDF8"/>',
        '<text x="205" y="380.5" class="leg">Beta / Pre-release</text>',
        '<line x1="316" y1="377" x2="334" y2="377" stroke="#B6FF3B" stroke-width="2" stroke-opacity="0.65" stroke-linecap="round"/>',
        '<circle cx="325" cy="377" r="2.2" fill="#0A0810" stroke="#B6FF3B" stroke-width="1.2"/>',
        '<text x="340" y="380.5" class="leg">Trend</text>',
        f'<text x="{width - 28}" y="380.5" text-anchor="end" class="foot">Updated {updated} UTC · SpiderTox Labs · GitHub Releases API</text>',
        '</svg>',
    ]
    return "\n".join(parts) + "\n"


def main():
    total, per_version, beta_only = collect(fetch_releases())
    out = os.path.join(ROOT, "docs/readme/downloads.svg")
    os.makedirs(os.path.dirname(out), exist_ok=True)
    with open(out, "w") as f:
        f.write(svg(total, per_version, beta_only))
    readme = os.path.join(ROOT, "README.md")
    text = open(readme).read()
    text = re.sub(r"(<!-- downloads-total -->).*?(<!-- /downloads-total -->)",
                  rf"\g<1>{total:,}\g<2>", text, flags=re.S)
    open(readme, "w").write(text)
    print(f"total={total} apk_total={sum(per_version.values())} beta_only={sorted(beta_only)} versions={dict(per_version)}")


if __name__ == "__main__":
    main()
