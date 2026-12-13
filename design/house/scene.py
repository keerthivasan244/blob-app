from geo import P, pts
R = lambda v: round(v, 1)

def cloud(cx, cy, s, fill, op=1):
    return (f'<g opacity="{op}" fill="{fill}"><ellipse cx="{R(cx)}" cy="{R(cy)}" rx="{R(14*s)}" ry="{R(6*s)}"/>'
            f'<circle cx="{R(cx-6*s)}" cy="{R(cy-4*s)}" r="{R(6*s)}"/><circle cx="{R(cx+4*s)}" cy="{R(cy-6*s)}" r="{R(7.5*s)}"/></g>')

def window_scene(wid, X, Y, W, H):
    """Live view through a window: sky, sun or moon, drifting clouds, a swaying tree, rain and lightning."""
    hz = Y + H * 0.72
    o = [f'<clipPath id="{wid}"><rect x="{X}" y="{Y}" width="{W}" height="{H}"/></clipPath>', f'<g clip-path="url(#{wid})">']
    # skies
    o.append(f'<sc-if value="{{{{wSun}}}}" hint-placeholder-val="{{{{ true }}}}"><rect x="{X}" y="{Y}" width="{W}" height="{H}" fill="url(#skyDay)"/>'
             f'<circle class="pulse" cx="{R(X+W*0.74)}" cy="{R(Y+H*0.2)}" r="{R(W*0.2)}" fill="#FFE9A8" opacity="0.5"/>'
             f'<circle cx="{R(X+W*0.74)}" cy="{R(Y+H*0.2)}" r="{R(W*0.1)}" fill="#FFD66B"/></sc-if>')
    o.append(f'<sc-if value="{{{{wRain}}}}" hint-placeholder-val="{{{{ false }}}}"><rect x="{X}" y="{Y}" width="{W}" height="{H}" fill="url(#skyRain)"/></sc-if>')
    o.append(f'<sc-if value="{{{{wStorm}}}}" hint-placeholder-val="{{{{ false }}}}"><rect x="{X}" y="{Y}" width="{W}" height="{H}" fill="url(#skyStorm)"/>'
             f'<rect class="flash" x="{X}" y="{Y}" width="{W}" height="{H}" fill="#E9E6FF"/>'
             f'<path class="flash" d="M{R(X+W*0.36)} {Y} l-6 {R(H*0.26)} h7 l-9 {R(H*0.3)} l16 -{R(H*0.36)} h-7 l6 -{R(H*0.2)}z" fill="#FFF6C8"/></sc-if>')
    o.append(f'<sc-if value="{{{{wNight}}}}" hint-placeholder-val="{{{{ false }}}}"><rect x="{X}" y="{Y}" width="{W}" height="{H}" fill="url(#skyNight)"/>'
             f'<circle cx="{R(X+W*0.72)}" cy="{R(Y+H*0.2)}" r="{R(W*0.1)}" fill="#FFF4CC"/><circle cx="{R(X+W*0.72+W*0.05)}" cy="{R(Y+H*0.2-W*0.03)}" r="{R(W*0.09)}" fill="#26245E"/>'
             f'<g class="tw" fill="#FFFFFF"><circle cx="{R(X+W*0.14)}" cy="{R(Y+H*0.12)}" r="1.4"/><circle cx="{R(X+W*0.4)}" cy="{R(Y+H*0.3)}" r="1.1"/></g>'
             f'<g class="tw2" fill="#FFFFFF"><circle cx="{R(X+W*0.3)}" cy="{R(Y+H*0.1)}" r="1"/><circle cx="{R(X+W*0.55)}" cy="{R(Y+H*0.42)}" r="1.3"/></g></sc-if>')
    # drifting clouds (light by day, grey in rain)
    o.append('<sc-if value="{{wSun}}" hint-placeholder-val="{{ true }}">'
             f'<g class="drift1">{cloud(X-10, Y+H*0.3, W/80, "#FFFFFF", 0.95)}</g>'
             f'<g class="drift2">{cloud(X-40, Y+H*0.15, W/110, "#FFFFFF", 0.85)}</g>'
             f'<g class="fly"><path d="M{R(X-20)} {R(Y+H*0.4)}q3-3 6 0q3-3 6 0" stroke="#4E4A70" stroke-width="1.4" fill="none" stroke-linecap="round"/></g></sc-if>')
    o.append('<sc-if value="{{wet}}" hint-placeholder-val="{{ false }}">'
             f'<g class="drift3">{cloud(X-20, Y+H*0.16, W/70, "#8E96B0", 0.95)}</g>'
             f'<g class="drift4">{cloud(X-50, Y+H*0.3, W/85, "#A6ADC4", 0.9)}</g>'
             f'<g class="drift1">{cloud(X+W*0.3, Y+H*0.08, W/75, "#7D85A0", 0.9)}</g></sc-if>')
    o.append('<sc-if value="{{wNight}}" hint-placeholder-val="{{ false }}">'
             f'<g class="drift2">{cloud(X-30, Y+H*0.35, W/90, "#4A4690", 0.8)}</g></sc-if>')
    # hills and a tree that sways with the wind
    o.append(f'<path d="M{X} {R(hz)}C{R(X+W*0.25)} {R(hz-H*0.08)} {R(X+W*0.5)} {R(hz-H*0.05)} {R(X+W*0.62)} {R(hz-H*0.01)}S{R(X+W*0.9)} {R(hz-H*0.07)} {X+W} {R(hz-H*0.03)}V{Y+H}H{X}Z" fill="{{{{hillFar}}}}"/>')
    o.append(f'<path d="M{X} {R(hz+H*0.1)}C{R(X+W*0.3)} {R(hz+H*0.02)} {R(X+W*0.6)} {R(hz+H*0.06)} {X+W} {R(hz+H*0.04)}V{Y+H}H{X}Z" fill="{{{{hillNear}}}}"/>')
    tx, tb = X + W * 0.24, hz + H * 0.03
    th = H * 0.32
    o.append(f'<g class="{{{{swayClass}}}}"><path d="M{R(tx-1.5)} {R(tb)}h3l-0.6 -{R(th*0.45)}h-1.8z" fill="#7A5134"/>'
             f'<ellipse cx="{R(tx)}" cy="{R(tb-th*0.62)}" rx="{R(W*0.1)}" ry="{R(th*0.34)}" fill="{{{{treeCol}}}}"/>'
             f'<ellipse cx="{R(tx-W*0.04)}" cy="{R(tb-th*0.7)}" rx="{R(W*0.05)}" ry="{R(th*0.18)}" fill="#FFFFFF" opacity="0.12"/></g>')
    # rain: a loop of slanted streaks, plus drops sliding down the glass
    rain = []
    for c in range(-2, int(W / 7) + 3):
        for r_ in range(0, int((H + 40) / 20) + 1):
            x = X + c * 7 + (r_ % 2) * 3.5
            y = Y - 40 + r_ * 20
            rain.append(f'M{R(x)} {R(y)}l-2.4 8')
    o.append('<sc-if value="{{wet}}" hint-placeholder-val="{{ false }}">'
             f'<g class="rainfall"><path d="{" ".join(rain)}" stroke="#DDE6FF" stroke-opacity="0.75" stroke-width="1.1" stroke-linecap="round"/></g>'
             f'<g fill="#EAF0FF" opacity="0.8"><ellipse class="slide1" cx="{R(X+W*0.2)}" cy="{R(Y+H*0.2)}" rx="1.6" ry="2.2"/><ellipse class="slide2" cx="{R(X+W*0.66)}" cy="{R(Y+H*0.12)}" rx="1.4" ry="2"/>'
             f'<ellipse class="slide3" cx="{R(X+W*0.45)}" cy="{R(Y+H*0.5)}" rx="1.5" ry="2.1"/><circle cx="{R(X+W*0.82)}" cy="{R(Y+H*0.6)}" r="1.2"/><circle cx="{R(X+W*0.12)}" cy="{R(Y+H*0.7)}" r="1"/></g></sc-if>')
    o.append('</g>')
    # glass reflection
    o.append(f'<path d="M{R(X+W*0.08)} {R(Y+H*0.55)}L{R(X+W*0.42)} {Y+2}h{R(W*0.1)}L{R(X+W*0.12)} {R(Y+H*0.72)}z" fill="#FFFFFF" opacity="0.14"/>')
    return "".join(o)

def ground_window():
    # opening on the back wall, glass set back (recessed) by depth s=0.94
    ox0, oy0, ox1, oy1 = 153, 155, 243, 287
    g0 = P(ox0 - 195, oy0, 0.94); g1 = P(ox1 - 195, oy1, 0.94)
    o = ['<rect x="146" y="148" width="104" height="146" rx="5" fill="#FFFFFF" stroke="#D9CCF7" stroke-width="2"/>']
    o.append(f'<rect x="{ox0}" y="{oy0}" width="{ox1-ox0}" height="{oy1-oy0}" fill="#E6DEFA"/>')
    X, Y = g0[0], g0[1]; W = g1[0] - X; H = oy1 - Y
    o.append(window_scene('winG', X, Y, round(W, 1), round(H, 1)))
    # reveals: left and right jambs and the soffit, all seen in perspective
    o.append(f'<polygon points="{ox0},{oy0} {X},{Y} {X},{oy1} {ox0},{oy1}" fill="#EDE6FC"/>')
    o.append(f'<polygon points="{ox1},{oy0} {g1[0]},{Y} {g1[0]},{oy1} {ox1},{oy1}" fill="#E2D9F7"/>')
    o.append(f'<polygon points="{ox0},{oy0} {ox1},{oy0} {g1[0]},{Y} {X},{Y}" fill="#D8CDF3"/>')
    mx = round((X + g1[0]) / 2, 1); my = round(Y + H * 0.48, 1)
    o.append(f'<path d="M{mx} {Y}V{oy1}M{X} {my}H{g1[0]}" stroke="#FFFFFF" stroke-width="4.5"/>')
    o.append(f'<path d="M{mx+2.2} {Y}V{oy1}M{X} {my+2.2}H{g1[0]}" stroke="#3B2A6B" stroke-opacity="0.12" stroke-width="1.2"/>')
    # sill, with its shadow on the wall
    o.append('<rect x="138" y="288" width="120" height="8" rx="2" fill="#FFFFFF" stroke="#D9CCF7" stroke-width="1.5"/><rect x="140" y="296" width="116" height="3" fill="#F1ECFD"/>'
             '<path d="M142 300h112" stroke="#3B2A6B" stroke-opacity="0.12" stroke-width="4"/>')
    # rod and curtains with soft gathers
    o.append('<path d="M128 142H268" stroke="#A86A43" stroke-width="4" stroke-linecap="round"/><circle cx="127" cy="142" r="4.5" fill="#8A5634"/><circle cx="269" cy="142" r="4.5" fill="#8A5634"/>')
    o.append(curtain(132, 156, 144, 318, 'url(#curtain)', '#E2648C', left=True))
    o.append(curtain(240, 264, 144, 318, 'url(#curtain)', '#E2648C', left=False))
    return "".join(o), (X, Y, W, H, mx, my)

def curtain(x0, x1, y0, y1, fill, line, left):
    w = x1 - x0
    # gathered at the rod, tied back gently at 2/3 height, falling to the hem
    if left:
        d = (f'M{x0} {y0}H{x1}C{x1-2} {y0+60} {x1+4} {y0+110} {x1-4} {y0+122}C{x1-6} {y0+140} {x1-2} {y1-y0+y0-20} {x1+2} {y1}'
             f'H{x0+2}C{x0+4} {y0+120} {x0-2} {y0+60} {x0} {y0}Z')
    else:
        d = (f'M{x1} {y0}H{x0}C{x0+2} {y0+60} {x0-4} {y0+110} {x0+4} {y0+122}C{x0+6} {y0+140} {x0+2} {y1-20} {x0-2} {y1}'
             f'H{x1-2}C{x1-4} {y0+120} {x1+2} {y0+60} {x1} {y0}Z')
    folds = "".join(f'<path d="M{x0+w*f:.1f} {y0+2}C{x0+w*f+1.5:.1f} {y0+60} {x0+w*f-1.5:.1f} {y0+120} {x0+w*f+1:.1f} {y1-2}" stroke="{line}" stroke-opacity="0.35" stroke-width="1.2" fill="none"/>' for f in (0.3, 0.62))
    rings = "".join(f'<circle cx="{x0+w*f:.1f}" cy="{y0-1}" r="2.2" fill="none" stroke="#8A5634" stroke-width="1.2"/>' for f in (0.15, 0.5, 0.85))
    return f'<path d="{d}" fill="{fill}"/>{folds}{rings}'

def up_window():
    ox0, oy0, ox1, oy1 = 226, 156, 290, 234
    g0 = P(ox0 - 195, oy0, 0.95); g1 = P(ox1 - 195, oy1, 0.95)
    X, Y = ox0, g0[1]; W = round(g1[0] - ox0, 1); H = round(oy1 - Y, 1)
    o = ['<rect x="220" y="150" width="76" height="90" rx="5" fill="#FFFFFF" stroke="#E2D6FA" stroke-width="2"/>',
         f'<rect x="{ox0}" y="{oy0}" width="{ox1-ox0}" height="{oy1-oy0}" fill="#E6DEFA"/>']
    o.append(window_scene('winF', X, Y, W, H))
    o.append(f'<polygon points="{ox1},{oy0} {g1[0]},{Y} {g1[0]},{oy1} {ox1},{oy1}" fill="#E2D9F7"/>')
    o.append(f'<polygon points="{ox0},{oy0} {ox1},{oy0} {g1[0]},{Y} {ox0},{Y}" fill="#D8CDF3"/>')
    mx = round(X + W / 2, 1); my = round(Y + H * 0.48, 1)
    o.append(f'<path d="M{mx} {Y}V{oy1}M{X} {my}H{g1[0]}" stroke="#FFFFFF" stroke-width="3.5"/>')
    o.append('<rect x="214" y="238" width="88" height="7" rx="2" fill="#FFFFFF" stroke="#E2D6FA"/><path d="M216 246h84" stroke="#3B2A6B" stroke-opacity="0.1" stroke-width="3"/>')
    o.append('<path d="M206 144H310" stroke="#A86A43" stroke-width="3.5" stroke-linecap="round"/><circle cx="205" cy="144" r="3.5" fill="#8A5634"/><circle cx="311" cy="144" r="3.5" fill="#8A5634"/>')
    o.append(curtain(208, 224, 146, 250, 'url(#curtainB)', '#5FA889', True))
    o.append(curtain(292, 308, 146, 250, 'url(#curtainB)', '#5FA889', False))
    return "".join(o)

def sun_patch():
    """Sunlight through the window lands on the floor. Light comes straight in, about 50 degrees high,
    so the patch is the window shape projected forward, edges running to the vanishing point."""
    Z0, t = 600.0, 1.19
    s_of = lambda h: Z0 / (Z0 - (520 - h) / t)
    panes = [(-42, 0.5), (5.5, 48)]
    bands = [(224, 287), (155, 218)]
    o = []
    for (h0, h1) in bands:
        sa, sb = s_of(h1), s_of(h0)
        for (a, b) in panes:
            q = [P(a, 520, sa), P(b, 520, sa), P(b, 520, sb), P(a, 520, sb)]
            o.append(f'<polygon points="{pts(q)}"/>')
    return ('<sc-if value="{{wSun}}" hint-placeholder-val="{{ true }}"><g fill="#FFF3C4" opacity="0.38">' + "".join(o) + '</g></sc-if>')
