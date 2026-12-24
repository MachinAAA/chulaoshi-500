# -*- coding: utf-8 -*-
"""物联网题库生成：raw_iot.json + iot6.md -> bank/iot.tsv"""
import json, io, os, re

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, 'bank')
os.makedirs(OUT, exist_ok=True)
D = '@@'


def norm(s):
    return re.sub(r'[\s，。、（）()？?：:,.!！“”"\'’‘…—\-]', '', s)[:26]


raw = json.load(open(os.path.join(HERE, 'extracted', 'raw_iot.json'), encoding='utf-8'))
iot6 = []
for line in io.open(os.path.join(HERE, 'extracted', 'iot6.md'), encoding='utf-8'):
    line = line.strip()
    if not line or line.startswith('#') or '|' not in line:
        continue
    f = line.split('|')
    if len(f) == 9:  # 1|单选|stem|A|B|C|D|ans
        typ = {'单选': 'S', '多选': 'M'}[f[1]]
        iot6.append(dict(src='物联网/6.jpg', num=int(f[0]), type=typ, stem=f[2], options=f[3:7], answer=f[7], analysis=''))
    elif len(f) == 8:  # 1|判断|stem|对|错|||ans  (7 fields after split?) handle below
        pass

# re-parse iot6 lines generically (split by |, last field = answer)
iot6 = []
for line in io.open(os.path.join(HERE, 'extracted', 'iot6.md'), encoding='utf-8'):
    line = line.strip()
    if not line or line.startswith('#') or '|' not in line:
        continue
    f = line.split('|')
    num, typ, stem, ans = int(f[0]), f[1], f[2], f[-1]
    opts = [x for x in f[3:-1] if x != '']
    if typ == '判断':
        iot6.append(dict(src='物联网/6.jpg', num=num, type='S', stem=stem, options=['正确', '错误'],
                         answer='A' if ans == '对' else 'B', analysis='', judge=True))
    elif typ == '单选':
        iot6.append(dict(src='物联网/6.jpg', num=num, type='S', stem=stem, options=opts, answer=ans, analysis=''))
    else:
        iot6.append(dict(src='物联网/6.jpg', num=num, type='M', stem=stem, options=opts, answer=ans, analysis=''))

items = raw + iot6

# ---- 改写/修正表 ----
# 填空 -> 选择题：key = (src, num) ; value = dict(type='S'|'M', stem, options, answer, analysis)
FILL = {
    ('物联网/1.txt', 16): dict(type='M', stem='物联网构建的“三化”包括以下哪些方面？', options=['规模化', '智能化', '全球化', '本地化'], answer='ABC',
                           analysis='物联网“三化”：规模化、智能化、全球化。'),
    ('物联网/1.txt', 17): dict(type='M', stem='智能泊车系统的硬件架构主要由哪些部分组成？', options=['出入口', '停车位', '控制部分', '数据库服务器'], answer='ABC',
                           analysis='硬件架构三部分：出入口、停车位、控制部分。'),
    ('物联网/1.txt', 18): dict(type='S', stem='环境监测报警系统中，Android数据网关通过( )发送数据采集指令启动传感器设备。', options=['Wi-Fi网络', '蓝牙网络', '红外网络', '串口总线'], answer='A',
                           analysis='数据网关通过 Wi-Fi 网络（或 ZigBee 网络）发送指令。'),
    ('物联网/1.txt', 19): dict(type='M', stem='云计算的核心特点包括以下哪些？', options=['计算资源虚拟化', '资源共享', '安全性', '本地化部署'], answer='ABC',
                           analysis='云计算特点：资源虚拟化、资源共享、安全性、按需服务。'),
    ('物联网/1.txt', 20): dict(type='M', stem='MEMS技术制造的传感器可以应用于以下哪些类型？', options=['气体传感器', '温度传感器', '压力传感器', '颜色传感器'], answer='ABC',
                           analysis='MEMS 可制造气体、温度、压力等传感器。'),
    ('物联网/2.txt', 16): dict(type='M', stem='无线传感器网络的节点主要包括哪些？', options=['传感器节点', '中继节点', '网关节点', '蓝牙节点'], answer='ABC',
                           analysis='WSN 节点三类：传感器节点、中继节点、网关节点。'),
    ('物联网/2.txt', 17): dict(type='S', stem='基于物联网的公交车收费系统中，安卓手机作为( )，实现数据的处理和显示。', options=['数据网关', '无线AP', '高频RFID读卡器', '数据库服务器'], answer='A',
                           analysis='安卓手机作为数据网关，负责数据处理与显示。'),
    ('物联网/2.txt', 18): dict(type='M', stem='关于无线传感器网络的MAC协议，下列说法正确的有( )。', options=['注重能量有效性', 'S-MAC采用周期性休眠/唤醒机制', 'T-MAC比S-MAC更节能', 'MAC协议主要解决路由选择问题'], answer='ABC',
                           analysis='MAC 协议关注能量有效性；S-MAC 周期休眠/唤醒；T-MAC 在 S-MAC 基础上更节能。路由选择属网络层。'),
    ('物联网/2.txt', 19): dict(type='S', stem='公交车收费系统的软件模块包括公交车收费程序、打卡收费程序和( )。', options=['公交系统数据库', '车辆导航程序', '视频监控程序', '语音播报模块'], answer='A',
                           analysis='软件模块：公交车收费程序、打卡收费程序、公交系统数据库。'),
    ('物联网/2.txt', 20): dict(type='S', stem='TADAP协议的功能包括路由选择、能量节省和( )。', options=['查询和属性', '数据加密', '身份认证', '流量计费'], answer='A',
                           analysis='TADAP 功能：路由选择、能量节省、查询和属性。'),
    ('物联网/3.txt', 17): dict(type='M', stem='蓝牙系统的硬件组成包括哪些？', options=['蓝牙模块', '蓝牙适配器', '蓝牙设备', 'RFID读卡器'], answer='ABC',
                           analysis='蓝牙系统硬件：蓝牙模块、蓝牙适配器、蓝牙设备。'),
    ('物联网/3.txt', 19): dict(type='M', stem='蓝牙4.0版本包含以下哪些技术？', options=['Classic', 'LE', 'EDR', 'Wi-Fi'], answer='ABC',
                           analysis='蓝牙 4.0 含 Classic、LE（低功耗）、EDR 三种技术。'),
    ('物联网/3.txt', 20): dict(type='S', stem='无线传感器网络应用层的传感器管理协议(SMP)具备定位寻址、访问控制和( )功能。', options=['安全管理', '路由选择', '流量控制', '时钟同步'], answer='A',
                           analysis='SMP 功能：定位寻址、访问控制、安全管理。'),
    ('物联网/4.txt', 16): dict(type='M', stem='RFID系统由哪些部分组成？', options=['标签', '读写器', '天线', '数据库'], answer='ABC',
                           analysis='RFID 系统三部分：标签、读写器、天线。'),
    ('物联网/4.txt', 17): dict(type='S', stem='RFID标签按功能可分为只读标签、读写标签和( )三类。', options=['一次写入多次读出标签(WORM)', '有源标签', '无源标签', '半主动标签'], answer='A',
                           analysis='按功能分：只读(RO)、读写(RW)、一次写入多次读出(WORM)。'),
    ('物联网/4.txt', 18): dict(type='S', stem='半主动RFID系统采用( )调制技术实现信息传输。', options=['反向散射', '正向散射', '频分复用', '幅移键控'], answer='A',
                           analysis='半主动 RFID 采用反向散射调制。'),
    ('物联网/4.txt', 19): dict(type='S', stem='( )是RFID系统的标识部分，它通常由一个集成电路和一个小型天线组成。', options=['标签', '读写器', '天线', '服务器'], answer='A',
                           analysis='电子标签=芯片+天线，是 RFID 的标识部分。'),
    ('物联网/4.txt', 20): dict(type='S', stem='电磁传播型RFID系统的识别距离通常( )1m，典型距离约几米。', options=['大于', '小于', '等于', '不超过'], answer='A',
                           analysis='电磁传播型（微波）识别距离大于 1m，典型几米。'),
}
# 修正源题答案错误：2.txt Q25 正确答案应为“错误”（数据库不止一个用户表）
FIX = {('物联网/2.txt', 25): dict(answer='B', analysis='公交车收费系统数据库需多张表（用户、余额、消费记录等），并非只用一个用户表。')}

# 统一题干里的填空占位符
DROP = {('物联网/3.txt', 16), ('物联网/3.txt', 18)}  # 与 2.txt 同题（填空题改写后题干不同，手动去重）
clean = []
seen = set()
for x in items:
    key = (x['src'], x['num'])
    if key in DROP:
        print('dup dropped(drop-list):', x['src'], x['num'], x['stem'][:26])
        continue
    if key in FILL:
        f = FILL[key]
        x = dict(src=x['src'], num=x['num'], type=f['type'], stem=f['stem'], options=f['options'],
                 answer=f['answer'], analysis=f['analysis'], judge=(len(f['options']) == 2), conv=True)
    elif key in FIX:
        x = dict(x); x.update(FIX[key])
    k = norm(x['stem'])
    if k in seen:
        print('dup dropped:', x['src'], x['num'], x['stem'][:26])
        continue
    seen.add(k)
    clean.append(x)

# 题干里的 "____" / "(        )" 统一成 "( )"
for x in clean:
    x['stem'] = re.sub(r'_{2,}', '( )', x['stem'])
    x['stem'] = re.sub(r'\(\s+\)|（\s+）', '( )', x['stem'])
    x['stem'] = x['stem'].strip()

with io.open(os.path.join(OUT, 'iot.tsv'), 'w', encoding='utf-8') as w:
    for x in clean:
        if x['type'] == 'Q':
            w.write(D.join(['Q', x['stem'], x['answer'], x['src']]) + '\n')
        else:
            src = x['src'] + ('·改写' if x.get('conv') else '')
            w.write(D.join([x['type'], x['stem']] + x['options'] + [x['answer'], x.get('analysis', '') or '', src]) + '\n')

from collections import Counter
print('total', len(clean), Counter(x['type'] for x in clean), 'M', sum(1 for x in clean if x['type'] == 'M'))
# validation
bad = [x for x in clean if x['type'] in ('S', 'M') and (not x.get('answer') or x['answer'] == '?')]
print('bad', [(x['src'], x['num']) for x in bad])
for x in clean:
    if x['type'] == 'S' and len(x['options']) not in (2, 4):
        print('opt count', x['src'], x['num'], len(x['options']))
