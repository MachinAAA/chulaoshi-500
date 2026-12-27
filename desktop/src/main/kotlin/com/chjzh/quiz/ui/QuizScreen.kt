package com.chjzh.quiz.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chjzh.quiz.desktop.AnswerRecord
import com.chjzh.quiz.desktop.AppStore
import com.chjzh.quiz.desktop.QType
import com.chjzh.quiz.desktop.Question
import com.chjzh.quiz.desktop.QuizMode
import com.chjzh.quiz.desktop.SoundEngine
import com.chjzh.quiz.desktop.Subject
import com.chjzh.quiz.desktop.WrongEntity
import com.chjzh.quiz.desktop.drawPool
import com.chjzh.quiz.desktop.judge
import com.chjzh.quiz.desktop.lettersOf
import com.chjzh.quiz.desktop.maskOf
import com.chjzh.quiz.desktop.maxPoints
import com.chjzh.quiz.desktop.RegisterKeys
import com.chjzh.quiz.ui.theme.C
import com.chjzh.quiz.ui.theme.R
import com.chjzh.quiz.ui.theme.S
import com.chjzh.quiz.ui.theme.T
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private fun quizModeTitle(mode: QuizMode): String = when (mode) {
    QuizMode.RANDOM -> "随机练习"
    QuizMode.WRONG -> "刷错题"
    QuizMode.SEQUENTIAL -> "顺序刷题"
}

/**
 * 答题页（桌面重排）：左栏题目 + 底部主按钮，右栏答题卡 + 统计。
 * 键盘：1–4 作答、←/→ 切题、Enter 确定/下一题/查看结果、Esc 退出。
 * 与手机端规则一致：已答题只读回看、未答题可作答、可跳过；全部答完才出成绩。
 */
@Composable
fun QuizScreen(
    subject: Subject,
    mode: QuizMode,
    wrong: List<WrongEntity>,
    store: AppStore,
    onExit: () -> Unit,
    onOpenWrongBook: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var round by remember { mutableIntStateOf(0) }
    val questions = remember(subject.id, round) { drawPool(subject, mode, wrong) }
    val initRecords = remember(subject.id, round) { if (mode == QuizMode.SEQUENTIAL) store.seqLoad(subject.id) else null }

    // 已判题结果（按题目保存，可跨页只读回看）；未判的多选勾选暂存在 pending
    val results = remember(subject.id, round) {
        mutableStateMapOf<String, AnswerRecord>().apply {
            initRecords?.forEach { rec ->
                val qq = questions.firstOrNull { it.id == rec.first } ?: return@forEach
                val sel = qq.options.indices.filter { (rec.second shr it) and 1 == 1 }.toSet()
                put(qq.id, AnswerRecord(qq, sel, rec.third == maxPoints(qq), rec.third))
            }
        }
    }
    val pending = remember(subject.id, round) { mutableStateMapOf<String, Set<Int>>() }
    val startPage = remember(subject.id, round) {
        if (initRecords != null && initRecords.isNotEmpty()) {
            val firstUnanswered = questions.indexOfFirst { qq -> initRecords.none { it.first == qq.id } }
            if (firstUnanswered >= 0) firstUnanswered else 0
        } else 0
    }
    val initComplete = remember(subject.id, round) {
        mode == QuizMode.SEQUENTIAL && !initRecords.isNullOrEmpty() && questions.all { qq -> initRecords.any { it.first == qq.id } }
    }
    var finished by remember(subject.id, round) { mutableStateOf(initComplete) }
    var showExitDialog by remember { mutableStateOf(false) }
    var showRestartDialog by remember { mutableStateOf(false) }
    var pagerRef by remember(subject.id, round) { mutableStateOf<PagerState?>(null) }

    val answered = results.size
    val allDone = answered == questions.size
    val correctCount = results.values.count { it.correct }
    val wrongCount = answered - correctCount
    val gainedTotal = results.values.fold(0) { acc, r -> acc + r.gained }
    val rawMax = questions.fold(0) { acc, qq -> acc + maxPoints(qq) }

    fun submitFor(qq: Question, sel: Set<Int>) {
        if (results.containsKey(qq.id)) return
        if (sel.isEmpty()) return
        val (ok, pts) = judge(qq, sel)
        results[qq.id] = AnswerRecord(qq, sel, ok, pts)
        pending.remove(qq.id)
        if (ok) SoundEngine.playCorrect(store.soundOn.value) else SoundEngine.playWrong(store.soundOn.value)
        if (ok) store.markCorrected(qq.id) else store.recordWrong(subject.id, qq.id)
        if (mode == QuizMode.SEQUENTIAL) {
            store.seqSave(subject.id, results.values.map { Triple(it.q.id, maskOf(it.selected), it.gained) })
        }
    }

    fun choose(qq: Question, i: Int) {
        if (i !in qq.options.indices || results.containsKey(qq.id)) return
        if (qq.type == QType.SINGLE) {
            submitFor(qq, setOf(i))
        } else if (qq.type == QType.MULTI) {
            val cur = pending[qq.id] ?: emptySet()
            pending[qq.id] = if (i in cur) cur - i else cur + i
        }
    }

    fun jumpToNextUnanswered(pager: PagerState) {
        val n = questions.size
        for (k in 1..n) {
            val j = (pager.currentPage + k) % n
            if (!results.containsKey(questions[j].id)) {
                scope.launch { pager.animateScrollToPage(j) }
                return
            }
        }
    }

    fun exitResult() {
        if (mode == QuizMode.SEQUENTIAL) store.seqClear(subject.id)
        onExit()
    }

    RegisterKeys { ev ->
        if (ev.type != KeyEventType.KeyDown) return@RegisterKeys false
        if (showExitDialog || showRestartDialog) {
            if (ev.key == Key.Escape) { showExitDialog = false; showRestartDialog = false }
            return@RegisterKeys true
        }
        if (finished) return@RegisterKeys false
        val pager = pagerRef ?: return@RegisterKeys false
        val page = pager.currentPage
        val qq = questions.getOrNull(page) ?: return@RegisterKeys false
        val res = results[qq.id]
        when (ev.key) {
            Key.One, Key.NumPad1 -> { choose(qq, 0); true }
            Key.Two, Key.NumPad2 -> { choose(qq, 1); true }
            Key.Three, Key.NumPad3 -> { choose(qq, 2); true }
            Key.Four, Key.NumPad4 -> { choose(qq, 3); true }
            Key.Five, Key.NumPad5 -> { choose(qq, 4); true }
            Key.DirectionLeft -> {
                if (page > 0) scope.launch { pager.animateScrollToPage(page - 1) }
                true
            }
            Key.DirectionRight -> {
                if (page < questions.lastIndex) scope.launch { pager.animateScrollToPage(page + 1) }
                true
            }
            Key.Enter, Key.NumPadEnter -> {
                when {
                    res == null && qq.type == QType.MULTI -> submitFor(qq, pending[qq.id] ?: emptySet())
                    res != null && allDone -> finished = true
                    res != null && !allDone -> jumpToNextUnanswered(pager)
                }
                true
            }
            Key.Escape -> { showExitDialog = true; true }
            else -> false
        }
    }

    if (questions.isEmpty()) {
        PagePane(760.dp) {
            Column(Modifier.fillMaxSize()) {
                TopBar(title = subject.name, onBack = onExit)
                EmptyState(
                    title = "还没有错题",
                    desc = "答错的题会自动记入错题本。",
                    actionText = "返回科目页",
                    onAction = onExit,
                )
            }
        }
        return
    }

    if (finished) {
        val wrongs = questions.mapNotNull { results[it.id] }.filter { !it.correct }
        val accuracy = (correctCount * 100f / questions.size).roundToInt()
        val score = if (rawMax == 0) 0 else (gainedTotal * 100f / rawMax).roundToInt()
        PagePane(1180.dp) {
            Column(Modifier.fillMaxSize()) {
                TopBar(
                    title = if (mode == QuizMode.WRONG) "刷错题结果" else "本次成绩",
                    subtitle = "${subject.name} · ${quizModeTitle(mode)}",
                    onBack = onExit,
                )
                Row(
                    Modifier.weight(1f).fillMaxWidth().padding(start = S.x6, end = S.x6, top = S.x2),
                    horizontalArrangement = Arrangement.spacedBy(S.x6),
                ) {
                    // 左：成绩卡 + 操作
                    Column(
                        Modifier.width(360.dp).fillMaxHeight().verticalScroll(rememberScrollState()),
                    ) {
                        ResultSummary(
                            wrongMode = mode == QuizMode.WRONG,
                            score = score, accuracy = accuracy, rawScore = gainedTotal, rawMax = rawMax,
                            correctCount = correctCount, wrongCount = wrongCount, total = questions.size,
                        )
                        Spacer(Modifier.height(S.x4))
                        AppButton(
                            if (mode == QuizMode.SEQUENTIAL) "重新刷一遍" else "再刷一组",
                            onClick = {
                                if (mode == QuizMode.SEQUENTIAL) store.seqClear(subject.id)
                                round += 1
                            },
                            modifier = Modifier.fillMaxWidth(), height = 46.dp,
                        )
                        Spacer(Modifier.height(S.x3))
                        AppButton("查看错题本", onClick = onOpenWrongBook, kind = BtnKind.SECONDARY, modifier = Modifier.fillMaxWidth(), height = 46.dp)
                        Spacer(Modifier.height(S.x1))
                        AppButton("返回科目页", onClick = { exitResult() }, kind = BtnKind.TEXT, modifier = Modifier.fillMaxWidth(), height = 44.dp)
                        Spacer(Modifier.height(S.x4))
                    }
                    // 右：错题清单
                    Column(Modifier.weight(1f).fillMaxHeight()) {
                        if (wrongs.isEmpty()) {
                            WhiteCard(modifier = Modifier.fillMaxWidth(), padding = S.x6) {
                                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(Modifier.size(56.dp).background(C.successTint, CircleShape), contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = C.successInk, modifier = Modifier.size(28.dp))
                                    }
                                    Spacer(Modifier.height(S.x3))
                                    Text("本次没有答错的题目", style = T.h3)
                                    Spacer(Modifier.height(S.x1))
                                    Text("答错的题会自动记入错题本，可随时回来重刷。", style = T.caption)
                                }
                            }
                        } else {
                            Text("答错 ${wrongs.size} 题（已存入错题本）", style = T.h3, modifier = Modifier.padding(bottom = S.x3))
                            LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(S.x3)) {
                                items(wrongs, key = { it.q.id }) { rec ->
                                    WhiteCard(modifier = Modifier.fillMaxWidth(), padding = S.x4) {
                                        Column {
                                            Row(verticalAlignment = Alignment.Top) {
                                                Badge(if (rec.q.type == QType.MULTI) "多选" else "单选", C.dangerTint, C.dangerInk)
                                                Spacer(Modifier.width(S.x3))
                                                Text(rec.q.stem, style = T.label.copy(lineHeight = 22.sp), color = C.ink, modifier = Modifier.weight(1f))
                                            }
                                            Spacer(Modifier.height(S.x2))
                                            Text(
                                                "正确答案：${lettersOf(rec.q.answer)}   ·   你的选择：${lettersOf(rec.selected)}   ·   本题得 ${rec.gained} 分",
                                                style = T.tiny, color = C.inkMuted,
                                            )
                                        }
                                    }
                                }
                                item { Spacer(Modifier.height(S.x6)) }
                            }
                        }
                    }
                }
            }
        }
        return
    }

    // ---- 答题界面 ----
    // key(round)：重来/重新刷一遍时重建 PagerState
    key(round) {
        val pager = rememberPagerState(initialPage = startPage.coerceIn(0, questions.lastIndex), pageCount = { questions.size })
        SideEffect { pagerRef = pager }

        PagePane(1220.dp) {
            Row(Modifier.fillMaxSize().padding(start = S.x6, end = S.x6, top = S.x2)) {
                // 左栏：题目
                Column(Modifier.weight(1f).fillMaxHeight()) {
                    Row(
                        Modifier.fillMaxWidth().padding(top = S.x2, bottom = S.x3),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(quizModeTitle(mode), style = T.h2, maxLines = 1)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                "${subject.name} · 第 ${pager.currentPage + 1} / ${questions.size} 题 · 已答对 $correctCount",
                                style = T.caption, color = C.inkMuted, maxLines = 1,
                            )
                        }
                        if (mode == QuizMode.SEQUENTIAL) {
                            Surface(
                                onClick = { showRestartDialog = true },
                                shape = RoundedCornerShape(R.box), color = C.surface,
                                border = BorderStroke(1.dp, C.line),
                                modifier = Modifier.pointerHoverIcon(PointerIcon.Hand),
                            ) {
                                Box(Modifier.padding(horizontal = S.x3, vertical = 7.dp), contentAlignment = Alignment.Center) {
                                    Text("重来", style = T.tiny.copy(fontWeight = FontWeight.SemiBold), color = C.ink2)
                                }
                            }
                            Spacer(Modifier.width(S.x2))
                        } else {
                            Badge("原始分 $gainedTotal / $rawMax", C.primaryTint, C.primaryInk)
                            Spacer(Modifier.width(S.x2))
                        }
                        NavArrow(right = false, enabled = pager.currentPage > 0) {
                            scope.launch { pager.animateScrollToPage(pager.currentPage - 1) }
                        }
                        Spacer(Modifier.width(6.dp))
                        NavArrow(right = true, enabled = pager.currentPage < questions.lastIndex) {
                            scope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
                        }
                    }
                    LinearProgressIndicator(
                        progress = { if (questions.isEmpty()) 0f else answered.toFloat() / questions.size },
                        modifier = Modifier.fillMaxWidth().height(6.dp),
                        color = C.primaryBar, trackColor = C.line,
                    )
                    HorizontalPager(
                        state = pager,
                        modifier = Modifier.weight(1f).fillMaxWidth().padding(top = S.x3),
                        beyondViewportPageCount = 1,
                    ) { pageIndex ->
                        val pq = questions[pageIndex]
                        val pres = results[pq.id]
                        val judged = pres != null
                        val shownSel = pres?.selected ?: (pending[pq.id] ?: emptySet())
                        QuestionPage(
                            q = pq, pageIndex = pageIndex, total = questions.size,
                            judged = judged, pres = pres, shownSel = shownSel,
                            onChoose = { i -> choose(pq, i) },
                        )
                    }
                    val curQ = questions[pager.currentPage.coerceIn(0, questions.lastIndex)]
                    val curRes = results[curQ.id]
                    val curPending = pending[curQ.id] ?: emptySet()
                    QuizBottomBar(
                        q = curQ, res = curRes, pending = curPending, allDone = allDone,
                        onConfirm = { submitFor(curQ, curPending) },
                        onNext = { jumpToNextUnanswered(pager) },
                        onResult = { finished = true },
                    )
                    Spacer(Modifier.height(S.x4))
                }

                Spacer(Modifier.width(S.x6))

                // 右栏：答题卡 + 统计
                Column(Modifier.width(272.dp).fillMaxHeight().verticalScroll(rememberScrollState())) {
                    AnswerSheet(
                        questions = questions, results = results, current = pager.currentPage,
                        onJump = { j -> scope.launch { pager.animateScrollToPage(j) } },
                    )
                    Spacer(Modifier.height(S.x4))
                    WhiteCard(modifier = Modifier.fillMaxWidth(), padding = S.x4) {
                        Column(Modifier.fillMaxWidth()) {
                            Text("本次统计", style = T.overline)
                            Spacer(Modifier.height(S.x2))
                            StatRow("已答", "$answered / ${questions.size}", C.ink)
                            StatRow("答对", "$correctCount 题", C.successInk)
                            StatRow("答错", "$wrongCount 题", C.dangerInk)
                            StatRow("原始分", "$gainedTotal / $rawMax", C.primaryInk)
                        }
                    }
                    Spacer(Modifier.height(S.x6))
                }
            }
        }
    }

    if (showExitDialog) {
        ConfirmDialog(
            title = if (mode == QuizMode.SEQUENTIAL) "退出顺序刷题？" else "退出本次练习？",
            text = if (mode == QuizMode.SEQUENTIAL) "进度与已得分数已按题保存，下次进入可继续/回看已答题目；答错的题已记入错题本。"
            else "已答错的题已自动记入错题本；本次作答进度和未提交的得分不会保留。",
            confirmText = "退出",
            destructive = true,
            onConfirm = { showExitDialog = false; onExit() },
            onDismiss = { showExitDialog = false },
        )
    }
    if (showRestartDialog) {
        ConfirmDialog(
            title = "从头重刷？",
            text = "当前顺序刷题的全部已答记录与得分将清零，从第 1 题重新开始。已记入错题本的错题不受影响。",
            confirmText = "重新开始",
            destructive = true,
            onConfirm = {
                showRestartDialog = false
                store.seqClear(subject.id)
                round += 1
            },
            onDismiss = { showRestartDialog = false },
        )
    }
}

@Composable
private fun NavArrow(right: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val src = remember { MutableInteractionSource() }
    val hovered by src.collectIsHoveredAsState()
    Surface(
        onClick = onClick, enabled = enabled, shape = RoundedCornerShape(10.dp),
        color = if (enabled && hovered) C.primaryTint else C.surface,
        border = BorderStroke(1.dp, if (enabled && hovered) C.primaryBar else C.line),
        modifier = Modifier.size(34.dp).pointerHoverIcon(if (enabled) PointerIcon.Hand else PointerIcon.Default),
        interactionSource = src,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                if (right) Icons.Default.KeyboardArrowRight else Icons.Default.KeyboardArrowLeft,
                contentDescription = if (right) "下一题" else "上一题",
                tint = if (enabled) C.ink2 else C.inkFaint, modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun QuestionPage(
    q: Question,
    pageIndex: Int,
    total: Int,
    judged: Boolean,
    pres: AnswerRecord?,
    shownSel: Set<Int>,
    onChoose: (Int) -> Unit,
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(start = 2.dp, end = S.x6, top = S.x2, bottom = S.x6),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Badge(
                if (q.type == QType.MULTI) "多选" else if (q.type == QType.SINGLE) "单选" else "简答",
                if (q.type == QType.MULTI) C.warningTint else C.primaryTint,
                if (q.type == QType.MULTI) C.warningInk else C.primaryInk,
            )
            Spacer(Modifier.width(S.x2))
            Text("第 ${pageIndex + 1} / $total 题", style = T.tiny, color = C.inkMuted)
            if (judged && pres != null) {
                Spacer(Modifier.width(S.x2))
                if (pres.correct) Badge("已作答", C.successTint, C.successInk)
                else if (pres.gained > 0) Badge("已作答 · 得 ${pres.gained} 分", C.warningTint, C.warningInk)
                else Badge("已作答 · 0 分", C.dangerTint, C.dangerInk)
            }
        }
        Spacer(Modifier.height(S.x3))
        Text(
            q.stem,
            style = T.h2.copy(fontSize = 21.sp, lineHeight = 33.sp, fontWeight = FontWeight.SemiBold),
        )
        Spacer(Modifier.height(S.x4))
        q.options.forEachIndexed { i, opt ->
            val state = optionState(q, i, shownSel, judged)
            OptionRow(
                letter = "ABCDE"[i].toString(),
                text = opt,
                state = state,
                enabled = !judged,
                onClick = { onChoose(i) },
            )
            Spacer(Modifier.height(S.x3))
        }
        if (pres != null) {
            Spacer(Modifier.height(S.x1))
            val partial = q.type == QType.MULTI && !pres.correct && pres.gained == 1
            FeedbackCard(correct = pres.correct, partial = partial, q = q, selected = pres.selected)
        }
    }
}

private enum class OptState { DEFAULT, SELECTED, CORRECT, WRONG_SELECTED, DIMMED }

private fun optionState(q: Question, i: Int, selected: Set<Int>, judged: Boolean): OptState {
    if (!judged) return if (i in selected) OptState.SELECTED else OptState.DEFAULT
    val isAns = i in q.answer
    return when {
        isAns -> OptState.CORRECT
        i in selected -> OptState.WRONG_SELECTED
        else -> OptState.DIMMED
    }
}

@Composable
private fun OptionRow(letter: String, text: String, state: OptState, enabled: Boolean, onClick: () -> Unit) {
    val bg: Color
    val border: Color
    val borderW: Int
    val letterBg: Color
    val letterFg: Color
    val textColor: Color
    when (state) {
        OptState.DEFAULT -> { bg = C.surface; border = C.line; borderW = 1; letterBg = C.page; letterFg = C.ink2; textColor = C.ink }
        OptState.SELECTED -> { bg = C.primaryTint; border = C.primary; borderW = 2; letterBg = C.primary; letterFg = Color.White; textColor = C.primaryInk }
        OptState.CORRECT -> { bg = C.successTint; border = C.success; borderW = 2; letterBg = C.success; letterFg = Color.White; textColor = C.successDeep }
        OptState.WRONG_SELECTED -> { bg = C.dangerTint; border = C.dangerFill; borderW = 2; letterBg = C.dangerFill; letterFg = Color.White; textColor = C.dangerDeep }
        OptState.DIMMED -> { bg = C.surface; border = C.line; borderW = 1; letterBg = C.page; letterFg = C.inkFaint; textColor = C.inkMuted }
    }
    val src = remember { MutableInteractionSource() }
    val hovered by src.collectIsHoveredAsState()
    val hoverable = enabled && hovered && state == OptState.DEFAULT
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(R.box),
        color = bg,
        border = BorderStroke(if (hoverable) 1.5.dp else borderW.dp, if (hoverable) C.primaryBar else border),
        shadowElevation = if (hoverable) 2.dp else 0.dp,
        modifier = Modifier.fillMaxWidth().pointerHoverIcon(if (enabled) PointerIcon.Hand else PointerIcon.Default),
        interactionSource = src,
    ) {
        Row(
            Modifier.padding(horizontal = S.x4, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.size(30.dp).background(letterBg, CircleShape),
                contentAlignment = Alignment.Center,
            ) { Text(letter, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = letterFg) }
            Spacer(Modifier.width(S.x3))
            Text(
                text,
                style = T.body.copy(fontSize = 16.sp, lineHeight = 25.sp),
                color = textColor, modifier = Modifier.weight(1f),
            )
            when (state) {
                OptState.CORRECT -> Icon(Icons.Default.Check, contentDescription = "正确", tint = C.success, modifier = Modifier.size(20.dp))
                OptState.WRONG_SELECTED -> Icon(Icons.Default.Close, contentDescription = "错误", tint = C.dangerFill, modifier = Modifier.size(20.dp))
                else -> {}
            }
        }
    }
}

@Composable
private fun FeedbackCard(correct: Boolean, partial: Boolean, q: Question, selected: Set<Int>) {
    val tint = if (correct) C.successTint else if (partial) C.warningTint else C.dangerTint
    val bar = if (correct) C.successBar else if (partial) C.warningBar else C.dangerBar
    val deep = if (correct) C.successDeep else if (partial) C.warningInk else C.dangerInk
    val soft = if (correct) C.successInk else if (partial) C.warningDeep else C.dangerInk
    val title = when {
        correct && q.type == QType.MULTI -> "回答正确，+2 分"
        correct -> "回答正确，+1 分"
        partial -> "漏选，得 1 分"
        else -> "回答错误，本题 0 分"
    }
    Surface(shape = RoundedCornerShape(R.box), color = tint, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            Box(Modifier.width(4.dp).fillMaxHeight().background(bar, RoundedCornerShape(2.dp)))
            Column(Modifier.padding(S.x4).weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (correct) Icons.Default.Check else Icons.Default.Close,
                        contentDescription = null, tint = deep, modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(S.x1))
                    Text(title, style = T.bodyStrong.copy(fontSize = 15.sp), color = deep)
                }
                Spacer(Modifier.height(S.x1))
                Text(
                    "正确答案：" + lettersOf(q.answer) +
                        if (q.type == QType.MULTI && !correct && selected.isNotEmpty()) "    你的选择：" + lettersOf(selected) else "",
                    style = T.caption.copy(fontWeight = FontWeight.Medium), color = soft,
                )

                // 逐项解析：每个选项为什么对 / 为什么错
                if (q.optionNotes.size == q.options.size) {
                    Spacer(Modifier.height(S.x3))
                    Text("逐项解析", style = T.tiny.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp), color = deep)
                    Spacer(Modifier.height(3.dp))
                    q.options.forEachIndexed { i, opt ->
                        val isAns = i in q.answer
                        val mine = i in selected
                        val mark = if (isAns) "✓" else "✕"
                        val label = "ABCDE"[i]
                        val tail = if (mine) "（你选的）" else ""
                        val rowColor = if (isAns) C.successDeep else if (mine) C.dangerInk else C.inkMuted
                        val weight = if (isAns || mine) FontWeight.Medium else FontWeight.Normal
                        Text(
                            "$mark $label. $opt$tail —— ${q.optionNotes[i]}",
                            style = T.caption.copy(fontSize = 13.5.sp, lineHeight = 21.sp, fontWeight = weight),
                            color = rowColor,
                        )
                        Spacer(Modifier.height(3.dp))
                    }
                }

                if (q.analysis.isNotBlank()) {
                    Spacer(Modifier.height(S.x1))
                    Text("解析", style = T.tiny.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp), color = deep)
                    Spacer(Modifier.height(3.dp))
                    Text(q.analysis, style = T.caption.copy(fontSize = 14.sp, lineHeight = 23.sp), color = deep)
                }
            }
        }
    }
}

@Composable
private fun QuizBottomBar(
    q: Question, res: AnswerRecord?, pending: Set<Int>, allDone: Boolean,
    onConfirm: () -> Unit, onNext: () -> Unit, onResult: () -> Unit,
) {
    Surface(
        color = C.surface, shape = RoundedCornerShape(R.box), border = BorderStroke(1.dp, C.line),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(horizontal = S.x4, vertical = S.x2), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "1–4 选择 · ← / → 切换题目 · Enter 确定 / 下一题 · Esc 退出",
                style = T.tiny, color = C.inkMuted, modifier = Modifier.weight(1f),
            )
            when {
                q.type == QType.MULTI && res == null -> AppButton(
                    "确定", onConfirm, enabled = pending.isNotEmpty(),
                    modifier = Modifier.width(160.dp), height = 40.dp,
                )
                res != null && allDone -> AppButton(
                    "查看结果", onResult, modifier = Modifier.width(160.dp), height = 40.dp,
                )
                res != null -> AppButton(
                    "下一题", onNext, modifier = Modifier.width(160.dp), height = 40.dp,
                )
            }
        }
    }
}

@Composable
private fun AnswerSheet(
    questions: List<Question>,
    results: Map<String, AnswerRecord>,
    current: Int,
    onJump: (Int) -> Unit,
) {
    WhiteCard(modifier = Modifier.fillMaxWidth(), padding = S.x4) {
        Column(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("答题卡", style = T.h3, modifier = Modifier.weight(1f))
                Text("${results.size} / ${questions.size}", style = T.tiny.copy(fontWeight = FontWeight.SemiBold), color = C.inkMuted)
            }
            Spacer(Modifier.height(S.x3))
            GridColumns(items = questions.withIndex().toList(), minItemWidth = 34.dp, spacing = 6.dp) { (i, q) ->
                val rec = results[q.id]
                val bg: Color
                val fg: Color
                val bd: Color
                when {
                    rec == null -> { bg = C.surface; fg = C.ink2; bd = C.line }
                    rec.correct -> { bg = C.successTint; fg = C.successInk; bd = C.successBar }
                    rec.gained == 1 -> { bg = C.warningTint; fg = C.warningInk; bd = C.warningBar }
                    else -> { bg = C.dangerTint; fg = C.dangerInk; bd = C.dangerFill }
                }
                val isCur = i == current
                Surface(
                    onClick = { onJump(i) },
                    shape = RoundedCornerShape(9.dp),
                    color = bg,
                    border = BorderStroke(if (isCur) 2.dp else 1.dp, if (isCur) C.primary else bd),
                    modifier = Modifier.height(34.dp).fillMaxWidth().pointerHoverIcon(PointerIcon.Hand),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("${i + 1}", fontSize = 12.sp, fontWeight = if (isCur || rec != null) FontWeight.Bold else FontWeight.Medium, color = fg)
                    }
                }
            }
            Spacer(Modifier.height(S.x3))
            Row(horizontalArrangement = Arrangement.spacedBy(S.x2)) {
                LegendDot(C.successBar, "答对")
                LegendDot(C.warningBar, "漏选")
                LegendDot(C.dangerFill, "答错")
                LegendDot(C.line, "未答")
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).background(color, CircleShape))
        Spacer(Modifier.width(4.dp))
        Text(label, style = T.tiny.copy(fontSize = 11.sp), color = C.inkMuted)
    }
}

@Composable
private fun StatRow(label: String, value: String, valueColor: Color) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = T.caption, color = C.inkMuted, modifier = Modifier.weight(1f))
        Text(value, style = T.label.copy(fontWeight = FontWeight.SemiBold), color = valueColor)
    }
}

@Composable
private fun ResultSummary(
    wrongMode: Boolean, score: Int, accuracy: Int, rawScore: Int, rawMax: Int,
    correctCount: Int, wrongCount: Int, total: Int,
) {
    val passed = score >= 85
    WhiteCard(modifier = Modifier.fillMaxWidth(), padding = S.x6) {
        Column(Modifier.fillMaxWidth()) {
            if (wrongMode) {
                Text("正确率", style = T.overline)
                Spacer(Modifier.height(S.x2))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text("$accuracy", style = T.hero.copy(fontSize = 60.sp, lineHeight = 64.sp), color = if (accuracy >= 80) C.primaryInk else C.ink)
                    Text("%", style = T.h2, color = C.inkMuted, modifier = Modifier.padding(bottom = 9.dp, start = 2.dp))
                }
                Spacer(Modifier.height(S.x2))
                Text("答对 $correctCount 题 / 共 $total 题 · 答错 $wrongCount 题", style = T.caption)
            } else {
                Text("本次得分", style = T.overline)
                Spacer(Modifier.height(S.x2))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text("$score", style = T.hero.copy(fontSize = 60.sp, lineHeight = 64.sp), color = if (passed) C.primaryInk else C.dangerInk)
                    Text("分", style = T.h2, color = C.inkMuted, modifier = Modifier.padding(bottom = 9.dp, start = 4.dp))
                }
                Spacer(Modifier.height(S.x2))
                Badge(
                    if (passed) "及格" else "未及格（差 ${85 - score} 分）",
                    if (passed) C.successTint else C.dangerTint,
                    if (passed) C.successInk else C.dangerInk,
                )
            }
            Spacer(Modifier.height(S.x4))
            Box(Modifier.fillMaxWidth().height(1.dp).background(C.line))
            Spacer(Modifier.height(S.x3))
            ResultStat("答对", "$correctCount 题", C.successInk)
            ResultStat("答错", "$wrongCount 题", C.dangerInk)
            ResultStat("原始分", "$rawScore / $rawMax", C.ink)
            ResultStat("正确率", "$accuracy%", C.ink)
        }
    }
}

@Composable
private fun ResultStat(label: String, value: String, color: Color) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = T.label, color = C.ink2, modifier = Modifier.weight(1f))
        Text(value, style = T.bodyStrong.copy(fontSize = 15.sp), color = color)
    }
}
