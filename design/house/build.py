"""Builds the house pages for the design canvas (.dc.html) from Room.tpl and the generators."""
import os
import shutil
from geo import *
from parts import *
from furn import desk
import cozy
import plate
import items
import re

def rail_mask(svg):
    svg = re.sub(r'(fill|stroke)="(?!none)[^"]*"', r'\1="#FFFFFF"', svg)
    return re.sub(r'\s(opacity|stroke-opacity|fill-opacity)="[^"]*"', '', svg)


HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.environ.get('HOUSE_OUT', os.path.join(HERE, 'out')) + '/'


def read(name):
    return open(os.path.join(HERE, name)).read()


def page(init_floor='g', init_sheet=None, init_tab='house', title='Blob · Home', sheet=True, script=True):
    t = read('Room.tpl')
    t = plate.ground(t)   # the ground floor is the painted picture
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
        '@@STAIRS_UP@@': up_m,
        # the railing has its own layer above Mochi (see Room.tpl); the mask is its silhouette, so the
        # weather and night tints fall on it exactly as on the room under it
        '@@STAIR_RAIL@@': plate.rail(),
        '@@STAIR_RAIL_MASK@@': plate.rail_mask(),
        '@@MARKS@@': marks(),
        '@@SHOP_G_WALL@@': items.layer('g_wall'),
        '@@SHOP_G_DESK@@': items.layer('g_desk'),
        '@@SHOP_G_FRIDGE@@': items.layer('g_fridge'),
        '@@SHOP_G_FRONT@@': items.layer('g_front'),
        '@@SHOP_G_GLOW@@': items.glows('g') + items.fresh('g'),
        '@@SHOP_F_WALL@@': items.layer('f_wall'),
        '@@SHOP_F_SILL@@': items.layer('f_sill'),
        '@@SHOP_F_MID@@': items.layer('f_mid'),
        '@@SHOP_F_BED@@': items.layer('f_bed'),
        '@@SHOP_F_FRONT@@': items.layer('f_front'),
        '@@SHOP_F_GLOW@@': items.glows('f') + items.fresh('f'),
        '@@FRIDGE@@': fridge(),
        '@@DESK@@': desk(),
        '@@WARDROBE@@': wardrobe(),
        '@@STAIRS_DOWN@@': stairs_down(),
        '@@SHEET@@': read('sheet.tpl').replace('@@SHEET_HINT@@', 'true' if init_sheet else 'false') if sheet else '',
        '@@SCRIPT@@': read('script.tpl').replace('@@INIT_FLOOR@@', init_floor).replace('@@INIT_SHEET@@', f"'{init_sheet}'" if init_sheet else 'null').replace('@@INIT_TAB@@', init_tab) if script else '',
    }
    # the two floor() copies need distinct clip ids
    # only the first floor is still drawn: the ground floor is the picture
    assert t.count('@@FLOOR@@') == 1
    t = t.replace('@@FLOOR@@', floor().replace('floorClip', 'floorClipF'))
    # the cozy palette: the room itself is drawn warm; Mochi, the piggy bank, the top bar and the
    # shop's own items keep their colours
    t = cozy.warm_except(t, [('<!-- Mochi: follows you', '<!-- the stair railing'),
                             ('<g transform="translate(17 3.4)">', 'fill="url(#gold)" stroke="#C98A12"/></g>'),
                             ('<!-- top bar', '@@SHEET@@')])
    rep['@@WP_G@@'] = cozy.wallpaper('wpG', '#EFE3D3', '#D9B97A')
    rep['@@WP_B@@'] = cozy.wallpaper('wpB', '#F1E4D4', '#D9B97A')
    for k, v in rep.items():
        if k not in t:
            assert k in plate.DROPPED, k
            continue
        if not k.startswith(('@@SHOP_', '@@SHEET', '@@SCRIPT', '@@TITLE', '@@WP_')):
            v = cozy.warm(v)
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
        shutil.copy(os.path.join(HERE, 'ground.webp'), OUT + 'ground.webp')
        shutil.copy(os.path.join(HERE, 'wall_mask.png'), OUT + 'wall_mask.png')
        print(fname)
