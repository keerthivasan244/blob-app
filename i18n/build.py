"""Builds the app's translation tables (app/src/main/assets/i18n/<code>.json) from the files here.

en.txt lists every text the app shows, one per line: an id, a tab, the English text.
Each <code>.txt has the same ids with that language's text. {0}, {1}… are the parts that change
(numbers, names). A translation may leave one out (an English plural "s", say) but never adds one.
\\n stands for a line break. Run: python3 i18n/build.py
"""
import json, os, re, sys

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, '..', 'app', 'src', 'main', 'assets', 'i18n')
HOLE = re.compile(r'\{\d+\}')


def read(path):
    out = {}
    for n, line in enumerate(open(path, encoding='utf-8'), 1):
        line = line.rstrip('\n')
        if not line.strip():
            continue
        if '\t' not in line:
            sys.exit(f'{path}:{n}: no tab')
        i, text = line.split('\t', 1)
        if i in out:
            sys.exit(f'{path}:{n}: id {i} twice')
        out[i] = text.replace('\\n', '\n')
    return out


def main():
    en = read(os.path.join(HERE, 'en.txt'))
    os.makedirs(OUT, exist_ok=True)
    bad = False
    for name in sorted(os.listdir(HERE)):
        if not name.endswith('.txt') or name == 'en.txt':
            continue
        code = name[:-4]
        tr = read(os.path.join(HERE, name))
        table = {}
        for i, text in tr.items():
            if i not in en:
                print(f'{code}: unknown id {i}'); bad = True; continue
            extra = set(HOLE.findall(text)) - set(HOLE.findall(en[i]))
            if extra:
                print(f'{code} {i}: adds {extra}'); bad = True; continue
            table[en[i]] = text
        missing = [i for i in en if i not in tr]
        if missing:
            print(f'{code}: {len(missing)} missing: {" ".join(missing[:30])}')
        with open(os.path.join(OUT, code + '.json'), 'w', encoding='utf-8') as f:
            json.dump(table, f, ensure_ascii=False, separators=(',', ':'), sort_keys=True)
        print(f'{code}: {len(table)} texts')
    if bad:
        sys.exit(1)


main()
