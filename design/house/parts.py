from geo import *

def walls(wp):
    L = [(0, 0), (14, 0), (80, 120), (80, 520), (0, 652)]
    R = [(390, 0), (376, 0), (310, 120), (310, 520), (390, 652)]
    o = []
    o.append('<polygon points="14,0 376,0 310,120 80,120" fill="url(#ceil)"/>')
    o.append(f'<rect x="80" y="120" width="230" height="400" fill="url(#{wp})"/>')
    o.append(f'<polygon points="{pts(L)}" fill="url(#{wp})"/><polygon points="{pts(R)}" fill="url(#{wp})"/>')
    return "\n".join(o)

def shade_sides():
    L = [(0, 0), (14, 0), (80, 120), (80, 520), (0, 652)]
    R = [(390, 0), (376, 0), (310, 120), (310, 520), (390, 652)]
    return (f'<polygon points="{pts(L)}" fill="url(#shadeL)"/><polygon points="{pts(R)}" fill="url(#shadeR)"/>'
            '<path d="M80 120V520M310 120V520" stroke="#3B2A6B" stroke-opacity="0.08" stroke-width="6"/>'
            '<path d="M80 120L14 0M310 120L376 0" stroke="#3B2A6B" stroke-opacity="0.06" stroke-width="4"/>')

def crown():
    return ('<rect x="80" y="120" width="230" height="8" fill="#FFFFFF"/><path d="M80 128H310" stroke="#DCD2F7" stroke-width="1.5"/>'
            + side_band(120, 128, '#FFFFFF'))

def baseboard():
    return ('<rect x="80" y="504" width="230" height="16" fill="#FFFFFF"/><path d="M80 504H310" stroke="#DCD2F7" stroke-width="1.5"/>'
            + side_band(504, 520, '#FFFFFF'))

def wainscot():
    o = ['<rect x="80" y="410" width="230" height="94" fill="#FFFFFF"/>']
    for x in [88, 146, 204, 262]:
        o.append(f'<rect x="{x}" y="420" width="{40 if x == 262 else 50}" height="76" rx="3" fill="none" stroke="#E7E0FA" stroke-width="2"/>')
    o.append('<rect x="80" y="404" width="230" height="8" fill="#FFFFFF" stroke="#DCD2F7" stroke-width="1.5"/>')
    o.append(side_band(410, 504, '#FFFFFF'))
    o.append(side_band(404, 412, '#FFFFFF', 'stroke="#DCD2F7" stroke-width="1.5"'))
    return "\n".join(o)

def floor():
    return ('<clipPath id="floorClip"><polygon points="0,652 80,520 310,520 390,652 390,844 0,844"/></clipPath>'
            f'<g clip-path="url(#floorClip)">{planks()}<rect x="0" y="520" width="390" height="324" fill="url(#floorShade)"/></g>')

def fridge():
    face = [wallR(330, 300), wallR(382, 300), wallR(382, 520), wallR(330, 520)]
    div = [wallR(330, 382), wallR(382, 382)]
    h1 = [wallR(337, 335), wallR(337, 372)]; h2 = [wallR(337, 395), wallR(337, 445)]
    top = [wallR(330, 300), wallR(382, 300), wallR(382, 292), wallR(330, 292)]
    sh = [wallR(326, 520), wallR(386, 520), (386, 660), (318, 566)]
    return (f'<polygon points="{pts(sh)}" fill="#3B2A6B" opacity="0.14"/>'
            f'<polygon points="{pts(face)}" fill="url(#fridgeG)" stroke="#5FA889" stroke-width="2" stroke-linejoin="round"/>'
            f'<polygon points="{pts(top)}" fill="#E2F6EC" stroke="#5FA889" stroke-width="1.5"/>'
            f'<path d="M{div[0][0]} {div[0][1]}L{div[1][0]} {div[1][1]}" stroke="#5FA889" stroke-width="2.5"/>'
            f'<path d="M{h1[0][0]} {h1[0][1]}L{h1[1][0]} {h1[1][1]}M{h2[0][0]} {h2[0][1]}L{h2[1][0]} {h2[1][1]}" stroke="#7E8AA8" stroke-width="5" stroke-linecap="round"/>'
            f'<path d="M{h1[0][0]+1.5} {h1[0][1]}L{h1[1][0]+1.5} {h1[1][1]}M{h2[0][0]+1.5} {h2[0][1]}L{h2[1][0]+1.5} {h2[1][1]}" stroke="#FFFFFF" stroke-width="1.5" stroke-linecap="round"/>')

def marks():
    strip = [wallR(313, 300), wallR(322, 300), wallR(322, 450), wallR(313, 450)]
    o = [f'<polygon points="{pts(strip)}" fill="#FFFFFF" stroke="#DCD2F7" stroke-width="1"/>']
    for h in [430, 410, 390]:
        a, b = wallR(313, h), wallR(322, h)
        o.append(f'<path d="M{a[0]} {a[1]}L{b[0]} {b[1]}" stroke="#5B4BD6" stroke-width="3"/>')
    a, b = wallR(313, 362), wallR(322, 362)
    o.append(f'<path d="M{a[0]} {a[1]}L{b[0]} {b[1]}" stroke="#B9ABF7" stroke-width="2.5" stroke-dasharray="3 2"/>')
    return "\n".join(o)

def wardrobe():
    face = [wallR(326, 220), wallR(386, 220), wallR(386, 520), wallR(326, 520)]
    top = [wallR(326, 220), wallR(386, 220), wallR(386, 210), wallR(326, 210)]
    d1 = [wallR(331, 228), wallR(354, 228), wallR(354, 512), wallR(331, 512)]
    d2 = [wallR(358, 228), wallR(382, 228), wallR(382, 512), wallR(358, 512)]
    mir = [wallR(335, 260), wallR(350, 260), wallR(350, 360), wallR(335, 360)]
    k1, k2 = wallR(352, 380), wallR(361, 380)
    sh = [wallR(322, 520), wallR(390, 520), (390, 664), (314, 560)]
    peek_a, peek_b = wallR(354, 300), wallR(358, 300)
    return (f'<polygon points="{pts(sh)}" fill="#3B2A6B" opacity="0.14"/>'
            f'<polygon points="{pts(face)}" fill="url(#woodV)" stroke="#8A5634" stroke-width="2" stroke-linejoin="round"/>'
            f'<polygon points="{pts(top)}" fill="#A86A43"/>'
            f'<polygon points="{pts(d1)}" fill="url(#woodV2)" stroke="#A86A43" stroke-width="1.5"/><polygon points="{pts(d2)}" fill="url(#woodV2)" stroke="#A86A43" stroke-width="1.5"/>'
            f'<polygon points="{pts(mir)}" fill="url(#mirror)" stroke="#FFFFFF" stroke-width="2"/>'
            f'<circle cx="{k1[0]}" cy="{k1[1]}" r="3" fill="#FFD66B" stroke="#B88A1C"/><circle cx="{k2[0]}" cy="{k2[1]}" r="3" fill="#FFD66B" stroke="#B88A1C"/>'
            f'<path d="M{peek_a[0]-2} {peek_a[1]+30}q6-10 12-2" stroke="#FF8FB1" stroke-width="5" fill="none" stroke-linecap="round"/>')

def side_light():
    # sunlight from the ground-floor window falling on the floor
    return '<polygon points="150,520 246,520 292,640 168,640" fill="#FFF6D6" opacity="0.35"/>'
