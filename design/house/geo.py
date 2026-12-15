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

RISE, XS = 26, [-66, -82, -98, -115]   # ground-floor flight: height of each step, and where each step's front edge is
TOPS = [520 - RISE * (k + 1) for k in range(7)]
SR = SB - 0.025                         # the railing's line, just inside the open side of the flight

def _rail_h(xw):
    """Height of the handrail above a point of the flight: 72 above the step nosings, parallel to the pitch."""
    return (TOPS[0] - 72) - (XS[0] - xw) * (RISE / 16.0)

def stairs_up():
    """Ground floor: three steps rise to the left through a doorway in the left wall; the rest of the
    flight carries on up behind the wall. Every step is a box: a white riser facing the room, a wooden
    tread on top, and the open side of the flight closed by a white stringer with a wooden cap."""
    op, o = _door('url(#stairwell)')
    # the flight beyond the doorway, seen through it (darker: it is in the stairwell's shade)
    o.append(f'<clipPath id="doorClip"><polygon points="{pts(op)}"/></clipPath><g clip-path="url(#doorClip)">')
    for k in range(6, 2, -1):
        x0, x1 = -115 - (k - 3) * 16, -115 - (k - 2) * 16
        ri = [P(x0, TOPS[k - 1], SA), P(x0, TOPS[k], SA), P(x0, TOPS[k], SB), P(x0, TOPS[k - 1], SB)]
        tr = [P(x0, TOPS[k], SA), P(x1, TOPS[k], SA), P(x1, TOPS[k], SB), P(x0, TOPS[k], SB)]
        o.append(f'<polygon points="{pts(ri)}" fill="#DCD2F7"/><polygon points="{pts(tr)}" fill="#B98058"/>')
    o.append('</g>')
    o.append(f'<polygon points="{pts([P(XS[0] + 3, 520, SA), P(-115, 520, SA), P(-115, 520, SB + 0.06), P(XS[0] + 5, 520, SB + 0.06)])}" fill="#3B2A6B" opacity="0.12"/>')
    # the steps in the room, top step first; each tread covers only its own step
    for k in (2, 1, 0):
        base = 520 if k == 0 else TOPS[k - 1]
        ri = [P(XS[k], base, SA), P(XS[k], TOPS[k], SA), P(XS[k], TOPS[k], SB), P(XS[k], base, SB)]
        tr = [P(XS[k], TOPS[k], SA), P(XS[k + 1], TOPS[k], SA), P(XS[k + 1], TOPS[k], SB), P(XS[k], TOPS[k], SB)]
        o.append(f'<polygon points="{pts(ri)}" fill="#FBF8FF" stroke="#DCD2F7" stroke-width="1" stroke-linejoin="round"/>')
        o.append(f'<polygon points="{pts(tr)}" fill="url(#woodTop)" stroke="#A86A43" stroke-width="1" stroke-linejoin="round"/>')
        a, b = P(XS[k], TOPS[k], SA), P(XS[k], TOPS[k], SB)
        o.append(f'<path d="M{a[0]} {a[1]}L{b[0]} {b[1]}" stroke="#8A5634" stroke-width="2.2" stroke-linecap="round"/>')
    # the stringer: the open side of the flight, white, with a wooden cap following the steps
    saw = [P(XS[0], 520, SB), P(XS[0], TOPS[0], SB), P(XS[1], TOPS[0], SB), P(XS[1], TOPS[1], SB),
           P(XS[2], TOPS[1], SB), P(XS[2], TOPS[2], SB), P(-115, TOPS[2], SB)]
    o.append(f'<polygon points="{pts(saw + [P(-115, 520, SB)])}" fill="#F4EEFF"/>')
    o.append(f'<polyline points="{pts(saw)}" fill="none" stroke="#A86A43" stroke-width="2.4" stroke-linejoin="miter"/>')
    o.append(f'<path d="M{P(XS[0], 520, SB)[0]} {P(XS[0], 520, SB)[1]}L{P(-115, 520, SB)[0]} {P(-115, 520, SB)[1]}" stroke="#DCD2F7" stroke-width="2"/>')
    return "\n".join(o), ''

def stairs_front():
    """The parts of the ground-floor staircase nearer to us than someone climbing it: the newel post,
    the balusters and the handrail, and the doorway's near jamb. Drawn again over Mochi while he is
    on the stairs, so he climbs behind the railing."""
    o = []
    # near jamb of the doorway
    q = [P(-115, DOOR, SB), P(-115, DOOR, SB + 0.04), P(-115, 520, SB + 0.04), P(-115, 520, SB)]
    o.append(f'<polygon points="{pts(q)}" fill="#FFFFFF" stroke="#DCD2F7" stroke-width="1"/>')
    # balusters: two on each step
    for k in range(3):
        for f in (0.3, 0.75):
            xw = XS[k] + (XS[k + 1] - XS[k]) * f
            a, b = P(xw, TOPS[k], SR), P(xw, _rail_h(xw), SR)
            o.append(f'<path d="M{a[0]} {a[1]}L{b[0]} {b[1]}" stroke="#FFFFFF" stroke-width="3.2" stroke-linecap="round"/>'
                     f'<path d="M{round(a[0]+1.2,1)} {a[1]}L{round(b[0]+1.2,1)} {b[1]}" stroke="#D9CCF7" stroke-width="1"/>')
    # newel post: a square post standing on the floor just in front of the bottom step, at the open
    # corner of the flight, drawn as a solid box in perspective (front face, the side facing the room,
    # a plinth at the foot and a cap with its top showing), with the handrail running into it
    R1 = lambda v: round(v, 1)
    px0, px1 = XS[0] + 1, XS[0] + 9               # its width, in front of the first riser
    d0, d1 = SB - 0.05, SB                         # its depth, along the open edge of the flight
    xc, dc = (px0 + px1) / 2, (d0 + d1) / 2
    top = _rail_h(xc) - 17                         # its cap stands clear above where the handrail meets it

    def box(xa, xb, da, db, hb, ht, front, side, topc=None):
        f = [P(xa, ht, db), P(xb, ht, db), P(xb, hb, db), P(xa, hb, db)]
        s = [P(xb, ht, db), P(xb, ht, da), P(xb, hb, da), P(xb, hb, db)]
        out = poly_(s, side) + poly_(f, front)
        if topc:
            out += poly_([P(xa, ht, da), P(xb, ht, da), P(xb, ht, db), P(xa, ht, db)], topc)
        return out

    def poly_(q, fill):
        return f'<polygon points="{pts([(R1(x), R1(y)) for x, y in q])}" fill="{fill}" stroke="#7A4A2A" stroke-width="0.8" stroke-linejoin="round"/>'

    # handrail from the post up into the doorway (drawn first: it runs into the post)
    r0, r1 = P(xc, _rail_h(xc), SR), P(-115, _rail_h(-115), SR)
    o.append(f'<path d="M{r0[0]} {r0[1]}L{r1[0]} {r1[1]}" stroke="#8A5634" stroke-width="6" stroke-linecap="round"/>'
             f'<path d="M{r0[0]} {round(r0[1]-1.6,1)}L{r1[0]} {round(r1[1]-1.6,1)}" stroke="#C48A58" stroke-width="2" stroke-linecap="round"/>')
    # contact shadow on the floor
    fb = P(xc, 520, d1)
    o.append(f'<ellipse cx="{R1(fb[0] + 2)}" cy="{R1(fb[1] - 1.5)}" rx="{R1(9 * SB)}" ry="2.6" fill="#3B2A6B" opacity="0.22"/>')
    # plinth at the foot, a touch wider than the shaft
    o.append(box(px0 - 1.2, px1 + 1.2, d0 - 0.006, d1 + 0.006, 520, 509, '#9A6440', '#7F5030', '#B77C52'))
    # the shaft
    o.append(box(px0, px1, d0, d1, 509, top + 7, '#A86A43', '#8A5634'))
    a, b = P(px0 + 1.4, top + 8, d1), P(px0 + 1.4, 508, d1)
    o.append(f'<path d="M{a[0]} {a[1]}L{b[0]} {b[1]}" stroke="#D9A070" stroke-width="1.6" stroke-opacity="0.75"/>')
    # the cap, wider again, with its top face catching the light
    o.append(box(px0 - 1.6, px1 + 1.6, d0 - 0.008, d1 + 0.008, top + 7, top, '#93603C', '#7A4A2A', '#C48A58'))

    return "\n".join(o)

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
