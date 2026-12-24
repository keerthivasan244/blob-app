"""Blob's app icon: the lilac jelly Mochi on a deep indigo tile, with two gold sparks.

One source for the Android adaptive icon (background, foreground and monochrome vector drawables),
an SVG preview and the Play Store's 512 px icon.

    python3 design/icon/icon.py          # writes the three drawables and design/icon/preview.svg
"""
import os
import re

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.normpath(os.path.join(HERE, '..', '..', 'app', 'src', 'main', 'res', 'drawable'))

# Mochi as in the owner's picture: a pale jelly bell on two small feet, closed happy eyes, a small smile
BODY = 'M100.0 45.5C107.3 45.5 115.7 46.8 122.0 48.5C128.3 50.2 133.0 52.8 138.0 56.0C143.0 59.2 148.0 63.7 152.0 68.0C156.0 72.3 159.2 77.2 162.0 82.0C164.8 86.8 167.0 92.0 169.0 97.0C171.0 102.0 172.2 107.2 174.0 112.0C175.8 116.8 178.0 121.7 180.0 126.0C182.0 130.3 184.6 134.3 186.0 138.0C187.4 141.7 188.4 144.8 188.5 148.0C188.6 151.2 188.2 154.1 186.5 157.0C184.8 159.9 182.1 163.2 178.0 165.5C173.9 167.8 168.7 169.7 162.0 171.0C155.3 172.3 148.3 173.0 138.0 173.5C127.7 174.0 112.7 174.0 100.0 174.0C87.3 174.0 72.3 174.0 62.0 173.5C51.7 173.0 44.7 172.3 38.0 171.0C31.3 169.7 26.1 167.8 22.0 165.5C17.9 163.2 15.2 159.9 13.5 157.0C11.8 154.1 11.4 151.2 11.5 148.0C11.6 144.8 12.6 141.7 14.0 138.0C15.4 134.3 18.0 130.3 20.0 126.0C22.0 121.7 24.2 116.8 26.0 112.0C27.8 107.2 29.0 102.0 31.0 97.0C33.0 92.0 35.2 86.8 38.0 82.0C40.8 77.2 44.0 72.3 48.0 68.0C52.0 63.7 57.0 59.2 62.0 56.0C67.0 52.8 71.7 50.2 78.0 48.5C84.3 46.8 92.7 45.5 100.0 45.5Z'
FEET = 'M43.5,171.5a15,7 0,1 0,30 0a15,7 0,1 0,-30 0zM123,171.5a15,7 0,1 0,30 0a15,7 0,1 0,-30 0z'
# the eyes and smile, traced from the picture (filled shapes)
FACE = 'M86.59 97.56L86.51 97.12L85.93 95.80L83.91 92.50L82.54 90.83L81.14 89.42L79.02 87.88L77.57 87.09L76.47 86.74L74.05 86.38L72.86 86.38L70.84 86.69L69.21 87.26L67.58 88.14L65.82 89.60L64.01 91.71L62.30 94.17L60.36 98.09L60.23 98.58L60.23 99.28L60.36 99.68L60.76 100.25L61.15 100.64L61.73 101.00L62.34 101.17L62.91 101.17L64.01 100.91L64.94 100.16L65.25 99.68L65.77 98.36L66.52 96.99L67.40 95.76L68.77 94.09L69.34 93.51L71.80 92.02L72.73 91.71L73.48 91.58L74.49 91.67L76.12 92.15L76.69 92.41L77.44 92.94L78.98 94.53L80.43 96.51L81.62 98.49L82.24 99.10L83.20 99.68L83.69 99.81L84.39 99.81L84.92 99.72L85.40 99.50L85.80 99.24L86.29 98.71L86.51 98.18ZM112.47 98.88L112.12 98.05L111.51 97.48L110.76 97.08L110.27 96.99L109.79 97.04L109.04 97.34L108.34 97.92L107.63 98.80L106.66 99.72L105.12 100.51L102.79 101.04L99.75 101.04L98.65 100.86L97.11 100.34L95.70 99.37L94.43 98.00L93.81 97.48L93.11 97.12L92.32 97.08L91.57 97.34L90.73 98.05L90.33 98.97L90.33 99.81L90.47 100.34L90.73 100.86L91.35 101.75L92.18 102.58L93.42 103.51L95.31 104.52L96.72 105.00L98.70 105.40L100.11 105.53L102.26 105.57L104.73 105.31L106.00 105.00L107.24 104.56L108.86 103.77L109.66 103.29L110.76 102.32L112.17 100.56L112.47 99.72ZM116.43 97.17L116.48 97.74L116.70 98.31L116.96 98.66L117.58 99.19L118.28 99.46L118.99 99.46L120.04 99.15L120.62 98.80L121.19 98.18L121.67 97.30L122.82 95.63L124.18 93.95L125.19 92.99L126.47 92.11L127.97 91.45L128.76 91.27L129.60 91.27L130.74 91.53L131.84 92.06L133.07 92.85L134.57 94.35L135.67 95.80L136.77 97.56L137.17 98.49L137.69 99.37L138.53 100.07L139.28 100.42L139.81 100.56L140.33 100.60L140.95 100.47L141.57 100.12L141.96 99.76L142.27 99.37L142.54 98.66L142.54 98.00L142.23 97.08L140.95 94.44L140.38 93.47L138.84 91.27L136.90 89.25L135.36 88.06L133.12 86.74L131.66 86.30L129.46 85.99L128.41 86.03L127.44 86.25L126.51 86.34L125.33 86.65L124.05 87.22L122.46 88.28L120.88 89.77L119.38 91.58L118.02 93.69L116.92 95.63L116.61 96.33Z'
GLOSS = 'M52,65a20,20 0,1 0,40 0a20,20 0,1 0,-40 0z'
# two gold sparks above his right side, as in the design (in icon units, 108 x 108)
SPARKS = 'M68.5,29L70,34.6M73.8,36.6L78,33'

# Mochi is 177 x 133 units with his feet; at 0.31 he is 55 dp wide, so he stays inside the
# 66 dp safe circle that every launcher mask keeps (launchers show the middle 72 dp of the 108)
S, TX, TY = 0.31, 23.0, 21.9

LIGHT, MAIN, INK = 'E2C9E2', 'A893C5', '1E1230'


def svg(mask=None, size=108, full=False, uid='i'):
    m = {'circle': '<circle cx="54" cy="54" r="36"/>', 'squircle': '<rect x="18" y="18" width="72" height="72" rx="24"/>',
         'square': '<rect x="18" y="18" width="72" height="72" rx="14"/>'}.get(mask)
    vb = '0 0 108 108' if full else '18 18 72 72'
    clip = f'<clipPath id="m{uid}">{m}</clipPath>' if m else ''
    return f'''<svg xmlns="http://www.w3.org/2000/svg" viewBox="{vb}" width="{size}" height="{size}"><defs>{clip}
<radialGradient id="bg{uid}" gradientUnits="userSpaceOnUse" cx="54" cy="60" r="62"><stop offset="0" stop-color="#3A2C6E"/><stop offset="0.6" stop-color="#221A44"/><stop offset="1" stop-color="#15112B"/></radialGradient>
<radialGradient id="glow{uid}" gradientUnits="userSpaceOnUse" cx="54" cy="58" r="34"><stop offset="0" stop-color="#8B6FF0" stop-opacity="0.55"/><stop offset="1" stop-color="#8B6FF0" stop-opacity="0"/></radialGradient>
<linearGradient id="b{uid}" gradientUnits="userSpaceOnUse" x1="0" y1="55.8" x2="0" y2="174"><stop offset="0" stop-color="#{LIGHT}"/><stop offset="1" stop-color="#{MAIN}"/></linearGradient>
<linearGradient id="sh{uid}" gradientUnits="userSpaceOnUse" x1="82.3" y1="0" x2="188.5" y2="0"><stop offset="0" stop-color="#3A2463" stop-opacity="0"/><stop offset="1" stop-color="#3A2463" stop-opacity="0.16"/></linearGradient>
<linearGradient id="base{uid}" gradientUnits="userSpaceOnUse" x1="0" y1="138" x2="0" y2="174"><stop offset="0" stop-color="#3A2463" stop-opacity="0"/><stop offset="1" stop-color="#3A2463" stop-opacity="0.16"/></linearGradient>
<linearGradient id="ink{uid}" gradientUnits="userSpaceOnUse" x1="0" y1="45.5" x2="0" y2="174"><stop offset="0" stop-color="#{INK}" stop-opacity="0.22"/><stop offset="0.55" stop-color="#{INK}" stop-opacity="0.42"/><stop offset="1" stop-color="#{INK}" stop-opacity="0.55"/></linearGradient>
<linearGradient id="rim{uid}" gradientUnits="userSpaceOnUse" x1="11.5" y1="0" x2="73.5" y2="0"><stop offset="0" stop-color="#FFFFFF" stop-opacity="0.5"/><stop offset="1" stop-color="#FFFFFF" stop-opacity="0"/></linearGradient>
<radialGradient id="gl{uid}" gradientUnits="userSpaceOnUse" cx="72" cy="65" r="20"><stop offset="0" stop-color="#FFF6FA" stop-opacity="0.9"/><stop offset="0.72" stop-color="#FFF6FA" stop-opacity="0.7"/><stop offset="1" stop-color="#FFF6FA" stop-opacity="0"/></radialGradient>
<clipPath id="bc{uid}"><path d="{BODY}"/></clipPath></defs>
<g clip-path="{f'url(#m{uid})' if m else 'none'}">
<rect width="108" height="108" fill="url(#bg{uid})"/>
<ellipse cx="54" cy="58" rx="40" ry="34" fill="url(#glow{uid})"/>
<ellipse cx="54" cy="77.8" rx="25" ry="3" fill="#0B0820" fill-opacity="0.55"/>
<g transform="translate({TX} {TY}) scale({S})">
<path d="{FEET}" fill="#{MAIN}"/><path d="{FEET}" fill="#{INK}" fill-opacity="0.22" stroke="#{INK}" stroke-opacity="0.5" stroke-width="3.6"/>
<path d="{BODY}" fill="url(#b{uid})"/>
<path d="{BODY}" fill="url(#sh{uid})"/>
<g clip-path="url(#bc{uid})"><path d="{BODY}" fill="none" stroke="url(#rim{uid})" stroke-width="12"/><path d="{BODY}" fill="url(#base{uid})"/></g>
<g transform="rotate(-24 72 65) translate(72 65) scale(1 0.55) translate(-72 -65)"><path d="{GLOSS}" fill="url(#gl{uid})"/></g>
<path d="{BODY}" fill="none" stroke="#{MAIN}" stroke-width="3.8"/><path d="{BODY}" fill="none" stroke="url(#ink{uid})" stroke-width="3.8"/>
<path d="{FACE}" fill="#271D37" stroke="#FFF4FA" stroke-opacity="0.5" stroke-width="2.2" stroke-linejoin="round" paint-order="stroke"/>
</g>
<path d="{SPARKS}" fill="none" stroke="#FFC94D" stroke-width="2.6" stroke-linecap="round"/>
</g></svg>'''


HEAD = ('<?xml version="1.0" encoding="utf-8"?>\n<!-- Blob\'s app icon: the lilac jelly Mochi on a deep indigo tile. '
        'Generated by design/icon/icon.py; edit that, not this. -->\n')
VEC = ('<vector xmlns:android="http://schemas.android.com/apk/res/android"\n    xmlns:aapt="http://schemas.android.com/aapt"\n'
       '    android:width="108dp" android:height="108dp" android:viewportWidth="108" android:viewportHeight="108">\n')


def g(kind, gtype, items, **a):
    attrs = ' '.join(f'android:{k}="{v}"' for k, v in a.items())
    stops = ''.join(f'\n                <item android:offset="{o}" android:color="#{c}" />' for o, c in items)
    return (f'\n            <aapt:attr name="android:{kind}">\n                <gradient android:type="{gtype}" {attrs}>{stops}'
            f'\n                </gradient>\n            </aapt:attr>')


def background():
    return HEAD + VEC + (
        '    <path android:pathData="M0,0h108v108h-108Z">' +
        g('fillColor', 'radial', [(0, 'FF3A2C6E'), (0.6, 'FF221A44'), (1, 'FF15112B')], centerX=54, centerY=60, gradientRadius=62) +
        '\n    </path>\n    <path android:pathData="M14,58a40,34 0,1 0,80 0a40,34 0,1 0,-80 0z">' +
        g('fillColor', 'radial', [(0, '8C8B6FF0'), (1, '008B6FF0')], centerX=54, centerY=58, gradientRadius=38) +
        '\n    </path>\n</vector>\n')


def mochi_vd(ind='        '):
    """Mochi's vector-drawable paths, in his own 200-unit space."""
    return (
        f'{ind}<path android:fillColor="#FF{MAIN}" android:pathData="{FEET}" />\n'
        f'{ind}<path android:fillColor="#38{INK}" android:strokeColor="#80{INK}" android:strokeWidth="3.6" android:pathData="{FEET}" />\n'
        f'{ind}<path android:pathData="{BODY}">' + g('fillColor', 'linear', [(0, 'FF' + LIGHT), (1, 'FF' + MAIN)], startX=0, startY=55.8, endX=0, endY=174) + f'\n{ind}</path>\n'
        f'{ind}<path android:pathData="{BODY}">' + g('fillColor', 'linear', [(0, '003A2463'), (1, '293A2463')], startX=82.3, startY=0, endX=188.5, endY=0) + f'\n{ind}</path>\n'
        f'{ind}<group>\n{ind}    <clip-path android:pathData="{BODY}" />\n'
        f'{ind}    <path android:strokeWidth="12" android:pathData="{BODY}">' + g('strokeColor', 'linear', [(0, '80FFFFFF'), (1, '00FFFFFF')], startX=11.5, startY=0, endX=73.5, endY=0) + f'\n{ind}    </path>\n'
        f'{ind}    <path android:pathData="{BODY}">' + g('fillColor', 'linear', [(0, '003A2463'), (1, '293A2463')], startX=0, startY=138, endX=0, endY=174) + f'\n{ind}    </path>\n'
        f'{ind}</group>\n'
        f'{ind}<group android:pivotX="72" android:pivotY="65" android:scaleY="0.55" android:rotation="-24">\n'
        f'{ind}    <path android:pathData="{GLOSS}">' + g('fillColor', 'radial', [(0, 'E6FFF6FA'), (0.72, 'B3FFF6FA'), (1, '00FFF6FA')], centerX=72, centerY=65, gradientRadius=20) + f'\n{ind}    </path>\n'
        f'{ind}</group>\n'
        f'{ind}<path android:strokeColor="#FF{MAIN}" android:strokeWidth="3.8" android:pathData="{BODY}" />\n'
        f'{ind}<path android:strokeWidth="3.8" android:pathData="{BODY}">' + g('strokeColor', 'linear', [(0, '38' + INK), (0.55, '6B' + INK), (1, '8C' + INK)], startX=0, startY=45.5, endX=0, endY=174) + f'\n{ind}</path>\n'
        f'{ind}<path android:strokeColor="#80FFF4FA" android:strokeWidth="2.2" android:strokeLineJoin="round" android:pathData="{FACE}" />\n'
        f'{ind}<path android:fillColor="#FF271D37" android:pathData="{FACE}" />\n')


def foreground():
    return HEAD + VEC + (
        '    <path android:fillColor="#8C0B0820" android:pathData="M29,77.8a25,3 0,1 0,50 0a25,3 0,1 0,-50 0z" />\n'
        f'    <group android:translateX="{TX}" android:translateY="{TY}" android:scaleX="{S}" android:scaleY="{S}">\n'
        + mochi_vd() +
        '    </group>\n'
        f'    <path android:strokeColor="#FFFFC94D" android:strokeWidth="2.6" android:strokeLineCap="round" android:pathData="{SPARKS}" />\n'
        '</vector>\n')


def stroke_shape(d, w, n=24):
    """A stroked curve (cubic segments, round ends) as a filled outline, to cut out of a silhouette."""
    import math
    out = []
    for seg in re.findall(r'M([\d.,-]+)C([\d.,-]+) ([\d.,-]+) ([\d.,-]+)', d):
        P = [tuple(map(float, q.split(','))) for q in seg]
        pts = []
        for i in range(n + 1):
            t = i / n
            x = sum(c * P[k][0] for k, c in enumerate([(1-t)**3, 3*(1-t)**2*t, 3*(1-t)*t*t, t**3]))
            y = sum(c * P[k][1] for k, c in enumerate([(1-t)**3, 3*(1-t)**2*t, 3*(1-t)*t*t, t**3]))
            pts.append((x, y))
        L, R = [], []
        for i, (x, y) in enumerate(pts):
            ax, ay = pts[max(i-1, 0)]; bx, by = pts[min(i+1, n)]
            dx, dy = bx - ax, by - ay; m = math.hypot(dx, dy) or 1
            nx, ny = -dy / m * w / 2, dx / m * w / 2
            L.append((x + nx, y + ny)); R.append((x - nx, y - ny))
        poly = L + R[::-1]
        out.append('M' + ' '.join(f'{x:.2f},{y:.2f}' for x, y in poly) + 'Z')
        r = w / 2
        for (x, y) in (pts[0], pts[-1]):
            out.append(f'M{x - r:.2f},{y:.2f}a{r},{r} 0,1 0,{2*r},0a{r},{r} 0,1 0,{-2*r},0z')
    return ''.join(out)


def monochrome():
    # one colour: the system tints it. Mochi's bell and feet with his face cut out, and the sparks
    return HEAD + VEC + (
        f'    <group android:translateX="{TX}" android:translateY="{TY}" android:scaleX="{S}" android:scaleY="{S}">\n'
        f'        <path android:fillColor="#FFFFFFFF" android:pathData="{FEET}" />\n'
        f'        <path android:fillColor="#FFFFFFFF" android:fillType="evenOdd" android:pathData="{BODY}{FACE}" />\n'
        '    </group>\n'
        f'    <path android:strokeColor="#FFFFFFFF" android:strokeWidth="2.6" android:strokeLineCap="round" android:pathData="{SPARKS}" />\n'
        '</vector>\n')


def widget_preview():
    return ('<?xml version="1.0" encoding="utf-8"?>\n<!-- Mochi as in the house, for the widget picker. The live widget draws him in your colour and hat.'
            ' Generated by design/icon/icon.py. -->\n'
            '<vector xmlns:android="http://schemas.android.com/apk/res/android"\n    xmlns:aapt="http://schemas.android.com/aapt"\n'
            '    android:width="120dp" android:height="120dp" android:viewportWidth="200" android:viewportHeight="200">\n'
            '    <path android:fillColor="#2E1F1B4D" android:pathData="M30,180a70,9 0,1 0,140 0a70,9 0,1 0,-140 0z" />\n'
            + mochi_vd('    ') + '</vector>\n')


if __name__ == '__main__':
    for name, body in [('ic_launcher_background', background()), ('ic_launcher_foreground', foreground()),
                       ('ic_launcher_monochrome', monochrome()), ('widget_preview_blob', widget_preview())]:
        open(os.path.join(RES, name + '.xml'), 'w').write(body)
    open(os.path.join(HERE, 'preview.svg'), 'w').write(svg())
    print('wrote the three icon drawables and design/icon/preview.svg')
