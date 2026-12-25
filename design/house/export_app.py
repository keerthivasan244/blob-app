"""Turns the house design into the app's asset: app/src/main/assets/house/index.html.

The design page uses the canvas's template language (sc-if, sc-for, {{holes}}). Here every
piece is rendered once as plain HTML/SVG and marked with data attributes, which house.js
updates in place from the app's data. Updating in place keeps the CSS animations running.
"""
import os
import re
import shutil
import build

HERE = os.path.dirname(os.path.abspath(__file__))
APP = os.path.normpath(os.path.join(HERE, '..', '..', 'app', 'src', 'main'))
DEST = os.path.join(APP, 'assets', 'house')

PHONES = ('<path d="M28 100Q28 30 100 30Q172 30 172 100" stroke="#5B4BD6" stroke-width="9" fill="none" stroke-linecap="round"/>'
          '<rect x="12" y="84" width="24" height="40" rx="11" fill="#F06FA8"/><rect x="164" y="84" width="24" height="40" rx="11" fill="#F06FA8"/>')
CROWN = ('<path d="M70 46L74 14L88 30L100 8L112 30L126 14L130 46Z" fill="url(#gold)" stroke="#C98A12" stroke-width="3" stroke-linejoin="round"/>'
         '<circle cx="100" cy="30" r="4" fill="#F06FA8"/>')
# The real guarded apps sit on the locker's shelves, seen only once it is unlocked.
SLOTS = [(100, 294), (124, 294), (100, 374), (124, 374), (100, 456), (124, 456)]


def locker_apps():
    out = []
    for i, (x, y) in enumerate(SLOTS):
        out.append(f'<sc-if value="{{{{apps.{i}}}}}"><rect x="{x - 1}" y="{y - 1}" width="22" height="22" rx="6" fill="#FFFFFF" opacity="0.12"/>'
                   f'<image data-b-href="apps.{i}.icon" x="{x}" y="{y}" width="20" height="20" preserveAspectRatio="xMidYMid meet"/></sc-if>')
    return ''.join(out)


def source():
    t = build.page('g', sheet=False, script=False)
    helmet = t[t.index('<helmet>') + 8:t.index('</helmet>')]
    body = t[t.index('</helmet>') + 9:t.index('</x-dc>')]
    helmet = re.sub(r'<link[^>]*fonts.googleapis[^>]*>', '', helmet)

    # app-only changes to the design
    a = body.index('<sc-if value="{{lockerOpen}}"')
    b = body.index('</sc-if>', a) + len('</sc-if>')
    body = body[:a] + '<sc-if value="{{lockerOpen}}">' + locker_apps() + '</sc-if>' + body[b:]
    flowers_end = '<!--/flowers--></sc-if>'
    assert body.count(flowers_end) == 2
    body = body.replace(flowers_end, flowers_end + f'<sc-if value="{{{{hatPhones}}}}">{PHONES}</sc-if><sc-if value="{{{{hatCrown}}}}">{CROWN}</sc-if>')
    # the top bar reads the real level and XP; the coin button opens the shop
    hud = [
        ('font-size:17px;position:relative">3<svg', 'font-size:17px;position:relative"><span data-text="level"></span><svg'),
        ('>86 XP to level 4<', '><span data-text="xpText"></span><'),
        ('aria-label="Level 3, 86 XP to level 4"', 'aria-label="{{levelLabel}}"'),
        ('<span style="position:absolute;left:0;top:0;bottom:0;width:45px;', '<span data-wpx="xpBar" style="position:absolute;left:0;top:0;bottom:0;width:45px;'),
    ]
    for x, y in hud:
        assert x in body, x
        body = body.replace(x, y)
    return helmet, body


def expand_for(body):
    def rep(m):
        lst, var, n, inner = m.group(1), m.group(2), int(m.group(3)), m.group(4)
        return ''.join(f'<sc-if value="{{{{{lst}.{i}}}}}">' + inner.replace('{{' + var + '.', '{{' + f'{lst}.{i}.') + '</sc-if>' for i in range(n))
    return re.sub(r'<sc-for list="\{\{([\w.]+)\}\}" as="(\w+)" hint-placeholder-count="(\d+)">(.*?)</sc-for>', rep, body, flags=re.S)


TAG = re.compile(r'<(/?)([a-zA-Z][\w-]*)((?:[^>"\']|"[^"]*"|\'[^\']*\')*)>')


def convert(body):
    body = expand_for(body)
    assert 'sc-for' not in body
    out, pos, in_svg, ifs = [], 0, 0, []
    for m in TAG.finditer(body):
        chunk = body[pos:m.start()]
        if in_svg:
            # text inside a drawing must stay SVG: an HTML span there would end the drawing
            chunk = re.sub(r'\{\{([\w.]+)\}\}', r'<tspan data-text="\1"></tspan>', chunk)
        out.append(chunk)
        pos = m.end()
        close, name, attrs = m.group(1), m.group(2), m.group(3)
        self_close = attrs.rstrip().endswith('/')
        if name == 'sc-if':
            if close:
                out.append(ifs.pop())
            else:
                expr = re.search(r'value="\{\{\s*([\w.]+)\s*\}\}"', attrs).group(1)
                if in_svg:
                    out.append(f'<g data-if="{expr}">'); ifs.append('</g>')
                else:
                    out.append(f'<div data-if="{expr}" style="display:contents">'); ifs.append('</div>')
            continue
        if name == 'svg':
            if close:
                in_svg -= 1
            elif not self_close:
                in_svg += 1
        if not close:
            def attr(a):
                k, v = a.group(1), a.group(2)
                if k == 'onClick':
                    return f' data-tap="{v}"'
                if k.startswith('onPointer'):
                    role = 'look' if v.startswith('look.') else 'rub'
                    return f' data-{role}="1"' if k == 'onPointerDown' else ''
                return f' data-b-{k}="{v}"'
            attrs = re.sub(r'\s([\w:-]+)="\{\{([\w.]+)\}\}"', attr, attrs)
            attrs = re.sub(r'\shint-placeholder-[\w-]+="[^"]*"', '', attrs)
            # data-look/data-rub can appear more than once after the rewrite
            attrs = re.sub(r'(\sdata-(look|rub)="1")(?=.*\sdata-\2="1")', '', attrs)
        out.append(f'<{close}{name}{attrs}>')
    out.append(body[pos:])
    html = ''.join(out)
    html = re.sub(r'\{\{([\w.]+)\}\}', r'<span data-text="\1"></span>', html)
    assert '{{' not in html and not ifs
    return html


FONTS = [('Fredoka', 600, 'fredoka_semibold.ttf'), ('Fredoka', 700, 'fredoka_bold.ttf'),
         ('Nunito', 600, 'nunito_semibold.ttf'), ('Nunito', 700, 'nunito_bold.ttf'), ('Nunito', 800, 'nunito_extrabold.ttf')]


def main():
    helmet, body = source()
    html_body = convert(body)
    # the top bar lives outside the scaled stage, so the app can keep it clear of the status bar
    a = html_body.index('<!-- top bar')
    b = html_body.rindex('</div>')
    hud = html_body[a:b]
    html_body = html_body[:a] + html_body[b:]
    faces = ''.join(f"@font-face{{font-family:'{f}';font-weight:{w};src:url(fonts/{n})}}" for f, w, n in FONTS)
    page = f'''<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no">
<style>{faces}
html,body{{margin:0;height:100%;overflow:hidden;-webkit-tap-highlight-color:transparent;user-select:none;-webkit-user-select:none;touch-action:none}}
html{{background:#3A2B22}}
html.wide{{background:radial-gradient(120% 70% at 50% 35%,#6E4E38,#2C1F18 70%)}}
#stage{{position:absolute;left:0;top:0;width:390px;height:844px;transform-origin:0 0;overflow:hidden}}
html.wide #stage{{box-shadow:0 0 0 1px rgba(255,255,255,0.08),0 20px 60px rgba(0,0,0,0.35)}}
#hud{{position:absolute;left:0;top:0;width:390px;height:100px;pointer-events:none}}
#hud > *{{pointer-events:auto}}
</style>
{helmet}
<style>.hot,.hot:hover,.hot:active,.hot:focus,.hot:focus-visible{{background:transparent!important;box-shadow:none!important;outline:none!important;-webkit-appearance:none;appearance:none;-webkit-tap-highlight-color:transparent!important;-webkit-touch-callout:none;filter:none!important}}.gear{{transition:transform .12s ease}}.gear:active{{transform:scale(0.92)}}</style>
</head>
<body>
<div id="stage">
{html_body}
</div>
<div id="hud">
{hud}
</div>
<script src="house.js"></script>
</body>
</html>
'''
    os.makedirs(os.path.join(DEST, 'fonts'), exist_ok=True)
    open(os.path.join(DEST, 'index.html'), 'w').write(page)
    shutil.copy(os.path.join(HERE, 'house.js'), os.path.join(DEST, 'house.js'))
    shutil.copy(os.path.join(HERE, 'ground.webp'), os.path.join(DEST, 'ground.webp'))
    for n in ('wall_mask.png', 'upstairs.webp', 'locker_door.png', 'shackle.png'):
        shutil.copy(os.path.join(HERE, n), os.path.join(DEST, n))
    for _, _, n in FONTS:
        shutil.copy(os.path.join(APP, 'res', 'font', n), os.path.join(DEST, 'fonts', n))
    print('wrote', os.path.relpath(os.path.join(DEST, 'index.html'), HERE), len(page))


if __name__ == '__main__':
    main()
