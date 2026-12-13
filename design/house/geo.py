# Perspective helpers for the room: vanishing point (195,330); back wall x 80..310, y 120..520 (world height h: 520 = floor)
VX, VY = 195, 330
def P(xw_scale_x, h, s):
    """xw: world x offset from centre at back wall scale (back wall spans -115..115); h: back-wall y; s: depth scale (1 = back wall)."""
    return (round(VX + xw_scale_x * s, 1), round(VY + (h - VY) * s, 1))
def pts(lst): return " ".join(f"{x},{y}" for x, y in lst)

def planks():
    out = []
    cols = ['#D49C73', '#DDA880', '#CF956B', '#D8A47C']
    for i in range(-9, 19):
        xb0 = 80 + i * 23; xb1 = xb0 + 23
        f = (844 - VY) / (520 - VY)
        xf0 = VX + (xb0 - VX) * f; xf1 = VX + (xb1 - VX) * f
        out.append(f'<polygon points="{xb0},520 {xb1},520 {xf1:.1f},844 {xf0:.1f},844" fill="{cols[i % 4]}"/>')
        y = 560 + ((i * 97) % 250)
        k = (y - VY) / (520 - VY)
        out.append(f'<path d="M{VX + (xb0 - VX) * k:.1f} {y}H{VX + (xb1 - VX) * k:.1f}" stroke="#B97D55" stroke-width="1.5" opacity="0.7"/>')
        out.append(f'<path d="M{xb0} 520L{xf0:.1f} 844" stroke="#B97D55" stroke-width="1" opacity="0.55"/>')
    return "\n".join(out)

def side_band(h0, h1, fill, extra=''):
    # band on both side walls between heights h0..h1 (back-wall y), from back corner (s=1) to the screen edge (s=1.7)
    L = [P(-115, h0, 1), P(-115, h1, 1), P(-115, h1, 1.75), P(-115, h0, 1.75)]
    R = [P(115, h0, 1), P(115, h1, 1), P(115, h1, 1.75), P(115, h0, 1.75)]
    return f'<polygon points="{pts(L)}" fill="{fill}" {extra}/><polygon points="{pts(R)}" fill="{fill}" {extra}/>'

def stairs_up():
    n = 9; rise = 30
    s = [2.0 - k * (1.0 / n) for k in range(n + 1)]
    wall = lambda sk: -115; inner = lambda sk: -65
    parts = []
    # side panel (faces into the room)
    prof = []
    for k in range(n):
        base = 520 - k * rise; top = 520 - (k + 1) * rise
        prof += [P(-65, base, s[k]), P(-65, top, s[k]), P(-65, top, s[k + 1])]
    prof += [P(-65, 520, s[n]), P(-65, 520, s[0])]
    parts.append(f'<polygon points="{pts(prof)}" fill="url(#stairSide)" stroke="#9E7AD8" stroke-width="1.5"/>')
    # panel moulding on the side
    parts.append(f'<polygon points="{pts([P(-65, 505, s[0]-0.06), P(-65, 505, s[n]+0.05), P(-65, 300, s[n]+0.05)])}" fill="none" stroke="#FFFFFF" stroke-opacity="0.55" stroke-width="2"/>')
    for k in range(n - 1, -1, -1):
        base = 520 - k * rise; top = 520 - (k + 1) * rise
        riser = [P(-115, base, s[k]), P(-65, base, s[k]), P(-65, top, s[k]), P(-115, top, s[k])]
        parts.append(f'<polygon points="{pts(riser)}" fill="#F7F2FF" stroke="#D9CCF7" stroke-width="1"/>')
        if top > VY - 2:
            tread = [P(-115, top, s[k]), P(-65, top, s[k]), P(-65, top, s[k + 1]), P(-115, top, s[k + 1])]
            parts.append(f'<polygon points="{pts(tread)}" fill="#C98A5E"/>')
            nose = [P(-115, top, s[k]), P(-65, top, s[k])]
            parts.append(f'<path d="M{nose[0][0]} {nose[0][1]}L{nose[1][0]} {nose[1][1]}" stroke="#A86A43" stroke-width="2.5"/>')
    # banister
    rail = [P(-65, 520 - (k + 1) * rise - 75, s[k]) for k in range(n)]
    for k in range(n):
        a = P(-65, 520 - (k + 1) * rise, s[k]); b = rail[k]
        parts.append(f'<path d="M{a[0]} {a[1]}L{b[0]} {b[1]}" stroke="#FFFFFF" stroke-width="{max(1.5, 3.2 * s[k] / 2):.1f}"/>')
    post_b = P(-65, 520, s[0]); post_t = P(-65, 520 - 125, s[0])
    parts.append(f'<rect x="{post_b[0]-7}" y="{post_t[1]}" width="14" height="{post_b[1]-post_t[1]}" rx="3" fill="#A86A43"/><rect x="{post_b[0]-9}" y="{post_t[1]-8}" width="18" height="10" rx="4" fill="#8A5634"/>')
    rp = [post_t] + rail[1:]
    parts.append(f'<polyline points="{pts(rp)}" fill="none" stroke="#8A5634" stroke-width="6" stroke-linecap="round" stroke-linejoin="round"/>')
    parts.append(f'<polyline points="{pts(rp)}" fill="none" stroke="#B9804A" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" transform="translate(0 -1.5)"/>')
    # stairwell opening above the top step
    op = [P(-115, 120, 1.0), P(-115, 120 + 0, 1.32), P(-115, 520 - n * rise, 1.32), P(-115, 520 - n * rise, 1.0)]
    return "\n".join(parts), f'<polygon points="{pts(op)}" fill="url(#stairwell)"/>'

def stairs_down():
    s0, s1 = 2.05, 1.42
    hole = [P(-118, 520, s0), P(-62, 520, s0), P(-62, 520, s1), P(-118, 520, s1)]
    parts = [f'<polygon points="{pts(hole)}" fill="url(#holeGrad)"/>']
    # top steps visible going down
    for i, (sa, sb) in enumerate([(1.55, 1.42), (1.70, 1.55), (1.86, 1.70)]):
        h = 520 + (i + 1) * 30
        st = [P(-118, h, sa), P(-62, h, sa), P(-62, h, sb), P(-118, h, sb)]
        parts.append(f'<polygon points="{pts(st)}" fill="{["#B07A52", "#9A6844", "#855838"][i]}"/>')
    # floor edge trim around the hole
    parts.append(f'<polygon points="{pts(hole)}" fill="none" stroke="#8A5634" stroke-width="4" stroke-linejoin="round"/>')
    # railing: along the inner edge and the back edge
    railh = 520 - 80
    a, b, c = P(-62, railh, s0), P(-62, railh, s1), P(-118, railh, s1)
    for sx in [s0, (s0 + s1) / 2, s1]:
        f, t = P(-62, 520, sx), P(-62, railh, sx)
        parts.append(f'<path d="M{f[0]} {f[1]}L{t[0]} {t[1]}" stroke="#FFFFFF" stroke-width="{3 * sx / 2:.1f}"/>')
    for xw in [-100, -82]:
        f, t = P(xw, 520, s1), P(xw, railh, s1)
        parts.append(f'<path d="M{f[0]} {f[1]}L{t[0]} {t[1]}" stroke="#FFFFFF" stroke-width="2"/>')
    pb, pt = P(-62, 520, s0), P(-62, railh - 20, s0)
    parts.append(f'<rect x="{pb[0]-7}" y="{pt[1]}" width="14" height="{pb[1]-pt[1]}" rx="3" fill="#A86A43"/><rect x="{pb[0]-9}" y="{pt[1]-8}" width="18" height="10" rx="4" fill="#8A5634"/>')
    parts.append(f'<polyline points="{pts([(pt[0], pt[1]+4), b, c])}" fill="none" stroke="#8A5634" stroke-width="5" stroke-linecap="round" stroke-linejoin="round"/>')
    return "\n".join(parts)

def wallR(x, h):
    s = (x - VX) / 115
    return (round(x, 1), round(VY + (h - VY) * s, 1))
def wallL(x, h):
    s = (VX - x) / 115
    return (round(x, 1), round(VY + (h - VY) * s, 1))
