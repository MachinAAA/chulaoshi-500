/* 学习页 7 个 Canvas 示意图（由 Android/桌面端 Diagrams.kt 逐图移植，步骤与配色一致） */
(function () {
  'use strict';
  var FONT = '"Microsoft YaHei UI","PingFang SC","Microsoft YaHei",system-ui,sans-serif';
  var COL = {
    page: '#F6FBFD', surface: '#FFFFFF', line: '#D3DEE4', n300: '#B1C0C8', n400: '#919EAC',
    ink: '#222435', ink2: '#494E62', inkMuted: '#5C6479', inkFaint: '#919EAC',
    primary: '#058163', primaryTint: '#EBFFFF', primaryInk: '#006B41', primaryBar: '#0D9488',
    success: '#0A882F', successInk: '#047B22', successDeep: '#006B17', successTint: '#EBFFF9', successBar: '#10963C',
    dangerFill: '#C41818', dangerInk: '#8F0101',
    warningBar: '#D97706', warningTint: '#FFFCEB', warningInk: '#6B1C00', warningDeep: '#A54100',
    infoBar: '#1246D5', infoInk: '#001994'
  };
  var WHITE = '#FFFFFF';

  function T(ctx, text, x, y, size, color, bold, align) {
    ctx.font = (bold ? '700 ' : '400 ') + size + 'px ' + FONT;
    ctx.fillStyle = color; ctx.textAlign = align || 'center'; ctx.textBaseline = 'middle';
    ctx.fillText(String(text), x, y);
  }
  function rrPath(ctx, x, y, w, h, r) {
    r = Math.min(r, w / 2, h / 2);
    ctx.beginPath();
    ctx.moveTo(x + r, y); ctx.lineTo(x + w - r, y); ctx.arcTo(x + w, y, x + w, y + r, r);
    ctx.lineTo(x + w, y + h - r); ctx.arcTo(x + w, y + h, x + w - r, y + h, r);
    ctx.lineTo(x + r, y + h); ctx.arcTo(x, y + h, x, y + h - r, r);
    ctx.lineTo(x, y + r); ctx.arcTo(x, y, x + r, y, r); ctx.closePath();
  }
  function fillRR(ctx, x, y, w, h, r, fill) { rrPath(ctx, x, y, w, h, r); ctx.fillStyle = fill; ctx.fill(); }
  function strokeRR(ctx, x, y, w, h, r, color, lw) { rrPath(ctx, x, y, w, h, r); ctx.strokeStyle = color; ctx.lineWidth = lw; ctx.stroke(); }
  function circleNode(ctx, cx, cy, r, bg, border, bw) {
    ctx.beginPath(); ctx.arc(cx, cy, r, 0, Math.PI * 2); ctx.fillStyle = bg; ctx.fill();
    if (border) { ctx.strokeStyle = border; ctx.lineWidth = bw || 2; ctx.stroke(); }
  }
  function roundBox(ctx, cx, cy, w, h, r, bg, border, bw) {
    fillRR(ctx, cx - w / 2, cy - h / 2, w, h, r, bg);
    if (border) strokeRR(ctx, cx - w / 2, cy - h / 2, w, h, r, border, bw || 1.5);
  }
  function seg(ctx, a, b, color, width, dashed) {
    ctx.save(); ctx.strokeStyle = color; ctx.lineWidth = width; ctx.lineCap = 'round';
    if (dashed) ctx.setLineDash([9, 9]);
    ctx.beginPath(); ctx.moveTo(a.x, a.y); ctx.lineTo(b.x, b.y); ctx.stroke(); ctx.restore();
  }
  function arrowLine(ctx, from, to, color, width, dashed, head) {
    head = head || 9;
    var dx = to.x - from.x, dy = to.y - from.y, len = Math.max(1, Math.hypot(dx, dy));
    var ux = dx / len, uy = dy / len;
    var end = { x: to.x - ux * head * 0.7, y: to.y - uy * head * 0.7 };
    seg(ctx, from, end, color, width, dashed);
    var px = -uy, py = ux;
    var p1 = { x: end.x - ux * head + px * head * 0.55, y: end.y - uy * head + py * head * 0.55 };
    var p2 = { x: end.x - ux * head - px * head * 0.55, y: end.y - uy * head - py * head * 0.55 };
    ctx.save(); ctx.strokeStyle = color; ctx.lineWidth = width; ctx.lineCap = 'round'; ctx.lineJoin = 'round';
    ctx.beginPath(); ctx.moveTo(p1.x, p1.y); ctx.lineTo(end.x + ux * 2, end.y + uy * 2); ctx.lineTo(p2.x, p2.y); ctx.stroke(); ctx.restore();
  }
  function bez(p0, c, p1, t) {
    var u = 1 - t;
    return { x: u * u * p0.x + 2 * u * t * c.x + t * t * p1.x, y: u * u * p0.y + 2 * u * t * c.y + t * t * p1.y };
  }

  /* ================= 1. 折半查找 ================= */
  var bsArr = [3, 7, 11, 15, 18, 23, 27, 31, 35];
  var bsSteps = [
    { low: 0, high: 8, mid: 4, found: false, desc: '初始 low=0，high=8，mid=(0+8)/2=4。a[4]=18，18 < 23，令 low=mid+1=5。' },
    { low: 5, high: 8, mid: 6, found: false, desc: 'low=5，high=8，mid=(5+8)/2=6。a[6]=27，27 > 23，令 high=mid−1=5。' },
    { low: 5, high: 5, mid: 5, found: true, desc: 'low=5，high=5，mid=5。a[5]=23=key，查找成功，返回下标 5。' },
    { low: 5, high: 5, mid: 5, found: true, desc: '查找成功，共比较 3 次。判定树高度 h=⌈log₂(n+1)⌉=4，为查找成功时的最多比较次数。' }
  ];
  function drawBS(ctx, w, h, s) {
    var m = bsSteps[s.step], margin = 12, gap = 4, n = bsArr.length;
    var cw = (w - margin * 2 - gap * (n - 1)) / n, ch = 46, top = 58;
    T(ctx, '查找目标：23', margin, 20, 13, COL.ink2, true, 'left');
    T(ctx, '有序表，共 ' + n + ' 个元素', w - margin, 20, 12, COL.inkMuted, false, 'right');
    for (var i = 0; i < n; i++) {
      var x = margin + i * (cw + gap), inRange = i >= m.low && i <= m.high, isMid = i === m.mid, bg, fg, bd;
      if (isMid && m.found) { bg = COL.successBar; fg = WHITE; bd = null; }
      else if (isMid) { bg = COL.warningBar; fg = WHITE; bd = null; }
      else if (inRange) { bg = COL.primaryTint; fg = COL.primaryInk; bd = COL.primary; }
      else { bg = COL.page; fg = COL.inkFaint; bd = COL.line; }
      fillRR(ctx, x, top, cw, ch, 10, bg);
      if (bd) strokeRR(ctx, x, top, cw, ch, 10, bd, 1.5);
      T(ctx, bsArr[i], x + cw / 2, top + ch / 2, 15, fg, true);
      T(ctx, i, x + cw / 2, top + ch + 14, 11, COL.inkFaint, false);
    }
    var xm = margin + m.mid * (cw + gap);
    T(ctx, 'mid', xm + cw / 2, top - 14, 11, m.found ? COL.successBar : COL.warningBar, true);
    var yBar = top + ch + 26, xl = margin + m.low * (cw + gap), xh = margin + m.high * (cw + gap);
    fillRR(ctx, xl, yBar, cw, 4, 2, COL.primaryBar);
    T(ctx, 'low = ' + m.low, xl + cw / 2, yBar + 15, 11, COL.primaryInk, true);
    fillRR(ctx, xh, yBar, cw, 4, 2, COL.infoBar);
    T(ctx, 'high = ' + m.high, xh + cw / 2, yBar + 15, 11, COL.infoInk, true);
  }

  /* ================= 2. 哈希表（链地址法） ================= */
  var htSteps = [
    [[], '初始状态：7 个桶（下标 0~6），散列函数 H(k) = k % 7，冲突处理采用链地址法。'],
    [[15, 1], '插入 15：H(15) = 15 % 7 = 1，桶 1 为空，存入桶 1。'],
    [[15, 1], [23, 2], '插入 23：H(23) = 23 % 7 = 2，桶 2 为空，存入桶 2。'],
    [[15, 1], [23, 2], [8, 1], '插入 8：H(8) = 8 % 7 = 1，桶 1 已登记关键字 15，发生冲突；按链地址法插入桶 1 单链表的末尾。'],
    [[15, 1], [23, 2], [8, 1], [30, 2], '插入 30：H(30) = 30 % 7 = 2，桶 2 已登记关键字 23，发生冲突；插入桶 2 单链表的末尾。'],
    [[15, 1], [23, 2], [8, 1], [30, 2], [17, 3], '插入 17：H(17) = 17 % 7 = 3，桶 3 为空，存入桶 3。装填因子 α = 5/7 ≈ 0.71。']
  ];
  function drawHT(ctx, w, h, s) {
    var pairs = htSteps[s.step][0], newest = pairs.length ? pairs[pairs.length - 1] : null;
    var topPad = 34, rowH = (h - topPad - 6) / 7;
    T(ctx, 'H(k) = k % 7', 12, 18, 14, COL.ink, true, 'left');
    T(ctx, '冲突处理：链地址法（拉链法）', w - 12, 18, 11.5, COL.inkMuted, false, 'right');
    for (var b = 0; b < 7; b++) {
      var cy = topPad + b * rowH + rowH / 2;
      var isCurrent = newest && newest[1] === b;
      if (isCurrent) fillRR(ctx, 8, cy - rowH / 2 + 3, w - 16, rowH - 6, 12, COL.primaryTint);
      var cx = 26;
      circleNode(ctx, cx, cy, 12, isCurrent ? COL.primary : COL.page, isCurrent ? null : COL.line, 1.5);
      T(ctx, b, cx, cy, 12, isCurrent ? WHITE : COL.ink2, true);
      var keys = pairs.filter(function (p) { return p[1] === b; }).map(function (p) { return p[0]; });
      var x = 56, nw = 46, nh = rowH - 14;
      for (var idx = 0; idx < keys.length; idx++) {
        var key = keys[idx];
        if (idx > 0) arrowLine(ctx, { x: x - 16, y: cy }, { x: x - 3, y: cy }, COL.inkFaint, 1.6, false, 6);
        var isNew = newest && newest[0] === key && newest[1] === b && idx === keys.length - 1;
        roundBox(ctx, x + nw / 2, cy, nw, nh, nh / 2, isNew ? COL.warningBar : COL.surface, isNew ? null : COL.primary, 1.5);
        T(ctx, key, x + nw / 2, cy, 13, isNew ? WHITE : COL.primaryInk, true);
        x += nw + 18;
      }
      if (!keys.length) T(ctx, '（空）', 62, cy, 11, COL.inkFaint, false, 'left');
    }
  }

  /* ================= 3. 邻接表与邻接矩阵 ================= */
  var almEdges = [[0, 1], [0, 2], [1, 2], [2, 3]];
  var almDesc = [
    '初始状态：4 个顶点，0 条边。各顶点的单链表为空，邻接矩阵为 4 阶零矩阵。',
    '插入边 (0,1)：邻接矩阵 A[0][1] = A[1][0] = 1（无向图对称）；顶点 0 的单链表插入 1，顶点 1 的单链表插入 0。',
    '插入边 (0,2)：A[0][2] = A[2][0] = 1；顶点 0 的单链表插入 2，顶点 2 的单链表插入 0。',
    '插入边 (1,2)：A[1][2] = A[2][1] = 1；顶点 1 的单链表插入 2，顶点 2 的单链表插入 1。',
    '插入边 (2,3)：A[2][3] = A[3][2] = 1；顶点 2 的单链表插入 3，顶点 3 的单链表插入 2。4 条边对应矩阵中 8 个 1、邻接表中 8 个边结点（每条边在两端各存一次）。'
  ];
  function drawALM(ctx, w, h, s) {
    var edges = almEdges.slice(0, s.step), newest = edges.length ? edges[edges.length - 1] : null;
    var leftW = w * 0.47, top = 40, rowH = (h - top - 8) / 4;
    T(ctx, '邻接表', 12, 18, 13, COL.ink, true, 'left');
    T(ctx, '邻接矩阵', leftW + 8, 18, 13, COL.ink, true, 'left');
    for (var v = 0; v < 4; v++) {
      var cy = top + v * rowH + rowH / 2;
      circleNode(ctx, 20, cy, 12, COL.primaryTint, COL.primary, 1.5);
      T(ctx, v, 20, cy, 12, COL.primaryInk, true);
      var neigh = [];
      edges.forEach(function (e) { if (e[0] === v) neigh.push(e[1]); else if (e[1] === v) neigh.push(e[0]); });
      var x = 44, nw = 24, nh = 22;
      for (var idx = 0; idx < neigh.length; idx++) {
        var nb = neigh[idx];
        if (idx > 0) seg(ctx, { x: x - 8, y: cy }, { x: x - 1, y: cy }, COL.inkFaint, 1.4, false);
        var isNew = newest && (newest[0] === v || newest[1] === v) && nb === (newest[0] === v ? newest[1] : newest[0]);
        roundBox(ctx, x + nw / 2, cy, nw, nh, 8, isNew ? COL.warningBar : COL.surface, isNew ? null : COL.line, 1.2);
        T(ctx, nb, x + nw / 2, cy, 12, isNew ? WHITE : COL.ink, true);
        x += nw + 8;
      }
      if (!neigh.length) T(ctx, '空', 52, cy, 11, COL.inkFaint, false, 'left');
    }
    var gapM = 12, mx0 = leftW + 8 + 18, cell = Math.min((w - gapM - mx0) / 4, 40), my0 = top + 14;
    for (var j = 0; j < 4; j++) T(ctx, j, mx0 + j * cell + cell / 2, my0 - 10, 11, COL.inkMuted, true);
    for (var i = 0; i < 4; i++) {
      T(ctx, i, mx0 - 12, my0 + i * cell + cell / 2, 11, COL.inkMuted, true);
      for (var jj = 0; jj < 4; jj++) {
        var has = edges.some(function (e) { return (e[0] === i && e[1] === jj) || (e[0] === jj && e[1] === i); });
        var isNew2 = newest && ((newest[0] === i && newest[1] === jj) || (newest[0] === jj && newest[1] === i));
        var bg, fg, bd;
        if (isNew2) { bg = COL.warningBar; fg = WHITE; bd = null; }
        else if (has) { bg = COL.primaryTint; fg = COL.primaryInk; bd = COL.primary; }
        else { bg = COL.page; fg = COL.inkFaint; bd = COL.line; }
        var xx = mx0 + jj * cell, yy = my0 + i * cell, cs = cell - 4;
        fillRR(ctx, xx, yy, cs, cs, 8, bg);
        if (bd) strokeRR(ctx, xx, yy, cs, cs, 8, bd, 1.2);
        T(ctx, has ? '1' : '0', xx + cs / 2, yy + cs / 2, 13, fg, has);
      }
    }
  }

  /* ================= 4. 哈夫曼树 ================= */
  var hfNodes = [
    ['A', 12, 0.22, 0.40, 0, true], ['B', 8, 0.50, 0.64, 0, true], ['C', 3, 0.72, 0.88, 0, true],
    ['D', 5, 0.88, 0.88, 0, true], ['', 8, 0.80, 0.64, 1, false], ['', 16, 0.64, 0.40, 2, false], ['', 28, 0.50, 0.14, 3, false]
  ];
  var hfEdges = [
    [4, 2, 1, '0', 0.70, 0.78], [4, 3, 1, '1', 0.90, 0.78],
    [5, 1, 2, '0', 0.54, 0.53], [5, 4, 2, '1', 0.76, 0.53],
    [6, 0, 3, '0', 0.33, 0.26], [6, 5, 3, '1', 0.61, 0.26]
  ];
  var hfDesc = [
    '初始：森林 F 中有 4 棵只有根结点的二叉树，权值分别为 C=3、D=5、B=8、A=12。',
    '合并权值最小的两棵树 3 和 5：新根结点权值为 8，C 为左子树，D 为右子树。',
    '合并权值最小的两棵树 8（B）和 8（新结点）：新根结点权值为 16，B 为左子树，8 结点为右子树。',
    '合并权值最小的两棵树 12（A）和 16：根结点权值为 28。左分支为 0、右分支为 1，得 A=0，B=10，C=110，D=111；WPL = 12×1 + 8×2 + 3×3 + 5×3 = 52，等于每次合并结果之和 8+16+28。'
  ];
  var hfTop = ['初始：4 棵单结点二叉树', '合并 3 与 5，得 8', '合并 8 与 8，得 16', '合并 12 与 16，得 28'];
  function drawHF(ctx, w, h, s) {
    var step = s.step, r = 19, topY = 26, padX = 16;
    function pt(i) {
      var n = hfNodes[i];
      return { x: padX + n[2] * (w - padX * 2), y: topY + n[3] * (h - topY - 18) };
    }
    hfEdges.forEach(function (e) {
      if (e[2] > step) return;
      var a = pt(e[0]), b = pt(e[1]), dx = b.x - a.x, dy = b.y - a.y, len = Math.hypot(dx, dy);
      var start = { x: a.x + dx / len * r, y: a.y + dy / len * r };
      var end = { x: b.x - dx / len * (r + 2), y: b.y - dy / len * (r + 2) };
      var newest = e[2] === step;
      seg(ctx, start, end, newest ? COL.primary : COL.inkFaint, newest ? 2.5 : 1.8, false);
      if (step >= 3) {
        var mx = padX + e[4] * (w - padX * 2), my = topY + e[5] * (h - topY - 18);
        T(ctx, e[3], mx, my, 12, COL.primaryInk, true);
      }
    });
    hfNodes.forEach(function (n, i) {
      if (n[4] > step) return;
      var p = pt(i), bg, fg, bd;
      if (n[4] === step && step >= 1) { bg = COL.warningBar; fg = WHITE; bd = null; }
      else if (n[5]) { bg = COL.surface; fg = COL.ink; bd = COL.primary; }
      else { bg = COL.primaryTint; fg = COL.primaryInk; bd = COL.primary; }
      circleNode(ctx, p.x, p.y, r, bg, bd, 2);
      T(ctx, n[1], p.x, p.y, 14, fg, true);
      if (n[5]) T(ctx, n[0], p.x, p.y + r + 10, 11.5, COL.inkMuted, true);
    });
    T(ctx, hfTop[step], w / 2, 13, 12, COL.ink2, true);
  }

  /* ================= 5. 线索二叉树 ================= */
  var ttDesc = [
    '初始：普通二叉树（二叉链表）。D 无右孩子，E 无左、右孩子，C 无左孩子；这些空的指针域将被改为线索。',
    '中序序列第一个结点 D：rchild 为空，令 rchild 指向后继 B，rtag=1。',
    '结点 E：lchild 为空，令其指向前驱 B（ltag=1）；rchild 为空，令其指向后继 A（rtag=1）。',
    '结点 C：lchild 为空，令其指向前驱 A（ltag=1）。线索化完成，中序序列为 D、B、E、A、C（结点右上角数字为访问次序）。'
  ];
  function drawTT(ctx, w, h, s) {
    var step = s.step, r = 19, topY = 30, padX = 22;
    function pt(x, y) { return { x: padX + x * (w - padX * 2), y: topY + y * (h - topY - 26) }; }
    var A = pt(0.50, 0.12), B = pt(0.27, 0.42), Cc = pt(0.73, 0.42), D = pt(0.12, 0.76), E = pt(0.42, 0.76);
    function treeEdge(a, b) {
      var dx = b.x - a.x, dy = b.y - a.y, len = Math.hypot(dx, dy);
      seg(ctx, { x: a.x + dx / len * r, y: a.y + dy / len * r }, { x: b.x - dx / len * r, y: b.y - dy / len * r }, COL.n400, 2, false);
    }
    treeEdge(A, B); treeEdge(A, Cc); treeEdge(B, D); treeEdge(B, E);
    function node(p, name, order) {
      circleNode(ctx, p.x, p.y, r, COL.surface, COL.ink2, 2);
      T(ctx, name, p.x, p.y, 15, COL.ink, true);
      if (order) {
        var ox = p.x + r * 0.85, oy = p.y - r * 0.85;
        circleNode(ctx, ox, oy, 9, COL.primary, null, 0);
        T(ctx, order, ox, oy, 10, WHITE, true);
      }
    }
    var showOrder = step >= 3;
    node(A, 'A', showOrder ? 4 : 0); node(B, 'B', showOrder ? 2 : 0); node(Cc, 'C', showOrder ? 5 : 0);
    node(D, 'D', showOrder ? 1 : 0); node(E, 'E', showOrder ? 3 : 0);
    function thread(from, mid, to, visible, newest) {
      if (!visible) return;
      var p = bez(from, mid, to, 0.26), e = bez(from, mid, to, 0.74);
      var c = { x: 2 * mid.x - 0.5 * (from.x + to.x), y: 2 * mid.y - 0.5 * (from.y + to.y) };
      var col = newest ? COL.warningBar : COL.primary;
      ctx.save(); ctx.strokeStyle = col; ctx.lineWidth = newest ? 2.6 : 2; ctx.lineCap = 'round'; ctx.setLineDash([10, 8]);
      ctx.beginPath(); ctx.moveTo(p.x, p.y); ctx.quadraticCurveTo(c.x, c.y, e.x, e.y); ctx.stroke(); ctx.restore();
      var before = bez(p, c, e, 0.90), dx = e.x - before.x, dy = e.y - before.y, dl = Math.max(0.01, Math.hypot(dx, dy));
      arrowLine(ctx, e, { x: e.x + dx / dl * 9, y: e.y + dy / dl * 9 }, col, 2, false, 8);
    }
    thread(D, { x: (D.x + B.x) / 2 - 34, y: (D.y + B.y) / 2 + 4 }, B, step >= 1, step === 1);
    thread(E, { x: (E.x + B.x) / 2 + 10, y: (E.y + B.y) / 2 + 42 }, B, step >= 2, step === 2);
    thread(E, { x: (E.x + A.x) / 2 + 46, y: (E.y + A.y) / 2 + 6 }, A, step >= 2, step === 2);
    thread(Cc, { x: (Cc.x + A.x) / 2 + 44, y: (Cc.y + A.y) / 2 }, A, step >= 3, step === 3);
  }

  /* ================= 6. 有向带权图 → 邻接矩阵 ================= */
  var gmArcs = [[0, 1, 2], [0, 2, 5], [1, 3, 3], [2, 3, 6], [3, 0, 1]];
  var gmDesc = [
    '初始：4 阶邻接矩阵各元素先记为 ∞（表示无弧）。按行考察每个顶点的出弧并填入权值。',
    '第 1 行（顶点 1 的出弧）：<1,2> 权值 2，<1,3> 权值 5，其余为 ∞。第 1 行非 ∞ 元素 2 个，出度为 2。',
    '第 2 行（顶点 2 的出弧）：<2,4> 权值 3，其余为 ∞。出度为 1。',
    '第 3 行（顶点 3 的出弧）：<3,4> 权值 6，其余为 ∞。出度为 1。',
    '第 4 行（顶点 4 的出弧）：<4,1> 权值 1，其余为 ∞。出度为 1。按列统计入度：第 1 列仅 <4,1>，顶点 1 入度为 1；第 4 列有 <2,4>、<3,4>，顶点 4 入度为 2。'
  ];
  function drawGM(ctx, w, h, s) {
    var step = s.step, leftW = w * 0.46, top = 46, bot = 14;
    var nxA = [0.26, 0.80, 0.24, 0.80], nyA = [0.22, 0.18, 0.80, 0.80];
    function vp(i) { return { x: 10 + nxA[i] * (leftW - 14), y: top + nyA[i] * (h - top - bot) }; }
    T(ctx, '有向带权图', 12, 18, 13, COL.ink, true, 'left');
    T(ctx, '邻接矩阵', leftW + 6, 18, 13, COL.ink, true, 'left');
    var r = 16;
    gmArcs.forEach(function (a) {
      var p = vp(a[0]), q = vp(a[1]), dx = q.x - p.x, dy = q.y - p.y, len = Math.hypot(dx, dy);
      var ux = dx / len, uy = dy / len;
      var start = { x: p.x + ux * (r + 3), y: p.y + uy * (r + 3) };
      var end = { x: q.x - ux * (r + 5), y: q.y - uy * (r + 5) };
      var cur = a[0] === step - 1 && step >= 1, done = a[0] < step - 1;
      var col = cur ? COL.warningBar : done ? COL.primary : COL.n300, lw = cur ? 3.2 : done ? 2.6 : 1.8;
      arrowLine(ctx, start, end, col, lw, false, 8);
      var mx = (p.x + q.x) / 2 - uy * 11, my = (p.y + q.y) / 2 + ux * 11;
      T(ctx, a[2], mx, my, 12.5, cur ? COL.warningDeep : done ? COL.primaryInk : COL.inkMuted, true);
    });
    for (var i = 0; i < 4; i++) {
      var p2 = vp(i);
      circleNode(ctx, p2.x, p2.y, r, COL.surface, COL.primary, 2);
      T(ctx, i + 1, p2.x, p2.y, 14, COL.ink, true);
    }
    var gapM = 10, mx0 = leftW + 6 + 20, cell = Math.min((w - gapM - mx0) / 4, 42), my0 = top + 12;
    for (var c = 0; c < 4; c++) T(ctx, c + 1, mx0 + c * cell + cell / 2, my0 - 11, 11, COL.inkMuted, true);
    for (var ii = 0; ii < 4; ii++) {
      T(ctx, ii + 1, mx0 - 12, my0 + ii * cell + cell / 2, 11, COL.inkMuted, true);
      for (var j = 0; j < 4; j++) {
        var arc = null;
        for (var k = 0; k < gmArcs.length; k++) if (gmArcs[k][0] === ii && gmArcs[k][1] === j) arc = gmArcs[k];
        var cs = cell - 4, x = mx0 + j * cell, y = my0 + ii * cell;
        var isCur = ii === step - 1 && step >= 1, done2 = ii < step - 1, bg, fg, bd;
        if (isCur) { bg = COL.warningTint; fg = arc ? COL.warningDeep : COL.inkFaint; bd = COL.warningBar; }
        else if (done2) { bg = COL.primaryTint; fg = arc ? COL.primaryInk : COL.inkFaint; bd = COL.primary; }
        else { bg = COL.page; fg = COL.inkFaint; bd = COL.line; }
        fillRR(ctx, x, y, cs, cs, 8, bg);
        if (bd) strokeRR(ctx, x, y, cs, cs, 8, bd, 1.4);
        if (arc && (done2 || isCur)) T(ctx, arc[2], x + cs / 2, y + cs / 2, 14, fg, true);
        else T(ctx, '∞', x + cs / 2, y + cs / 2, 15, fg, false);
      }
    }
  }

  /* ================= 7. Prim / Kruskal 最小生成树 ================= */
  var mstEdges = [[0, 1, 2], [0, 2, 3], [1, 2, 1], [1, 3, 4], [2, 3, 5], [2, 4, 6], [3, 4, 7]];
  var mstPos = [[0.13, 0.30], [0.42, 0.18], [0.38, 0.60], [0.68, 0.42], [0.72, 0.80]];
  var primSteps = [
    { chosen: [], cur: -1, rejected: [], included: 0x01, desc: '初始：U={1}（高亮）。连接 U 与 V−U 的候选边为 1–2(2)、1–3(3)。' },
    { chosen: [0], cur: 0, rejected: [], included: 0x03, desc: '第 1 步：候选边 1–2(2)、1–3(3) 中权值最小的是 1–2(2)，选入；U={1,2}，总权值 2。' },
    { chosen: [0, 2], cur: 2, rejected: [], included: 0x07, desc: '第 2 步：候选边 1–3(3)、2–3(1)、2–4(4)，选权值最小的 2–3(1)；U={1,2,3}，总权值 3。' },
    { chosen: [0, 2, 3], cur: 3, rejected: [], included: 0x0F, desc: '第 3 步：候选边 1–3(3，两端均在 U 中，不选)、2–4(4)、3–4(5)、3–5(6)，选 2–4(4)；U={1,2,3,4}，总权值 7。' },
    { chosen: [0, 2, 3, 5], cur: 5, rejected: [], included: 0x1F, desc: '第 4 步：候选边 3–4(5)、3–5(6)、4–5(7)，选 3–5(6)；全部顶点加入 U，算法结束，总权值 2+1+4+6 = 13。' }
  ];
  var kruskalSteps = [
    { chosen: [], cur: -1, rejected: [], included: 0, desc: '全部边按权值升序排列：2–3(1)、1–2(2)、1–3(3)、2–4(4)、3–4(5)、3–5(6)、4–5(7)。依次考察每条边，不形成回路则选入。' },
    { chosen: [2], cur: 2, rejected: [], included: 0, desc: '考察 2–3(1)：顶点 2 与 3 不在同一连通分量，选入并合并。' },
    { chosen: [2, 0], cur: 0, rejected: [], included: 0, desc: '考察 1–2(2)：顶点 1 与 2 不在同一连通分量，选入并合并。' },
    { chosen: [2, 0], cur: 1, rejected: [1], included: 0, desc: '考察 1–3(3)：顶点 1 与 3 已连通（1–2–3），加入会形成回路，舍弃（灰色虚线）。' },
    { chosen: [2, 0, 3], cur: 3, rejected: [1], included: 0, desc: '考察 2–4(4)：顶点 2 与 4 不在同一连通分量，选入并合并。' },
    { chosen: [2, 0, 3], cur: 4, rejected: [1, 4], included: 0, desc: '考察 3–4(5)：顶点 3 与 4 已连通（3–2–4），加入会形成回路，舍弃。' },
    { chosen: [2, 0, 3, 5], cur: 5, rejected: [1, 4], included: 0, desc: '考察 3–5(6)：顶点 3 与 5 不在同一连通分量，选入并合并。已选 4 条边（n−1 条），算法结束，总权值 1+2+4+6 = 13。' }
  ];
  function mstSteps(mode) { return mode === 0 ? primSteps : kruskalSteps; }
  function drawMST(ctx, w, h, s) {
    var mode = s.mode, steps = mstSteps(mode), m = steps[s.step];
    var top = 30, bot = 10, padX = 18, r = 17;
    function vp(i) { return { x: padX + mstPos[i][0] * (w - padX * 2), y: top + mstPos[i][1] * (h - top - bot) }; }
    var total = 0;
    m.chosen.forEach(function (ei) { total += mstEdges[ei][2]; });
    mstEdges.forEach(function (e, i) {
      var p = vp(e[0]), q = vp(e[1]), dx = q.x - p.x, dy = q.y - p.y, len = Math.hypot(dx, dy);
      var ux = dx / len, uy = dy / len;
      var start = { x: p.x + ux * (r + 2), y: p.y + uy * (r + 2) };
      var end = { x: q.x - ux * (r + 2), y: q.y - uy * (r + 2) };
      var isCur = i === m.cur, isChosen = m.chosen.indexOf(i) >= 0, isRej = m.rejected.indexOf(i) >= 0;
      var col = isCur ? COL.warningBar : isChosen ? COL.primary : isRej ? COL.n300 : COL.n400;
      var lw = isCur ? 4 : isChosen ? 3.4 : isRej ? 1.6 : 1.8;
      seg(ctx, start, end, col, lw, isRej);
      var off = 11, mx = (p.x + q.x) / 2 - uy * off, my = (p.y + q.y) / 2 + ux * off;
      fillRR(ctx, mx - 11, my - 9, 22, 18, 6, COL.surface);
      T(ctx, e[2], mx, my, 12.5, isCur ? COL.warningDeep : isChosen ? COL.primaryInk : isRej ? COL.inkFaint : COL.ink2, true);
    });
    for (var i = 0; i < 5; i++) {
      var p = vp(i), inSet = mode === 0 && ((m.included >> i) & 1) === 1;
      circleNode(ctx, p.x, p.y, r, inSet ? COL.primaryTint : COL.surface, inSet ? COL.primary : COL.inkFaint, inSet ? 2.4 : 1.6);
      T(ctx, i + 1, p.x, p.y, 14, inSet ? COL.primaryInk : COL.ink, true);
    }
    T(ctx, mode === 0 ? 'Prim：U 中顶点高亮（从顶点 1 出发）' : 'Kruskal：虚线为舍弃的边', 12, 16, 11.5, COL.inkMuted, false, 'left');
    T(ctx, '已选边权值之和：' + total, w - 12, 16, 12, COL.primaryInk, true, 'right');
  }

  var DG = {
    BINARY_SEARCH: { height: 184, steps: bsSteps, draw: drawBS },
    HASH_TABLE: { height: 286, steps: htSteps, draw: drawHT },
    ADJ_LIST_MATRIX: { height: 292, steps: almDesc.map(function (d) { return { desc: d }; }), draw: drawALM },
    HUFFMAN: { height: 302, steps: hfDesc.map(function (d) { return { desc: d }; }), draw: drawHF },
    THREADED_TREE: { height: 262, steps: ttDesc.map(function (d) { return { desc: d }; }), draw: drawTT },
    GRAPH_MATRIX: { height: 282, steps: gmDesc.map(function (d) { return { desc: d }; }), draw: drawGM },
    MST: { height: 250, steps: primSteps, draw: drawMST, mst: true }
  };

  function esc(s) { return String(s).replace(/[&<>"]/g, function (c) { return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' }[c]; }); }

  function mount(container, kind) {
    var def = DG[kind];
    if (!def) { container.innerHTML = ''; return; }
    var state = { step: 0, mode: 0 };
    if (container.__dgResize) window.removeEventListener('resize', container.__dgResize);

    function lastStep() { return (def.mst ? mstSteps(state.mode) : def.steps).length - 1; }
    function desc() { return (def.mst ? mstSteps(state.mode) : def.steps)[state.step].desc; }
    function paint() {
      var cv = container.querySelector('canvas');
      if (!cv) return;
      var dpr = Math.min(window.devicePixelRatio || 1, 3);
      var w = Math.max(200, cv.clientWidth || container.clientWidth || 300);
      cv.width = Math.round(w * dpr); cv.height = Math.round(def.height * dpr);
      cv.style.height = def.height + 'px';
      var ctx = cv.getContext('2d');
      ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
      ctx.clearRect(0, 0, w, def.height);
      def.draw(ctx, w, def.height, state);
    }
    function render() {
      var last = lastStep();
      var header = def.mst
        ? '<div class="dg-header"><button class="dg-btn' + (state.mode === 0 ? ' on' : '') + '" data-dg="mode:0">Prim（从 1 出发）</button><button class="dg-btn' + (state.mode === 1 ? ' on' : '') + '" data-dg="mode:1">Kruskal（边排队）</button></div>'
        : '';
      container.innerHTML = header +
        '<canvas></canvas>' +
        '<p class="dg-desc">' + esc(desc()) + '</p>' +
        '<div class="dg-foot">' +
        (state.step > 0 ? '<button class="dg-btn" data-dg="reset">重来</button>' : '') +
        '<button class="dg-btn' + (state.step < last ? ' on' : '') + '" data-dg="next"' + (state.step >= last ? ' disabled' : '') + '>' + (state.step < last ? '下一步' : '已完成') + '</button>' +
        '</div>';
      paint();
    }
    container.onclick = function (e) {
      var b = e.target.closest('[data-dg]');
      if (!b) return;
      var a = b.getAttribute('data-dg');
      if (a === 'next') { if (state.step < lastStep()) state.step++; }
      else if (a === 'reset') { var m = state.mode; state = { step: 0, mode: m }; }
      else if (a.indexOf('mode:') === 0) { state.mode = +a.slice(5); state.step = 0; }
      else return;
      render();
    };
    container.__dgResize = paint;
    window.addEventListener('resize', paint);
    render();
  }

  window.StudyDiagrams = { mount: mount };
})();
