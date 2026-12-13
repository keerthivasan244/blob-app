import re
"""Builds the house pages for the design canvas (.dc.html) from Room.tpl and the generators."""
import os
from geo import *
from parts import *

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.environ.get('HOUSE_OUT', os.path.join(HERE, 'out')) + '/'


def read(name):
    return open(os.path.join(HERE, name)).read()


def page(init_floor='g', init_sheet=None, init_tab='house', title='Blob · Home', sheet=True, script=True):
    t = read('Room.tpl')
    up_m, well = stairs_up()
    g = init_floor == 'g'
    rep = {
        '@@TITLE@@': title,
        '@@GROUND_DEFAULT@@': 'true' if g else 'false',
        '@@UP_DEFAULT@@': 'false' if g else 'true',
        '@@WALLS_SUN@@': walls('wpSun'),
        '@@WALLS_G@@': walls('wpG'),
        '@@WALLS_B@@': walls('wpB'),
        '@@CROWN@@': crown(),
        '@@WAINSCOT@@': wainscot(),
        '@@BASEBOARD@@': baseboard(),
        '@@SHADE@@': shade_sides(),
        '@@STAIRWELL@@': well,
        '@@STAIRS_UP@@': up_m + '\n<g id="stairRail">' + stairs_front() + '</g>',
        # the copy drawn over Mochi on the stairs (the one in the room is hidden meanwhile, so the
        # railing never looks bolder or brighter while he climbs)
        '@@STAIR_FRONT@@': stairs_front(),
        '@@MARKS@@': marks(),
        '@@FRIDGE@@': fridge(),
        '@@WARDROBE@@': wardrobe(),
        '@@STAIRS_DOWN@@': stairs_down(),
        '@@SHEET@@': read('sheet.tpl').replace('@@SHEET_HINT@@', 'true' if init_sheet else 'false') if sheet else '',
        '@@SCRIPT@@': read('script.tpl').replace('@@INIT_FLOOR@@', init_floor).replace('@@INIT_SHEET@@', f"'{init_sheet}'" if init_sheet else 'null').replace('@@INIT_TAB@@', init_tab) if script else '',
    }
    # the two floor() copies need distinct clip ids
    parts_ = t.split('@@FLOOR@@')
    assert len(parts_) == 3
    t = parts_[0] + floor().replace('floorClip', 'floorClipG') + parts_[1] + floor().replace('floorClip', 'floorClipF') + parts_[2]
    for k, v in rep.items():
        assert k in t, k
        t = t.replace(k, v)
    assert '@@' not in t
    return t


if __name__ == '__main__':
    os.makedirs(OUT, exist_ok=True)
    for title, fl, sh, tab, fname in [
        ('Blob · Home, ground floor', 'g', None, 'house', 'Room.dc.html'),
        ('Blob · Home, first floor', 'f', None, 'house', 'RoomUp.dc.html'),
        ('Blob · Shop', 'g', 'shop', 'mochi', 'Shop.dc.html'),
    ]:
        open(OUT + fname, 'w').write(page(fl, sh, tab, title))
        print(fname)
