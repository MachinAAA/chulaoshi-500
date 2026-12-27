# -*- coding: utf-8 -*-
"""合并 5 科 TSV -> questions.json，并做完整校验"""
import io, os, json, sys

HERE = os.path.dirname(os.path.abspath(__file__))
BANK = os.path.join(HERE, 'bank')
ROOT = os.path.dirname(HERE)
OUT = os.path.join(ROOT, 'android', 'app', 'src', 'main', 'assets', 'questions.json')
D = '@@'

SUBJECTS = [
    ('db', '数据库', 'db.tsv', '关系模型 · SQL · 范式 · 事务'),
    ('ds', '数据结构与算法', 'ds.tsv', '线性表 · 树 · 图 · 查找 · 排序'),
    ('iot', '物联网', 'iot.tsv', '感知层 · 网络层 · 应用层 · RFID'),
    ('la', '线代', 'la.tsv', '行列式 · 矩阵 · 方程组 · 特征值'),
    ('net', '计算机网络', 'net.tsv', '物理层 → 应用层 · 网络安全'),
]
# v1.3 追加题库（按题型追加在原题库之后，题号顺延）
EXTRAS = {'iot': ['iot_new.tsv'], 'net': ['net_new.tsv']}


def parse_file(path):
    txt = io.open(path, encoding='utf-8').read().lstrip('\ufeff')
    items = []
    for ln, line in enumerate(txt.splitlines(), 1):
        line = line.strip('\n').strip()
        if not line:
            continue
        f = line.split(D)
        ty = f[0].strip('\ufeff')
        if ty == 'Q':
            if len(f) != 4:
                raise SystemExit('Q line %d malformed (%d fields): %s' % (ln, len(f), line[:60]))
            items.append(dict(type='short', stem=f[1], options=[], answer=[], analysis='', src=f[3],
                              answerText=f[2].replace('\\n', '\n')))
        elif ty in ('S', 'M'):
            if len(f) < 7:
                raise SystemExit('line %d too short: %s' % (ln, line[:60]))
            src = f[-1]
            ans = f[-3]
            ana = f[-2]
            stem = f[1]
            opts = [o for o in f[2:-3] if o.strip() != '']
            if len(opts) < 2:
                raise SystemExit('too few options line %d: %s' % (ln, line[:60]))
            idx = []
            for c in ans:
                k = 'ABCDE'.index(c)
                if k >= len(opts):
                    raise SystemExit('answer out of range line %d: %s' % (ln, ans))
                idx.append(k)
            if not idx:
                raise SystemExit('empty answer line %d' % ln)
            if ty == 'S' and len(idx) != 1:
                raise SystemExit('single with %d answers line %d' % (len(idx), ln))
            if ty == 'M' and len(idx) < 2:
                print('WARN multi with one answer line %d: %s' % (ln, stem[:30]))
            items.append(dict(type='single' if ty == 'S' else 'multi', stem=stem, options=opts,
                              answer=sorted(idx), analysis=ana, src=src))
        else:
            raise SystemExit('bad type line %d: %r' % (ln, ty))
    return items


data = {'version': 1, 'subjects': []}
ok = True
for sid, name, fn, desc in SUBJECTS:
    items = parse_file(os.path.join(BANK, fn))
    for ex in EXTRAS.get(sid, []):
        items += parse_file(os.path.join(BANK, ex))
    qs = []
    # 逐选项解析（optnotes/<sid>.txt + <sid>_new.txt，每题一行：id@@选项A说明@@选项B说明…）
    notes_map = {}
    for nfn in [sid + '.txt', sid + '_new.txt']:
        notes_path = os.path.join(BANK, 'optnotes', nfn)
        if not os.path.exists(notes_path):
            continue
        for ln, line in enumerate(io.open(notes_path, encoding='utf-8'), 1):
            line = line.rstrip('\n').lstrip('\ufeff').strip()
            if not line:
                continue
            f = line.split(D)
            notes_map[f[0]] = f[1:]
    for i, it in enumerate(items, 1):
        q = {'id': '%s-%03d' % (sid, i)}
        q.update(it)
        if q['type'] == 'short':
            q['optionNotes'] = []
        else:
            notes = notes_map.get(q['id'])
            if notes is None:
                raise SystemExit('missing optionNotes for %s' % q['id'])
            if len(notes) != len(q['options']):
                raise SystemExit('optionNotes count mismatch %s: %d notes vs %d options' % (q['id'], len(notes), len(q['options'])))
            q['optionNotes'] = notes
        qs.append(q)
    n_s = sum(1 for q in qs if q['type'] == 'single')
    n_m = sum(1 for q in qs if q['type'] == 'multi')
    n_q = sum(1 for q in qs if q['type'] == 'short')
    print('%-4s %-8s total=%3d single=%3d multi=%2d short=%2d' % (sid, name, len(qs), n_s, n_m, n_q))
    if n_s < 25 or n_m < 7:
        print('  !! subject cannot draw 25 single + 7 multi'); ok = False
    data['subjects'].append({'id': sid, 'name': name, 'desc': desc, 'questions': qs})

os.makedirs(os.path.dirname(OUT), exist_ok=True)
with io.open(OUT, 'w', encoding='utf-8') as w:
    json.dump(data, w, ensure_ascii=False)
print('written', OUT, os.path.getsize(OUT), 'bytes')
print('ALL OK' if ok else 'CHECK FAILED')
