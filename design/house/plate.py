"""Both floors are painted pictures (ground.webp, upstairs.webp), drawn to the references the owner chose.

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

# things the pictures replace: their placeholders are no longer in the page
DROPPED = {'@@WALLS_B@@', '@@FLOOR@@', '@@WARDROBE@@', '@@STAIRS_DOWN@@', '@@WP_B@@',
           '@@WALLS_SUN@@', '@@WALLS_G@@', '@@CROWN@@', '@@WAINSCOT@@', '@@BASEBOARD@@', '@@SHADE@@',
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
      {marker('window: the live view outside (moves', 156, 160, 108, 160)}
      {marker('shelf: the firefly jar', 284, 222, 50, 86, group=True)}
      {marker('mailbox', 174, 326, 62, 64)}
      {marker('fridge with task notes', 340, 262, 50, 490)}
      <!-- desk: lamp, piggy bank --><g><rect x="116" y="412" width="214" height="194" fill="#000" fill-opacity="0"/></g><g><rect x="258" y="451" width="54" height="54" fill="url(#piggy)" fill-opacity="0"/></g><!-- end -->
      {marker('stairs up', 0, 372, 110, 318)}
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


# ---- the first floor: upstairs.webp ----
UP = 'upstairs.webp'
def up_image(extra=''):
    return f'<image href="{UP}" x="0" y="0" width="{W}" height="{H}" preserveAspectRatio="none"{extra}/>'

# the window's glass upstairs, its glazing bars, and the old drawing's glass the live view was drawn for
# the four panes as painted: the frame and bars between them and the curtains' edges stay untouched
UP_GLASS = ('<path d="M224.4,161H255.7V209.2H222.3V178Z"/><path d="M262.2,161H292.5L295.6,186L297.3,209.2H262.2Z"/>'
            '<path d="M222.4,214.6H255.7V263.9H222.4Z"/><path d="M262.5,214.6H297.4V263.9H262.5Z"/>')
UP_BARS = '<rect x="255.6" y="158" width="6.7" height="110"/><rect x="219" y="209.2" width="80" height="5.4"/>'
UP_OLD = (226.0, 164.7, 59.2, 69.3)
UP_NEW = (221.5, 160.0, 69.0, 106.0)
# the locker in the picture, the door cut from it (shackle painted out) and the shackle on its own
LOCKER = (78.6, 254.6, 67.0, 295.0)
DOOR = (75.897, 250.551, 73.154, 302.673)
SHACKLE = (120.703, 410.574, 24.689, 19.660)

UP_HOT = {
    'Stairs: go downstairs': 'poly:0,236 46,250 46,604 30,662 0,662',
    'App locker: guarded apps': 'poly:76,250 150,250 150,553 76,553',
    'Bed: weekly dream': 'poly:158,470 160,394 186,374 221,366 256,374 282,394 284,470 330,520 341,562 341,650 141,650 141,562 150,520',
    'Wardrobe: dress up': 'poly:338,200 390,148 390,662 338,592',
}

# invisible outlines of the painted things, for the tour's spotlight (it finds a thing by the comment
# before its drawing)
def marker(comment, x, y, w, h, group=False, extra=''):
    r = f'<rect x="{x}" y="{y}" width="{w}" height="{h}" fill="#000" fill-opacity="0"{extra}/>'
    return f'<!-- {comment} -->' + (f'<g>{r}</g>' if group else r) + '<!-- end -->'


def first(t):
    head = '<svg width="390" height="844" viewBox="0 0 390 844" role="img" class="{{shake}}" aria-label="Inside Mochi\'s house, first floor'
    a = t.index(head)
    body0 = t.index('>', a) + 1
    end = t.rindex('</svg>', 0, t.index('<div onPointerDown="{{look.down}}"', a))
    old = t[body0:end]
    i = old.index('<g clip-path="url(#winF)">')
    depth, j = 0, i
    for m in re.finditer(r'<g\b|</g>', old[i:]):
        depth += 1 if m.group(0) == '<g' else -1
        if depth == 0:
            j = i + m.end(); break
    view = old[i + len('<g clip-path="url(#winF)">'):j - len('</g>')]
    k = old.index('<rect x="90" y="246" width="56" height="262" rx="4" fill="#2E2752"/>')
    inside = old[k:old.index('<g class="{{doorClass}}">', k)]
    assert '{{lockerOpen}}' in inside
    # the inside in the picture's own locker green, a shade deeper than its door
    inside = inside.replace('fill="#2E2752"', 'fill="#525C47"').replace('stroke="#4D4380"', 'stroke="#68735C"')
    tints = old[old.index('<sc-if value="{{wRain}}" hint-placeholder-val="{{ false }}"><rect width="390" height="844"'):old.index('@@SHOP_F_GLOW@@')]
    assert '@@' not in tints

    sx, sy = UP_NEW[2] / UP_OLD[2], UP_NEW[3] / UP_OLD[3]
    tx, ty = UP_NEW[0] - UP_OLD[0] * sx, UP_NEW[1] - UP_OLD[1] * sy
    lx, ly, lw, lh = LOCKER
    ksx, ksy = lw / 56, lh / 262
    # the post above Mochi, tinted with the room at night and in bad weather
    post = (f'<g clip-path="url(#upPostClip)">{up_image()}'
            '<sc-if value="{{wRain}}" hint-placeholder-val="{{ false }}"><rect width="390" height="844" fill="#4E5E80" opacity="0.14"/></sc-if>'
            '<sc-if value="{{wStorm}}" hint-placeholder-val="{{ false }}"><rect width="390" height="844" fill="#262C4E" opacity="0.24"/></sc-if>'
            '<sc-if value="{{night}}" hint-placeholder-val="{{ false }}"><rect width="390" height="844" fill="#1A1545" opacity="0.3"/></sc-if></g>')
    assert t.count('@@UP_POST@@') == 1
    t = t.replace('@@UP_POST@@', post)
    new = f"""
      {up_image()}
      <!-- the window's view, live when the weather isn't sunny (the picture shows the sunny day) -->
      <sc-if value="{{{{wLive}}}}" hint-placeholder-val="{{{{ false }}}}">
        <clipPath id="winGlassF">{UP_GLASS}</clipPath><clipPath id="winBarsF">{UP_BARS}</clipPath>
        <!-- the painted view itself, re-lit for the weather (so it keeps the painting's texture),
             with the sun clouded over or turned to a moon, and rain falling past the glass -->
        <filter id="wxNightF" color-interpolation-filters="sRGB"><feColorMatrix values="0.05 0.10 0.02 0 0.05  0.06 0.12 0.02 0 0.07  0.10 0.20 0.04 0 0.19  0 0 0 1 0"/></filter>
        <filter id="wxRainF" color-interpolation-filters="sRGB"><feColorMatrix type="saturate" values="0.35"/><feComponentTransfer><feFuncR type="linear" slope="0.74" intercept="0.02"/><feFuncG type="linear" slope="0.78" intercept="0.03"/><feFuncB type="linear" slope="0.86" intercept="0.06"/></feComponentTransfer></filter>
        <filter id="wxStormF" color-interpolation-filters="sRGB"><feColorMatrix type="saturate" values="0.25"/><feComponentTransfer><feFuncR type="linear" slope="0.5" intercept="0.02"/><feFuncG type="linear" slope="0.54" intercept="0.03"/><feFuncB type="linear" slope="0.66" intercept="0.07"/></feComponentTransfer></filter>
        <filter id="wxSoftF" x="-50%" y="-50%" width="200%" height="200%"><feGaussianBlur stdDeviation="2.2"/></filter>
        <filter id="wxGlowF" x="-100%" y="-100%" width="300%" height="300%"><feGaussianBlur stdDeviation="3.5"/></filter>
        <g clip-path="url(#winGlassF)">
          <sc-if value="{{{{wNight}}}}" hint-placeholder-val="{{{{ false }}}}">
            <g filter="url(#wxNightF)">{up_image()}</g>
            <g fill="#FFF3D6"><circle class="tw" cx="236" cy="172" r="0.9"/><circle class="tw" cx="252" cy="166" r="0.7" style="animation-delay:-1s"/><circle class="tw" cx="244" cy="192" r="0.6" style="animation-delay:-2s"/><circle class="tw" cx="230" cy="221" r="0.6" style="animation-delay:-.5s"/><circle class="tw" cx="268" cy="196" r="0.7" style="animation-delay:-1.6s"/></g>
            <circle cx="280.6" cy="178.9" r="13" fill="#FFE9B0" opacity="0.35" filter="url(#wxGlowF)"/>
            <path d="M285.6,170.6a9,9 0 1 0 2.4,15.6a7.4,7.4 0 1 1 -2.4,-15.6z" fill="#FBEBC3"/>
          </sc-if>
          <sc-if value="{{{{wet}}}}" hint-placeholder-val="{{{{ false }}}}">
            <sc-if value="{{{{wRain}}}}" hint-placeholder-val="{{{{ false }}}}"><g filter="url(#wxRainF)">{up_image()}</g>
              <g filter="url(#wxSoftF)" fill="#C9CED3"><ellipse cx="276" cy="178" rx="17" ry="8"/><ellipse cx="286" cy="171" rx="10" ry="7"/><ellipse cx="266" cy="181" rx="9" ry="5"/></g></sc-if>
            <sc-if value="{{{{wStorm}}}}" hint-placeholder-val="{{{{ false }}}}"><g filter="url(#wxStormF)">{up_image()}</g>
              <g filter="url(#wxSoftF)" fill="#6E7584"><ellipse cx="276" cy="176" rx="22" ry="10"/><ellipse cx="240" cy="170" rx="18" ry="8"/><ellipse cx="258" cy="166" rx="14" ry="7"/></g></sc-if>
            <g class="wxRain" stroke="#E4ECF4" stroke-width="0.8" stroke-linecap="round" opacity="0.75">
              <path d="M226,150l-2,7M238,140l-2,7M251,152l-2,7M263,138l-2,7M276,149l-2,7M288,141l-2,7M232,175l-2,7M245,166l-2,7M258,178l-2,7M271,164l-2,7M284,176l-2,7M229,200l-2,7M242,192l-2,7M255,204l-2,7M268,190l-2,7M281,202l-2,7M235,226l-2,7M248,218l-2,7M261,230l-2,7M274,216l-2,7M287,228l-2,7M231,252l-2,7M244,244l-2,7M257,256l-2,7M270,242l-2,7M283,254l-2,7"/>
            </g>
          </sc-if>
        </g>
        <style>.wxRain{{animation:wxFall .55s linear infinite}}@keyframes wxFall{{from{{transform:translate(0,0)}}to{{transform:translate(-7px,26px)}}}}@media (prefers-reduced-motion:reduce){{.wxRain{{animation:none}}}}</style>
        <g clip-path="url(#winBarsF)">{up_image()}</g>
      </sc-if>
      <!-- warm halos to match the ground floor's lamp and bulb: the bedside lamp warms the wall and
           nightstand round it, and the egg light warms the floor -->
      <radialGradient id="upHalo" cx="50%" cy="50%" r="50%"><stop offset="0" stop-color="#FFD98C" stop-opacity="0.75"/><stop offset="0.45" stop-color="#FFC56E" stop-opacity="0.32"/><stop offset="1" stop-color="#FFB55A" stop-opacity="0"/></radialGradient>
      <g style="pointer-events:none">
        <ellipse cx="316" cy="450" rx="58" ry="52" fill="url(#upHalo)"/>
        <ellipse cx="318" cy="481" rx="34" ry="11" fill="url(#upHalo)" opacity="0.8"/>
        <ellipse cx="75" cy="704" rx="48" ry="40" fill="url(#upHalo)"/>
      </g>
      <!-- soft life in the picture's lights: the bedside lamp and the egg night light -->
      <g style="mix-blend-mode:screen;pointer-events:none">
        <!-- warm halos to match the ground floor's lamp, jar and bulb: the bedside lamp lights the
             wall and the nightstand round it, and the egg light glows on the floor -->
        <ellipse class="pulse" cx="315" cy="450" rx="20" ry="18" fill="url(#jarGlow)" opacity="0.7"/>
        <ellipse class="pulse" cx="75" cy="705" rx="26" ry="24" fill="url(#jarGlow)" opacity="0.6"/>
      </g>
      @@SHOP_F_WALL@@
      @@SHOP_F_SILL@@
      <!-- the name plate: Mochi's own name -->
      <text x="232.5" y="325.5" text-anchor="middle" font-family="Fredoka, sans-serif" font-weight="600" font-size="{{{{plateFont}}}}" fill="#423B54" transform="translate(232.5 325.5) scale(1.105) translate(-232.5 -325.5)">{{{{name}}}}</text>
      <!-- the locker: inside (the guarded apps, once it's unlocked), then the picture's own door -->
      <g transform="matrix({ksx:.4f} 0 0 {ksy:.4f} {lx - 90 * ksx:.2f} {ly - 246 * ksy:.2f})">{inside}</g>
      <g class="{{{{doorClass}}}}" style="transform-box:view-box;transform-origin:{lx}px 400px">
        <image href="locker_door.png" x="{DOOR[0]}" y="{DOOR[1]}" width="{DOOR[2]}" height="{DOOR[3]}" preserveAspectRatio="none"/>
        <g class="{{{{shackleClass}}}}"><image href="shackle.png" x="{SHACKLE[0]}" y="{SHACKLE[1]}" width="{SHACKLE[2]}" height="{SHACKLE[3]}" preserveAspectRatio="none"/></g>
      </g>
      {marker('app locker', 78.6, 254.6, 67.5, 295)}
      {marker('bed: weekly dream', 141, 366, 200, 284)}
      {marker('wardrobe on the right wall', 338, 150, 52, 512)}
      {marker('stairs down', 0, 236, 46, 426)}
      @@SHOP_F_MID@@
      @@SHOP_F_BED@@
      @@SHOP_F_FRONT@@
      {tints}@@SHOP_F_GLOW@@
    """
    t = t[:body0] + new + t[end:]
    for label, clip in UP_HOT.items():
        pat = re.compile(r'(aria-label="' + re.escape(label) + r'" data-clip=")[^"]*(")')
        assert len(pat.findall(t)) == 1, label
        t = pat.sub(lambda m: m.group(1) + clip + m.group(2), t, count=1)
    return t
