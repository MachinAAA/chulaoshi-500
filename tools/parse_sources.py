# -*- coding: utf-8 -*-
"""把原始 txt 题库解析成中间 JSON，供后续人工改写/补全。"""
import io, re, json, os, sys

BASE = r'C:\Users\Machin\Desktop\期末复习资料'
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'extracted')


def rd(p):
    return io.open(os.path.join(BASE, p), encoding='utf-8', errors='replace').read()


def parse_iot():
    items = []
    for i in range(1, 5):
        t = rd('物联网/%d.txt' % i)
        # split into question blocks by top-level "N. (type"
        blocks = re.split(r'\n(?=\d+\.\s*\((?:单选题|填空题|判断题|多选题))', '\n' + t)
        for b in blocks:
            b = b.strip()
            m = re.match(r'^(\d+)\.\s*\((单选题|填空题|判断题|多选题)[^)]*\)\s*(.*)$', b, flags=re.S)
            if not m:
                continue
            num, typ, rest = m.group(1), m.group(2), m.group(3)
            lines = [l.strip() for l in rest.splitlines()]
            stem = lines[0].strip()
            if typ == '单选题':
                opts = [re.sub(r'^[A-D]\.\s*', '', l) for l in lines[1:5]]
                am = re.search(r'正确答案:([A-D])', rest)
                items.append(dict(src='物联网/%d.txt' % i, num=int(num), type='S', stem=stem, options=opts,
                                  answer=am.group(1) if am else '?', analysis=''))
            elif typ == '判断题':
                am = re.search(r'正确答案:(对|错)', rest)
                items.append(dict(src='物联网/%d.txt' % i, num=int(num), type='S', stem=stem, options=['正确', '错误'],
                                  answer='A' if (am and am.group(1) == '对') else 'B', analysis='', judge=True))
            elif typ == '填空题':
                am = re.search(r'正确答案[：:]\s*\n\(1\)\s*(.+)', b)
                ans = am.group(1).strip() if am else '?'
                ans = re.sub(r'\(.*?\)|（.*?）', '', ans).strip()
                items.append(dict(src='物联网/%d.txt' % i, num=int(num), type='F', stem=stem, options=[],
                                  answer=ans, analysis=''))
            elif typ == '多选题':
                opts = [re.sub(r'^[A-D]\.\s*', '', l) for l in lines[1:5]]
                am = re.search(r'正确答案:([A-D]+)', rest)
                items.append(dict(src='物联网/%d.txt' % i, num=int(num), type='M', stem=stem, options=opts,
                                  answer=am.group(1) if am else '?', analysis=''))
    return items


def parse_db2():
    t = rd('数据库/2.txt')
    L = [l.strip() for l in t.splitlines() if l.strip()]
    blocks, cur = [], []
    for l in L:
        if l == '修订答案':
            blocks.append(cur); cur = []; continue
        if l in ('删除', 'AI 参考') or l.startswith('deepseek'):
            continue
        cur.append(l)
    out = []
    for b in blocks:
        stem = b[0]
        if '____' in stem:
            out.append(dict(src='数据库/2.txt', type='F', stem=stem, options=[], answer=b[1],
                            analysis=b[2] if len(b) > 2 else ''))
        elif len(b) >= 6 and re.search(r'\(\s*\)\s*(。)?\(\d\.\d\)$', stem):
            out.append(dict(src='数据库/2.txt', type='S', stem=re.sub(r'\(\d(\.\d)?\)$', '', stem).strip(),
                            options=b[1:5], answer=b[5], analysis=b[6] if len(b) > 6 else ''))
        elif len(b) >= 6 and stem.endswith(')(2.0)'):
            out.append(dict(src='数据库/2.txt', type='S', stem=re.sub(r'\(\d(\.\d)?\)$', '', stem).strip(),
                            options=b[1:5], answer=b[5], analysis=b[6] if len(b) > 6 else ''))
        else:
            out.append(dict(src='数据库/2.txt', type='Q', stem=re.sub(r'\(\d(\.\d)?\)$', '', stem).strip(),
                            options=[], answer='\n'.join(b[1:]), analysis=''))
    return out


def parse_net():
    out = []
    for f in ('计算机网络/1.txt', '计算机网络/4.txt'):
        t = rd(f)
        blocks = re.split(r'\n(?=\d+\.\s*\((?:单选题|多选题|判断题|简答题)\))', '\n' + t)
        for b in blocks:
            b = b.strip()
            m = re.match(r'^(\d+)\.\s*\((单选题|多选题|判断题|简答题)\)\s*(.*)$', b, flags=re.S)
            if not m:
                continue
            num, typ, rest = int(m.group(1)), m.group(2), m.group(3)
            lines = [l.strip() for l in rest.splitlines() if l.strip()]
            if typ in ('单选题', '多选题'):
                stem = lines[0]
                opts = []
                for l in lines[1:]:
                    mm = re.match(r'^([A-E])\.\s*(.*)$', l)
                    if mm:
                        opts.append(mm.group(2).strip())
                    if len(opts) == 4 and typ == '单选题':
                        # stop collecting once we hit 我的答案
                        pass
                # re-scan properly: options are lines starting with A.-D./E.
                opts = []
                for l in lines[1:]:
                    if l.startswith('我的答案'):
                        break
                    mm = re.match(r'^([A-E])\.\s*(.*)$', l)
                    if mm:
                        opts.append(mm.group(2).strip())
                am = re.search(r'正确答案:([A-E]+)', rest)
                out.append(dict(src=f, num=num, type='S' if typ == '单选题' else 'M', stem=stem, options=opts,
                                answer=am.group(1) if am else '?', analysis=''))
            elif typ == '判断题':
                am = re.search(r'正确答案:(对|错)', rest)
                out.append(dict(src=f, num=num, type='S', stem=lines[0], options=['正确', '错误'],
                                answer='A' if (am and am.group(1) == '对') else 'B', analysis='', judge=True))
            else:
                am = re.search(r'正确答案：\s*\n?(.*)$', rest, flags=re.S)
                out.append(dict(src=f, num=num, type='Q', stem=lines[0], options=[],
                                answer=(am.group(1).strip() if am else rest), analysis=''))
    return out


if __name__ == '__main__':
    iot = parse_iot()
    db2 = parse_db2()
    net = parse_net()
    for name, data in (('raw_iot', iot), ('raw_db2', db2), ('raw_net', net)):
        json.dump(data, io.open(os.path.join(OUT, name + '.json'), 'w', encoding='utf-8'), ensure_ascii=False, indent=1)
    print('iot', len(iot), 'db2', len(db2), 'net', len(net))
    from collections import Counter
    print('iot types', Counter(x['type'] for x in iot), 'jt', sum(1 for x in iot if x.get('judge')))
    print('db2 types', Counter(x['type'] for x in db2))
    print('net types', Counter(x['type'] for x in net))
    # sanity print suspicious
    for x in iot:
        if x['answer'] == '?' or (x['type'] in 'SM' and len(x['options']) != 4):
            print('IOT?', x['src'], x['num'], x['type'], x['stem'][:30], len(x['options']), x['answer'])
    for x in db2:
        if x['type'] == 'S' and len(x['options']) != 4:
            print('DB?', x['stem'][:30], len(x['options']))
        if x['type'] == 'Q':
            print('DB-Q', x['stem'][:30], '|', x['answer'][:40].replace('\n', ' '))
    for x in net:
        if x['type'] in 'SM' and len(x['options']) != 4 and not (x['type'] == 'M' and len(x['options']) == 5):
            print('NET?', x['src'], x['num'], x['type'], x['stem'][:30], len(x['options']), x['answer'])
        if x['type'] == 'Q':
            print('NET-Q', x['num'], x['stem'][:40], '|', x['answer'][:50].replace('\n', ' '))
