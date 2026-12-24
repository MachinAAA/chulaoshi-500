# -*- coding: utf-8 -*-
"""数据库题库生成：raw_db2.json + 改写表 + db_outline.tsv -> bank/db.tsv"""
import json, io, os, re

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, 'bank')
D = '@@'

# 重新解析 db2，保留解析文本
BASE = r'C:\Users\Machin\Desktop\期末复习资料'
t = io.open(os.path.join(BASE, '数据库', '2.txt'), encoding='utf-8', errors='replace').read()
L = [l.strip() for l in t.splitlines() if l.strip()]
blocks, cur = [], []
for l in L:
    if l == '修订答案':
        blocks.append(cur); cur = []; continue
    if l in ('删除', 'AI 参考') or l.startswith('deepseek'):
        continue
    cur.append(l)

# 问答(0-5) 改写
QA = {
    0: dict(type='M', stem='MySQL 通过哪些机制保障数据库的安全性？',
            options=['用户认证与权限管理', 'SSL/TLS 加密传输', '审计日志', '数据加密', '关闭日志功能'],
            answer='ABCD', analysis='MySQL 安全机制：账号认证与权限管理、SSL/TLS 加密传输、审计日志、数据加密、防火墙与访问控制等。'),
    1: dict(type='S', stem='数据库设计通常分为六个阶段，其中第一个阶段是( )。',
            options=['需求分析', '概念结构设计', '逻辑结构设计', '物理结构设计'],
            answer='A', analysis='数据库设计六阶段：需求分析→概念结构设计→逻辑结构设计→物理结构设计→数据库实施→数据库运行和维护。'),
    2: dict(type='S', stem='数据依赖对关系模式的影响不包括以下哪项？',
            options=['数据冗余', '更新异常', '插入异常', '提高查询效率'],
            answer='D', analysis='数据依赖设计不当会导致数据冗余以及更新、插入、删除异常，不会提高查询效率。'),
    3: dict(type='M', stem='数据库中的“关系”具有以下哪些性质？',
            options=['每一列分量不可再分（原子性）', '每一列的数据类型相同', '行的顺序、列的顺序都无关紧要', '允许出现完全相同的两行'],
            answer='ABC', analysis='关系：分量原子、同列同型、行列无序、不能有完全相同的两行（否则无法区分元组）。'),
    4: dict(type='Q', stem='DBA 的主要职责是什么？',
            answer='数据库的日常维护、备份与恢复、性能监控与优化、安全管理、故障处理及容量规划。DBA 负责数据库系统的运行维护，包括备份恢复、性能调优、权限与安全管理、故障排查和容量规划等。'),
    5: dict(type='Q', stem='试比较文件系统和数据库系统的特点。',
            answer='文件系统：数据以文件形式长期保存，由操作系统统一管理，冗余度大、数据独立性差、共享性弱，缺乏统一的数据控制功能，难以保证数据一致性和安全性。\n数据库系统：数据结构化，冗余度低，数据独立性高，共享性好，由 DBMS 统一管理和控制，提供安全性、完整性、并发控制和恢复功能，但系统复杂、开销较大。'),
}

# 填空(6-19) 改写为单选/多选
FILL = {
    6: ('S', '( )是设计关系数据库的指南和工具。', ['关系代数', '规范化理论', 'E-R 模型', '关系演算'], 'B', '规范化理论是设计关系数据库的指南和工具。'),
    7: ('S', '绘制数据流程图时，需要使用( )种基本成份。', ['三', '四', '五', '六'], 'B', '数据流程图由外部实体、处理过程、数据存储和数据流四种基本成份组成。'),
    8: ('S', '利用事先保存好的日志文件和数据库的副本，就有可能在数据库被破坏后( )。', ['提升并发性能', '压缩存储空间', '恢复数据库', '加密敏感数据'], 'C', '利用日志文件和数据库副本可在数据库被破坏后进行恢复。'),
    9: ('S', '如果一个关系满足 2NF，则该关系一定也满足( )（在 1NF~4NF 范围内）。', ['1NF', '3NF', '4NF', 'BCNF'], 'A', '2NF 是在 1NF 基础上消除部分函数依赖，满足 2NF 必然满足 1NF。'),
    10: ('S', '数据库的逻辑模型设计阶段，任务是将( )。', ['逻辑模型转换为物理模型', '现实世界转换为概念模型', '概念模型转换为逻辑模型', '逻辑模型转换为概念模型'], 'C', '逻辑设计阶段将概念模型（如 E-R 图）转换为 DBMS 支持的逻辑模型（如关系模型）。'),
    11: ('S', '( )有两种不同类型：关系代数型和关系演算型。', ['层次模型', '网状模型', '关系模型', 'E-R 模型'], 'C', '关系模型的数据操纵语言分为关系代数型和关系演算型两种类型。'),
    12: ('S', '从关系规范化理论的角度讲，一个只满足 1NF 的关系可能存在的四方面问题是：数据冗余度大、修改麻烦、( )、( )。', ['更新异常和丢失更新', '插入异常和删除异常', '并发冲突和死锁', '查询效率低和存储浪费'], 'B', '只满足 1NF 的关系存在数据冗余、修改麻烦、插入异常和删除异常四类问题。'),
    13: ('S', '关系代数中专门的关系运算包括：( )、投影、连接和除法。', ['并', '选择', '差', '交'], 'B', '专门的关系运算包括选择、投影、连接和除法。'),
    14: ('S', '数据库保护问题包括：( )、完整性、故障恢复和并发控制等多方面。', ['一致性', '可扩展性', '可移植性', '安全性'], 'D', '数据库保护通常包括安全性、完整性、故障恢复和并发控制四方面。'),
    15: ('S', '数据库管理系统(DBMS)通常提供( )、数据操纵、数据控制和数据库维护。', ['数据压缩', '数据定义', '数据传输', '数据备份'], 'B', 'DBMS 功能：数据定义、数据操纵、数据控制、数据库维护。'),
    16: ('S', '数据库恢复要涉及到的两个技术是数据转储和( )。', ['建立索引', '视图机制', '登记日志文件', '授权回收'], 'C', '数据库恢复主要依赖数据转储和登记日志文件两项技术。'),
    17: ('S', 'DBMS 并发控制的单位为( )。', ['程序', '表', '事务', '数据库'], 'C', 'DBMS 并发控制以事务为基本单位，保证事务的 ACID 特性。'),
    18: ('S', '实现概念模型最常用的表示方法是( )。', ['E-R 图', '关系模型', '数据流程图', '结构图'], 'A', '概念模型最常用的表示方法是实体-联系图（E-R 图）。'),
    19: ('S', '在三大传统的数据模型中，具有严格的数学理论基础的是( )。', ['层次模型', '关系模型', '网状模型', 'E-R 模型'], 'B', '关系模型建立在集合论和关系代数基础上，具有严格的数学理论基础。'),
}

out = []
for i, b in enumerate(blocks):
    if i in QA:
        q = QA[i]
        if q['type'] == 'Q':
            out.append(('Q', q['stem'], q['answer'], '数据库/2.txt'))
        else:
            out.append((q['type'], q['stem'], q.get('options', []), q['answer'], q['analysis'], '数据库/2.txt·改写'))
        continue
    if i in FILL:
        ty, stem, opts, ans, ana = FILL[i]
        out.append((ty, stem, opts, ans, ana, '数据库/2.txt·改写'))
        continue
    # 选择题
    stem = re.sub(r'\(\d(\.\d)?\)$', '', b[0]).strip()
    opts = b[1:5]
    ans_text = b[5].strip()
    idx = None
    for k, o in enumerate(opts):
        if o.strip() == ans_text:
            idx = k; break
    if idx is None:
        print('!! answer not matched:', stem[:30], '|', ans_text, '|', opts)
    letter = 'ABCD'[idx] if idx is not None else '?'
    ana = b[6] if len(b) > 6 else ''
    out.append(('S', stem, opts, letter, ana, '数据库/2.txt'))

# 补上大纲改写 66 题
ol = io.open(os.path.join(OUT, 'db_outline.tsv'), encoding='utf-8').read().lstrip('\ufeff').strip().splitlines()
ol = [x.lstrip('\ufeff') for x in ol if x.strip()]
print('outline lines', len(ol))

lines = []
for item in out:
    if item[0] == 'Q':
        lines.append(D.join(['Q', item[1], item[2].replace('\n', ' '), item[3]]))
    else:
        ty, stem, opts, ans, ana, src = item
        lines.append(D.join([ty, stem] + opts + [ans, ana, src]))
lines += ol
io.open(os.path.join(OUT, 'db.tsv'), 'w', encoding='utf-8').write('\n'.join(lines) + '\n')

from collections import Counter
types = Counter(l.split(D)[0] for l in lines)
print('db total', len(lines), types)
m = sum(1 for l in lines if l.startswith('M' + D)); s = types['S']
print('S', s, 'M', m, 'Q', types['Q'])
for i in range(0, 34):
    pass
