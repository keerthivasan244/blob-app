"""The house's cozy palette: warm cream walls, honey wood, sage fabrics and soft golden light.

warm() recolours the room's own drawing (walls, trim, furniture, fabrics) from the old lavender
palette to the cozy one. It is not applied to Mochi, the piggy bank, the top bar or the shop's
items, which keep their own colours.
"""
import re

MAP = {
    # lavender whites and trims -> creams
    'FBF9FF': 'F7EFE4', 'FBF8FF': 'F7EFE4', 'F4EEFF': 'F7EFE4', 'F3EEFF': 'F7EFE4', 'F2EEFB': 'F7EFE4', 'F1ECFD': 'F7EFE4',
    'EDE6FC': 'EEE2D2', 'ECE4FF': 'EEE2D2', 'E9E6FF': 'EEE2D2', 'E7E0FA': 'EEE2D2', 'E6DEFA': 'EEE2D2', 'E6DFFB': 'EEE2D2',
    'E5DCFA': 'EEE2D2', 'E4DCF6': 'EEE2D2', 'E2D9F7': 'EEE2D2', 'E2D6FA': 'E6D8C5', 'EEE8FF': 'EFE5D6',
    'DED4FF': 'E2D2BD', 'DCD2F7': 'E2D2BD', 'DCD2F2': 'E2D2BD', 'D9CCF7': 'DECBB4', 'D8CDF3': 'E2D2BD', 'D6CBEF': 'E2D2BD',
    'D3C6FB': 'E2D2BD', 'E5DDF7': 'E8DAC6', 'F7F4FF': 'FBF6EE', 'F3E6FF': 'F4EADB', 'E4D2FA': 'E4D3BC',
    'CFC3EE': 'D5C2A8', 'C9B8F2': 'D5C2A8', 'C3B6F3': 'C9B48F', 'C9A6E8': 'CDB497', 'B9ABF7': 'CDB79A', 'E2F6EC': 'F3D9B8',
    # purple inks -> warm browns
    '3B2A6B': '4A3324', '2A1F5C': '3A2618', '5E5A80': '6B5A4C',
    # purple furniture (the chair, the stair rail's knobs) -> sage
    '5B4BD6': '6F7E55', '4A3BB8': '5E6B47', '6A57DE': '76855B', '7A68E8': '8A9A6B', '8E7CF0': '9DAC7E', 'A797F5': 'B3C097',
    '4D4380': '55603F', '4535B8': '5E6B47', '2E2752': '3B4331', '4E4A70': '5F6B48',
    # the stairwell and the way down: dusky blue-grey, as in the evening light
    '6E5BC9': '5A5D74', 'A897F0': '8C8EA3', '8E7CE0': '7E8096', '4A3C86': '4A4A5E',
    # the locker's blue metal -> sage-grey
    '5D6FA6': '66705A', '6F81B8': '7A856A', '7E92C9': '8C977A', '8FA3D6': '8E9A78', '97AADB': '97A383', 'B9C8EE': 'B4BF9E',
    'B9C3E2': 'C4CBB3', 'D4DEF7': 'DCE0CE',
    # curtains: both floors in sage linen
    'F27AA0': '7F8F5E', 'FFA9C2': 'A3B283', 'F58DAE': '8C9C6A', 'FFB8CC': 'AEBC8E', 'E2648C': '6B7A4E',
    '7FBFA0': '7F8F5E', 'A8DDC2': 'A3B283', '8FCBAE': '8C9C6A', 'B8E6CF': 'AEBC8E',
    # the fridge: warm wood, like the cabinets
    'A9DCC6': 'D49A63', 'C9EEDD': 'E8B582',
    # quilt and rugs: sage and cream
    'FFB596': 'C3CCA2', 'FFC6AA': 'D1D9B4', 'FFA07C': '9AA978', 'F48A64': '86955F', 'FFC2A4': 'C3CCA2', 'FF9F7A': '9AA978',
    'FFEDE4': 'F5ECDD', 'FFD4C2': 'E6D7C0', 'F2B9A4': 'B4C09A',
}
_RX = re.compile('#(' + '|'.join(MAP) + ')', re.I)


def warm(s):
    return _RX.sub(lambda m: '#' + MAP[m.group(1).upper()], s)


def warm_except(s, keep):
    """warm() everywhere but inside the (start, end) marker pairs in keep."""
    out, pos = [], 0
    spans = []
    for a, b in keep:
        i = s.find(a)
        while i != -1:
            j = s.index(b, i) + len(b)
            spans.append((i, j))
            i = s.find(a, j)
    for i, j in sorted(spans):
        out.append(warm(s[pos:i])); out.append(s[i:j]); pos = j
    out.append(warm(s[pos:]))
    return ''.join(out)


# warm cream wallpaper with faint gold sparkles (four-point stars), sparse like a painted wall
STAR = 'l{a:.1f} {b:.1f} {b:.1f} {a:.1f}-{b:.1f} {a:.1f}-{a:.1f} {b:.1f}-{a:.1f}-{b:.1f}-{b:.1f}-{a:.1f} {b:.1f}-{a:.1f}z'


def star(x, y, r, fill, op):
    a, b = r * 0.28, r * 0.72
    return (f'<path d="M{x} {y - r}l{a:.1f} {b:.1f} {b:.1f} {a:.1f}-{b:.1f} {a:.1f}-{a:.1f} {b:.1f}'
            f'-{a:.1f}-{b:.1f}-{b:.1f}-{a:.1f} {b:.1f}-{a:.1f}z" fill="{fill}" opacity="{op}"/>')


def wallpaper(pid, base, speck):
    return (f'<pattern id="{pid}" width="96" height="96" patternUnits="userSpaceOnUse"><rect width="96" height="96" fill="{base}"/>'
            + star(20, 22, 7, speck, 0.55) + star(70, 58, 5, speck, 0.45) + star(38, 80, 3.5, speck, 0.4)
            + f'<circle cx="84" cy="14" r="1.3" fill="{speck}" opacity="0.5"/><circle cx="8" cy="62" r="1.1" fill="{speck}" opacity="0.45"/></pattern>')
