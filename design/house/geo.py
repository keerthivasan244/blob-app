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

SA, SB, DOOR = 1.28, 1.64, 270   # the stair doorway in the left wall: depth range and height of its top

def _door(fill):
    """The doorway in the left wall the stairs run through, with a white casing."""
    op = [P(-115, DOOR, SA), P(-115, DOOR, SB), P(-115, 520, SB), P(-115, 520, SA)]
    o = [f'<polygon points="{pts(op)}" fill="{fill}"/>']
    for q in ([P(-115, DOOR - 10, SA - 0.04), P(-115, DOOR - 10, SB + 0.04), P(-115, DOOR, SB + 0.04), P(-115, DOOR, SA - 0.04)],
              [P(-115, DOOR, SA - 0.04), P(-115, DOOR, SA), P(-115, 520, SA), P(-115, 520, SA - 0.04)],
              [P(-115, DOOR, SB), P(-115, DOOR, SB + 0.04), P(-115, 520, SB + 0.04), P(-115, 520, SB)]):
        o.append(f'<polygon points="{pts(q)}" fill="#FFFFFF" stroke="#DCD2F7" stroke-width="1"/>')
    return op, o

def stairs_up():
    """Ground floor: three steps rise to the left through a doorway in the left wall; the rest of the
    flight is out of sight behind it."""
    rise = 30
    xs = [-66, -82, -98, -115]          # front edge of each step in the room, then the wall
    tops = [520 - rise * (k + 1) for k in range(6)]
    op, o = _door('url(#stairwell)')
    # the flight carrying on up beyond the doorway, seen through it
    o.append(f'<clipPath id="doorClip"><polygon points="{pts(op)}"/></clipPath><g clip-path="url(#doorClip)">')
    for k in range(5, 2, -1):
        x0, x1 = -115 - (k - 3) * 16, -115 - (k - 2) * 16
        tr = [P(x0, tops[k], SA), P(x1, tops[k], SA), P(x1, tops[k], SB), P(x0, tops[k], SB)]
        ri = [P(x0, tops[k - 1], SA), P(x0, tops[k], SA), P(x0, tops[k], SB), P(x0, tops[k - 1], SB)]
        o.append(f'<polygon points="{pts(ri)}" fill="#EDE6FF" stroke="#C9BCF0"/><polygon points="{pts(tr)}" fill="#C98A5E" stroke="#A86A43"/>')
    o.append('</g>')
    o.append(f'<polygon points="{pts([P(xs[0] + 4, 520, SA), P(-115, 520, SA), P(-115, 520, SB + 0.05), P(xs[0] + 6, 520, SB + 0.05)])}" fill="#3B2A6B" opacity="0.12"/>')
    # the three steps in the room, highest first so the lower ones sit in front
    for k in (2, 1, 0):
        base = 520 if k == 0 else tops[k - 1]
        tr = [P(xs[k], tops[k], SA), P(-115, tops[k], SA), P(-115, tops[k], SB), P(xs[k], tops[k], SB)]
        ri = [P(xs[k], base, SA), P(xs[k], tops[k], SA), P(xs[k], tops[k], SB), P(xs[k], base, SB)]
        o.append(f'<polygon points="{pts(ri)}" fill="#F7F2FF" stroke="#D9CCF7" stroke-width="1"/>')
        o.append(f'<polygon points="{pts(tr)}" fill="url(#woodTop)" stroke="#A86A43" stroke-width="1"/>')
        a, b = P(xs[k], tops[k], SA), P(xs[k], tops[k], SB)
        o.append(f'<path d="M{a[0]} {a[1]}L{b[0]} {b[1]}" stroke="#A86A43" stroke-width="2.5" stroke-linecap="round"/>')
    # the open side of the flight, facing us
    prof = [P(xs[0], 520, SB), P(xs[0], tops[0], SB), P(xs[1], tops[0], SB), P(xs[1], tops[1], SB),
            P(xs[2], tops[1], SB), P(xs[2], tops[2], SB), P(-115, tops[2], SB), P(-115, 520, SB)]
    o.append(f'<polygon points="{pts(prof)}" fill="url(#stairSide)" stroke="#9E7AD8" stroke-width="1.5" stroke-linejoin="round"/>')
    # banister: newel post at the bottom step, balusters, and the rail rising into the doorway
    sR = SB - 0.02
    rail = lambda xw: P(xw, (tops[0] - 74) - (-66 - xw) * (rise / 16.0), sR)
    for k in range(3):
        xm = (xs[k] + xs[k + 1]) / 2
        f, t = P(xm, tops[k], sR), rail(xm)
        o.append(f'<path d="M{f[0]} {f[1]}L{t[0]} {t[1]}" stroke="#FFFFFF" stroke-width="3"/>')
    pb, pt = P(xs[0] + 3, 520, sR), P(xs[0] + 3, tops[0] - 84, sR)
    o.append(f'<rect x="{round(pb[0]-6,1)}" y="{pt[1]}" width="12" height="{round(pb[1]-pt[1],1)}" rx="3" fill="#A86A43"/><rect x="{round(pb[0]-8,1)}" y="{round(pt[1]-8,1)}" width="16" height="10" rx="4" fill="#8A5634"/>')
    r0, r1 = (pt[0], pt[1] + 6), rail(-114)
    o.append(f'<path d="M{r0[0]} {r0[1]}L{r1[0]} {r1[1]}" stroke="#8A5634" stroke-width="6" stroke-linecap="round"/>'
             f'<path d="M{r0[0]} {r0[1] - 1.5}L{r1[0]} {r1[1] - 1.5}" stroke="#B9804A" stroke-width="2" stroke-linecap="round"/>')
    return "\n".join(o), ''

def stairs_down():
    """First floor: the same doorway in the left wall, where the stairs arrive from below."""
    op, o = _door('url(#wellDown)')
    o.append(f'<clipPath id="doorClipF"><polygon points="{pts(op)}"/></clipPath><g clip-path="url(#doorClipF)">')
    land = [P(-115, 520, SA), P(-128, 520, SA), P(-128, 520, SB), P(-115, 520, SB)]
    o.append(f'<polygon points="{pts(land)}" fill="#B07A52"/>')
    a, b = P(-170, 520 - 20, SB - 0.03), P(-118, 520 - 92, SB - 0.03)
    o.append(f'<path d="M{a[0]} {a[1]}L{b[0]} {b[1]}" stroke="#8A5634" stroke-width="5" stroke-linecap="round"/>')
    o.append('</g>')
    o.append(f'<polygon points="{pts([P(-115, 520, SA), P(-104, 520, SA), P(-104, 520, SB), P(-115, 520, SB)])}" fill="#8A5634" opacity="0.5"/>')
    pb, pt = P(-108, 520, SB + 0.02), P(-108, 520 - 104, SB + 0.02)
    o.append(f'<rect x="{round(pb[0]-6,1)}" y="{pt[1]}" width="12" height="{round(pb[1]-pt[1],1)}" rx="3" fill="#A86A43"/><rect x="{round(pb[0]-8,1)}" y="{round(pt[1]-8,1)}" width="16" height="10" rx="4" fill="#8A5634"/>')
    return "\n".join(o)

def wallR(x, h):
    s = (x - VX) / 115
    return (round(x, 1), round(VY + (h - VY) * s, 1))
def wallL(x, h):
    s = (VX - x) / 115
    return (round(x, 1), round(VY + (h - VY) * s, 1))
