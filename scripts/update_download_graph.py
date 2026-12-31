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
                "User-Agent": "Antitox-Code-Download-Graph/3.0",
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
    if value <= 40:
        return int(math.ceil(value / 8) * 8)
    if value <= 160:
        return int(math.ceil(value / 20) * 20)
    if value <= 400:
        return int(math.ceil(value / 40) * 40)
    step = 10 ** (len(str(value)) - 2) * 4
    return int(math.ceil(value / step) * step)


def _chamfer_rect(x, y, w, h, c=10, corners="tr,bl"):
    """Return a sci-fi chamfered rectangle SVG path."""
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


def _bar_path(x, y, w, h, c=5):
    """Chamfered futuristic pillar bar path."""
    c = min(c, w / 3, max(0.0, h / 2))
    bottom = y + h
    return (
        f"M{x:.1f},{bottom:.1f} "
        f"L{x:.1f},{y + c:.1f} "
        f"L{x + c:.1f},{y:.1f} "
        f"L{x + w - c:.1f},{y:.1f} "
        f"L{x + w:.1f},{y + c:.1f} "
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

    left, right, top, chart_h = 68, 34, 182, 174
    bw, gap = 44, 14
    plot_w = len(items) * bw + (len(items) - 1) * gap
    width = max(1000, left + right + plot_w)
    extra = width - (left + right + plot_w)
    plot_left = left + extra / 2
    base_y = top + chart_h
    chamber_x, chamber_y = 22, 126
    chamber_w, chamber_h = width - 44, 246
    height = 462

    def fmt_ver(k):
        return f"{k[0]}.{k[1]}.{k[2]}"

    latest_is_beta = latest_key in beta_only
    latest_color = "#38BDF8" if latest_is_beta else "#C4B5FD"
    latest_edge = "#22D3EE" if latest_is_beta else "#8B5CF6"
    latest_label = "LATEST BETA" if latest_is_beta else "LATEST STABLE"

    # KPI holographic pods anchored from right edge
    card_h, card_y = 60, 29
    c3_w, c2_w, c1_w, c_gap = 158, 168, 118, 10
    c3_x = width - 26 - c3_w
    c2_x = c3_x - c_gap - c2_w
    c1_x = c2_x - c_gap - c1_w

    # Bar geometry + trend points
    bars = []
    trend_pts = []
    for i, (key, value) in enumerate(items):
        x = plot_left + i * (bw + gap)
        h = max(6.0, chart_h * value / ceil_val)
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

    outer_d = _chamfer_rect(0.75, 0.75, width - 1.5, height - 1.5, c=22, corners="tr,bl")
    clip_d = _chamfer_rect(0, 0, width, height, c=22, corners="tr,bl")
    chamber_d = _chamfer_rect(chamber_x, chamber_y, chamber_w, chamber_h, c=14, corners="tl,br")

    parts = [
        f'<svg xmlns="http://www.w3.org/2000/svg" width="{width}" height="{height}" '
        f'viewBox="0 0 {width} {height}" role="img" '
        f'aria-label="AntiTox Code APK downloads by version, {total:,} total downloads, {apk_total:,} APK downloads">',
        '<defs>',
        f'  <clipPath id="hudClip"><path d="{clip_d}"/></clipPath>',
        f'  <clipPath id="chamberClip"><path d="{chamber_d}"/></clipPath>',
        '  <linearGradient id="bgGrad" x1="0" y1="0" x2="1" y2="1">'
        '<stop offset="0%" stop-color="#050712"/>'
        '<stop offset="52%" stop-color="#070A18"/>'
        '<stop offset="100%" stop-color="#0B0616"/></linearGradient>',
        '  <linearGradient id="plasmaRail" x1="0" y1="0" x2="1" y2="0">'
        '<stop offset="0%" stop-color="#22D3EE"/>'
        '<stop offset="42%" stop-color="#8B5CF6"/>'
        '<stop offset="76%" stop-color="#C084FC"/>'
        '<stop offset="100%" stop-color="#B6FF3B"/></linearGradient>',
        '  <linearGradient id="frameBorder" x1="0" y1="0" x2="1" y2="1">'
        '<stop offset="0%" stop-color="#22D3EE" stop-opacity="0.72"/>'
        '<stop offset="45%" stop-color="#6D28D9" stop-opacity="0.55"/>'
        '<stop offset="100%" stop-color="#B6FF3B" stop-opacity="0.62"/></linearGradient>',
        '  <radialGradient id="auraCyan" cx="88%" cy="8%" r="48%">'
        '<stop offset="0%" stop-color="#06B6D4" stop-opacity="0.26"/>'
        '<stop offset="55%" stop-color="#4F46E5" stop-opacity="0.10"/>'
        '<stop offset="100%" stop-color="#050712" stop-opacity="0"/></radialGradient>',
        '  <radialGradient id="auraViolet" cx="18%" cy="18%" r="44%">'
        '<stop offset="0%" stop-color="#7C3AED" stop-opacity="0.20"/>'
        '<stop offset="100%" stop-color="#050712" stop-opacity="0"/></radialGradient>',
        '  <radialGradient id="auraVenom" cx="82%" cy="88%" r="42%">'
        '<stop offset="0%" stop-color="#B6FF3B" stop-opacity="0.14"/>'
        '<stop offset="100%" stop-color="#050712" stop-opacity="0"/></radialGradient>',
        '  <linearGradient id="barStable" x1="0" y1="0" x2="0" y2="1">'
        '<stop offset="0%" stop-color="#C084FC"/>'
        '<stop offset="32%" stop-color="#7C3AED"/>'
        '<stop offset="100%" stop-color="#2E1065" stop-opacity="0.92"/></linearGradient>',
        '  <linearGradient id="barPeak" x1="0" y1="0" x2="0" y2="1">'
        '<stop offset="0%" stop-color="#D9FF80"/>'
        '<stop offset="22%" stop-color="#B6FF3B"/>'
        '<stop offset="60%" stop-color="#10B981"/>'
        '<stop offset="100%" stop-color="#4C1D95" stop-opacity="0.95"/></linearGradient>',
        '  <linearGradient id="barBeta" x1="0" y1="0" x2="0" y2="1">'
        '<stop offset="0%" stop-color="#67E8F9"/>'
        '<stop offset="34%" stop-color="#0EA5E9"/>'
        '<stop offset="100%" stop-color="#312E81" stop-opacity="0.94"/></linearGradient>',
        '  <linearGradient id="barShell" x1="0" y1="0" x2="0" y2="1">'
        '<stop offset="0%" stop-color="#1E294A" stop-opacity="0.28"/>'
        '<stop offset="100%" stop-color="#0F172A" stop-opacity="0.06"/></linearGradient>',
        '  <linearGradient id="trendGrad" x1="0" y1="0" x2="1" y2="0">'
        '<stop offset="0%" stop-color="#22D3EE"/>'
        '<stop offset="55%" stop-color="#A855F7"/>'
        '<stop offset="88%" stop-color="#B6FF3B"/>'
        '<stop offset="100%" stop-color="#38BDF8"/></linearGradient>',
        '  <linearGradient id="areaFill" x1="0" y1="0" x2="0" y2="1">'
        '<stop offset="0%" stop-color="#22D3EE" stop-opacity="0.16"/>'
        '<stop offset="65%" stop-color="#7C3AED" stop-opacity="0.05"/>'
        '<stop offset="100%" stop-color="#050712" stop-opacity="0"/></linearGradient>',
        '  <linearGradient id="peakBeam" x1="0" y1="0" x2="0" y2="1">'
        '<stop offset="0%" stop-color="#B6FF3B" stop-opacity="0"/>'
        '<stop offset="35%" stop-color="#B6FF3B" stop-opacity="0.16"/>'
        '<stop offset="100%" stop-color="#B6FF3B" stop-opacity="0.04"/></linearGradient>',
        '  <linearGradient id="podGlass" x1="0" y1="0" x2="0" y2="1">'
        '<stop offset="0%" stop-color="#141C36" stop-opacity="0.92"/>'
        '<stop offset="100%" stop-color="#0B0F21" stop-opacity="0.88"/></linearGradient>',
        '  <pattern id="cyberGrid" width="32" height="32" patternUnits="userSpaceOnUse">'
        '<path d="M32 0 L0 0 0 32" fill="none" stroke="#38BDF8" stroke-width="0.6" stroke-opacity="0.065"/></pattern>',
        '  <pattern id="scanLines" width="4" height="4" patternUnits="userSpaceOnUse">'
        '<line x1="0" y1="0" x2="4" y2="0" stroke="#94A3B8" stroke-width="0.7" stroke-opacity="0.045"/></pattern>',
        '  <pattern id="ledCut" width="10" height="8" patternUnits="userSpaceOnUse">'
        '<rect x="0" y="5.6" width="10" height="2.4" fill="#060915" fill-opacity="0.82"/></pattern>',
        '  <pattern id="betaHatch" width="8" height="8" patternUnits="userSpaceOnUse" patternTransform="rotate(45)">'
        '<line x1="0" y1="0" x2="0" y2="8" stroke="#E0F2FE" stroke-width="1.3" stroke-opacity="0.28"/></pattern>',
        '  <filter id="softGlow" x="-50%" y="-30%" width="200%" height="160%">'
        '<feGaussianBlur stdDeviation="7"/></filter>',
        '  <filter id="lineGlow" x="-10%" y="-40%" width="120%" height="180%">'
        '<feGaussianBlur stdDeviation="3.2"/></filter>',
        '</defs>',
        '<style>'
        '.sans{font-family:Inter,"Segoe UI",ui-sans-serif,system-ui,-apple-system,sans-serif}'
        '.mono{font-family:"JetBrains Mono","SFMono-Regular",ui-monospace,Menlo,Consolas,monospace}'
        '.eyebrow{font-size:9.2px;font-weight:700;letter-spacing:1.7px;fill:#7DD3FC}'
        '.eyebrowDim{fill:#64748B}'
        '.hero{font-size:40px;font-weight:800;fill:#F8FAFC;letter-spacing:-1px}'
        '.heroUnit{font-size:11.5px;font-weight:700;letter-spacing:1.8px;fill:#94A3B8}'
        '.sub{font-size:10.5px;fill:#7C8AA8;letter-spacing:0.2px}'
        '.kpiLbl{font-size:8.2px;font-weight:700;letter-spacing:1.3px;fill:#8EA0BF}'
        '.kpiVal{font-size:14px;font-weight:700}'
        '.tick{font-size:9.2px;fill:#5D6D8F}'
        '.val{font-size:10px;font-weight:700;fill:#E2E8F0}'
        '.valPeak{font-size:11px;font-weight:800;fill:#B6FF3B}'
        '.valBeta{font-size:10px;font-weight:700;fill:#67E8F9}'
        '.ver{font-size:9.2px;font-weight:600;fill:#8A98B5}'
        '.verPeak{font-size:9.2px;font-weight:800;fill:#B6FF3B}'
        '.verBeta{font-size:9.2px;font-weight:700;fill:#67E8F9}'
        '.badgeTxt{font-size:7.2px;font-weight:800;letter-spacing:0.9px}'
        '.leg{font-size:9.8px;fill:#94A3B8;font-weight:600}'
        '.foot{font-size:9px;fill:#5D6D8F;letter-spacing:0.5px}'
        '</style>',
        '<g clip-path="url(#hudClip)">',
        f'  <rect width="{width}" height="{height}" fill="url(#bgGrad)"/>',
        f'  <rect width="{width}" height="{height}" fill="url(#auraCyan)"/>',
        f'  <rect width="{width}" height="{height}" fill="url(#auraViolet)"/>',
        f'  <rect width="{width}" height="{height}" fill="url(#auraVenom)"/>',
        f'  <rect width="{width}" height="{height}" fill="url(#scanLines)"/>',
        f'  <rect x="0" y="0" width="{width}" height="3.5" fill="url(#plasmaRail)"/>',
        '  <polygon points="0,3.5 290,3.5 278,10 0,10" fill="#22D3EE" fill-opacity="0.22"/>',
        f'  <polygon points="{width - 170},3.5 {width},3.5 {width},10 {width - 158},10" fill="#B6FF3B" fill-opacity="0.22"/>',
        '</g>',
        f'<path d="{outer_d}" fill="none" stroke="url(#frameBorder)" stroke-width="1.3"/>',
        '<path d="M12,30 L12,12 L30,12" fill="none" stroke="#22D3EE" stroke-width="1.8" stroke-linecap="square"/>',
        f'<path d="M{width - 12},{height - 30} L{width - 12},{height - 12} L{width - 30},{height - 12}" '
        'fill="none" stroke="#B6FF3B" stroke-width="1.8" stroke-linecap="square"/>',
        # Header left — telemetry pill + hero counter
        '<circle cx="33" cy="30" r="5.5" fill="#B6FF3B" fill-opacity="0.22"/>',
        '<circle cx="33" cy="30" r="2.8" fill="#B6FF3B"/>',
        '<text x="45" y="33.2" class="mono eyebrow">ANTITOX CODE'
        '<tspan class="eyebrowDim"> // RELEASE TELEMETRY · AI.INTELLI</tspan></text>',
        f'<text x="27" y="75" class="sans hero">{total:,}'
        '<tspan class="mono heroUnit" dx="12">TOTAL DOWNLOADS</tspan></text>',
        '<rect x="28" y="83" width="128" height="2" fill="url(#plasmaRail)" opacity="0.85"/>',
        f'<text x="28" y="102" class="mono sub">'
        f'TRACKING {len(items)} VERSIONS · ARM64 / UBUNTU CHROOT / X86_64 APKS · FORMERLY INTELLI AI</text>',
        # KPI Holographic Pod 1: APK BUILDS
        f'<path d="{_chamfer_rect(c1_x, card_y, c1_w, card_h, c=9, corners="tr,bl")}" '
        'fill="url(#podGlass)" stroke="#6D28D9" stroke-opacity="0.72" stroke-width="1.1"/>',
        f'<line x1="{c1_x + 12}" y1="{card_y}" x2="{c1_x + c1_w - 16}" y2="{card_y}" '
        'stroke="#C084FC" stroke-width="2"/>',
        f'<text x="{c1_x + 14}" y="{card_y + 21}" class="mono kpiLbl">APK BUILDS</text>',
        f'<text x="{c1_x + 14}" y="{card_y + 44}" class="mono kpiVal" fill="#F1F5F9">{apk_total:,}</text>',
        # KPI Holographic Pod 2: PEAK RELEASE
        f'<path d="{_chamfer_rect(c2_x, card_y, c2_w, card_h, c=9, corners="tr,bl")}" '
        'fill="url(#podGlass)" stroke="#B6FF3B" stroke-opacity="0.65" stroke-width="1.1"/>',
        f'<line x1="{c2_x + 12}" y1="{card_y}" x2="{c2_x + c2_w - 16}" y2="{card_y}" '
        'stroke="#B6FF3B" stroke-width="2"/>',
        f'<text x="{c2_x + 14}" y="{card_y + 21}" class="mono kpiLbl" fill="#A3E635">▲ PEAK RELEASE</text>',
        f'<text x="{c2_x + 14}" y="{card_y + 44}" class="mono kpiVal" fill="#B6FF3B">v{fmt_ver(peak_key)} · {peak_val}</text>',
        # KPI Holographic Pod 3: LATEST RELEASE / BETA
        f'<path d="{_chamfer_rect(c3_x, card_y, c3_w, card_h, c=9, corners="tr,bl")}" '
        f'fill="url(#podGlass)" stroke="{latest_edge}" stroke-opacity="0.7" stroke-width="1.1"/>',
        f'<line x1="{c3_x + 12}" y1="{card_y}" x2="{c3_x + c3_w - 16}" y2="{card_y}" '
        f'stroke="{latest_edge}" stroke-width="2"/>',
        f'<text x="{c3_x + 14}" y="{card_y + 21}" class="mono kpiLbl" fill="{latest_color}">◈ {latest_label}</text>',
        f'<text x="{c3_x + 14}" y="{card_y + 44}" class="mono kpiVal" fill="{latest_color}">v{fmt_ver(latest_key)} · {latest_val}</text>',
        # Plot chamber (glass deck with cyber grid)
        '<g clip-path="url(#chamberClip)">',
        f'  <rect x="{chamber_x}" y="{chamber_y}" width="{chamber_w}" height="{chamber_h}" fill="#060A18" fill-opacity="0.78"/>',
        f'  <rect x="{chamber_x}" y="{chamber_y}" width="{chamber_w}" height="{chamber_h}" fill="url(#cyberGrid)"/>',
    ]

    for key, value, x, y, h, cx in bars:
        if key == peak_key and value > 0:
            parts.append(
                f'  <rect x="{x - 16:.1f}" y="{chamber_y}" width="{bw + 32:.1f}" height="{base_y - chamber_y:.1f}" '
                'fill="url(#peakBeam)"/>'
            )

    parts.append('</g>')
    parts.append(f'<path d="{chamber_d}" fill="none" stroke="#22325C" stroke-width="1.1"/>')
    parts.append(
        f'<text x="{chamber_x + 18}" y="{chamber_y + 16}" class="mono badgeTxt" fill="#475569">'
        f'SCALE 000—{ceil_val:03d} // LINEAR APK TELEMETRY</text>'
    )
    parts.append(
        f'<text x="{chamber_x + chamber_w - 18}" y="{chamber_y + 16}" text-anchor="end" '
        'class="mono badgeTxt" fill="#22D3EE" fill-opacity="0.75">SYS:ONLINE · LIVE</text>'
    )

    # Horizontal laser-gridlines + Y-axis labels
    for step in range(5):
        frac = step / 4
        gy = base_y - chart_h * frac
        gval = round(ceil_val * frac)
        if step == 0:
            parts.append(
                f'<line x1="{plot_left - 10:.1f}" y1="{gy:.1f}" x2="{plot_left + plot_w + 10:.1f}" y2="{gy:.1f}" '
                'stroke="#38BDF8" stroke-opacity="0.55" stroke-width="1.3"/>'
            )
        else:
            parts.append(
                f'<line x1="{plot_left - 10:.1f}" y1="{gy:.1f}" x2="{plot_left + plot_w + 10:.1f}" y2="{gy:.1f}" '
                'stroke="#1E2D52" stroke-width="1" stroke-dasharray="3 6"/>'
            )
        parts.append(
            f'<text x="{plot_left - 16:.1f}" y="{gy + 3.2:.1f}" text-anchor="end" class="mono tick">{gval}</text>'
        )

    if area_line:
        parts.append(f'<path d="{area_line}" fill="url(#areaFill)"/>')

    for key, value, x, y, h, cx in bars:
        if key == peak_key and value > 0:
            parts.append(
                f'<rect x="{x - 2:.1f}" y="{y + 4:.1f}" width="{bw + 4:.1f}" height="{max(10.0, h - 4):.1f}" '
                'fill="#B6FF3B" opacity="0.22" filter="url(#softGlow)"/>'
            )

    # Segmented Energy-Cell Bars + pedestals + HUD labels
    for key, value, x, y, h, cx in bars:
        is_peak = key == peak_key and value > 0
        is_beta = key in beta_only
        path_d = _bar_path(x, y, bw, h, c=5)
        shell_d = _bar_path(x, top, bw, chart_h, c=5)

        if is_peak:
            fill, rim, cap_col, val_cls, ver_cls = "url(#barPeak)", "#B6FF3B", "#ECFFBA", "valPeak", "verPeak"
        elif is_beta:
            fill, rim, cap_col, val_cls, ver_cls = "url(#barBeta)", "#38BDF8", "#A5F3FC", "valBeta", "verBeta"
        else:
            fill, rim, cap_col, val_cls, ver_cls = "url(#barStable)", "#A855F7", "#E9D5FF", "val", "ver"

        parts.append(f'<path d="{shell_d}" fill="url(#barShell)" stroke="#1C2947" stroke-opacity="0.55" stroke-width="0.7"/>')
        parts.append(f'<path d="{path_d}" fill="{fill}"/>')
        parts.append(f'<path d="{path_d}" fill="url(#ledCut)"/>')
        if is_beta:
            parts.append(f'<path d="{path_d}" fill="url(#betaHatch)"/>')
        parts.append(f'<path d="{path_d}" fill="none" stroke="{rim}" stroke-opacity="0.52" stroke-width="0.9"/>')
        if h > 16:
            parts.append(
                f'<line x1="{x + 3.5:.1f}" y1="{y + 6:.1f}" x2="{x + 3.5:.1f}" y2="{base_y - 3:.1f}" '
                'stroke="#FFFFFF" stroke-opacity="0.22" stroke-width="1.2"/>'
            )
        if is_beta:
            parts.append(
                f'<line x1="{x + 5:.1f}" y1="{y + 1.2:.1f}" x2="{x + bw - 5:.1f}" y2="{y + 1.2:.1f}" '
                f'stroke="{cap_col}" stroke-width="2.4" stroke-dasharray="5 3"/>'
            )
        else:
            parts.append(
                f'<rect x="{x + 4.5:.1f}" y="{y:.1f}" width="{bw - 9:.1f}" height="2.8" rx="1" fill="{cap_col}"/>'
            )
        parts.append(
            f'<rect x="{x - 1:.1f}" y="{base_y + 1.5:.1f}" width="{bw + 2:.1f}" height="2.2" fill="{rim}" fill-opacity="0.78"/>'
        )
        parts.append(
            f'<line x1="{cx:.1f}" y1="{base_y + 3.7:.1f}" x2="{cx:.1f}" y2="{base_y + 8:.1f}" '
            f'stroke="{rim}" stroke-opacity="0.55" stroke-width="1"/>'
        )
        parts.append(f'<text x="{cx:.1f}" y="{y - 8:.1f}" text-anchor="middle" class="mono {val_cls}">{value}</text>')
        if is_peak:
            pw, ph = 52, 15
            px, py = cx - pw / 2, y - 37
            parts.append(
                f'<path d="{_chamfer_rect(px, py, pw, ph, c=4, corners="tr,bl")}" '
                'fill="#162411" stroke="#B6FF3B" stroke-opacity="0.88" stroke-width="1"/>'
            )
            parts.append(
                f'<text x="{cx:.1f}" y="{py + 10.2:.1f}" text-anchor="middle" class="mono badgeTxt" fill="#B6FF3B">▲ PEAK</text>'
            )

        parts.append(f'<text x="{cx:.1f}" y="{base_y + 32:.1f}" text-anchor="middle" class="mono {ver_cls}">{fmt_ver(key)}</text>')
        if is_beta:
            bw_p, bh_p = 40, 13
            bx_p, by_p = cx - bw_p / 2, base_y + 38
            parts.append(
                f'<path d="{_chamfer_rect(bx_p, by_p, bw_p, bh_p, c=3.5, corners="tr,bl")}" '
                'fill="#0B2338" stroke="#38BDF8" stroke-opacity="0.78" stroke-width="0.9"/>'
            )
            parts.append(
                f'<text x="{cx:.1f}" y="{by_p + 9.2:.1f}" text-anchor="middle" class="mono badgeTxt" fill="#67E8F9">BETA</text>'
            )

    # Dual-layer glowing velocity trend curve + target ring nodes
    if trend_line:
        parts.append(
            f'<path d="{trend_line}" fill="none" stroke="url(#trendGrad)" stroke-width="3.6" '
            'stroke-opacity="0.30" stroke-linecap="round" filter="url(#lineGlow)"/>'
        )
        parts.append(
            f'<path d="{trend_line}" fill="none" stroke="url(#trendGrad)" stroke-width="1.7" '
            'stroke-opacity="0.82" stroke-linecap="round"/>'
        )
        for key, value, x, y, h, cx in bars:
            nc = "#B6FF3B" if (key == peak_key and value > 0) else ("#38BDF8" if key in beta_only else "#C084FC")
            parts.append(f'<circle cx="{cx:.1f}" cy="{y:.1f}" r="4.0" fill="#050712" stroke="{nc}" stroke-opacity="0.9" stroke-width="1.2"/>')
            parts.append(f'<circle cx="{cx:.1f}" cy="{y:.1f}" r="1.5" fill="{nc}"/>')

    # Footer telemetry dock
    parts += [
        f'<line x1="24" y1="422" x2="{width - 24}" y2="422" stroke="#1E294A" stroke-width="1"/>',
        '<line x1="24" y1="422" x2="78" y2="422" stroke="#22D3EE" stroke-width="1.6"/>',
        f'<line x1="{width - 78}" y1="422" x2="{width - 24}" y2="422" stroke="#B6FF3B" stroke-width="1.6"/>',
        '<rect x="28" y="436" width="12" height="10" fill="#7C3AED" stroke="#C084FC" stroke-width="0.7"/>',
        '<line x1="28" y1="441" x2="40" y2="441" stroke="#060915" stroke-width="1.5"/>',
        '<text x="46" y="444.5" class="mono leg">STABLE</text>',
        '<rect x="108" y="436" width="12" height="10" fill="#B6FF3B" stroke="#E9FFB3" stroke-width="0.7"/>',
        '<line x1="108" y1="441" x2="120" y2="441" stroke="#060915" stroke-width="1.5"/>',
        '<text x="126" y="444.5" class="mono leg">PEAK</text>',
        '<rect x="176" y="436" width="12" height="10" fill="#0EA5E9" stroke="#67E8F9" stroke-width="0.7"/>',
        '<line x1="176" y1="441" x2="188" y2="441" stroke="#060915" stroke-width="1.5"/>',
        '<text x="194" y="444.5" class="mono leg">BETA</text>',
        '<line x1="244" y1="441" x2="266" y2="441" stroke="url(#trendGrad)" stroke-width="2" stroke-linecap="round"/>',
        '<circle cx="255" cy="441" r="3" fill="#050712" stroke="#22D3EE" stroke-width="1.1"/>',
        '<text x="272" y="444.5" class="mono leg">VELOCITY</text>',
        f'<text x="{width - 28}" y="444.5" text-anchor="end" class="mono foot">'
        f'SYNC {updated} UTC · SPIDERTOX LABS // GITHUB RELEASES API</text>',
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
