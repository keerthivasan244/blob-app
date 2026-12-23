"""Things you can buy in the shop, drawn once and used twice.

Each item is a small drawing in its own coordinates (0..w, 0..h). The house places it with
`at` (and `scale`) on its floor, shown only once it's bought. The same drawing, without its
animations, becomes the shop's picture of it: app/src/main/res/drawable/shop_<id>.xml.

Classes on groups animate the item in the house (see the shop styles in Room.tpl). Keep every
animated group free of its own transform attribute: a CSS animation replaces it.
"""
import math
import os
import re

HERE = os.path.dirname(os.path.abspath(__file__))
DRAWABLE = os.path.normpath(os.path.join(HERE, '..', '..', 'app', 'src', 'main', 'res', 'drawable'))


def star(x, y, r, fill, stroke=None, cls='', sw=0.8):
    """A four-pointed sparkle."""
    k = r * 0.28
    d = (f'M{x:g} {y - r:g}L{x + k:g} {y - k:g}L{x + r:g} {y:g}L{x + k:g} {y + k:g}L{x:g} {y + r:g}'
         f'L{x - k:g} {y + k:g}L{x - r:g} {y:g}L{x - k:g} {y - k:g}Z')
    c = f' class="{cls}"' if cls else ''
    s = f' stroke="{stroke}" stroke-width="{sw}" stroke-linejoin="round"' if stroke else ''
    return f'<path{c} d="{d}" fill="{fill}"{s}/>'


def star5(x, y, r, fill, stroke=None, cls='', sw=0.8):
    """A five-pointed star."""
    pts = []
    for i in range(10):
        a = -math.pi / 2 + i * math.pi / 5
        rr = r if i % 2 == 0 else r * 0.45
        pts.append(f'{x + rr * math.cos(a):.1f} {y + rr * math.sin(a):.1f}')
    c = f' class="{cls}"' if cls else ''
    s = f' stroke="{stroke}" stroke-width="{sw}" stroke-linejoin="round"' if stroke else ''
    return f'<path{c} d="M{"L".join(pts)}Z" fill="{fill}"{s}/>'


def note(x, y, fill, cls):
    return (f'<g class="{cls}"><ellipse cx="{x}" cy="{y}" rx="3" ry="2.3" fill="{fill}"/>'
            f'<path d="M{x + 2.6} {y}V{y - 11}l5 2.5" stroke="{fill}" stroke-width="1.6" fill="none" stroke-linecap="round" stroke-linejoin="round"/></g>')


# ---------------------------------------------------------------- the drawings

BOOKSHELF = f'''
<path d="M2 46h76M2 86h76" stroke="#3B2A6B" stroke-opacity="0.12" stroke-width="4"/>
<rect x="5" y="12" width="8" height="26" rx="1.5" fill="#8E7CF0" stroke="#6A57DE"/><rect x="5" y="16" width="8" height="2" fill="#FFFFFF" opacity="0.7"/><rect x="5" y="32" width="8" height="2" fill="#FFFFFF" opacity="0.7"/>
<rect x="14" y="8" width="9" height="30" rx="1.5" fill="#F06FA8" stroke="#C84C83"/><rect x="14" y="13" width="9" height="2.5" fill="#FFD66B"/>
<rect x="24" y="15" width="7" height="23" rx="1.5" fill="#FFD66B" stroke="#D9A92A"/><circle cx="27.5" cy="22" r="1.6" fill="#F06FA8"/>
<rect x="32" y="10" width="9" height="28" rx="1.5" fill="#5AAEF0" stroke="#2F7FC2"/><rect x="32" y="30" width="9" height="2.5" fill="#FFFFFF" opacity="0.7"/>
<g transform="rotate(16 42 38)"><rect x="42" y="13" width="8" height="25" rx="1.5" fill="#7FD3A6" stroke="#3A9566"/></g>
<path d="M58 28h16l-2 10h-12z" fill="#E8876B" stroke="#C9674D" stroke-linejoin="round"/>
<path d="M66 28c-6-2-9-8-7-12 4 1 7 5 7 12z" fill="#5DC18C" stroke="#3A9566" stroke-width="0.8"/>
<path d="M66 28c6-2 9-8 7-12-4 1-7 5-7 12z" fill="#4FB37E" stroke="#3A9566" stroke-width="0.8"/>
<path d="M66 27c-2.5-5-1-11 0-14 1.5 3 2.5 9 0 14z" fill="#7FD3A6" stroke="#3A9566" stroke-width="0.8"/>
<rect x="0" y="38" width="80" height="6" rx="1.5" fill="#C9865B" stroke="#A86A43"/>
<path d="M9 44l4 7M71 44l-4 7" stroke="#A86A43" stroke-width="2.2" stroke-linecap="round"/>
<rect x="6" y="70" width="30" height="8" rx="1.5" fill="#5AAEF0" stroke="#2F7FC2"/>
<rect x="9" y="63" width="26" height="7" rx="1.5" fill="#FF8FB1" stroke="#D97399"/>
<rect x="7" y="57" width="28" height="6" rx="1.5" fill="#FFD66B" stroke="#D9A92A"/>
<path d="M47 62a11 11 0 0 0 22 0" stroke="#C9865B" stroke-width="1.6" fill="none"/>
<circle cx="58" cy="61" r="9.5" fill="#8FCFFF" stroke="#2F7FC2"/>
<path d="M52 57c3-3 7-2 8 1s-2 5-5 4-4 3-6 1zM60 64c2-1 5 0 5 2s-3 2-5 1z" fill="#7FD3A6"/>
<path d="M58 71v5M52 77.5h12" stroke="#8A5634" stroke-width="2.4" stroke-linecap="round"/>
<rect x="0" y="78" width="80" height="6" rx="1.5" fill="#C9865B" stroke="#A86A43"/>
<path d="M9 84l4 6M71 84l-4 6" stroke="#A86A43" stroke-width="2.2" stroke-linecap="round"/>
{star(21, 3, 3.5, '#FFD66B', cls='tw')}
'''

PORTRAIT = f'''
<path d="M32 3L10 20M32 3L54 20" stroke="#8A5634" stroke-width="1.2"/>
<circle cx="32" cy="3" r="2.2" fill="#8A5634"/>
<path d="M8 84h52" stroke="#3B2A6B" stroke-opacity="0.12" stroke-width="3"/>
<rect x="4" y="18" width="56" height="64" rx="4" fill="#F5BF3C" stroke="#C98A12" stroke-width="1.5"/>
<rect x="7" y="21" width="50" height="58" rx="3" fill="none" stroke="#FFE38A" stroke-width="1.2"/>
<rect x="10" y="24" width="44" height="52" rx="2" fill="#FFE9F2" stroke="#E9B949"/>
{star(17, 31, 3, '#FFD66B')}{star(47, 35, 2.4, '#B9ABF7')}{star(45, 28, 1.6, '#FF8FB1')}
<ellipse cx="32" cy="70" rx="14" ry="2.5" fill="#3B2A6B" opacity="0.12"/>
<path d="M17 69C15 57 21 41 32 41C43 41 49 57 47 69C46 72 18 72 17 69Z" fill="#FF9466" data-b-fill="col.main" stroke="#3B2A6B" stroke-opacity="0.25"/>
<ellipse cx="25" cy="49" rx="3.4" ry="2.2" fill="#FFFFFF" opacity="0.6"/>
<path d="M24.5 57q2-2.6 4 0M35.5 57q2-2.6 4 0" stroke="#1F1B4D" stroke-width="1.6" fill="none" stroke-linecap="round"/>
<ellipse cx="23.5" cy="62" rx="2.6" ry="1.6" fill="#FF8FB1" opacity="0.75"/><ellipse cx="40.5" cy="62" rx="2.6" ry="1.6" fill="#FF8FB1" opacity="0.75"/>
<path d="M30 61.5q2 2 4 0" stroke="#1F1B4D" stroke-width="1.3" fill="none" stroke-linecap="round"/>
<circle cx="4" cy="18" r="3" fill="#FFE38A" stroke="#C98A12"/><circle cx="60" cy="18" r="3" fill="#FFE38A" stroke="#C98A12"/>
<circle cx="4" cy="82" r="3" fill="#FFE38A" stroke="#C98A12"/><circle cx="60" cy="82" r="3" fill="#FFE38A" stroke="#C98A12"/>
{star(56, 14, 4, '#FFFFFF', cls='tw2')}
'''

BALLOONS = f'''
<g class="bal">
<path d="M15 42C11 62 22 92 18 126" stroke="#8A86A8" stroke-width="1" fill="none"/>
<path d="M38 35C36 62 25 96 18 126" stroke="#8A86A8" stroke-width="1" fill="none"/>
<path d="M28 70C27 90 21 108 18 126" stroke="#8A86A8" stroke-width="1" fill="none"/>
<ellipse cx="15" cy="24" rx="13" ry="16" fill="#FF8FB1" stroke="#D97399" stroke-width="1.2"/>
<path d="M13 39.5l2 3 2-3z" fill="#D97399"/>
<ellipse cx="10" cy="17" rx="3" ry="5" fill="#FFFFFF" opacity="0.55" transform="rotate(-20 10 17)"/>
<ellipse cx="38" cy="18" rx="12" ry="15" fill="#8FCFFF" stroke="#2F7FC2" stroke-width="1.2"/>
<path d="M36 32.5l2 3 2-3z" fill="#2F7FC2"/>
<ellipse cx="33" cy="12" rx="2.6" ry="4.6" fill="#FFFFFF" opacity="0.55" transform="rotate(-20 33 12)"/>
<ellipse cx="28" cy="54" rx="12" ry="15" fill="#FFD66B" stroke="#D9A92A" stroke-width="1.2"/>
<path d="M26 68.5l2 3 2-3z" fill="#D9A92A"/>
<ellipse cx="23" cy="48" rx="2.6" ry="4.6" fill="#FFFFFF" opacity="0.6" transform="rotate(-20 23 48)"/>
</g>
'''

DISCO = f'''
<path d="M25 0V31" stroke="#5E5A80" stroke-width="1.2"/>
<rect x="21" y="28" width="8" height="5" rx="1.2" fill="#8A86A8"/>
<circle cx="25" cy="48" r="16" fill="#B8BCD6" stroke="#7D7FA8" stroke-width="1.2"/>
<path d="M10.2 42h29.6M9 48h32M10.2 54h29.6M14.4 36h21.2M14.4 60h21.2M25 32v32M17 33.6q-5 14.4 0 28.8M33 33.6q5 14.4 0 28.8" stroke="#FFFFFF" stroke-opacity="0.55" stroke-width="0.8" fill="none"/>
<rect x="17.6" y="37" width="6" height="4.6" fill="#FFFFFF" opacity="0.9"/>
<rect x="26" y="49" width="6" height="4.6" fill="#E6E0FF"/>
<rect class="tw" x="26" y="37" width="6" height="4.6" fill="#FF8FB1"/>
<rect class="tw2" x="18" y="49" width="6" height="4.6" fill="#8FCFFF"/>
<rect class="tw3" x="26" y="55" width="5" height="4" fill="#FFD66B"/>
<rect class="tw3" x="13" y="43" width="4" height="4.4" fill="#B9ABF7"/>
<rect class="tw" x="33" y="43" width="4" height="4.4" fill="#7FD3A6"/>
{star(6, 40, 5, '#FFFFFF', cls='tw')}{star(45, 58, 4, '#FFFFFF', cls='tw2')}{star(42, 30, 3, '#FFD66B', cls='tw3')}
'''
# the coloured light the disco ball throws round the room (house only, in house units)
DISCO_SPOTS = ''.join(
    f'<circle class="{c}" cx="{x}" cy="{y}" r="{r}" fill="{f}" opacity="0.55"/>'
    for x, y, r, f, c in [(96, 236, 3.5, '#FF8FB1', 'tw'), (132, 312, 3, '#8FCFFF', 'tw2'), (268, 196, 3.5, '#FFD66B', 'tw3'),
                          (300, 318, 3, '#7FD3A6', 'tw'), (238, 372, 2.6, '#B9ABF7', 'tw2'), (156, 360, 3, '#FFD66B', 'tw'),
                          (290, 150, 2.6, '#FF8FB1', 'tw3'), (112, 150, 3, '#8FCFFF', 'tw2'), (214, 262, 2.4, '#FF8FB1', 'tw3')])

LAVA = '''
<circle class="pulse" cx="11" cy="22" r="15" fill="#FF8FB1" opacity="0.25"/>
<path d="M6 34C3 24 6 12 8 6h6c2 6 5 18 2 28z" fill="#FF8FB1" stroke="#D97399" stroke-width="1"/>
<ellipse cx="11" cy="33" rx="4.5" ry="1.8" fill="#FFD66B"/>
<g class="rise"><ellipse cx="11" cy="27" rx="2.8" ry="3.8" fill="#FFD66B"/></g>
<g class="sink"><ellipse cx="10" cy="15" rx="2" ry="2.8" fill="#FFB347"/></g>
<path d="M8.5 10c-1 5-1.5 11-.5 17" stroke="#FFFFFF" stroke-opacity="0.6" stroke-width="1.2" fill="none" stroke-linecap="round"/>
<path d="M8 6l1-4h4l1 4z" fill="#4E4A70"/>
<rect x="5" y="33.5" width="12" height="3" rx="1" fill="#6A6690"/>
<path d="M3 48h16l-3-12h-10z" fill="#4E4A70"/>
<path d="M6 44h10" stroke="#8E7CF0" stroke-width="1.2"/>
'''

TROPHY = f'''
<ellipse cx="15" cy="40" rx="13" ry="2.2" fill="#3B2A6B" opacity="0.2"/>
<rect x="4" y="31" width="22" height="9" rx="1.8" fill="#6A4FB8" stroke="#4535B8"/>
<rect x="8" y="34" width="14" height="3" rx="1" fill="#F5BF3C"/>
<path d="M6 32C5 22 9 13 15 13C21 13 25 22 24 32Z" fill="#F5BF3C" stroke="#C98A12" stroke-width="1.2"/>
<path d="M9.5 20q2-4.5 5.5-5" stroke="#FFF3C4" stroke-width="1.8" fill="none" stroke-linecap="round"/>
<path d="M10.5 24q1.6-2 3.2 0M16.3 24q1.6-2 3.2 0" stroke="#8A5A0E" stroke-width="1.2" fill="none" stroke-linecap="round"/>
<path d="M13.5 27.5q1.5 1.4 3 0" stroke="#8A5A0E" stroke-width="1" fill="none" stroke-linecap="round"/>
<path d="M10 13.5l1-6 2.6 3 1.4-4.5 1.4 4.5 2.6-3 1 6z" fill="#FFE38A" stroke="#C98A12" stroke-width="0.8" stroke-linejoin="round"/>
{star(3, 12, 3.4, '#FFE38A', cls='tw')}{star(28, 20, 2.8, '#FFFFFF', cls='tw2')}{star(24, 4, 2.2, '#FFE38A', cls='tw3')}
'''

FISHBOWL = '''
<ellipse cx="45" cy="120" rx="44" ry="5" fill="#3B2A6B" opacity="0.15"/>
<rect x="14" y="112" width="6" height="7" rx="1.5" fill="#8A5634"/><rect x="70" y="112" width="6" height="7" rx="1.5" fill="#8A5634"/>
<rect x="10" y="70" width="70" height="44" rx="4" fill="#C9865B" stroke="#A86A43" stroke-width="1.5"/>
<path d="M6 71h78l-4-7h-70z" fill="#DDA070" stroke="#A86A43" stroke-width="1.2" stroke-linejoin="round"/>
<path d="M14 92h62" stroke="#A86A43" stroke-width="1.4"/>
<circle cx="45" cy="82" r="2.2" fill="#8A5634"/><circle cx="45" cy="103" r="2.2" fill="#8A5634"/>
<ellipse cx="45" cy="66" rx="24" ry="3" fill="#3B2A6B" opacity="0.15"/>
<path d="M30 14C12 22 12 58 28 66h34C78 58 78 22 60 14Z" fill="#E6F6FF" fill-opacity="0.7" stroke="#8FCFFF" stroke-width="2"/>
<path d="M17.4 30C15 44 18 60 28.5 64.5h33C72 60 75 44 72.6 30Z" fill="#8FCFFF" fill-opacity="0.6"/>
<path d="M18 30h54" stroke="#FFFFFF" stroke-opacity="0.8" stroke-width="1.5"/>
<path d="M24 63c8-5 34-5 42 0l-3 2h-36z" fill="#F5D79A"/>
<circle cx="56" cy="62" r="2" fill="#FF8FB1"/><circle cx="60" cy="63" r="1.4" fill="#FFFFFF"/>
<g class="weed"><path d="M33 63c-5-6 3-10-1-17 5 4 7 10 3 17z" fill="#4FB37E"/><path d="M37 63c3-5-2-9 1-14 3 4 3 9-1 14z" fill="#5DC18C"/></g>
<g class="swim">
<path d="M37 47l-7-5.5v11z" fill="#FF9A3C" stroke="#D96F1A" stroke-width="0.9" stroke-linejoin="round"/>
<ellipse cx="45" cy="47" rx="8.5" ry="5.8" fill="#FF9A3C" stroke="#D96F1A" stroke-width="1"/>
<path d="M43 41.6l3-4 2.6 4.4" fill="#FFB46B" stroke="#D96F1A" stroke-width="0.8" stroke-linejoin="round"/>
<circle cx="49.5" cy="45.8" r="1.4" fill="#1F1B4D"/>
<path d="M42 45v4" stroke="#FFC98A" stroke-width="1.2" stroke-linecap="round"/>
</g>
<g class="bub"><circle cx="55" cy="44" r="1.7" fill="none" stroke="#FFFFFF" stroke-width="0.9"/></g>
<g class="bub2"><circle cx="57" cy="47" r="1.1" fill="none" stroke="#FFFFFF" stroke-width="0.9"/></g>
<ellipse cx="45" cy="14" rx="15.5" ry="3.2" fill="none" stroke="#8FCFFF" stroke-width="2"/>
<path d="M23 30c-3 7-3 15 0 22" stroke="#FFFFFF" stroke-opacity="0.75" stroke-width="2.6" fill="none" stroke-linecap="round"/>
'''

CACTUS = f'''
<rect x="0" y="30" width="62" height="4" rx="1.2" fill="#FFFFFF" stroke="#E2D6FA"/>
<path d="M8 22h18l-2 8h-14z" fill="#E8876B" stroke="#C9674D" stroke-linejoin="round"/>
<rect x="7" y="20" width="20" height="4" rx="1.5" fill="#D9705A"/>
<path d="M23 16h3c1.5 0 2.5-1 2.5-2.5V9.5a1.6 1.6 0 0 0-3.2 0V13h-2.3z" fill="#5DC18C" stroke="#3A9566" stroke-width="0.8"/>
<path d="M11 20V10c0-4 3-6 6-6s6 2 6 6v10z" fill="#5DC18C" stroke="#3A9566" stroke-width="1"/>
<path d="M13.5 8v2M20.5 8v2M13 16v2M21 16v2" stroke="#3A9566" stroke-width="0.8" stroke-linecap="round"/>
<circle cx="17" cy="4" r="2.6" fill="#FF8FB1" stroke="#D97399" stroke-width="0.6"/>
<circle cx="15" cy="12.5" r="0.9" fill="#1F1B4D"/><circle cx="19" cy="12.5" r="0.9" fill="#1F1B4D"/>
<path d="M15.6 15q1.4 1.4 2.8 0" stroke="#1F1B4D" stroke-width="0.9" fill="none" stroke-linecap="round"/>
<ellipse cx="13.6" cy="14.6" rx="1.2" ry="0.8" fill="#FF8FB1"/><ellipse cx="20.4" cy="14.6" rx="1.2" ry="0.8" fill="#FF8FB1"/>
<path d="M38 24h14l-2 6h-10z" fill="#8E7CF0" stroke="#6A57DE" stroke-linejoin="round"/>
<path d="M45 24v-10" stroke="#3A9566" stroke-width="1.5"/>
<path d="M45 20c-3-1-5-3-5-5 3 0 5 2 5 5zM45 22c3-1 5-3 5-5-3 0-5 2-5 5z" fill="#5DC18C"/>
<g class="sway"><circle cx="45" cy="8.5" r="2.4" fill="#FFD66B"/><circle cx="49.3" cy="11.3" r="2.4" fill="#FFD66B"/><circle cx="47.6" cy="16" r="2.4" fill="#FFD66B"/><circle cx="42.4" cy="16" r="2.4" fill="#FFD66B"/><circle cx="40.7" cy="11.3" r="2.4" fill="#FFD66B"/><circle cx="45" cy="12.4" r="2.2" fill="#FF9466"/></g>
'''

# glow-in-the-dark stars on the upstairs walls (house units)
GLOW_AT = [(100, 150, 5), (126, 178, 3.4), (84, 206, 4), (140, 136, 3), (214, 136, 2.6), (306, 152, 4.2), (318, 188, 3), (300, 124, 2.6), (160, 128, 2.4)]
MOON_STICKER = '<path d="M84 160a10 10 0 1 0 12 13a8 8 0 1 1 -12 -13z" fill="#FFF6A8" stroke="#E6C84A" stroke-width="0.8"/>'


def glowstars(bright=False):
    out = [MOON_STICKER]
    for i, (x, y, r) in enumerate(GLOW_AT):
        if bright:
            out.append(f'<circle class="pulse" cx="{x}" cy="{y}" r="{r * 2.2:g}" fill="#F3FFB0" opacity="0.35"/>')
        out.append(star5(x, y, r, '#FFF6A8', '#E6C84A', cls=('tw', 'tw2', 'tw3')[i % 3] if bright else ''))
    return ''.join(out)


GLOWSTARS_PIC = (MOON_STICKER.replace('M84 160', 'M14 18') +
                 ''.join(star5(x, y, r, '#FFF6A8', '#E6C84A') for x, y, r in [(44, 16, 8), (30, 40, 6), (52, 46, 5), (12, 52, 4), (54, 30, 3)]))

NEON_HEART = 'M30 46C14 36 8 26 12 18c4-7 13-7 18 0 5-7 14-7 18 0 4 8-2 18-18 28z'
NEON = f'''
<rect x="4" y="5" width="52" height="47" rx="7" fill="#FFFFFF" fill-opacity="0.3" stroke="#FFFFFF" stroke-opacity="0.8"/>
<circle cx="9" cy="10" r="1.4" fill="#C9C0E8"/><circle cx="51" cy="10" r="1.4" fill="#C9C0E8"/><circle cx="9" cy="47" r="1.4" fill="#C9C0E8"/><circle cx="51" cy="47" r="1.4" fill="#C9C0E8"/>
<path class="pulse" d="{NEON_HEART}" stroke="#FF5FA2" stroke-opacity="0.35" stroke-width="8" fill="none" stroke-linejoin="round"/>
<path d="{NEON_HEART}" stroke="#FF5FA2" stroke-width="3.4" fill="none" stroke-linejoin="round"/>
<path d="{NEON_HEART}" stroke="#FFE1EE" stroke-width="1.2" fill="none" stroke-linejoin="round"/>
<path d="M44 51c3 2 5 4 5 7" stroke="#4E4A70" stroke-width="1.3" fill="none" stroke-linecap="round"/>
{star(47, 12, 3, '#FFFFFF', cls='tw')}
'''
NEON_GLOW = f'''<path class="pulse" d="{NEON_HEART}" stroke="#FF5FA2" stroke-opacity="0.5" stroke-width="12" fill="none" stroke-linejoin="round"/>
<path d="{NEON_HEART}" stroke="#FF5FA2" stroke-width="3.4" fill="none" stroke-linejoin="round"/>
<path d="{NEON_HEART}" stroke="#FFE1EE" stroke-width="1.2" fill="none" stroke-linejoin="round"/>'''

MOON_D = 'M25 28A18 18 0 1 0 25 64A30 30 0 0 1 25 28Z'
MOON = f'''
<path d="M25 0V28M39 0V17" stroke="#5E5A80" stroke-width="1.1"/>
<circle class="pulse" cx="22" cy="46" r="24" fill="#FFF1B0" opacity="0.35"/>
<path d="{MOON_D}" fill="#FFF1B0" stroke="#E9C65A" stroke-width="1.2" stroke-linejoin="round"/>
<path d="M12.5 44q2 2 4 0" stroke="#C9A23A" stroke-width="1.3" fill="none" stroke-linecap="round"/>
<ellipse cx="13" cy="49" rx="2" ry="1.2" fill="#FFB3C7"/>
<circle cx="18" cy="56" r="1.6" fill="#F2DE8A"/><circle cx="11" cy="37" r="1.2" fill="#F2DE8A"/>
{star5(39, 22, 5, '#FFD66B', '#E0A82E', cls='tw')}
'''
MOON_GLOW = f'''<circle class="pulse" cx="22" cy="46" r="30" fill="#FFF1B0" opacity="0.45"/>
<path d="{MOON_D}" fill="#FFF6C8" stroke="#E9C65A" stroke-width="1.2" stroke-linejoin="round"/>
<path d="M12.5 44q2 2 4 0" stroke="#C9A23A" stroke-width="1.3" fill="none" stroke-linecap="round"/>'''

BEANBAG = '''
<ellipse cx="46" cy="56" rx="43" ry="5" fill="#3B2A6B" opacity="0.15"/>
<path d="M8 50C2 36 10 18 30 14c12-3 22 2 28 8 10 2 26 8 26 26 0 6-6 9-14 9H18c-6 0-9-3-10-7z" fill="#8E7CF0" stroke="#6A57DE" stroke-width="1.5"/>
<path d="M22 36c10 6 32 6 46 0" stroke="#6A57DE" stroke-width="1.5" fill="none" stroke-opacity="0.7" stroke-linecap="round"/>
<path d="M22 22c6-4 14-5 20-3" stroke="#FFFFFF" stroke-opacity="0.5" stroke-width="3" fill="none" stroke-linecap="round"/>
<path d="M14 46c2 3 5 4 8 4" stroke="#FFFFFF" stroke-opacity="0.3" stroke-width="2" fill="none" stroke-linecap="round"/>
<path d="M54 24l14-7 9 12-14 7z" fill="#FFD66B" stroke="#D9A92A" stroke-linejoin="round"/>
<path d="M65 24.5c-1-2-4-1.5-3 .8l2.6 2.4 1.8-3c.9-2.2-2-3.2-3-.6" fill="#FF8FB1"/>
'''

KITTY = '''
<ellipse cx="50" cy="64" rx="46" ry="5" fill="#3B2A6B" opacity="0.14"/>
<ellipse cx="50" cy="54" rx="46" ry="14" fill="#FFB3C7" stroke="#E58AA6" stroke-width="1.5"/>
<ellipse cx="50" cy="51" rx="38" ry="9.5" fill="#FFC9D7"/>
<circle cx="5" cy="56" r="2.6" fill="#E58AA6"/><circle cx="95" cy="56" r="2.6" fill="#E58AA6"/>
<g class="tail"><path d="M76 49c11-1 15-9 8-14" stroke="#F2A24A" stroke-width="6" fill="none" stroke-linecap="round"/><path d="M84 35.5c1.5 1 2.5 2.4 2.4 4" stroke="#FFF1DE" stroke-width="3" fill="none" stroke-linecap="round"/></g>
<g class="breathe">
<path d="M24 50c-2-14 10-25 28-25s30 8 28 22c-1 5-8 6-14 6H32c-5 0-8-1-8-3z" fill="#FFB066" stroke="#D9822B" stroke-width="1.2"/>
<path d="M52 27c-1 4 0 7 2 9M62 28c-1 4 0 7 2 9M71 32c-1 3 0 6 2 7" stroke="#E08A2E" stroke-width="2" fill="none" stroke-linecap="round"/>
<ellipse cx="42" cy="51" rx="6" ry="3.5" fill="#FFD2A6" stroke="#D9822B" stroke-width="1"/>
</g>
<path d="M19 31l-1.5-11 10 6z" fill="#FFB066" stroke="#D9822B" stroke-width="1.1" stroke-linejoin="round"/>
<path d="M36 26l5.5-8.5 2 10.5z" fill="#FFB066" stroke="#D9822B" stroke-width="1.1" stroke-linejoin="round"/>
<path d="M20 28.5l-.6-5 4 2.5zM38.5 25.5l2.5-3.8.8 4.4z" fill="#FF8FB1"/>
<circle cx="30" cy="39" r="13" fill="#FFB066" stroke="#D9822B" stroke-width="1.2"/>
<path d="M28 27c0 3 1 5 2 6M33 27c0 3-1 5-2 6" stroke="#E08A2E" stroke-width="1.6" fill="none" stroke-linecap="round"/>
<path d="M22.5 40q3 2.6 6 0M32 40q3 2.6 6 0" stroke="#7A4A1A" stroke-width="1.4" fill="none" stroke-linecap="round"/>
<path d="M28.6 44l1.6 1.6 1.6-1.6z" fill="#E58AA6"/>
<ellipse cx="22" cy="45" rx="2.6" ry="1.5" fill="#FF8FB1" opacity="0.7"/><ellipse cx="38.6" cy="45" rx="2.6" ry="1.5" fill="#FF8FB1" opacity="0.7"/>
<path d="M16 44h-5M16 46.5l-5 1.5M44.5 44h5M44.5 46.5l5 1.5" stroke="#D9822B" stroke-width="0.7" stroke-linecap="round"/>
<g class="zz"><path d="M50 13h6l-6 7h6" stroke="#8E7CF0" stroke-width="1.7" fill="none" stroke-linecap="round" stroke-linejoin="round"/></g>
<g class="zz2"><path d="M60 3h4.5l-4.5 5h4.5" stroke="#B9ABF7" stroke-width="1.4" fill="none" stroke-linecap="round" stroke-linejoin="round"/></g>
'''

RECORD = f'''
<ellipse cx="50" cy="78" rx="44" ry="4" fill="#3B2A6B" opacity="0.15"/>
<rect x="10" y="44" width="80" height="33" rx="3" fill="#C9865B" stroke="#A86A43" stroke-width="1.4"/>
<path d="M10 55h80M10 66h80" stroke="#A86A43" stroke-width="1.2"/>
<path d="M22 44v33M78 44v33" stroke="#A86A43" stroke-opacity="0.5" stroke-width="1"/>
<rect x="6" y="26" width="88" height="19" rx="4" fill="#F06FA8" stroke="#C84C83" stroke-width="1.3"/>
<path d="M10 26.5l6-10h68l6 10z" fill="#FF8FB1" stroke="#C84C83" stroke-width="1.1" stroke-linejoin="round"/>
<g transform="translate(46 21) scale(1 0.24)"><g class="spin">
<circle r="22" fill="#2E2752"/>
<circle r="16" fill="none" stroke="#4A4080" stroke-width="1.6"/><circle r="11" fill="none" stroke="#4A4080" stroke-width="1.6"/>
<path d="M0 0L-14 -17A22 22 0 0 1 -2 -21.9Z" fill="#FFFFFF" opacity="0.3"/>
<circle r="6" fill="#FFD66B"/><circle r="1.6" fill="#2E2752"/>
</g></g>
<path d="M80 14l-3 9-12 3" stroke="#E6E0FF" stroke-width="2.2" fill="none" stroke-linecap="round" stroke-linejoin="round"/>
<circle cx="80" cy="14" r="3" fill="#E6E0FF" stroke="#8A86A8"/>
<circle cx="16" cy="35.5" r="2.6" fill="#FFD66B" stroke="#D9A92A" stroke-width="0.8"/><circle cx="24" cy="35.5" r="2.6" fill="#FFFFFF" stroke="#D9CCF7" stroke-width="0.8"/>
<path d="M60 31h26M60 35.5h26M60 40h26" stroke="#C84C83" stroke-width="1.2" stroke-linecap="round"/>
{note(26, 10, '#8E7CF0', 'note1')}{note(58, 4, '#F06FA8', 'note2')}{note(40, 0, '#5AAEF0', 'note3')}
'''

LIGHTS_PIC = '''
<path d="M2 14Q16 30 30 16T58 16T86 16" fill="none" stroke="#5E5A80" stroke-width="1.6"/>
<circle cx="9" cy="22" r="4.4" fill="#FFD66B"/><circle cx="23" cy="25" r="4.4" fill="#FF8FB1"/><circle cx="37" cy="22" r="4.4" fill="#7FD3A6"/>
<circle cx="51" cy="25" r="4.4" fill="#8FCFFF"/><circle cx="65" cy="22" r="4.4" fill="#B9ABF7"/><circle cx="79" cy="25" r="4.4" fill="#FFD66B"/>
<path d="M8 17.6h2M22 20.6h2M36 17.6h2M50 20.6h2M64 17.6h2M78 20.6h2" stroke="#5E5A80" stroke-width="2"/>
<circle cx="7.6" cy="20.6" r="1.3" fill="#FFFFFF" opacity="0.8"/><circle cx="21.6" cy="23.6" r="1.3" fill="#FFFFFF" opacity="0.8"/><circle cx="35.6" cy="20.6" r="1.3" fill="#FFFFFF" opacity="0.8"/>
<circle cx="49.6" cy="23.6" r="1.3" fill="#FFFFFF" opacity="0.8"/><circle cx="63.6" cy="20.6" r="1.3" fill="#FFFFFF" opacity="0.8"/><circle cx="77.6" cy="23.6" r="1.3" fill="#FFFFFF" opacity="0.8"/>
'''

SUNNY_PIC = (
    '<rect x="0" y="0" width="64" height="64" rx="8" fill="#FFF1C4"/>'
    + ''.join(f'<rect x="{x}" y="0" width="7" height="64" fill="#FFE39A"/>' for x in (6, 24, 42))
    + '<path d="M60 0h-52a8 8 0 0 0-8 8v4h64v-4a8 8 0 0 0-4-8z" fill="none"/>'
    + ''.join(star(x, y, 3.2, '#FFB347') for x, y in [(19, 14), (37, 30), (55, 12), (19, 46), (55, 48), (37, 60)])
    + '<rect x="0.6" y="0.6" width="62.8" height="62.8" rx="8" fill="none" stroke="#E9B949" stroke-width="1.2"/>'
)

STARRUG_PIC = (
    '<ellipse cx="50" cy="34" rx="48" ry="16" fill="#3B2A6B" opacity="0.1"/>'
    '<ellipse cx="50" cy="31" rx="47" ry="15" fill="#D9CEFA" stroke="#C3B6F3" stroke-width="2"/>'
    '<ellipse cx="50" cy="31" rx="38" ry="10.5" fill="none" stroke="#FFFFFF" stroke-width="2.4" stroke-dasharray="6 5"/>'
    + ''.join(star(x, y, r, '#FFD66B', '#E0A82E', sw=0.6) for x, y, r in [(26, 28, 5), (74, 33, 5), (50, 40, 4.4), (58, 22, 4.4), (38, 22, 3.4)])
)


# ---------------------------------------------------------------- the catalogue
# id: drawing, its size, where it goes (floor, top-left in house units, scale), the house layer it's
# drawn in, and what glows above the dark at night (in the drawing's own units).
ITEMS = {
    'cactus':    dict(art=CACTUS, w=62, h=34, floor='f', at=(225, 207), layer='f_sill'),
    'balloons':  dict(art=BALLOONS, w=52, h=128, floor='f', at=(303, 575), layer='f_front'),
    'bookshelf': dict(art=BOOKSHELF, w=80, h=92, floor='g', at=(78, 334), scale=0.85, layer='g_wall'),
    'portrait':  dict(art=PORTRAIT, w=64, h=86, floor='g', at=(244, 318), layer='g_wall'),
    'glowstars': dict(art=None, pic=GLOWSTARS_PIC, w=64, h=64, floor='f', layer='f_wall', house=lambda: glowstars(), glow_abs=lambda: glowstars(True)),
    'beanbag':   dict(art=BEANBAG, w=92, h=62, floor='f', at=(14, 706), scale=0.8, layer='f_front'),
    'lavalamp':  dict(art=LAVA, w=22, h=48, floor='g', at=(194, 442), layer='g_desk',
                      glow='<ellipse class="pulse" cx="11" cy="22" rx="20" ry="24" fill="#FF8FB1" opacity="0.35"/>' + '<path d="M6 34C3 24 6 12 8 6h6c2 6 5 18 2 28z" fill="#FF9DBD"/><ellipse cx="11" cy="27" rx="2.8" ry="3.8" fill="#FFE38A"/>'),
    'neon':      dict(art=NEON, w=60, h=58, floor='f', at=(151, 224), layer='f_wall', glow=NEON_GLOW),
    'fishbowl':  dict(art=FISHBOWL, w=90, h=126, floor='g', at=(104, 738), scale=0.8, layer='g_front'),
    'record':    dict(art=RECORD, w=100, h=82, floor='f', at=(52, 578), scale=0.82, layer='f_mid'),
    'kitty':     dict(art=KITTY, w=100, h=70, floor='f', at=(240, 486), scale=0.74, layer='f_bed'),
    'moonlamp':  dict(art=MOON, w=50, h=70, floor='f', at=(176, 56), layer='f_wall', glow=MOON_GLOW),
    'disco':     dict(art=DISCO, w=50, h=66, floor='g', at=(170, 56), layer='g_wall', extra=DISCO_SPOTS,
                      glow='<circle class="pulse" cx="25" cy="48" r="26" fill="#E6E0FF" opacity="0.3"/>' + DISCO),
    'trophy':    dict(art=TROPHY, w=30, h=42, floor='g', at=(353, 242), layer='g_fridge'),
    # the first three: drawn in Room.tpl itself, here only for their shop pictures
    'lights':    dict(art=None, pic=LIGHTS_PIC, w=88, h=34, floor='g'),
    'sunny':     dict(art=None, pic=SUNNY_PIC, w=64, h=64, floor='g'),
    'starrug':   dict(art=None, pic=STARRUG_PIC, w=100, h=50, floor='g'),
}


def place(i, inner):
    x, y = i['at']
    s = i.get('scale', 1)
    return f'<g transform="translate({x} {y})">' + (f'<g transform="scale({s})">{inner}</g>' if s != 1 else inner) + '</g>'


def layer(name):
    """The bought things drawn in one layer of the house, each shown only once it's bought."""
    out = []
    for k, i in ITEMS.items():
        if i.get('layer') != name:
            continue
        body = i['house']() if 'house' in i else place(i, i['art'])
        body += i.get('extra', '')
        out.append(f'<!-- shop: {k} -->\n      <sc-if value="{{{{own.{k}}}}}" hint-placeholder-val="{{{{ false }}}}">{body}</sc-if>')
    return '\n      '.join(out)


def glows(floor):
    """Above the dark at night: what lights up."""
    out = []
    for k, i in ITEMS.items():
        if i['floor'] != floor:
            continue
        g = i['glow_abs']() if 'glow_abs' in i else (place(i, i['glow']) if 'glow' in i else '')
        if k == 'lights' and floor == 'g':
            g = ''.join(f'<circle class="{c}" cx="{x}" cy="{y}" r="7" fill="{f}" opacity="0.45"/><circle class="{c}" cx="{x}" cy="{y}" r="4" fill="{f}"/>'
                        for x, y, f, c in [(98, 143, '#FFD66B', 'tw'), (154, 141, '#7FD3A6', 'tw'), (210, 141, '#FF8FB1', 'tw'), (266, 141, '#8FCFFF', 'tw'),
                                           (126, 146, '#FF8FB1', 'tw2'), (182, 145, '#FFD66B', 'tw2'), (238, 145, '#B9ABF7', 'tw2'), (292, 139, '#FFD66B', 'tw2')])
        if k == 'disco':
            g += DISCO_SPOTS
        if g:
            out.append(f'<sc-if value="{{{{glow.{k}}}}}" hint-placeholder-val="{{{{ false }}}}">{g}</sc-if>')
    return ''.join(out)


def fresh(floor):
    """A burst of sparkles round a thing just bought, when you come to see it."""
    out = []
    for k, i in ITEMS.items():
        if i['floor'] != floor:
            continue
        if 'at' in i:
            s = i.get('scale', 1)
            cx, cy = i['at'][0] + i['w'] * s / 2, i['at'][1] + i['h'] * s / 2
        else:
            cx, cy = {'lights': (195, 140), 'sunny': (195, 240), 'starrug': (214, 700), 'glowstars': (200, 160)}[k]
        r = max(i['w'], i['h']) * i.get('scale', 1) / 2 + 8
        sparks = ''.join(star(cx + (r + 4) * math.cos(a), cy + (r + 4) * math.sin(a), 6, '#FFD66B', '#FFFFFF', sw=1.2)
                         for a in [j * math.pi / 4 for j in range(8)])
        out.append(f'<sc-if value="{{{{fresh.{k}}}}}" hint-placeholder-val="{{{{ false }}}}"><g class="freshRing">'
                   f'<circle cx="{cx:g}" cy="{cy:g}" r="{r:g}" fill="none" stroke="#FFFFFF" stroke-width="3"/>'
                   f'<circle cx="{cx:g}" cy="{cy:g}" r="{r:g}" fill="#FFE38A" opacity="0.25"/>{sparks}</g></sc-if>')
    return ''.join(out)


# ---------------------------------------------------------------- shop pictures (VectorDrawable)

SHAPE = re.compile(r'<(/?)(g|path|rect|circle|ellipse|polygon)\b((?:[^>"]|"[^"]*")*?)(/?)>')


def attrs_of(s):
    return dict(re.findall(r'([\w:-]+)="([^"]*)"', s))


def shape_d(tag, a):
    f = lambda k, d=0.0: float(a.get(k, d))
    if tag == 'path':
        return a['d']
    if tag == 'polygon':
        p = a['points'].replace(',', ' ').split()
        return 'M' + ' '.join(p) + 'Z'
    if tag in ('circle', 'ellipse'):
        cx, cy = f('cx'), f('cy')
        rx = f('r') if tag == 'circle' else f('rx')
        ry = f('r') if tag == 'circle' else f('ry')
        return f'M{cx - rx:g},{cy:g}a{rx:g},{ry:g} 0 1,0 {2 * rx:g},0a{rx:g},{ry:g} 0 1,0 {-2 * rx:g},0Z'
    if tag == 'rect':
        x, y, w, h = f('x'), f('y'), f('width'), f('height')
        r = min(f('rx', a.get('ry', 0)), w / 2, h / 2)
        if r <= 0:
            return f'M{x:g},{y:g}h{w:g}v{h:g}h{-w:g}Z'
        return (f'M{x + r:g},{y:g}h{w - 2 * r:g}a{r:g},{r:g} 0 0 1 {r:g},{r:g}v{h - 2 * r:g}a{r:g},{r:g} 0 0 1 {-r:g},{r:g}'
                f'h{-(w - 2 * r):g}a{r:g},{r:g} 0 0 1 {-r:g},{-r:g}v{-(h - 2 * r):g}a{r:g},{r:g} 0 0 1 {r:g},{-r:g}Z')
    raise ValueError(tag)


def color(c):
    c = c.strip()
    if c.startswith('url('):
        return '#F5BF3C'
    if re.fullmatch(r'#[0-9a-fA-F]{3}', c):
        c = '#' + ''.join(ch * 2 for ch in c[1:])
    return c.upper()


def group_attrs(t):
    """An SVG transform as VectorDrawable group attributes (translate, scale, rotate about a point)."""
    out = {}
    for name, args in re.findall(r'(\w+)\(([^)]*)\)', t or ''):
        v = [float(x) for x in args.replace(',', ' ').split()]
        if name == 'translate':
            out['android:translateX'] = v[0]
            out['android:translateY'] = v[1] if len(v) > 1 else 0
        elif name == 'scale':
            out['android:scaleX'] = v[0]
            out['android:scaleY'] = v[1] if len(v) > 1 else v[0]
        elif name == 'rotate':
            out['android:rotation'] = v[0]
            if len(v) == 3:
                out['android:pivotX'] = v[1]
                out['android:pivotY'] = v[2]
        else:
            raise ValueError(t)
    return out


def drawable(svg, w, h, pad=2):
    out, opened, alpha = [], [], [1.0]
    for m in SHAPE.finditer(svg):
        close, tag, rest, _ = m.groups()
        a = attrs_of(rest)
        if tag == 'g':
            if close:
                out.append('</group>' * opened.pop())
                alpha.pop()
                continue
            # translate(...) scale(...) becomes nested groups, one per part
            parts = re.findall(r'\w+\([^)]*\)', a.get('transform', '')) or ['']
            for p in parts:
                ga = group_attrs(p)
                out.append('<group' + ''.join(f' {k}="{v:g}"' for k, v in ga.items()) + '>')
            opened.append(len(parts))
            alpha.append(alpha[-1] * float(a.get('opacity', 1)))
            continue
        if close:
            continue
        op = alpha[-1] * float(a.get('opacity', 1))
        p = [f'android:pathData="{shape_d(tag, a)}"']
        fill = a.get('fill', '#000000')
        if fill != 'none':
            p.append(f'android:fillColor="{color(fill)}"')
            fa = op * float(a.get('fill-opacity', 1))
            if fa < 1:
                p.append(f'android:fillAlpha="{fa:.2f}"')
        stroke = a.get('stroke')
        if stroke and stroke != 'none':
            p.append(f'android:strokeColor="{color(stroke)}"')
            p.append(f'android:strokeWidth="{float(a.get("stroke-width", 1)):g}"')
            sa = op * float(a.get('stroke-opacity', 1))
            if sa < 1:
                p.append(f'android:strokeAlpha="{sa:.2f}"')
            if 'stroke-linecap' in a:
                p.append(f'android:strokeLineCap="{a["stroke-linecap"]}"')
            if 'stroke-linejoin' in a:
                p.append(f'android:strokeLineJoin="{a["stroke-linejoin"]}"')
        path = '<path ' + ' '.join(p) + '/>'
        if a.get('transform'):
            parts = re.findall(r'\w+\([^)]*\)', a['transform'])
            path = ''.join('<group' + ''.join(f' {k}="{v:g}"' for k, v in group_attrs(t).items()) + '>' for t in parts) + path + '</group>' * len(parts)
        out.append(path)
    assert not opened
    body = '\n    '.join(x for x in out if x)
    W, H = w + 2 * pad, h + 2 * pad
    return (f'<?xml version="1.0" encoding="utf-8"?>\n'
            f'<!-- Made by design/house/items.py: the shop\'s picture of this item. Do not edit. -->\n'
            f'<vector xmlns:android="http://schemas.android.com/apk/res/android"\n'
            f'    android:width="{W:g}dp" android:height="{H:g}dp" android:viewportWidth="{W:g}" android:viewportHeight="{H:g}">\n'
            f'  <group android:translateX="{pad}" android:translateY="{pad}">\n    {body}\n  </group>\n</vector>\n')


def write_drawables():
    for k, i in ITEMS.items():
        svg = i.get('pic') or i['art']
        open(os.path.join(DRAWABLE, f'shop_{k}.xml'), 'w').write(drawable(svg, i['w'], i['h']))


def preview_svg():
    """All the shop pictures side by side, for a look in a browser."""
    cells = []
    for n, (k, i) in enumerate(ITEMS.items()):
        x, y = (n % 4) * 130, (n // 4) * 140
        s = min(110 / i['w'], 110 / i['h'])
        cells.append(f'<g transform="translate({x + 10} {y + 10})"><rect width="120" height="130" rx="12" fill="#F4EDFF"/>'
                     f'<g transform="translate({60 - i["w"] * s / 2:g} {60 - i["h"] * s / 2:g}) scale({s:g})">{i.get("pic") or i["art"]}</g>'
                     f'<text x="60" y="124" text-anchor="middle" font-size="12" font-family="sans-serif">{k}</text></g>')
    rows = (len(ITEMS) + 3) // 4
    return f'<svg xmlns="http://www.w3.org/2000/svg" width="530" height="{rows * 140 + 20}">{"".join(cells)}</svg>'


if __name__ == '__main__':
    write_drawables()
    print('wrote', len(ITEMS), 'shop pictures')
