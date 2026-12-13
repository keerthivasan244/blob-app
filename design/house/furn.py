from geo import P, pts
R = lambda v: round(v, 1)
def poly(q, fill, extra=''):
    return f'<polygon points="{pts(q)}" fill="{fill}" {extra}/>'

def desk():
    a0, a1, s0, s1, top, ap = -60, 104, 1.0, 1.16, 450, 462
    o = []
    # floor shadow under the desk
    o.append(poly([P(a0, 520, s0), P(a1, 520, s0), P(a1 + 4, 520, s1 + 0.03), P(a0 - 2, 520, s1 + 0.03)], '#3B2A6B', 'opacity="0.13"'))
    # back legs, then front legs
    for xw in (a0 + 3, a1 - 4):
        b, t = P(xw, 520, s0 + 0.01), P(xw, ap, s0 + 0.01)
        o.append(f'<rect x="{R(b[0]-3.5)}" y="{t[1]}" width="7" height="{R(b[1]-t[1])}" fill="#93603C"/>')
    # drawer box under the right side
    dq = [P(56, ap, s1), P(a1 - 2, ap, s1), P(a1 - 2, 488, s1), P(56, 488, s1)]
    o.append(poly(dq, 'url(#woodV2)', 'stroke="#A86A43" stroke-width="1.2"'))
    c = P((56 + a1 - 2) / 2, 475, s1)
    o.append(f'<rect x="{R(c[0]-8)}" y="{R(c[1]-2)}" width="16" height="4" rx="2" fill="#8A5634"/><path d="M{R(dq[0][0]+3)} {R(dq[0][1]+3)}H{R(dq[1][0]-3)}" stroke="#FFFFFF" stroke-opacity="0.35"/>')
    for xw in (a0 + 2, a1 - 3):
        b, t = P(xw, 520, s1), P(xw, ap, s1)
        o.append(f'<rect x="{R(b[0]-4.5)}" y="{t[1]}" width="9" height="{R(b[1]-t[1])}" rx="1.5" fill="#A86A43"/><rect x="{R(b[0]-4.5)}" y="{t[1]}" width="3" height="{R(b[1]-t[1])}" fill="#FFFFFF" opacity="0.15"/>')
    # top surface with grain running toward the vanishing point
    tq = [P(a0, top, s0), P(a1, top, s0), P(a1, top, s1), P(a0, top, s1)]
    o.append(poly(tq, 'url(#woodTop)', 'stroke="#A86A43" stroke-width="1.2" stroke-linejoin="round"'))
    for xw in (-36, -12, 12, 36, 60, 84):
        p, q = P(xw, top, s0 + 0.01), P(xw, top, s1 - 0.01)
        o.append(f'<path d="M{p[0]} {p[1]}L{q[0]} {q[1]}" stroke="#B9774D" stroke-opacity="0.35" stroke-width="0.8"/>')
    # front edge (apron)
    fq = [P(a0, top, s1), P(a1, top, s1), P(a1, ap, s1), P(a0, ap, s1)]
    o.append(poly(fq, '#B9774D', 'stroke="#8A5634" stroke-width="1"'))
    o.append(f'<path d="M{fq[0][0]} {R(fq[0][1]+1)}H{fq[1][0]}" stroke="#E7B48A" stroke-width="1.2"/>')
    return "".join(o)

def chair():
    """The spare chair, pushed in at the desk with its back to us, as a chair at a desk stands.
    Returns the whole chair, the seat centre (for Mochi) and the backrest alone (drawn again in
    front of Mochi when he sits on it)."""
    a0, a1, sb, sf, seat = -2, 34, 1.15, 1.26, 488
    o = []
    o.append(poly([P(a0 - 2, 520, sb), P(a1 + 2, 520, sb), P(a1 + 3, 520, sf + 0.02), P(a0 - 3, 520, sf + 0.02)], '#3B2A6B', 'opacity="0.14"'))
    # far legs, under the desk side of the seat
    for xw in (a0 + 3, a1 - 3):
        b_, t_ = P(xw, 520, sb), P(xw, seat + 6, sb)
        o.append(f'<rect x="{R(b_[0]-2.5)}" y="{t_[1]}" width="5" height="{R(b_[1]-t_[1])}" rx="2" fill="#4A3BB8"/>')
    # seat: top, then its front edge
    sq = [P(a0, seat, sb), P(a1, seat, sb), P(a1, seat, sf), P(a0, seat, sf)]
    o.append(poly(sq, '#8E7CF0', 'stroke="#6A57DE" stroke-width="1.5" stroke-linejoin="round"'))
    fe = [P(a0, seat, sf), P(a1, seat, sf), P(a1, seat + 6, sf), P(a0, seat + 6, sf)]
    o.append(poly(fe, '#6A57DE'))
    back = []
    # near legs run up into the back posts
    for xw in (a0 + 3, a1 - 3):
        b_, t_ = P(xw, 520, sf), P(xw, 440, sf)
        back.append(f'<rect x="{R(b_[0]-3)}" y="{t_[1]}" width="6" height="{R(b_[1]-t_[1])}" rx="2.5" fill="#5B4BD6"/>')
        back.append(f'<rect x="{R(b_[0]-2)}" y="{R(t_[1]+2)}" width="1.6" height="{R(b_[1]-t_[1]-4)}" rx="0.8" fill="#8E7CF0"/>')
    # top rail and two slats, seen from behind
    tl, br = P(a0 + 1, 440, sf), P(a1 - 1, 452, sf)
    back.append(f'<rect x="{tl[0]}" y="{tl[1]}" width="{R(br[0]-tl[0])}" height="{R(br[1]-tl[1])}" rx="5" fill="#7A68E8" stroke="#5B4BD6" stroke-width="1.5"/>')
    back.append(f'<path d="M{R(tl[0]+5)} {R(tl[1]+3.5)}H{R(br[0]-5)}" stroke="#A797F5" stroke-width="1.6" stroke-linecap="round"/>')
    for xw in (a0 + 12, a1 - 12):
        p_, q_ = P(xw, 452, sf), P(xw, seat - 2, sf)
        back.append(f'<rect x="{R(p_[0]-2.5)}" y="{p_[1]}" width="5" height="{R(q_[1]-p_[1])}" rx="2" fill="#6A57DE"/>')
    o.extend(back)
    seat_c = P((a0 + a1) / 2, seat, (sb + sf) / 2)
    return "".join(o), seat_c, "".join(back)

def pillow(TL, TR, BR, BL, k=6):
    mid = lambda a, b: ((a[0] + b[0]) / 2, (a[1] + b[1]) / 2)
    mt, mr, mb, ml = mid(TL, TR), mid(TR, BR), mid(BR, BL), mid(BL, TL)
    d = (f'M{R(TL[0])} {R(TL[1])}Q{R(mt[0])} {R(mt[1]-k-2)} {R(TR[0])} {R(TR[1])}Q{R(mr[0]+k)} {R(mr[1])} {R(BR[0])} {R(BR[1])}'
         f'Q{R(mb[0])} {R(mb[1]+k)} {R(BL[0])} {R(BL[1])}Q{R(ml[0]-k)} {R(ml[1])} {R(TL[0])} {R(TL[1])}Z')
    cx, cy = (TL[0] + BR[0]) / 2, (TL[1] + BR[1]) / 2
    inner = lambda p, f=0.82: (cx + (p[0] - cx) * f, cy + (p[1] - cy) * f)
    a, b, c, e = inner(TL), inner(TR), inner(BR), inner(BL)
    seam = (f'M{R(a[0])} {R(a[1])}Q{R(cx)} {R(a[1]-k)} {R(b[0])} {R(b[1])}Q{R(c[0]+k*0.8)} {R(cy)} {R(c[0])} {R(c[1])}'
            f'Q{R(cx)} {R(c[1]+k*0.8)} {R(e[0])} {R(e[1])}Q{R(a[0]-k*0.8)} {R(cy)} {R(a[0])} {R(a[1])}Z')
    w = BR[0] - BL[0]
    return (f'<ellipse cx="{R(cx)}" cy="{R(BR[1]+3)}" rx="{R(w*0.48)}" ry="4" fill="#3B2A6B" opacity="0.12"/>'
            f'<path d="{d}" fill="url(#pillowG)" stroke="#CFC3EE" stroke-width="1.5" stroke-linejoin="round"/>'
            f'<path d="{seam}" fill="none" stroke="#E4DCF6" stroke-width="1.2" stroke-dasharray="2 2"/>'
            + ''.join(f'<path d="M{R(c0[0]+dx*3)} {R(c0[1]+dy*3)}Q{R(c0[0]+dx*9)} {R(c0[1]+dy*6)} {R(c0[0]+dx*13)} {R(c0[1]+dy*12)}" stroke="#D6CBEF" stroke-width="1.3" fill="none" stroke-linecap="round"/>'
                      for (c0, dx, dy) in ((TL, 1, 1), (TR, -1, 1), (BL, 1, -1), (BR, -1, -1))) +
            f'<path d="M{R(BL[0]+6)} {R(BL[1]-3)}Q{R(cx)} {R(BL[1]+2)} {R(BR[0]-6)} {R(BR[1]-3)}" stroke="#CFC3EE" stroke-opacity="0.7" stroke-width="3" fill="none" stroke-linecap="round"/>'
            f'<path d="M{R(TL[0]+4)} {R(TL[1]+3)}Q{R(mt[0])} {R(mt[1]-k+2)} {R(TR[0]-6)} {R(TR[1]+2)}" stroke="#FFFFFF" stroke-width="2.5" fill="none" stroke-linecap="round" opacity="0.9"/>')

def bed():
    L, Rr, s0, s1 = -26, 74, 1.0, 1.62
    o = []
    # floor shadow
    o.append(poly([P(L - 4, 520, s0), P(Rr + 4, 520, s0), P(Rr + 6, 520, s1 + 0.04), P(L - 6, 520, s1 + 0.04)], '#3B2A6B', 'opacity="0.16"'))
    # headboard: wooden frame with a tufted, upholstered panel
    hl, hr = P(L - 6, 0, 1)[0], P(Rr + 6, 0, 1)[0]
    cx = (hl + hr) / 2
    o.append(f'<path d="M{hl} 472V384Q{R(cx)} 332 {hr} 384V472Z" fill="url(#woodV)" stroke="#8A5634" stroke-width="2"/>')
    o.append(f'<path d="M{hl+8} 466V390Q{R(cx)} 346 {hr-8} 390V466Z" fill="url(#tuft)" stroke="#C9865B" stroke-width="1.5"/>')
    for (bx, by) in [(cx - 34, 392), (cx, 380), (cx + 34, 392), (cx - 17, 414), (cx + 17, 414), (cx - 34, 436), (cx, 436), (cx + 34, 436)]:
        o.append(f'<circle cx="{R(bx)}" cy="{by}" r="2.4" fill="#C9A6E8"/><circle cx="{R(bx-0.6)}" cy="{by-0.6}" r="0.9" fill="#FFFFFF" opacity="0.7"/>')
    # frame and legs
    fr = [P(L - 2, 478, s1 + 0.01), P(Rr + 2, 478, s1 + 0.01), P(Rr + 2, 496, s1 + 0.01), P(L - 2, 496, s1 + 0.01)]
    for xw in (L + 2, Rr - 2):
        b, t = P(xw, 520, s1), P(xw, 496, s1)
        o.append(f'<rect x="{R(b[0]-5)}" y="{t[1]}" width="10" height="{R(b[1]-t[1])}" rx="2" fill="#8A5634"/>')
    o.append(poly(fr, 'url(#woodV)', 'stroke="#8A5634" stroke-width="1.5"'))
    # mattress: fitted sheet on top, quilted side facing us
    top = [P(L, 450, s0), P(Rr, 450, s0), P(Rr, 450, s1), P(L, 450, s1)]
    o.append(poly(top, '#FBF9FF', 'stroke="#DCD2F2" stroke-width="1.5"'))
    front = [P(L, 450, s1), P(Rr, 450, s1), P(Rr, 478, s1), P(L, 478, s1)]
    o.append(poly(front, '#F2EEFB', 'stroke="#DCD2F2" stroke-width="1.5"'))
    # pillows, leaning against the headboard
    o.append(pillow(P(-20, 414, 1.02), P(20, 414, 1.02), P(21, 450, 1.16), P(-21, 450, 1.16)))
    o.append(pillow(P(28, 414, 1.02), P(68, 414, 1.02), P(69, 450, 1.16), P(27, 450, 1.16)))
    # duvet: lies over the mattress from s=1.2, drapes over the front and falls in soft folds
    d0, d1, dh = 1.2, s1 + 0.01, 446
    E, F, G, H = P(L - 2, dh, d0), P(Rr + 2, dh, d0), P(Rr + 2, dh, d1), P(L - 2, dh, d1)
    o.append(f'<path d="M{E[0]} {E[1]}L{F[0]} {F[1]}L{G[0]} {G[1]}L{H[0]} {H[1]}Z" fill="url(#quiltTop)" stroke="#E07F57" stroke-width="1.5" stroke-linejoin="round"/>')
    # stitched quilting: lines run toward the vanishing point, evenly either side of the bed's centre
    mid = (L + Rr) / 2
    for xw in (mid - 40, mid, mid + 40):
        p, q = P(xw, dh, d0 + 0.08), P(xw, dh, d1 - 0.01)
        o.append(f'<path d="M{p[0]} {p[1]}L{q[0]} {q[1]}" stroke="#FFFFFF" stroke-opacity="0.55" stroke-width="1.2" stroke-dasharray="4 3"/>')
    for s_ in (1.38, 1.5):
        p, q = P(L, dh, s_), P(Rr, dh, s_)
        o.append(f'<path d="M{R(p[0]+3)} {p[1]}L{R(q[0]-3)} {q[1]}" stroke="#FFFFFF" stroke-opacity="0.55" stroke-width="1.2" stroke-dasharray="4 3"/>')
    # soft folds where the duvet bends over the front corners, mirrored about the bed's centre
    for side in (-1, 1):
        xe = L + 4 if side < 0 else Rr - 4
        for (dxa, sa, dxb, sb, bow) in [(0, 1.44, 16, 1.6, 4), (4, 1.33, 26, 1.58, 6)]:
            p, q = P(xe - side * dxa, dh, sa), P(xe - side * dxb, dh, sb)
            m = ((p[0] + q[0]) / 2 - side * bow, (p[1] + q[1]) / 2)
            o.append(f'<path d="M{p[0]} {p[1]}Q{R(m[0])} {R(m[1])} {q[0]} {q[1]}" stroke="#D9714A" stroke-opacity="0.22" stroke-width="3" fill="none" stroke-linecap="round"/>')
    # a soft highlight where the duvet rolls over the front edge
    rl, rr = P(L - 2, dh, d1 - 0.04), P(Rr + 2, dh, d1 - 0.04)
    o.append(f'<path d="M{R(rl[0]+4)} {rl[1]}L{R(rr[0]-4)} {rr[1]}" stroke="#FFFFFF" stroke-opacity="0.35" stroke-width="2.5" stroke-linecap="round"/>')
    # folded-back sheet band at the top of the duvet
    band = [E, F, P(Rr + 2, dh, d0 + 0.06), P(L - 2, dh, d0 + 0.06)]
    o.append(poly(band, '#FFFFFF', 'stroke="#E4DCF6" stroke-width="1.2"'))
    b2 = P(L - 2, dh, d0 + 0.06), P(Rr + 2, dh, d0 + 0.06)
    o.append(f'<path d="M{b2[0][0]} {R(b2[0][1]+1.5)}L{b2[1][0]} {R(b2[1][1]+1.5)}" stroke="#3B2A6B" stroke-opacity="0.12" stroke-width="2"/>')
    # the drape: hangs straight down, hem gently scalloped, vertical folds
    hy = P(0, 490, d1 + 0.01)[1]
    x0, x1 = H[0] - 1, G[0] + 1
    n = 6; step = (x1 - x0) / n
    hem = f'L{R(x1)} {R(hy)}'
    for i in range(n, 0, -1):
        xa = x1 - (n - i + 1) * step + step
        hem += f'Q{R(xa - step/2)} {R(hy + (5 if i % 2 else 3))} {R(xa - step)} {R(hy)}'
    o.append(f'<path d="M{H[0]} {H[1]}L{G[0]} {G[1]}{hem}Z" fill="url(#quiltFront)" stroke="#E07F57" stroke-width="1.5" stroke-linejoin="round"/>')
    for i in range(1, n):
        xf = x0 + i * step
        o.append(f'<path d="M{R(xf)} {R(H[1]+4)}C{R(xf+2)} {R(H[1]+24)} {R(xf-2)} {R(hy-16)} {R(xf)} {R(hy+2)}" stroke="#C9603A" stroke-opacity="0.2" stroke-width="5" fill="none" stroke-linecap="round"/>'
                 f'<path d="M{R(xf+3)} {R(H[1]+6)}C{R(xf+5)} {R(H[1]+24)} {R(xf+1)} {R(hy-16)} {R(xf+3)} {R(hy)}" stroke="#FFFFFF" stroke-opacity="0.3" stroke-width="1.5" fill="none"/>')
    o.append(f'<path d="M{H[0]} {R(H[1]+1)}L{G[0]} {R(G[1]+1)}" stroke="#FFC2A4" stroke-width="2"/>')
    return "".join(o)

def nightstand():
    a0, a1, s0, s1, top = 88, 112, 1.0, 1.13, 470
    o = [poly([P(a0, 520, s0), P(a1, 520, s0), P(a1, 520, s1 + 0.02), P(a0 - 1, 520, s1 + 0.02)], '#3B2A6B', 'opacity="0.14"')]
    fr = [P(a0, top, s1), P(a1, top, s1), P(a1, 520, s1), P(a0, 520, s1)]
    o.append(poly(fr, 'url(#woodV2)', 'stroke="#A86A43" stroke-width="1.2"'))
    mid = P((a0 + a1) / 2, 494, s1)
    o.append(f'<path d="M{R(fr[0][0]+2)} {R(mid[1])}H{R(fr[1][0]-2)}" stroke="#A86A43" stroke-width="1.2"/><circle cx="{mid[0]}" cy="{R(mid[1]-11)}" r="1.8" fill="#8A5634"/><circle cx="{mid[0]}" cy="{R(mid[1]+11)}" r="1.8" fill="#8A5634"/>')
    tq = [P(a0, top, s0), P(a1, top, s0), P(a1, top, s1), P(a0, top, s1)]
    o.append(poly(tq, 'url(#woodTop)', 'stroke="#A86A43" stroke-width="1.2"'))
    # little lamp on it
    b = P((a0 + a1) / 2, top, (s0 + s1) / 2)
    o.append(f'<circle class="pulse" cx="{b[0]}" cy="{R(b[1]-22)}" r="16" fill="url(#glow)"/>'
             f'<rect x="{R(b[0]-1.5)}" y="{R(b[1]-18)}" width="3" height="16" fill="#8A5634"/><ellipse cx="{b[0]}" cy="{R(b[1]-1)}" rx="6" ry="2" fill="#8A5634"/>'
             f'<path d="M{R(b[0]-8)} {R(b[1]-16)}L{R(b[0]-5)} {R(b[1]-28)}H{R(b[0]+5)}L{R(b[0]+8)} {R(b[1]-16)}Z" fill="#FFE7B0" stroke="#E8B860" stroke-width="1"/>')
    return "".join(o)

def locker():
    x0, y0, x1, y1 = 90, 246, 146, 508
    o = [f'<rect x="{x0-4}" y="{y1-4}" width="{x1-x0+8}" height="12" rx="4" fill="#3B2A6B" opacity="0.16"/>']
    # inside (seen only when the door swings open): shelves with the locked apps
    o.append(f'<rect x="{x0}" y="{y0}" width="{x1-x0}" height="{y1-y0}" rx="4" fill="#2E2752"/>')
    o.append(f'<path d="M{x0+4} 320H{x1-4}M{x0+4} 400H{x1-4}" stroke="#4D4380" stroke-width="3"/>')
    o.append('<sc-if value="{{lockerOpen}}" hint-placeholder-val="{{ false }}">'
             '<rect x="102" y="296" width="20" height="20" rx="5" fill="#F06FA8"/><circle cx="112" cy="306" r="4.6" fill="none" stroke="#FFFFFF" stroke-width="2"/>'
             '<rect x="124" y="296" width="20" height="20" rx="5" fill="#E53935"/><path d="M131 301l7 5-7 5z" fill="#FFFFFF"/>'
             '<rect x="112" y="376" width="20" height="20" rx="5" fill="#1F1B4D"/><path d="M123 379v9a3 3 0 1 1-3-3" stroke="#FFFFFF" stroke-width="2" fill="none"/></sc-if>')
    # the door: hinged on the left, swings toward us when unlocked
    door = []
    door.append(f'<rect x="{x0}" y="{y0}" width="{x1-x0}" height="{y1-y0}" rx="4" fill="url(#metal)" stroke="#5D6FA6" stroke-width="2"/>')
    door.append(f'<rect x="{x0+5}" y="{y0+6}" width="{x1-x0-10}" height="{y1-y0-12}" rx="3" fill="none" stroke="#7E92C9" stroke-width="1.5"/>')
    for yy in (262, 270, 278, 286):
        door.append(f'<path d="M{x0+12} {yy}H{x1-12}" stroke="#5D6FA6" stroke-width="2.5" stroke-linecap="round"/><path d="M{x0+12} {yy+1.5}H{x1-12}" stroke="#D4DEF7" stroke-width="1" stroke-linecap="round"/>')
    for yy in (470, 478, 486):
        door.append(f'<path d="M{x0+12} {yy}H{x1-12}" stroke="#5D6FA6" stroke-width="2.5" stroke-linecap="round"/>')
    door.append(f'<rect x="{x0+14}" y="304" width="28" height="14" rx="2" fill="#FFFFFF" stroke="#5D6FA6"/><path d="M{x0+18} 311h20" stroke="#B9C3E2" stroke-width="2"/>')
    door.append(f'<rect x="{x1-12}" y="372" width="5" height="40" rx="2.5" fill="#5D6FA6"/><rect x="{x1-11}" y="374" width="1.6" height="36" fill="#D4DEF7"/>')
    for (rx, ry) in [(x0 + 3, 256), (x0 + 3, 498), (x0 + 3, 377)]:
        door.append(f'<rect x="{rx-2}" y="{ry-8}" width="4" height="16" rx="1" fill="#6F81B8"/>')
    door.append('<g class="{{shackleClass}}"><path d="M131 424v-7a6 6 0 0 1 12 0v7" stroke="#C98A12" stroke-width="3" fill="none"/></g>'
                '<rect x="127" y="422" width="20" height="17" rx="3" fill="url(#gold)" stroke="#C98A12"/><circle cx="137" cy="429" r="2" fill="#8A5A0A"/><path d="M137 430v4" stroke="#8A5A0A" stroke-width="1.6"/>')
    o.append('<g class="{{doorClass}}">' + "".join(door) + '</g>')
    o.append('<path class="tw" d="M150 412l1.4 3.2 3.2 1.4-3.2 1.4-1.4 3.2-1.4-3.2-3.2-1.4 3.2-1.4z" fill="#FFFFFF"/>')
    return "".join(o)
