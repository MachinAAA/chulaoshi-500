# -*- coding: utf-8 -*-
import json, io, os, re
HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, 'bank')
D = '@@'
raw = json.load(open(os.path.join(HERE, 'extracted', 'raw_net.json'), encoding='utf-8'))
lines = []
for x in raw:
    stem = x['stem'].strip()
    stem = stem.replace('（  ）', '( )').replace('（ ）', '( )').replace('（）', '( )').replace('（   ）', '( )')
    if x['type'] == 'Q':
        ans = re.sub(r'\s*\n\s*', ' ', x['answer'].strip())
        lines.append(D.join(['Q', stem, ans, x['src']]))
    else:
        opts = [o.strip().rstrip('。') if o.strip().endswith('。') and len(o.strip()) > 6 else o.strip() for o in x['options']]
        lines.append(D.join([x['type'], stem] + opts + [x['answer'], '', x['src']]))
print('raw net lines', len(lines))
extra = io.open(os.path.join(OUT, 'net_extra.tsv'), encoding='utf-8').read().lstrip('\ufeff').strip().splitlines()
extra = [l.lstrip('\ufeff') for l in extra if l.strip()]
print('extra lines', len(extra))
all_lines = lines + extra
io.open(os.path.join(OUT, 'net.tsv'), 'w', encoding='utf-8').write('\n'.join(all_lines) + '\n')
from collections import Counter
c = Counter(l.split(D)[0] for l in all_lines)
print('net total', len(all_lines), c)
