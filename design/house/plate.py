"""The ground floor is a painted picture (ground.webp), drawn to the reference the owner chose.

The picture holds the whole room: walls, window, clock, hourglass, firefly jar, mailbox, desk,
lamp, piggy bank, chair, stairs, fridge, rug, plants and the light. Mochi, the top bar and the
shop's things stay live and are drawn over it, and so does the window's view when the weather
isn't sunny. Two pieces of the picture are cut out again to sit in front of Mochi: the stair
railing (he climbs behind it) and the desk chair (he sits behind it when focusing).
"""
import re

IMG = 'ground.webp'
W, H = 390, 844

def image(extra=''):
    return f'<image href="{IMG}" x="0" y="0" width="{W}" height="{H}" preserveAspectRatio="none"{extra}/>'

# outlines traced on the picture, in house units
# the open gaps between the chair back's slats (x ranges, from y 521 to 544.8)
CHAIR_GAPS = [(195.7, 202.6), (211.3, 218.6), (227.7, 234.6)]
CHAIR = '186,500 190,494 240,494 244,500 245,548 250,552 251,570 244,574 244,603 236,603 236,576 194,576 194,603 186,603 186,574 180,570 179,552 185,548'
RAIL = ['0.0,378.6 0.0,408.8 1.8,413.3 2.7,413.3 2.3,402.8 3.2,402.4 4.6,403.3 5.5,406.0 16.5,422.0 14.6,423.4 15.1,427.1 13.7,427.5 13.7,430.3 14.6,430.3 15.1,428.5 16.0,429.4 18.3,429.4 18.3,438.5 19.2,438.5 19.2,429.4 18.3,428.9 18.3,427.5 19.7,427.1 30.2,443.6 30.7,456.8 31.6,456.8 32.0,446.3 34.8,450.4 34.8,461.4 35.7,464.6 36.6,464.6 36.6,458.2 37.5,455.0 45.3,466.9 45.3,472.4 46.2,472.4 46.7,469.6 59.0,488.4 59.0,499.4 60.0,499.4 60.9,491.6 74.6,512.7 74.6,638.6 73.2,639.0 73.2,640.4 74.6,641.3 73.2,642.2 73.2,651.8 74.6,652.3 74.6,659.2 73.2,659.6 73.2,680.2 105.3,679.8 106.2,679.3 106.2,676.5 104.4,676.1 106.2,672.9 106.2,667.4 104.8,666.0 104.8,651.8 103.9,650.9 103.9,626.2 105.3,625.7 105.3,624.8 103.9,624.4 103.9,603.8 106.2,599.6 106.2,596.4 104.8,596.4 105.3,598.3 104.4,599.6 103.9,596.0 106.2,595.5 106.2,574.0 103.9,573.6 103.9,490.2 74.6,490.2 74.6,493.0 73.7,493.0 36.6,433.9 36.6,417.5 35.7,417.5 35.7,427.5 33.9,428.0 30.7,424.3 20.6,407.4 16.5,402.8 11.0,393.2 9.2,391.8 3.2,381.3', '2.3,384 5.8,384 5.8,546 2.3,546', '15,405 19.3,405 19.3,549 15,549', '31,429 35.2,429 35.2,599 31,599', '46,451 49.6,451 49.6,597 46,597', '60,473 64,473 64,641 60,641']

# the window's glass in the picture, between the curtains, and its two glazing bars
GLASS = ('168,168 249,168 249,200 251,230 257,250 262,258 259,275 257,300 257,311 '
         '165,311 163,300 161,275 158,258 160,250 165,230 167,200')
BARS = '<rect x="205.2" y="166" width="6.2" height="146"/><rect x="156" y="235.6" width="106" height="7"/>'
# the old drawing's glass, which the live view was drawn for
OLD = (155.5, 165.5, 84.6, 121.5)
NEW = (158.0, 168.0, 101.0, 143.0)

# things the picture replaces: their placeholders are no longer in the page
DROPPED = {'@@WALLS_SUN@@', '@@WALLS_G@@', '@@CROWN@@', '@@WAINSCOT@@', '@@BASEBOARD@@', '@@SHADE@@',
           '@@MARKS@@', '@@FRIDGE@@', '@@DESK@@', '@@STAIRWELL@@', '@@STAIRS_UP@@', '@@WP_G@@'}

# tap areas on the picture's objects
HOT = {
    'Stairs: go upstairs': 'poly:0,372 100,490 110,500 110,690 0,690',
    'Window: weather': 'poly:150,150 270,150 270,330 150,330',
    "Firefly jar: today's numbers": 'poly:284,222 334,222 334,308 284,308',
    'Mailbox: friends': 'poly:174,326 236,326 236,390 174,390',
    'Desk: focus': 'poly:116,412 262,412 262,452 330,452 330,606 116,606',
    'Piggy bank: shop': 'ellipse:285,478,27,27',
    'Fridge: tasks': 'poly:340,292 390,262 390,752 340,752',
}


def _between(t, a, b, start=0):
    i = t.index(a, start)
    j = t.index(b, i + len(a))
    return i, j


def ground(t):
    head = '<svg width="390" height="844" viewBox="0 0 390 844" role="img" class="{{shake}}" aria-label="Inside Mochi\'s house, ground floor'
    a = t.index(head)
    body0 = t.index('>', a) + 1
    end = t.rindex('</svg>', 0, t.index('<div onPointerDown="{{look.down}}"', a))
    old = t[body0:end]

    def grab(x, y):
        i = old.index(x); j = old.index(y, i)
        return old[i:j + len(y)]
    lights = grab('<sc-if value="{{hasLights}}"', '</sc-if>')
    i = old.index('<g clip-path="url(#winG)">') + len('<g clip-path="url(#winG)">')
    j = old.index('</g><path d="M162.3 232.3', i)
    view = old[i:j]
    stars = grab('<sc-if value="{{hasStarRug}}"', '</sc-if>')
    # the painted lamp already glows: when it is on, only a soft warm pool around its shade and the desk
    # (the drawn room's light beam is shaped for its own lamp, so it is not used over the picture)
    lamp = '<sc-if value="{{lampOn}}" hint-placeholder-val="{{ false }}"><ellipse cx="226" cy="446" rx="50" ry="32" fill="url(#glow)"/></sc-if>'
    tints = old[old.index('<sc-if value="{{wRain}}" hint-placeholder-val="{{ false }}"><rect width="390" height="844"'):old.index('@@SHOP_G_GLOW@@')]
    assert '@@' not in tints and 'M324 722' not in tints

    sx, sy = NEW[2] / OLD[2], NEW[3] / OLD[3]
    tx, ty = NEW[0] - OLD[0] * sx, NEW[1] - OLD[1] * sy
    new = f"""
      {image()}
      <!-- the sunny wallpaper (from the shop), laid over the picture's walls -->
      <sc-if value="{{{{wallSunny}}}}" hint-placeholder-val="{{{{ false }}}}">
        <mask id="wallMask" maskUnits="userSpaceOnUse" x="0" y="0" width="390" height="844"><image href="wall_mask.png" x="0" y="0" width="390" height="844" preserveAspectRatio="none"/></mask>
        <rect width="390" height="844" fill="url(#wpSun)" mask="url(#wallMask)" style="mix-blend-mode:multiply"/>
      </sc-if>
      <!-- the window's view, live when the weather isn't sunny (the picture shows the sunny day) -->
      <sc-if value="{{{{wLive}}}}" hint-placeholder-val="{{{{ false }}}}">
        <clipPath id="winGlass"><polygon points="{GLASS}"/></clipPath><clipPath id="winBars">{BARS}</clipPath>
        <g clip-path="url(#winGlass)"><g transform="matrix({sx:.4f} 0 0 {sy:.4f} {tx:.2f} {ty:.2f})">{view}</g></g>
        <g clip-path="url(#winBars)">{image()}</g>
      </sc-if>
      <!-- soft life in the picture's lights -->
      <g style="mix-blend-mode:screen;pointer-events:none">
        <ellipse class="pulse" cx="309" cy="262" rx="20" ry="26" fill="url(#jarGlow)" opacity="0.55"/>
        <ellipse class="pulse" cx="232" cy="474" rx="14" ry="16" fill="url(#jarGlow)" opacity="0.45"/>
        <circle class="pulse" cx="51" cy="752" r="26" fill="url(#jarGlow)" opacity="0.5"/>
      </g>
      {lights}
      @@SHOP_G_WALL@@
      @@SHOP_G_FRIDGE@@
      <g transform="translate(214 700) scale(1.13 1.1) translate(-215 -656)">{stars}</g>
      <g transform="translate(-60 8)">{lamp}</g>
      @@SHOP_G_DESK@@
      @@SHOP_G_FRONT@@
      {tints}@@SHOP_G_GLOW@@
    """
    t = t[:body0] + new + t[end:]

    # tap areas
    for label, clip in HOT.items():
        pat = re.compile(r'(aria-label="' + re.escape(label) + r'" data-clip=")[^"]*(")')
        assert pat.search(t), label
        t = pat.sub(lambda m: m.group(1) + clip + m.group(2), t, count=1)
    # Mochi's own tap area on the ground floor, on the rug
    t = t.replace('data-clip="ellipse:217,617,56,53" style="left:160px;top:563px;', 'data-clip="ellipse:217,685,56,53" style="left:160px;top:631px;')

    # at the desk he sits on the picture's own chair, seen from behind, working: big enough that his dome
    # rises over the chair back and his sides spill past it, and seen through the gaps between its slats
    i = t.index('<sc-if value="{{atDesk}}"')
    k = t.index('</svg>', i) + len('</svg>')
    e = t.index('</sc-if>', k)
    S, BASE = 0.58, 545          # his size, and where his base rests: on the seat, behind the back rest
    x, y = 215 - 100 * S, BASE - 174 * S
    back = t[i:k].replace('<svg x="166.3" y="434.4" width="96" height="96"',
                          f'<svg x="{x:.1f}" y="{y:.1f}" width="{200 * S:.0f}" height="{200 * S:.0f}"')
    assert back != t[i:k]
    gaps = ''.join(f'M{x0},521H{x1}V544.8H{x0}Z' for x0, x1 in CHAIR_GAPS)
    t = t[:i] + back + \
        f'<clipPath id="chairClip"><path clip-rule="evenodd" d="M{CHAIR.replace(" ", "L")}Z{gaps}"/></clipPath>' \
        f'<g clip-path="url(#chairClip)">{image()}</g>' + t[e:]
    # nothing hides him on the stairs but the railing in front: he fades out at the top
    t = re.sub(r'<clipPath id="mochiStairClip">.*?</clipPath>',
               '<clipPath id="mochiStairClip"><rect x="-40" y="-200" width="470" height="1100"/></clipPath>', t, count=1)
    return t


def rail_mask():
    return ''.join(f'<polygon points="{p}" fill="#FFFFFF"/>' for p in RAIL)


def rail():
    return f'<g mask="url(#railMask)">{image()}</g>'
