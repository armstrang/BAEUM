"""BAEUM "Hanji Line" icon family — single source of truth.
Each icon = stroke paths (1.75dp, round caps/joins), tone paths (duotone fill, 20% alpha)
and solid paths (small full-alpha dots). Generates:
  - app/src/main/java/com/armstrang/baeum/ui/icons/HanjiIcons.kt (Compose ImageVectors)
  - /tmp/look/hanji_sheet.png contact sheet (with --preview)
Run: python3 tools/hanji_icons.py [--preview]
"""
import math, os, sys

def poly_star(cx, cy, r, k, n=5, rot=-90):
    pts = []
    for i in range(n * 2):
        a = math.radians(rot + i * 180 / n)
        rr = r if i % 2 == 0 else r * k
        pts.append((cx + rr * math.cos(a), cy + rr * math.sin(a)))
    return "M" + "L".join("%.2f,%.2f" % p for p in pts) + "Z"

def circle(cx, cy, r):
    return f"M{cx - r:.2f},{cy:.2f}a{r},{r} 0 1,0 {2*r:.2f},0a{r},{r} 0 1,0 {-2*r:.2f},0Z"

def rrect(x, y, w, h, r):
    return (f"M{x + r},{y}H{x + w - r}a{r},{r} 0 0 1 {r},{r}V{y + h - r}a{r},{r} 0 0 1 {-r},{r}"
            f"H{x + r}a{r},{r} 0 0 1 {-r},{-r}V{y + r}a{r},{r} 0 0 1 {r},{-r}Z")

def flower(cx, cy, petals=5, r_out=9.4, r_in=2.4):
    # mugunghwa: rounded petals made of quadratic curves between notches
    d = ""
    for i in range(petals):
        a0 = math.radians(-90 + i * 360 / petals - 360 / petals / 2)
        a1 = math.radians(-90 + i * 360 / petals + 360 / petals / 2)
        am = (a0 + a1) / 2
        p0 = (cx + r_in * math.cos(a0), cy + r_in * math.sin(a0))
        p1 = (cx + r_in * math.cos(a1), cy + r_in * math.sin(a1))
        c0 = (cx + r_out * 1.05 * math.cos(am - 0.42), cy + r_out * 1.05 * math.sin(am - 0.42))
        c1 = (cx + r_out * 1.05 * math.cos(am + 0.42), cy + r_out * 1.05 * math.sin(am + 0.42))
        d += ("M%.2f,%.2f" % p0 if i == 0 else "") + "C%.2f,%.2f %.2f,%.2f %.2f,%.2f" % (*c0, *c1, *p1)
    return d + "Z"

def gear(cx, cy, r_out=8.6, r_in=6.6, teeth=8):
    pts = []
    for i in range(teeth * 4):
        a = math.radians(i * 360 / (teeth * 4) - 90 + 360 / teeth / 8)
        r = r_out if (i % 4) in (1, 2) else r_in
        pts.append((cx + r * math.cos(a), cy + r * math.sin(a)))
    return "M" + "L".join("%.2f,%.2f" % p for p in pts) + "Z"

ICONS = {
    # name: (stroke, tone, solid)
    "Home": (["M3,10.8C6.4,10.2 9.4,7.9 12,4.6C14.6,7.9 17.6,10.2 21,10.8", "M5.6,10.4V19.5H18.4V10.4", "M10.2,19.5V15.2H13.8V19.5"],
             ["M5.6,10.6C8.2,9.6 10.3,7.9 12,5.9C13.7,7.9 15.8,9.6 18.4,10.6V19.5H5.6Z"], []),
    "Learn": (["M12,7.4C10,5.9 7,5.5 3.5,6V18.4C7,18 10,18.5 12,20C14,18.5 17,18 20.5,18.4V6C17,5.5 14,5.9 12,7.4Z", "M12,7.4V20", "M6.2,9.6C7.6,9.5 8.9,9.8 9.9,10.4", "M6.2,12.8C7.6,12.7 8.9,13 9.9,13.6"],
              ["M12,7.4C14,5.9 17,5.5 20.5,6V18.4C17,18 14,18.5 12,20Z"], []),
    "Speak": (["M9,7.5a3,3 0 0 1 6,0V11a3,3 0 0 1 -6,0Z", "M6,11a6,6 0 0 0 12,0", "M12,17V20.5", "M9.2,20.5H14.8", "M10.9,7.6H13.1", "M10.9,10H13.1"],
              ["M9,7.5a3,3 0 0 1 6,0V11a3,3 0 0 1 -6,0Z"], []),
    "Exam": (["M6,3.5H14.6L19,7.9V19.5a1,1 0 0 1 -1,1H7a1,1 0 0 1 -1,-1Z", "M14.6,3.5V7.9H19", "M8.8,16H15.2", "M8.8,18.3H12.6"],
             ["M6,3.5H14.6L19,7.9V19.5a1,1 0 0 1 -1,1H7a1,1 0 0 1 -1,-1Z"],
             [circle(9.4, 11.6, 1.25), circle(15.4, 11.6, 1.25)] ),
    "Progress": (["M4.5,13.2C9,12.4 13,9.6 18.6,5.6", rrect(5.6, 15.4, 2.6, 4.6, 1.1), rrect(10.4, 13.2, 2.6, 6.8, 1.1), rrect(15.2, 10.6, 2.6, 9.4, 1.1)],
                 [rrect(5.6, 15.4, 2.6, 4.6, 1.1), rrect(10.4, 13.2, 2.6, 6.8, 1.1), rrect(15.2, 10.6, 2.6, 9.4, 1.1)],
                 [circle(18.9, 5.4, 1.5)]),
    "Words": ([rrect(3.5, 4, 17, 16, 3), "M7.4,8.6H11.6C11.6,11.6 10.4,14 7.4,15.8", "M15,7.6V16.4", "M15,11.8H17.2"],
              [rrect(3.5, 4, 17, 16, 3)], []),
    "Cards": (["M8.2,6.6V5.5a2,2 0 0 1 2,-2H18.5a2,2 0 0 1 2,2V14a2,2 0 0 1 -2,2H17.3", rrect(3.5, 8, 13.8, 12.5, 2.2), "M7.2,12.2H11", "M7.2,15H13.6"],
              [rrect(3.5, 8, 13.8, 12.5, 2.2)], []),
    "Quiz": ([circle(12, 12, 8.75), "M9.5,9.6C9.5,7.9 10.6,6.8 12.1,6.8C13.7,6.8 14.7,7.9 14.7,9.2C14.7,10.6 13.6,11.2 12.7,11.8C12.2,12.2 12,12.7 12,13.6"],
             [circle(12, 12, 8.75)], [circle(12, 16.6, 1.15)]),
    "Grammar": ([rrect(2.9, 7, 7.8, 10, 2.4), rrect(13.3, 7, 7.8, 10, 2.4), "M10.7,12H13.3", "M5.6,10V14H8.1"],
                [rrect(2.9, 7, 7.8, 10, 2.4), rrect(13.3, 7, 7.8, 10, 2.4)], [circle(17.2, 12, 1.5)]),
    "Hangul": ([rrect(3.5, 3.5, 17, 17, 4.2), "M10.5,7H13.5", "M8.6,9.4H15.4", circle(12, 14.2, 2.6)],
               [rrect(3.5, 3.5, 17, 17, 4.2)], []),
    "Streak": (["M12,3C13,6.5 17.5,8.5 17.5,13.5C17.5,17.4 15,20.5 12,20.5C9,20.5 6.5,17.8 6.5,14.5C6.5,11.8 8,10.3 9.3,9C9.4,11 10.3,12.2 11.3,12.5C10.8,9.2 11.2,6 12,3Z",
                "M12,20.5C10.6,20.5 9.6,19.3 9.6,17.8C9.6,16.2 11,15.2 12,13.9C13,15.2 14.4,16.2 14.4,17.8C14.4,19.3 13.4,20.5 12,20.5Z"],
               ["M12,3C13,6.5 17.5,8.5 17.5,13.5C17.5,17.4 15,20.5 12,20.5C9,20.5 6.5,17.8 6.5,14.5C6.5,11.8 8,10.3 9.3,9C9.4,11 10.3,12.2 11.3,12.5C10.8,9.2 11.2,6 12,3Z"], []),
    "Xp": ([flower(12, 12)], [flower(12, 12)], [circle(12, 12, 1.7)]),
    "Shield": (["M12,3.5L19,6V11.5C19,15.8 16.2,19 12,20.5C7.8,19 5,15.8 5,11.5V6Z", "M12,8.4L15,12L12,15.6L9,12Z"],
               ["M12,3.5L19,6V11.5C19,15.8 16.2,19 12,20.5C7.8,19 5,15.8 5,11.5V6Z"], []),
    "Stamp": ([rrect(4, 4, 16, 16, 4.2), poly_star(12, 12.4, 4.6, 0.45)], [rrect(4, 4, 16, 16, 4.2)], []),
    "Listen": (["M4.6,15V12.5a7.4,7.4 0 0 1 14.8,0V15", rrect(3.4, 13.4, 4.2, 6.8, 1.7), rrect(16.4, 13.4, 4.2, 6.8, 1.7)],
               [rrect(3.4, 13.4, 4.2, 6.8, 1.7), rrect(16.4, 13.4, 4.2, 6.8, 1.7)], []),
    "Timer": ([circle(12, 13.4, 7.6), "M12,9.6V13.4L14.6,15.3", "M10,3.4H14", "M12,3.4V5.8"], [circle(12, 13.4, 7.6)], []),
    "Workplace": (["M5,15.4C5,10.6 8,7.2 12,7.2C16,7.2 19,10.6 19,15.4", "M3,15.4H21V16.9a1.1,1.1 0 0 1 -1.1,1.1H4.1A1.1,1.1 0 0 1 3,16.9Z", "M12,7.2V11.4", "M9,8.1V11.8", "M15,8.1V11.8"],
                  ["M5,15.4C5,10.6 8,7.2 12,7.2C16,7.2 19,10.6 19,15.4Z"], []),
    "Conversation": (["M5.5,4.5H13.5a2,2 0 0 1 2,2V10.5a2,2 0 0 1 -2,2H8.6L5.6,15V12.5H5.5a2,2 0 0 1 -2,-2V6.5a2,2 0 0 1 2,-2Z",
                      "M18.5,10.2a2,2 0 0 1 2,2V16a2,2 0 0 1 -2,2V20.4L15.6,18H11.6a2,2 0 0 1 -2,-2V15"],
                     ["M5.5,4.5H13.5a2,2 0 0 1 2,2V10.5a2,2 0 0 1 -2,2H8.6L5.6,15V12.5H5.5a2,2 0 0 1 -2,-2V6.5a2,2 0 0 1 2,-2Z"], []),
    "History": (["M7.4,4H17a2,2 0 0 1 2,2V20H9.4", "M9.4,20a2.2,2.2 0 0 1 -4.4,0V17.6H9.4V20", "M7.4,4a2.2,2.2 0 0 0 -2.2,2.2V7.6H7.4", "M7.4,4V17.6", "M10.4,8.6H15.6", "M10.4,11.6H15.6", "M10.4,14.6H13.6"],
                ["M7.4,4H17a2,2 0 0 1 2,2V20H9.4V17.6H7.4Z"], []),
    "Reminder": (["M7,16.4V11C7,7.9 9.2,5.5 12,5.5C14.8,5.5 17,7.9 17,11V16.4", "M5.4,16.4H18.6", "M12,3.4V5.5", "M7.3,10.2H16.7"],
                 ["M7,16.4V11C7,7.9 9.2,5.5 12,5.5C14.8,5.5 17,7.9 17,11V16.4Z"], [circle(12, 19.3, 1.3)]),
    "Pronunciation": ([rrect(3.4, 5, 17.2, 14, 5), "M8,10.4V13.6", "M10.7,8.6V15.4", "M13.3,7.4V16.6", "M16,9.8V14.2"], [rrect(3.4, 5, 17.2, 14, 5)], []),
    "Settings": ([gear(12, 12), circle(12, 12, 2.8)], [gear(12, 12)], []),
    "Bookmark": (["M7,4H17a1,1 0 0 1 1,1V20L12,16.4L6,20V5a1,1 0 0 1 1,-1Z"], ["M7,4H17a1,1 0 0 1 1,1V20L12,16.4L6,20V5a1,1 0 0 1 1,-1Z"], []),
    "Flag": (["M6,21V3.8", "M6,4.4H17.4L14.8,8.4L17.4,12.4H6"], ["M6,4.4H17.4L14.8,8.4L17.4,12.4H6Z"], []),
    "Boss": (["M12,19L4.4,9.4A9.6,9.6 0 0 1 19.6,9.4Z", "M12,19L8.2,6.9", "M12,19V6.2", "M12,19L15.8,6.9", "M12,19V21.4"],
             ["M12,19L4.4,9.4A9.6,9.6 0 0 1 19.6,9.4Z"], []),
    "Vault": ([rrect(4.5, 10, 15, 9.8, 2), rrect(3.4, 6.2, 17.2, 4.2, 1.6), circle(12, 14.6, 1.5)], [rrect(4.5, 10, 15, 9.8, 2)], []),
    "Audio": (["M4.5,9.6H7.6L12,5.6V18.4L7.6,14.4H4.5a1,1 0 0 1 -1,-1V10.6a1,1 0 0 1 1,-1Z", "M15.4,9.2C16.3,10 16.8,11 16.8,12C16.8,13 16.3,14 15.4,14.8", "M17.9,6.6C19.5,8 20.5,9.9 20.5,12C20.5,14.1 19.5,16 17.9,17.4"],
              ["M4.5,9.6H7.6L12,5.6V18.4L7.6,14.4H4.5a1,1 0 0 1 -1,-1V10.6a1,1 0 0 1 1,-1Z"], []),
    "Lock": ([rrect(5, 10.4, 14, 10.1, 2.6), "M8,10.4V8a4,4 0 0 1 8,0V10.4"], [rrect(5, 10.4, 14, 10.1, 2.6)], [circle(12, 15.3, 1.25)]),
}

# Unselected/outline variants = same strokes without tone (for toggles + nav "off" state)
OUTLINE = ["Home", "Learn", "Speak", "Exam", "Progress", "Bookmark", "Flag", "Stamp"]

def kotlin():
    out = ['package com.armstrang.baeum.ui.icons', '',
           'import androidx.compose.ui.graphics.Color',
           'import androidx.compose.ui.graphics.SolidColor',
           'import androidx.compose.ui.graphics.StrokeCap',
           'import androidx.compose.ui.graphics.StrokeJoin',
           'import androidx.compose.ui.graphics.vector.ImageVector',
           'import androidx.compose.ui.graphics.vector.addPathNodes',
           'import androidx.compose.ui.unit.dp', '',
           '// GENERATED by tools/hanji_icons.py — edit the Python source, not this file.',
           '/**',
           ' * BAEUM "Hanji Line" icons: 24dp grid, 1.75dp round strokes, duotone tone layer at 20%',
           ' * alpha. Layers are black so `Icon(tint = accent)` (SrcIn) keeps the duotone ratio.',
           ' * `*Off` variants drop the tone layer (unselected toggles / nav tabs).',
           ' */',
           'object HanjiIcons {']
    def emit(name, stroke, tone, solid):
        out.append(f'    val {name}: ImageVector by lazy {{')
        out.append(f'        hanji("{name}",')
        out.append('            stroke = listOf(' + ", ".join(f'"{p}"' for p in stroke) + '),')
        out.append('            tone = listOf(' + ", ".join(f'"{p}"' for p in tone) + '),')
        out.append('            solid = listOf(' + ", ".join(f'"{p}"' for p in solid) + ')')
        out.append('        )')
        out.append('    }')
    for name, (s, t, d) in ICONS.items():
        emit(name, s, t, d)
        if name in OUTLINE:
            emit(name + "Off", s, [], d)
    out += ['}', '',
            'private fun hanji(name: String, stroke: List<String>, tone: List<String>, solid: List<String>): ImageVector =',
            '    ImageVector.Builder(name = "Hanji.$name", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)',
            '        .apply {',
            '            tone.forEach { addPath(pathData = addPathNodes(it), fill = SolidColor(Color.Black), fillAlpha = 0.20f) }',
            '            solid.forEach { addPath(pathData = addPathNodes(it), fill = SolidColor(Color.Black)) }',
            '            stroke.forEach {',
            '                addPath(',
            '                    pathData = addPathNodes(it), stroke = SolidColor(Color.Black), strokeLineWidth = 1.75f,',
            '                    strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round',
            '                )',
            '            }',
            '        }.build()', '']
    return "\n".join(out)

def preview(path, accent="#A99BFF", bg="#141B33"):
    import cairosvg
    names = list(ICONS)
    cols = 7; cell = 132; rows = math.ceil(len(names) / cols)
    parts = [f'<svg xmlns="http://www.w3.org/2000/svg" width="{cols*cell}" height="{rows*cell}"><rect width="100%" height="100%" fill="{bg}"/>']
    for i, n in enumerate(names):
        s, t, d = ICONS[n]
        x = (i % cols) * cell + 18; y = (i // cols) * cell + 10
        g = f'<g transform="translate({x},{y}) scale(4)">'
        g += "".join(f'<path d="{p}" fill="{accent}" fill-opacity=".2"/>' for p in t)
        g += "".join(f'<path d="{p}" fill="{accent}"/>' for p in d)
        g += "".join(f'<path d="{p}" fill="none" stroke="{accent}" stroke-width="1.75" stroke-linecap="round" stroke-linejoin="round"/>' for p in s)
        g += '</g>'
        parts.append(g + f'<text x="{x+48}" y="{y+118}" fill="#9FAAC7" font-size="13" font-family="sans-serif" text-anchor="middle">{n}</text>')
    parts.append('</svg>')
    cairosvg.svg2png(bytestring="".join(parts).encode(), write_to=path)

if __name__ == "__main__":
    root = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
    dst = f"{root}/app/src/main/java/com/armstrang/baeum/ui/icons/HanjiIcons.kt"
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    open(dst, "w").write(kotlin())
    if "--preview" in sys.argv:
        preview("/tmp/look/hanji_sheet.png")
    print("icons:", len(ICONS))
