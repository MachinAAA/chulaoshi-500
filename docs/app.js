/* 褚老师精选500题 · 网页版（PWA）逻辑：与 Android / Windows 桌面端同一题库、同一计分与存档规则 */
(function () {
  'use strict';
  var $ = function (s, r) { return (r || document).querySelector(s); };
  var LETTERS = 'ABCDE';
  var LS = 'chulaoshi_v1';
  var MODE_TITLE = { random: '随机练习', wrong: '刷错题', sequential: '顺序刷题' };
  var LOOKS = {
    db: { tint: '#EBF8FF', ink: '#001994', g: '库' }, ds: { tint: '#EBFFFF', ink: '#006B41', g: '构' },
    iot: { tint: '#FFFCEB', ink: '#6B1C00', g: '物' }, la: { tint: '#FFEBFA', ink: '#8F0225', g: '代' },
    net: { tint: '#EBFFF9', ink: '#047B22', g: '网' }
  };
  var IC = {
    back: '<svg viewBox="0 0 24 24" width="21" height="21" aria-hidden="true"><path d="M15 4.5 7.5 12 15 19.5" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"/></svg>',
    chev: '<svg viewBox="0 0 24 24" width="20" height="20" aria-hidden="true"><path d="M9 5l7 7-7 7" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/></svg>',
    chevW: '<svg viewBox="0 0 24 24" width="24" height="24" aria-hidden="true"><path d="M9 5l7 7-7 7" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"/></svg>',
    gear: '<svg viewBox="0 0 24 24" width="20" height="20" aria-hidden="true"><path fill="currentColor" d="M19.14 12.94c.04-.3.06-.61.06-.94 0-.32-.02-.64-.07-.94l2.03-1.58c.18-.14.23-.41.12-.61l-1.92-3.32c-.12-.22-.37-.29-.59-.22l-2.39.96c-.5-.38-1.03-.7-1.62-.94L14.4 2.81c-.04-.24-.24-.41-.48-.41h-3.84c-.24 0-.43.17-.47.41L9.25 5.35c-.59.24-1.13.57-1.62.94l-2.39-.96c-.22-.08-.47 0-.59.22L2.74 8.87c-.12.21-.08.47.12.61l2.03 1.58c-.05.3-.09.63-.09.94s.02.64.07.94l-2.03 1.58c-.18.14-.23.41-.12.61l1.92 3.32c.12.22.37.29.59.22l2.39-.96c.5.38 1.03.7 1.62.94l.36 2.54c.05.24.24.41.48.41h3.84c.24 0 .44-.17.47-.41l.36-2.54c.59-.24 1.13-.56 1.62-.94l2.39.96c.22.08.47 0 .59-.22l1.92-3.32c.12-.22.07-.47-.12-.61l-2.01-1.58zM12 15.6c-1.98 0-3.6-1.62-3.6-3.6s1.62-3.6 3.6-3.6 3.6 1.62 3.6 3.6-1.62 3.6-3.6 3.6z"/></svg>',
    okc: '<svg viewBox="0 0 24 24" width="34" height="34" aria-hidden="true"><path d="M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20zm-1.2 14.3-4-4 1.4-1.4 2.6 2.6 5.4-5.4 1.4 1.4-6.8 6.8z" fill="currentColor"/></svg>'
  };

  function esc(s) { return String(s == null ? '' : s).replace(/[&<>"]/g, function (c) { return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' }[c]; }); }
  function shuffle(a) { a = a.slice(); for (var i = a.length - 1; i > 0; i--) { var j = Math.floor(Math.random() * (i + 1)); var t = a[i]; a[i] = a[j]; a[j] = t; } return a; }
  function pad2(n) { return n < 10 ? '0' + n : '' + n; }
  function fmtTime(ts) { if (!ts) return '—'; var d = new Date(ts); return pad2(d.getMonth() + 1) + '-' + pad2(d.getDate()) + ' ' + pad2(d.getHours()) + ':' + pad2(d.getMinutes()); }
  function cnt(s, type) { return s.questions.filter(function (q) { return q.type === type; }).length; }
  function maxPts(q) { return q.type === 'single' ? 1 : q.type === 'multi' ? 2 : 0; }
  function lettersOf(idx) { return idx.slice().sort(function (a, b) { return a - b; }).map(function (i) { return LETTERS[i]; }).join('、'); }
  function maskOf(sel) { return sel.reduce(function (a, i) { return a | (1 << i); }, 0); }
  function judge(q, sel) {
    var ans = q.answer || [];
    var a = ans.slice().sort(function (x, y) { return x - y; }).join(','), s = sel.slice().sort(function (x, y) { return x - y; }).join(',');
    if (q.type === 'single') { var ok = s === a; return [ok, ok ? 1 : 0]; }
    if (q.type === 'multi') { if (s === a) return [true, 2]; if (sel.length && sel.every(function (i) { return ans.indexOf(i) >= 0; })) return [false, 1]; return [false, 0]; }
    return [false, 0];
  }
  var CODE_LINE = /^\s*(import\s+\w|from\s+\w+\s+import|def\s+\w+\s*\(|class\s+\w+|return\b|if\b.*:|elif\b.*:|else\s*:|for\b.*:|while\b.*:|print\(|#include|#\s|\/\/|public\s|private\s|static\s|void\s|int\s+\w+|char\s+\w+|float\s+\w+|unsigned\s|sbit\s|System\.out|console\.log|SELECT\b|CREATE\b)/;
  function looksLikeCode(t) { return String(t || '').split('\n').filter(function (l) { return CODE_LINE.test(l); }).length >= 2; }
  function look(id) { return LOOKS[id] || LOOKS.net; }

  /* ---------- 状态与本地存储 ---------- */
  var app = { bank: null, subs: {}, qmap: {}, soundOn: true, wrongs: {}, seq: {}, stack: [{ name: 'home' }], u: {} };
  var Q = null;           // 当前答题页状态
  var modalOpen = false;

  function loadState() {
    try {
      var s = JSON.parse(localStorage.getItem(LS) || '{}');
      app.soundOn = s.soundOn !== false;
      app.wrongs = s.wrongs || {};
      app.seq = s.seq || {};
    } catch (e) { }
  }
  function saveState() { try { localStorage.setItem(LS, JSON.stringify({ soundOn: app.soundOn, wrongs: app.wrongs, seq: app.seq })); } catch (e) { } }
  function recordWrong(sid, qid) {
    var w = app.wrongs[qid], now = Date.now();
    if (w) { w.n = (w.n || 1) + 1; w.at = now; w.fixed = false; w.sid = sid; }
    else app.wrongs[qid] = { sid: sid, n: 1, at: now, fixed: false, fixedAt: 0 };
    saveState();
  }
  function markCorrected(qid) { var w = app.wrongs[qid]; if (w && !w.fixed) { w.fixed = true; w.fixedAt = Date.now(); saveState(); } }
  function removeWrong(qid) { if (app.wrongs[qid]) { delete app.wrongs[qid]; saveState(); } }
  function clearSubjectWrongs(sid) { Object.keys(app.wrongs).forEach(function (q) { if (app.wrongs[q].sid === sid) delete app.wrongs[q]; }); saveState(); }
  function clearAllWrongs() { app.wrongs = {}; saveState(); }
  function clearAllSeqs() { app.seq = {}; saveState(); }
  function seqClear(sid) { if (app.seq[sid]) { delete app.seq[sid]; saveState(); } }
  function wrongCountOf(sid) { return Object.keys(app.wrongs).filter(function (q) { return app.wrongs[q].sid === sid; }).length; }
  function seqSubjectCount() { return Object.keys(app.seq).filter(function (k) { return app.seq[k] && app.seq[k].length; }).length; }

  /* ---------- 音效（WebAudio 合成，无外部文件） ---------- */
  var ac = null;
  function unlockAudio() {
    if (!ac) { try { ac = new (window.AudioContext || window.webkitAudioContext)(); } catch (e) { } }
    if (ac && ac.state === 'suspended') { try { ac.resume(); } catch (e) { } }
  }
  function beep(ok) {
    if (!app.soundOn) return;
    unlockAudio();
    if (!ac) return;
    try {
      var t = ac.currentTime;
      var tone = function (freq, start, dur, type, vol) {
        var o = ac.createOscillator(), g = ac.createGain();
        o.type = type || 'sine'; o.frequency.value = freq;
        g.gain.setValueAtTime(0.0001, t + start);
        g.gain.exponentialRampToValueAtTime(vol || 0.15, t + start + 0.012);
        g.gain.exponentialRampToValueAtTime(0.0001, t + start + dur);
        o.connect(g); g.connect(ac.destination);
        o.start(t + start); o.stop(t + start + dur + 0.03);
      };
      if (ok) { tone(880, 0, 0.12); tone(1318.5, 0.09, 0.2); }
      else { tone(233, 0, 0.2, 'triangle', 0.18); tone(174, 0.14, 0.28, 'triangle', 0.18); }
    } catch (e) { }
  }

  /* ---------- 路由（栈 + History，支持手机返回手势） ---------- */
  function nav(entry) { app.stack.push(entry); try { history.pushState({ d: app.stack.length }, ''); } catch (e) { } render(); }
  function replace(entry) { app.stack[app.stack.length - 1] = entry; try { history.replaceState({ d: app.stack.length }, ''); } catch (e) { } render(); }
  function back() { if (app.stack.length > 1) history.back(); }
  window.addEventListener('popstate', function () {
    if (modalOpen) { closeModalDom(); return; }
    if (app.stack.length > 1) { app.stack.pop(); render(); }
  });

  /* ---------- 弹层 ---------- */
  function openModal(html, center) {
    var m = $('#modal');
    m.innerHTML = html;
    modalOpen = true;
    try { history.pushState({ d: app.stack.length, m: 1 }, ''); } catch (e) { }
    var ov = m.querySelector('.overlay');
    if (ov) ov.addEventListener('click', function (e) { if (e.target === ov) closeModal(); });
  }
  function closeModalDom() { modalOpen = false; $('#modal').innerHTML = ''; }
  function closeModal() { if (!modalOpen) return; if (history.state && history.state.m) history.back(); else closeModalDom(); }
  function dialog(title, text, confirmText, onConfirm, opts) {
    opts = opts || {};
    openModal('<div class="overlay center"><div class="dialog"><h3>' + esc(title) + '</h3><p>' + esc(text) + '</p><div class="d-actions"><button class="d-cancel">' + esc(opts.cancelText || '取消') + '</button><button class="btn ' + (opts.danger ? 'danger' : 'primary') + '" style="width:auto;min-width:92px;padding:0 22px;height:42px">' + esc(confirmText) + '</button></div></div></div>');
    var m = $('#modal');
    m.querySelector('.d-cancel').onclick = closeModal;
    m.querySelector('.d-actions .btn').onclick = function () { closeModal(); if (onConfirm) onConfirm(); };
  }
  var toastT = 0;
  function toast(text) {
    var t = $('#toast'); t.textContent = text; t.hidden = false;
    clearTimeout(toastT); toastT = setTimeout(function () { t.hidden = true; }, 1800);
  }

  /* ---------- 渲染入口 ---------- */
  function render() {
    var top = app.stack[app.stack.length - 1];
    Q = null;
    var v = VIEWS[top.name];
    $('#app').innerHTML = v.html(top);
    if (v.mount) v.mount(top);
    if (top.name !== 'quiz' && top.name !== 'short') window.scrollTo(0, 0);
  }

  /* ================= 通用片段 ================= */
  function emptyHtml(title, desc, btnText, act, data) {
    var attrs = '';
    if (data) Object.keys(data).forEach(function (k) { attrs += ' data-' + k + '="' + esc(data[k]) + '"'; });
    return '<div class="empty"><div class="em-ic">' + IC.okc + '</div><h3>' + esc(title) + '</h3><p>' + esc(desc) + '</p>' +
      (btnText ? '<button class="btn primary" data-act="' + act + '"' + attrs + '>' + esc(btnText) + '</button>' : '') + '</div>';
  }

  /* ================= 首页 ================= */
  function homeHtml() {
    var b = app.bank, wrongs = Object.keys(app.wrongs).length;
    return '<div class="page">' +
      '<div class="home-head"><div class="hh-text"><h1 class="home-title">褚老师精选500题</h1><p class="caption" style="margin-top:2px">' + b.subjects.length + ' 科 · ' + b.totalQuestions + ' 题</p></div>' +
      '<div class="head-actions"><button class="chip-btn' + (app.soundOn ? ' on' : '') + '" data-act="toggleSound"><span class="dot"></span>音效 ' + (app.soundOn ? '开' : '关') + '</button>' +
      '<button class="iconbtn bordered" data-act="openSettings" aria-label="设置">' + IC.gear + '</button></div></div>' +
      '<div class="card stats3"><div class="st"><b>' + b.subjects.length + '</b><span>科目</span></div><div class="st"><b>' + b.totalQuestions + '</b><span>题目总数</span></div><div class="st"><b' + (wrongs ? ' style="color:var(--dangerInk)"' : '') + '>' + wrongs + '</b><span>错题</span></div></div>' +
      '<div class="section-label">选择科目</div>' +
      b.subjects.map(function (s) {
        var lk = look(s.id), wc = wrongCountOf(s.id);
        return '<button class="card tap subject-card" data-act="openSubject" data-id="' + s.id + '">' +
          '<span class="tile" style="background:' + lk.tint + ';color:' + lk.ink + '">' + lk.g + '</span>' +
          '<span class="sc-main"><b>' + esc(s.name) + '</b><span>单选 ' + cnt(s, 'single') + ' · 多选 ' + cnt(s, 'multi') + ' · 简答 ' + cnt(s, 'short') + '</span></span>' +
          '<span class="sc-side"><span class="cnt">' + s.questions.length + ' 题</span>' + (wc ? '<span class="badge b-danger">错题 ' + wc + '</span>' : '') + '</span>' +
          '<span class="chev">' + IC.chev + '</span></button>';
      }).join('') + '<div style="height:16px"></div></div>';
  }

  /* ================= 科目页 ================= */
  function subjectHtml(id) {
    var s = app.subs[id]; if (!s) return '';
    var lk = look(id), wrongN = wrongCountOf(id), obj = s.questions.filter(function (q) { return q.type !== 'short'; }).length;
    var topics = (window.STUDY && window.STUDY[id] || []).length;
    var entries = [
      ['顺', '顺序刷题', obj + ' 题', 'seq'], ['刷', '刷错题', wrongN + ' 题', 'wrong'], ['本', '错题本', wrongN + ' 题', 'wb'],
      ['答', '简答题特训', cnt(s, 'short') + ' 张', 'short'], ['览', '题目总览', s.questions.length + ' 题', 'ov'], ['学', '学习页', topics + ' 个专题', 'study']
    ];
    return '<div class="page"><div class="topbar"><button class="iconbtn" data-act="back" aria-label="返回">' + IC.back + '</button>' +
      '<div class="tb-text"><h1>' + esc(s.name) + '</h1><p>共 ' + s.questions.length + ' 题 · 单选 ' + cnt(s, 'single') + ' · 多选 ' + cnt(s, 'multi') + ' · 简答 ' + cnt(s, 'short') + '</p></div></div>' +
      '<button class="start-card" data-act="startQuiz" data-id="' + id + '"><span class="sc-t"><span class="k">随机组卷</span><h2>开始刷题</h2><p>随机抽取 25 道单选 + 7 道多选，共 32 题</p>' +
      '<span class="pills"><span class="pill">满分 100</span><span class="pill">85 分及格</span><span class="pill">单选 1 分 / 多选 2 分</span></span></span>' +
      '<span class="go">' + IC.chevW + '</span></button>' +
      '<div class="section-label">其他练习</div><div class="entries">' +
      entries.map(function (e) {
        return '<button class="card tap entry" data-act="entry" data-kind="' + e[3] + '" data-id="' + id + '"><span class="tile sm" style="background:' + lk.tint + ';color:' + lk.ink + '">' + e[0] + '</span><b>' + e[1] + '</b><span class="tr">' + e[2] + '</span><span class="chev">' + IC.chev + '</span></button>';
      }).join('') + '</div><div style="height:20px"></div></div>';
  }

  /* ================= 答题 ================= */
  var QT = { random: MODE_TITLE.random, wrong: MODE_TITLE.wrong, sequential: MODE_TITLE.sequential };

  function buildQuiz(sid, mode) {
    var subj = app.subs[sid] || app.bank.subjects[0], qs;
    if (mode === 'random') {
      qs = shuffle(subj.questions.filter(function (q) { return q.type === 'single'; })).slice(0, 25)
        .concat(shuffle(subj.questions.filter(function (q) { return q.type === 'multi'; })).slice(0, 7));
      qs = shuffle(qs);
    } else if (mode === 'wrong') {
      qs = shuffle(subj.questions.filter(function (q) { return app.wrongs[q.id] && app.wrongs[q.id].sid === sid && q.type !== 'short'; })).slice(0, 32);
    } else {
      qs = subj.questions.filter(function (q) { return q.type !== 'short'; });
    }
    var q = { sid: sid, mode: mode, qs: qs, results: {}, pending: {}, index: 0, finished: false, lock: false };
    if (mode === 'sequential') {
      var recs = app.seq[sid] || [];
      recs.forEach(function (r) {
        var qq = null; for (var i = 0; i < qs.length; i++) if (qs[i].id === r[0]) { qq = qs[i]; break; }
        if (!qq) return;
        var sel = []; for (var k = 0; k < qq.options.length; k++) if ((r[1] >> k) & 1) sel.push(k);
        q.results[qq.id] = { sel: sel, correct: r[2] === maxPts(qq), gained: r[2] };
      });
      var answered = Object.keys(q.results).length;
      if (answered) {
        var idx = -1; for (var j = 0; j < qs.length; j++) if (!q.results[qs[j].id]) { idx = j; break; }
        q.index = idx >= 0 ? idx : 0;
        q.finished = qs.length > 0 && qs.every(function (x) { return !!q.results[x.id]; });
      }
    }
    return q;
  }

  function allDone() { return Object.keys(Q.results).length === Q.qs.length; }
  function counts() {
    var c = 0, w = 0, g = 0, mx = 0;
    Q.qs.forEach(function (q) { mx += maxPts(q); var r = Q.results[q.id]; if (r) { g += r.gained; if (r.correct) c++; else w++; } });
    return { correct: c, wrong: w, gained: g, rawMax: mx, answered: c + w };
  }
  function optionState(q, i, sel, judged) {
    if (!judged) return sel.indexOf(i) >= 0 ? 'selected' : '';
    var isAns = q.answer.indexOf(i) >= 0;
    if (isAns) return 'correct';
    if (sel.indexOf(i) >= 0) return 'wrong';
    return 'dimmed';
  }
  function slideHtml(q) {
    var r = Q.results[q.id], judged = !!r, sel = r ? r.sel : (Q.pending[q.id] || []);
    var bt = q.type === 'multi' ? ['多选', 'b-warning'] : q.type === 'single' ? ['单选', 'b-primary'] : ['简答', 'b-primary'];
    var h = '<span class="badge ' + bt[1] + '">' + bt[0] + '</span><div class="q-stem">' + esc(q.stem) + '</div>';
    for (var i = 0; i < q.options.length; i++) {
      var st = optionState(q, i, sel, judged);
      h += '<button class="opt ' + st + '" data-act="pick" data-q="' + q.id + '" data-i="' + i + '"' + (judged ? ' disabled' : '') + '>' +
        '<span class="lt">' + LETTERS[i] + '</span><span class="ot">' + esc(q.options[i]) + '</span>' +
        '<span class="mk">' + (st === 'correct' ? '✓' : st === 'wrong' ? '✕' : '') + '</span></button>';
    }
    if (r) h += feedbackHtml(q, r);
    return h;
  }
  function feedbackHtml(q, r) {
    var partial = q.type === 'multi' && !r.correct && r.gained === 1;
    var cls = r.correct ? '' : partial ? 'warn' : 'bad';
    var title = r.correct ? (q.type === 'multi' ? '回答正确，+2 分' : '回答正确，+1 分') : partial ? '漏选，得 1 分' : '回答错误，本题 0 分';
    var h = '<div class="fb ' + cls + '"><div class="bar"></div><div class="fbc">' +
      '<div class="fbt">' + (r.correct ? '✓' : '✕') + ' ' + title + '</div>' +
      '<div class="fa">正确答案：' + lettersOf(q.answer) + (q.type === 'multi' && !r.correct && r.sel.length ? '    你的选择：' + lettersOf(r.sel) : '') + '</div>';
    if (q.optionNotes && q.optionNotes.length === q.options.length) {
      h += '<div class="fl">逐项解析</div>';
      for (var i = 0; i < q.options.length; i++) {
        var isAns = q.answer.indexOf(i) >= 0, mine = r.sel.indexOf(i) >= 0;
        h += '<div class="fn ' + (isAns ? 'ok' : mine ? 'mine' : '') + '">' + (isAns ? '✓' : '✕') + ' ' + LETTERS[i] + '. ' + esc(q.options[i]) + (mine ? '（你选的）' : '') + ' —— ' + esc(q.optionNotes[i]) + '</div>';
      }
    }
    if (q.analysis) h += '<div class="fl">解析</div><div class="fx">' + esc(q.analysis) + '</div>';
    return h + '</div></div>';
  }
  function bottomHtml() {
    var q = Q.qs[Q.index], r = Q.results[q.id];
    if (!r && q.type === 'multi') { var p = Q.pending[q.id] || []; return '<button class="btn primary" data-act="qConfirm"' + (p.length ? '' : ' disabled') + '>确定</button>'; }
    if (r && allDone()) return '<button class="btn primary" data-act="qResult">查看结果</button>';
    if (r) return '<button class="btn primary" data-act="qNextUnanswered">下一题</button>';
    return '';
  }
  function paintChrome() {
    if (!Q) return;
    var c = counts(), sub = $('#qh-sub'), pr = $('#q-prog'), bd = $('#qh-badge'), qb = $('#qb');
    if (sub) sub.textContent = '第 ' + (Q.index + 1) + ' / ' + Q.qs.length + ' 题 · 已答对 ' + c.correct;
    if (pr) pr.style.width = (Q.qs.length ? (c.answered * 100 / Q.qs.length) : 0) + '%';
    if (bd) bd.textContent = '原始分 ' + c.gained + ' / ' + c.rawMax;
    if (qb) qb.innerHTML = bottomHtml();
  }
  function paintSlide(qid) {
    var i = -1; for (var k = 0; k < Q.qs.length; k++) if (Q.qs[k].id === qid) { i = k; break; }
    if (i < 0) return;
    var el = document.querySelector('.slide[data-i="' + i + '"]');
    if (el) el.innerHTML = slideHtml(Q.qs[i]);
  }
  function goPage(i, smooth) {
    i = Math.max(0, Math.min(Q.qs.length - 1, i));
    var el = $('#pager'); if (!el) return;
    Q.index = i; paintChrome();
    var left = i * el.clientWidth;
    if (smooth === false) { el.scrollLeft = left; return; }
    Q.lock = true;
    try { el.scrollTo({ left: left, behavior: 'smooth' }); } catch (e) { el.scrollLeft = left; }
    clearTimeout(Q.lockT);
    Q.lockT = setTimeout(function () { Q.lock = false; syncIndex(); }, 460);
  }
  function syncIndex() {
    if (!Q || Q.lock || Q.finished) return;
    var el = $('#pager'); if (!el || !el.clientWidth) return;
    var idx = Math.max(0, Math.min(Q.qs.length - 1, Math.round(el.scrollLeft / el.clientWidth)));
    if (idx !== Q.index) { Q.index = idx; paintChrome(); }
  }
  function jumpNext() {
    var n = Q.qs.length;
    for (var k = 1; k <= n; k++) {
      var j = (Q.index + k) % n;
      if (!Q.results[Q.qs[j].id]) { goPage(j); return; }
    }
  }
  function pick(q, i) {
    if (Q.results[q.id]) return;
    if (q.type === 'single') { submit(q, [i]); return; }
    if (q.type === 'multi') {
      var cur = (Q.pending[q.id] || []).slice(), at = cur.indexOf(i);
      if (at >= 0) cur.splice(at, 1); else { cur.push(i); cur.sort(function (a, b) { return a - b; }); }
      if (cur.length) Q.pending[q.id] = cur; else delete Q.pending[q.id];
      paintSlide(q.id); paintChrome();
    }
  }
  function submit(q, sel) {
    if (Q.results[q.id] || !sel || !sel.length) return;
    var j = judge(q, sel);
    Q.results[q.id] = { sel: sel.slice().sort(function (a, b) { return a - b; }), correct: j[0], gained: j[1] };
    delete Q.pending[q.id];
    beep(j[0]);
    if (Q.mode === 'sequential') {
      var recs = [];
      Q.qs.forEach(function (x) { var r = Q.results[x.id]; if (r) recs.push([x.id, maskOf(r.sel), r.gained]); });
      app.seq[Q.sid] = recs; saveState();
    }
    if (j[0]) markCorrected(q.id); else recordWrong(Q.sid, q.id);
    paintSlide(q.id); paintChrome();
  }

  function quizHtml(top) {
    if (!top.q) top.q = buildQuiz(top.id, top.mode);
    Q = top.q;
    var subj = app.subs[Q.sid] || app.bank.subjects[0];
    if (!Q.qs.length) {
      return '<div class="page"><div class="topbar"><button class="iconbtn" data-act="back" aria-label="返回">' + IC.back + '</button><div class="tb-text"><h1>' + esc(subj.name) + '</h1></div></div>' +
        emptyHtml('还没有错题', '答错的题会自动记入错题本。', '返回科目页', 'back') + '</div>';
    }
    if (Q.finished) return resultHtml(subj);
    var c = counts();
    return '<div class="quiz-shell">' +
      '<div class="quiz-head"><button class="iconbtn" data-act="quizExit" aria-label="退出">' + IC.back + '</button>' +
      '<div class="qh-text"><h1>' + QT[Q.mode] + '</h1><p id="qh-sub"></p></div>' +
      (Q.mode === 'sequential' ? '<button class="chip" data-act="quizRestart">重来</button>' : '<span class="badge b-primary" id="qh-badge"></span>') + '</div>' +
      '<div class="progress"><i id="q-prog" style="width:' + (c.answered * 100 / Q.qs.length) + '%"></i></div>' +
      '<div class="pager" id="pager">' + Q.qs.map(function (q, i) { return '<div class="slide" data-i="' + i + '">' + slideHtml(q) + '</div>'; }).join('') + '</div>' +
      '<div class="bottombar" id="qb">' + bottomHtml() + '</div></div>';
  }

  function resultHtml(subj) {
    var c = counts(), n = Q.qs.length;
    var accuracy = n ? Math.round(c.correct * 100 / n) : 0, score = c.rawMax ? Math.round(c.gained * 100 / c.rawMax) : 0, passed = score >= 85;
    var wrongs = Q.qs.filter(function (q) { return Q.results[q.id] && !Q.results[q.id].correct; }).map(function (q) { return { q: q, r: Q.results[q.id] }; });
    var hero = Q.mode === 'wrong'
      ? '<div class="ov">正确率</div><div class="score-big' + (accuracy >= 80 ? '' : ' fail') + '"><b>' + accuracy + '</b><span>%</span></div><div class="sum">答对 ' + c.correct + ' 题 / 共 ' + n + ' 题 · 答错 ' + c.wrong + ' 题</div>'
      : '<div class="ov">本次得分</div><div class="score-big' + (passed ? '' : ' fail') + '"><b>' + score + '</b><span>分</span></div>' +
      '<span class="badge ' + (passed ? 'b-success' : 'b-danger') + '">' + (passed ? '及格' : '未及格（差 ' + (85 - score) + ' 分）') + '</span>' +
      '<div class="sum">答对 ' + c.correct + ' 题 · 答错 ' + c.wrong + ' 题 · 原始分 ' + c.gained + ' / ' + c.rawMax + '</div>';
    var wl = wrongs.length
      ? '<div class="section-label">答错 ' + wrongs.length + ' 题（已存入错题本）</div>' + wrongs.map(function (x) {
        return '<div class="card wrong-item"><div class="wq"><span class="badge b-danger">' + (x.q.type === 'multi' ? '多选' : '单选') + '</span><div class="ws">' + esc(x.q.stem) + '</div></div>' +
          '<div class="wa">正确答案：<b>' + lettersOf(x.q.answer) + '</b> · 本题得 ' + x.r.gained + ' 分</div></div>';
      }).join('')
      : '<div class="card" style="margin-top:14px;text-align:center;padding:26px 16px"><span class="badge b-success" style="font-size:13px;padding:4px 12px">全部答对</span><p class="caption" style="margin-top:8px">本次没有答错的题目</p></div>';
    return '<div class="page" style="padding-top:calc(6px + var(--top-safe))">' +
      '<div class="topbar"><button class="iconbtn" data-act="resultBack" aria-label="返回">' + IC.back + '</button><div class="tb-text"><h1>' + (Q.mode === 'wrong' ? '刷错题结果' : '本次成绩') + '</h1><p>' + esc(subj.name) + '</p></div></div>' +
      '<div class="card score-card">' + hero + '</div>' +
      '<div class="result-actions"><button class="btn primary" data-act="retryQuiz">' + (Q.mode === 'sequential' ? '重新刷一遍' : '再刷一组') + '</button>' +
      '<button class="btn secondary" data-act="openWrongBook">查看错题本</button><button class="btn text" data-act="resultBack">返回科目页</button></div>' +
      wl + '<div style="height:20px"></div></div>';
  }

  function initPager() {
    var el = $('#pager'); if (!el) return;
    el.scrollLeft = Q.index * el.clientWidth;
    var raf = 0;
    el.addEventListener('scroll', function () {
      if (raf) return;
      raf = requestAnimationFrame(function () { raf = 0; syncIndex(); });
    }, { passive: true });
    paintChrome();
    window.scrollTo(0, 0);
  }

  /* ================= 错题本 ================= */
  function wrongbookHtml(id) {
    var s = app.subs[id]; if (!s) return '';
    var rows = Object.keys(app.wrongs).filter(function (qid) { return app.wrongs[qid].sid === id && app.qmap[qid]; })
      .map(function (qid) { return { qid: qid, w: app.wrongs[qid], q: app.qmap[qid] }; })
      .sort(function (a, b) { return b.w.at - a.w.at; });
    var f = app.u.wbFilter || 0;
    var shown = rows.filter(function (r) { return f === 1 ? !r.w.fixed : f === 2 ? r.w.fixed : true; });
    var nTodo = rows.filter(function (r) { return !r.w.fixed; }).length, nDone = rows.length - nTodo;
    var body;
    if (!rows.length) body = emptyHtml('还没有错题', '答错的题会自动记入错题本。', '开始刷题', 'startQuiz', { id: id });
    else body = '<div class="chip-row" style="padding-left:0;padding-right:0;margin-top:2px">' +
      '<button class="chip' + (f === 0 ? ' sel' : '') + '" data-act="wbFilter" data-f="0">全部 ' + rows.length + '</button>' +
      '<button class="chip' + (f === 1 ? ' sel' : '') + '" data-act="wbFilter" data-f="1">未订正 ' + nTodo + '</button>' +
      '<button class="chip' + (f === 2 ? ' sel' : '') + '" data-act="wbFilter" data-f="2">已订正 ' + nDone + '</button></div>' +
      '<div class="wlist">' + (shown.length ? shown.map(function (r) {
        return '<button class="card tap wrow" data-act="wbOpen" data-qid="' + r.qid + '"><div class="wr-top"><span class="badge b-danger">错题 ' + (r.w.n || 1) + ' 次</span>' +
          '<span class="badge ' + (r.w.fixed ? 'b-success' : 'b-warning') + '">' + (r.w.fixed ? '已订正' : '未订正') + '</span><span class="wr-time">' + fmtTime(r.w.at) + '</span></div>' +
          '<div class="wr-stem">' + esc(r.q.stem) + '</div></button>';
      }).join('') : '<p class="caption" style="padding:20px 4px">' + (f === 1 ? '没有未订正的错题' : '还没有已订正的错题') + '</p>') + '</div>';
    return '<div class="page"><div class="topbar"><button class="iconbtn" data-act="back" aria-label="返回">' + IC.back + '</button>' +
      '<div class="tb-text"><h1>错题本</h1><p>' + esc(s.name) + ' · 共 ' + rows.length + ' 题 · 未订正 ' + nTodo + '</p></div>' +
      (rows.length ? '<button class="chip" style="color:var(--danger);border-color:transparent;background:transparent" data-act="wbClearAsk">清空</button>' : '') + '</div>' +
      body + '<div style="height:20px"></div></div>';
  }
  function detailHtml(q, w) {
    var h = '<div class="detail-head"><span class="badge b-danger">错题 ' + (w.n || 1) + ' 次</span><span class="badge ' + (w.fixed ? 'b-success' : 'b-warning') + '">' + (w.fixed ? '已订正' : '未订正') + '</span><span class="dt">最近答错 ' + fmtTime(w.at) + '</span></div>' +
      '<div class="detail-stem">' + esc(q.stem) + '</div>';
    for (var i = 0; i < q.options.length; i++) {
      var isAns = q.answer.indexOf(i) >= 0, note = (q.optionNotes && q.optionNotes[i]) || '';
      h += '<div class="dopt' + (isAns ? ' ans' : '') + '"><span class="dl">' + LETTERS[i] + '</span><div class="dc"><div class="do">' + esc(q.options[i]) + '</div>' +
        (note ? '<div class="dn">' + (isAns ? '✓ ' : '✕ ') + esc(note) + '</div>' : '') + '</div>' + (isAns ? '<span class="dm">✓</span>' : '') + '</div>';
    }
    h += '<div class="divider"></div><div class="ans-line">正确答案：' + lettersOf(q.answer) + '</div>';
    if (q.analysis) h += '<div class="an-label">解析</div><div class="an-text">' + esc(q.analysis) + '</div>';
    h += '<div class="btn-row" style="margin-top:18px"><button class="btn danger sm" id="wb-rm">移出错题本</button><button class="btn text sm" id="wb-close" style="flex:none;padding:0 18px">关闭</button></div>';
    return h;
  }

  /* ================= 简答题特训 ================= */
  function shortHtml(id) {
    var s = app.subs[id]; if (!s) return '';
    var shorts = s.questions.filter(function (q) { return q.type === 'short'; });
    if (!shorts.length) {
      return '<div class="page"><div class="topbar"><button class="iconbtn" data-act="back" aria-label="返回">' + IC.back + '</button><div class="tb-text"><h1>简答题特训</h1><p>' + esc(s.name) + '</p></div></div>' +
        emptyHtml('本科目暂无简答题', '这个科目的题库里没有需要保留成简答题的内容。', '返回科目页', 'back') + '</div>';
    }
    return '<div class="quiz-shell"><div class="quiz-head"><button class="iconbtn" data-act="back" aria-label="返回">' + IC.back + '</button>' +
      '<div class="qh-text"><h1>简答题特训</h1><p>' + esc(s.name) + ' · 共 ' + shorts.length + ' 张卡片</p></div>' +
      '<span class="badge b-primary" id="sh-idx">1 / ' + shorts.length + '</span></div>' +
      '<div class="short-pager" id="shp">' + shorts.map(function (q) {
        return '<div class="short-slide"><div class="short-card"><span class="badge b-primary">题目</span><div class="stem">' + esc(q.stem) + '</div>' +
          '<div class="divider"></div><span class="badge b-success">答案</span><div class="ans-text' + (looksLikeCode(q.answerText) ? ' code' : '') + '" style="margin-top:12px">' + esc(q.answerText) + '</div></div></div>';
      }).join('') + '</div></div>';
  }

  /* ================= 题目总览 ================= */
  function overviewHtml(id) {
    var s = app.subs[id]; if (!s) return '';
    var f = app.u.ovFilter || 0;
    var count = { single: cnt(s, 'single'), multi: cnt(s, 'multi'), short: cnt(s, 'short') };
    var list = f === 0 ? s.questions : s.questions.filter(function (q) { return q.type === (f === 1 ? 'single' : f === 2 ? 'multi' : 'short'); });
    var ord = {}; s.questions.forEach(function (q, i) { ord[q.id] = i + 1; });
    var cards = list.map(function (q) {
      var multi = q.type === 'multi', short = q.type === 'short';
      var h = '<div class="card ov-card"><div class="ov-top"><span class="ov-no">#' + ('00' + ord[q.id]).slice(-3) + '</span>' +
        '<span class="badge ' + (multi ? 'b-warning' : 'b-primary') + '">' + (multi ? '多选' : short ? '简答' : '单选') + '</span>' +
        (short ? '' : '<span class="ans">答案 ' + lettersOf(q.answer) + '</span>') + '</div><div class="ov-stem">' + esc(q.stem) + '</div>';
      if (short) {
        h += '<div class="ov-short' + (looksLikeCode(q.answerText) ? ' code' : '') + '">' + esc(q.answerText) + '</div>';
      } else {
        for (var i = 0; i < q.options.length; i++) {
          var isAns = q.answer.indexOf(i) >= 0, note = (q.optionNotes && q.optionNotes[i]) || '';
          h += '<div class="opt-line' + (isAns ? ' ans' : '') + '"><span class="ol">' + LETTERS[i] + '</span><div class="oc"><div class="oo">' + esc(q.options[i]) + '</div>' +
            (note ? '<div class="on">' + (isAns ? '✓ ' : '✕ ') + esc(note) + '</div>' : '') + '</div>' + (isAns ? '<span class="om">✓</span>' : '') + '</div>';
        }
        if (q.analysis) h += '<div class="divider"></div><div class="an-label" style="margin:4px 0 2px">解析</div><div class="an-text">' + esc(q.analysis) + '</div>';
      }
      return h + '</div>';
    }).join('');
    return '<div class="page"><div class="topbar"><button class="iconbtn" data-act="back" aria-label="返回">' + IC.back + '</button>' +
      '<div class="tb-text"><h1>题目总览</h1><p>' + esc(s.name) + ' · 共 ' + s.questions.length + ' 题</p></div></div>' +
      '<div class="chip-row" style="padding-left:0;padding-right:0">' +
      '<button class="chip' + (f === 0 ? ' sel' : '') + '" data-act="ovFilter" data-f="0">全部 ' + s.questions.length + '</button>' +
      '<button class="chip' + (f === 1 ? ' sel' : '') + '" data-act="ovFilter" data-f="1">单选 ' + count.single + '</button>' +
      '<button class="chip' + (f === 2 ? ' sel' : '') + '" data-act="ovFilter" data-f="2">多选 ' + count.multi + '</button>' +
      '<button class="chip' + (f === 3 ? ' sel' : '') + '" data-act="ovFilter" data-f="3">简答 ' + count.short + '</button></div>' +
      '<div style="margin-top:12px">' + cards + '</div><div style="height:20px"></div></div>';
  }

  /* ================= 学习页 ================= */
  function studyHtml(id) {
    var s = app.subs[id]; if (!s) return '';
    var topics = (window.STUDY && window.STUDY[id]) || [], lk = look(id);
    var body = topics.length ? topics.map(function (t, i) {
      return '<button class="card tap topic-card" data-act="openTopic" data-id="' + id + '" data-tid="' + t.id + '">' +
        '<span class="num" style="background:' + lk.tint + ';color:' + lk.ink + '">' + pad2(i + 1) + '</span><b>' + esc(t.title) + '</b>' +
        (t.diagram ? '<span class="badge b-primary">示意图</span>' : '') + '<span class="chev">' + IC.chev + '</span></button>';
    }).join('') : '<p class="caption" style="padding:20px 4px">本科目暂无学习专题。</p>';
    return '<div class="page"><div class="topbar"><button class="iconbtn" data-act="back" aria-label="返回">' + IC.back + '</button>' +
      '<div class="tb-text"><h1>学习页</h1><p>' + esc(s.name) + ' · ' + topics.length + ' 个专题</p></div></div>' + body + '<div style="height:20px"></div></div>';
  }
  function topicHtml(top) {
    var topics = (window.STUDY && window.STUDY[top.id]) || [], topic = null;
    for (var i = 0; i < topics.length; i++) if (topics[i].id === top.tid) topic = topics[i];
    if (!topic) return '<div class="page"><div class="topbar"><button class="iconbtn" data-act="back" aria-label="返回">' + IC.back + '</button><div class="tb-text"><h1>学习页</h1></div></div>' + emptyHtml('专题不存在', '返回学习页重新选择。', '返回', 'back') + '</div>';
    var h = '<div class="page"><div class="topbar"><button class="iconbtn" data-act="back" aria-label="返回">' + IC.back + '</button>' +
      '<div class="tb-text"><h1>学习页</h1><p>' + esc(topic.title) + '</p></div></div><div class="topic-body"><h1>' + esc(topic.title) + '</h1><p class="intro">' + esc(topic.intro) + '</p>';
    if (topic.diagram) h += '<div class="section-label">示意图</div><div class="card diagram-card" id="dg-host"></div>' + (topic.cap ? '<p class="diagram-cap">' + esc(topic.cap) + '</p>' : '');
    topic.sections.forEach(function (sec) { h += '<div class="sec"><h3>' + esc(sec.h) + '</h3><p>' + esc(sec.b) + '</p></div>'; });
    return h + '<div style="height:36px"></div></div></div>';
  }

  /* ================= 设置 ================= */
  function settingsHtml() {
    var wrongN = Object.keys(app.wrongs).length, seqN = seqSubjectCount();
    return '<div class="page"><div class="topbar"><button class="iconbtn" data-act="back" aria-label="返回">' + IC.back + '</button>' +
      '<div class="tb-text"><h1>设置</h1><p>音效、本地数据与安装说明</p></div></div>' +
      '<div class="card set-card"><div class="set-row"><div class="sr-main"><b>答题音效</b><span>答对、答错时播放提示音</span></div>' +
      '<button class="switch' + (app.soundOn ? ' on' : '') + '" data-act="toggleSound" aria-label="音效开关"><i></i></button></div></div>' +

      '<div class="section-label">数据与存储</div><div class="card set-card">' +
      '<div class="kv"><b>保存位置</b><span>仅保存在当前浏览器（本机），不会上传</span></div><div class="divider" style="margin:2px 0"></div>' +
      '<div class="kv"><b>错题本</b><span>' + wrongN + ' 题</span></div><div class="divider" style="margin:2px 0"></div>' +
      '<div class="kv"><b>顺序刷题存档</b><span>' + seqN + ' 个科目</span></div>' +
      '<div class="btn-row" style="margin-top:12px;flex-wrap:wrap"><button class="btn danger sm" style="flex:1;min-width:130px"' + (wrongN ? '' : ' disabled') + ' data-act="clearWrongsAsk">清空全部错题</button>' +
      '<button class="btn secondary sm" style="flex:1;min-width:130px"' + (seqN ? '' : ' disabled') + ' data-act="clearSeqsAsk">清空顺序刷题存档</button></div>' +
      '<p class="set-note">清除后无法恢复。清理浏览器（Safari「网站数据」）也会清空这些记录；错题本与顺序刷题存档在手机 App、桌面版与网页版之间互不相通。</p></div>' +

      '<div class="section-label">添加到主屏幕（像 App 一样使用）</div><div class="card set-card">' +
      '<div class="kv"><b>iPhone</b><span>用 Safari 打开本页 → 点底部「分享」按钮 → 选择「添加到主屏幕」。之后从桌面图标打开，可全屏使用并离线刷题。</span></div><div class="divider" style="margin:2px 0"></div>' +
      '<div class="kv"><b>Android</b><span>用 Chrome 打开本页 → 右上角菜单 → 「安装应用」或「添加到主屏幕」。</span></div>' +
      '<p class="set-note">首次打开后题库会缓存到本机，之后没有网络也能刷题。</p></div>' +

      '<div class="section-label">关于</div><div class="card set-card"><div class="about-row">' +
      '<span class="tile" style="background:var(--primary);color:#fff">褚</span><div><b>褚老师精选500题 · 网页版</b>' +
      '<span>版本 1.0.0 · ' + app.bank.subjects.length + ' 科 · ' + app.bank.totalQuestions + ' 题</span>' +
      '<span>与手机 App、Windows 桌面版同一个题库，功能一致。</span></div></div></div><div style="height:24px"></div></div>';
  }

  /* ================= 各视图 ================= */
  var VIEWS = {
    home: { html: homeHtml },
    subject: { html: function (t) { return subjectHtml(t.id); } },
    quiz: { html: quizHtml, mount: function () { if (Q && !Q.finished && Q.qs.length) initPager(); } },
    wrongbook: { html: function (t) { return wrongbookHtml(t.id); } },
    short: {
      html: function (t) { return shortHtml(t.id); },
      mount: function () {
        var el = $('#shp'), badge = $('#sh-idx'); if (!el) return;
        var n = el.children.length, raf = 0;
        el.addEventListener('scroll', function () {
          if (raf) return;
          raf = requestAnimationFrame(function () { raf = 0; var i = Math.max(0, Math.min(n - 1, Math.round(el.scrollLeft / el.clientWidth))); if (badge) badge.textContent = (i + 1) + ' / ' + n; });
        }, { passive: true });
        window.scrollTo(0, 0);
      }
    },
    overview: { html: function (t) { return overviewHtml(t.id); } },
    study: { html: function (t) { return studyHtml(t.id); } },
    topic: {
      html: topicHtml,
      mount: function (t) {
        var host = $('#dg-host'); if (!host) return;
        var topics = (window.STUDY && window.STUDY[t.id]) || [];
        for (var i = 0; i < topics.length; i++) if (topics[i].id === t.tid && topics[i].diagram) { window.StudyDiagrams.mount(host, topics[i].diagram); break; }
      }
    },
    settings: { html: settingsHtml }
  };

  /* ================= 交互动作 ================= */
  var ACTIONS = {
    back: function () { back(); },
    openSettings: function () { nav({ name: 'settings' }); },
    toggleSound: function () { app.soundOn = !app.soundOn; saveState(); unlockAudio(); render(); },
    openSubject: function (d) { nav({ name: 'subject', id: d.id }); },
    startQuiz: function (d) { nav({ name: 'quiz', id: d.id, mode: 'random' }); },
    entry: function (d) {
      var id = d.id;
      if (d.kind === 'seq') nav({ name: 'quiz', id: id, mode: 'sequential' });
      else if (d.kind === 'wrong') nav({ name: 'quiz', id: id, mode: 'wrong' });
      else if (d.kind === 'wb') { app.u.wbFilter = 0; nav({ name: 'wrongbook', id: id }); }
      else if (d.kind === 'short') nav({ name: 'short', id: id });
      else if (d.kind === 'ov') { app.u.ovFilter = 0; nav({ name: 'overview', id: id }); }
      else if (d.kind === 'study') nav({ name: 'study', id: id });
    },
    openTopic: function (d) { nav({ name: 'topic', id: d.id, tid: d.tid }); },

    /* 答题页 */
    pick: function (d) { if (!Q) return; var q = null; for (var i = 0; i < Q.qs.length; i++) if (Q.qs[i].id === d.q) { q = Q.qs[i]; break; } if (q) pick(q, +d.i); },
    qConfirm: function () { if (Q) submit(Q.qs[Q.index], (Q.pending[Q.qs[Q.index].id] || []).slice()); },
    qNextUnanswered: function () { if (Q) jumpNext(); },
    qResult: function () { if (Q) { Q.finished = true; render(); } },
    quizExit: function () {
      if (!Q) { back(); return; }
      dialog(Q.mode === 'sequential' ? '退出顺序刷题？' : '退出本次练习？',
        Q.mode === 'sequential' ? '进度与已得分数已按题保存，下次进入可继续/回看已答题目；答错的题已记入错题本。' : '已答错的题已自动记入错题本；本次作答进度和未提交的得分不会保留。',
        '退出', function () { back(); }, { danger: true });
    },
    quizRestart: function () {
      if (!Q) return;
      dialog('从头重刷？', '当前顺序刷题的全部已答记录与得分将清零，从第 1 题重新开始。已记入错题本的错题不受影响。', '重新开始', function () {
        seqClear(Q.sid); var top = app.stack[app.stack.length - 1]; top.q = buildQuiz(top.id, 'sequential'); render();
      }, { danger: true });
    },
    resultBack: function () { back(); },
    retryQuiz: function () {
      var top = app.stack[app.stack.length - 1];
      if (top.name !== 'quiz') return;
      if (top.mode === 'sequential') seqClear(top.id);
      top.q = buildQuiz(top.id, top.mode); render();
    },
    openWrongBook: function () { var top = app.stack[app.stack.length - 1]; replace({ name: 'wrongbook', id: top.id }); },

    /* 错题本 */
    wbFilter: function (d) { app.u.wbFilter = +d.f; render(); },
    wbOpen: function (d) {
      var q = app.qmap[d.qid], w = app.wrongs[d.qid]; if (!q || !w) return;
      openModal('<div class="overlay"><div class="sheet">' + detailHtml(q, w) + '</div></div>');
      var rm = $('#wb-rm'), cl = $('#wb-close');
      if (rm) rm.onclick = function () { closeModal(); removeWrong(d.qid); render(); };
      if (cl) cl.onclick = closeModal;
    },
    wbClearAsk: function () {
      var top = app.stack[app.stack.length - 1], s = app.subs[top.id], n = wrongCountOf(top.id);
      dialog('清空错题本？', '将删除「' + s.name + '」错题本里的全部 ' + n + ' 道题，包括已订正记录，且无法恢复。', '清空', function () {
        clearSubjectWrongs(top.id); app.u.wbFilter = 0; render();
      }, { danger: true });
    },

    /* 总览 */
    ovFilter: function (d) { app.u.ovFilter = +d.f; render(); },

    /* 设置 */
    clearWrongsAsk: function () {
      dialog('清空全部错题？', '将删除全部 ' + Object.keys(app.wrongs).length + ' 道错题及订正记录，且无法恢复。', '清空', function () { clearAllWrongs(); render(); }, { danger: true });
    },
    clearSeqsAsk: function () {
      dialog('清空顺序刷题存档？', '将清除 ' + seqSubjectCount() + ' 个科目的顺序刷题进度与得分，已记入错题本的错题不受影响。', '清空', function () { clearAllSeqs(); render(); }, { danger: true });
    }
  };

  document.addEventListener('click', function (e) {
    if (modalOpen) return;
    var el = e.target.closest ? e.target.closest('[data-act]') : null;
    if (!el) return;
    var fn = ACTIONS[el.getAttribute('data-act')];
    if (fn) { e.preventDefault(); fn(el.dataset, el); }
  });
  document.addEventListener('touchstart', unlockAudio, { passive: true, once: true });

  document.addEventListener('keydown', function (e) {
    if (modalOpen) { if (e.key === 'Escape') { closeModal(); e.preventDefault(); } return; }
    var top = app.stack[app.stack.length - 1]; if (!top) return;
    if (top.name === 'short') {
      var sp = $('#shp');
      if (sp && (e.key === 'ArrowRight' || e.key === 'ArrowLeft')) { e.preventDefault(); sp.scrollBy({ left: (e.key === 'ArrowRight' ? 1 : -1) * sp.clientWidth, behavior: 'smooth' }); }
      else if (e.key === 'Escape') { back(); e.preventDefault(); }
      return;
    }
    if (top.name !== 'quiz' || !Q || Q.finished || !Q.qs.length) return;
    var q = Q.qs[Q.index], r = Q.results[q.id];
    if (e.key >= '1' && e.key <= '5') { var i = +e.key - 1; if (i < q.options.length) { pick(q, i); e.preventDefault(); } }
    else if (e.key === 'ArrowRight') { goPage(Q.index + 1); e.preventDefault(); }
    else if (e.key === 'ArrowLeft') { goPage(Q.index - 1); e.preventDefault(); }
    else if (e.key === 'Enter') {
      e.preventDefault();
      if (!r && q.type === 'multi') submit(q, (Q.pending[q.id] || []).slice());
      else if (r && allDone()) { Q.finished = true; render(); }
      else if (r) jumpNext();
    } else if (e.key === 'Escape') { ACTIONS.quizExit(); e.preventDefault(); }
  });

  window.addEventListener('resize', function () {
    if (!Q || Q.finished) return;
    var el = $('#pager'); if (!el) return;
    clearTimeout(Q.rzT);
    Q.rzT = setTimeout(function () { el.scrollLeft = Q.index * el.clientWidth; }, 80);
  });

  /* ---------- 启动 ---------- */
  function boot() {
    loadState();
    try { history.replaceState({ d: 1 }, ''); } catch (e) { }
    fetch('questions.json', { cache: 'no-cache' }).then(function (r) { if (!r.ok) throw new Error('HTTP ' + r.status); return r.json(); }).then(function (data) {
      app.bank = data;
      data.totalQuestions = 0;
      data.subjects.forEach(function (s) {
        app.subs[s.id] = s; data.totalQuestions += s.questions.length;
        s.questions.forEach(function (q) { app.qmap[q.id] = q; });
      });
      render();
    }).catch(function (err) {
      $('#app').innerHTML = '<div class="empty"><div class="em-ic">' + IC.okc + '</div><h3>题库加载失败</h3><p>请检查网络后刷新重试。<br>' + esc(String(err && err.message || err)) + '</p></div>';
    });
    if ('serviceWorker' in navigator) {
      window.addEventListener('load', function () { try { navigator.serviceWorker.register('./sw.js').catch(function () { }); } catch (e) { } });
    }
  }
  boot();
})();
