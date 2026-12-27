package com.chjzh.quiz.ui

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chjzh.quiz.data.QType
import com.chjzh.quiz.data.Question
import com.chjzh.quiz.data.SoundFx
import com.chjzh.quiz.data.Subject
import com.chjzh.quiz.data.WrongEntity
import com.chjzh.quiz.data.WrongRepo
import com.chjzh.quiz.ui.theme.C
import com.chjzh.quiz.ui.theme.R
import com.chjzh.quiz.ui.theme.S
import com.chjzh.quiz.ui.theme.T
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToInt

enum class QuizMode { RANDOM, WRONG, SEQUENTIAL }

data class AnswerRecord(val q: Question, val selected: Set<Int>, val correct: Boolean, val gained: Int)

private fun drawPool(subject: Subject, mode: QuizMode, wrong: List<WrongEntity>): List<Question> = when (mode) {
    QuizMode.RANDOM -> (subject.singles.shuffled().take(25) + subject.multis.shuffled().take(7)).shuffled()
    QuizMode.WRONG -> {
        val ids = wrong.map { it.questionId }.toSet()
        subject.questions.filter { it.id in ids && it.type != QType.SHORT }.shuffled().take(32)
    }
    QuizMode.SEQUENTIAL -> subject.questions.filter { it.type != QType.SHORT }
}

private fun maxPoints(q: Question): Int = when (q.type) {
    QType.SINGLE -> 1
    QType.MULTI -> 2
    else -> 0
}

/** 计分：单选满分 1 分；多选全对 2 分、漏选（只选了正确项但没选全）得 1 分、错选 0 分。 */
private fun judge(q: Question, sel: Set<Int>): Pair<Boolean, Int> {
    val ans = q.answer.toSet()
    return when (q.type) {
        QType.SINGLE -> {
            val ok = sel == ans
            ok to (if (ok) 1 else 0)
        }
        QType.MULTI -> when {
            sel == ans -> true to 2
            sel.isNotEmpty() && ans.containsAll(sel) -> false to 1
            else -> false to 0
        }
        else -> false to 0
    }
}

fun lettersOf(idx: Collection<Int>): String = idx.sorted().joinToString("、") { "ABCDE"[it].toString() }

/* ---------- 顺序刷题按题存档（v2）：已答题目 → (题目id, 选项位掩码, 得分) ---------- */

private object SeqStore {
    private fun prefs(ctx: Context) = ctx.getSharedPreferences("quiz_prefs", Context.MODE_PRIVATE)
    private fun key(sid: String) = "seq_$sid"

    fun load(ctx: Context, sid: String): List<Triple<String, Int, Int>>? {
        val raw = prefs(ctx).getString(key(sid), null) ?: return null
        return try {
            val o = JSONObject(raw)
            if (o.optInt("v", 0) != 2) return null
            val arr = o.optJSONArray("r") ?: JSONArray()
            val out = ArrayList<Triple<String, Int, Int>>()
            for (i in 0 until arr.length()) {
                val p = arr.getJSONArray(i)
                out.add(Triple(p.getString(0), p.getInt(1), p.getInt(2)))
            }
            out
        } catch (e: Exception) {
            null
        }
    }

    fun save(ctx: Context, sid: String, records: List<Triple<String, Int, Int>>) {
        val o = JSONObject()
        o.put("v", 2)
        val arr = JSONArray()
        records.forEach { (qid, mask, gained) -> arr.put(JSONArray().put(qid).put(mask).put(gained)) }
        o.put("r", arr)
        prefs(ctx).edit().putString(key(sid), o.toString()).apply()
    }

    fun clear(ctx: Context, sid: String) {
        prefs(ctx).edit().remove(key(sid)).apply()
    }
}

private fun maskOf(sel: Set<Int>): Int = sel.fold(0) { acc, i -> acc or (1 shl i) }

@Composable
fun QuizScreen(
    subject: Subject,
    mode: QuizMode,
    wrong: List<WrongEntity>,
    soundOn: Boolean,
    onExit: () -> Unit,
    onOpenWrongBook: () -> Unit,
) {
    val ctx = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    var round by remember { mutableIntStateOf(0) }
    val questions = remember(round) { drawPool(subject, mode, wrong) }
    val initRecords = remember(round) { if (mode == QuizMode.SEQUENTIAL) SeqStore.load(ctx, subject.id) else null }

    // 已判题结果（按题目保存，可跨页只读回看）；未判的多选勾选暂存在 pending
    val results = remember(round) {
        mutableStateMapOf<String, AnswerRecord>().apply {
            initRecords?.forEach { rec ->
                val qq = questions.firstOrNull { it.id == rec.first } ?: return@forEach
                val sel = qq.options.indices.filter { (rec.second shr it) and 1 == 1 }.toSet()
                put(qq.id, AnswerRecord(qq, sel, rec.third == maxPoints(qq), rec.third))
            }
        }
    }
    val pending = remember(round) { mutableStateMapOf<String, Set<Int>>() }
    val startPage = remember(round) {
        if (initRecords != null && initRecords.isNotEmpty()) {
            val firstUnanswered = questions.indexOfFirst { qq -> initRecords.none { it.first == qq.id } }
            if (firstUnanswered >= 0) firstUnanswered else 0
        } else 0
    }
    val initComplete = remember(round) {
        mode == QuizMode.SEQUENTIAL && !initRecords.isNullOrEmpty() && questions.all { qq -> initRecords.any { it.first == qq.id } }
    }
    var finished by remember(round) { mutableStateOf(initComplete) }
    var showExitDialog by remember { mutableStateOf(false) }
    var showRestartDialog by remember { mutableStateOf(false) }

    if (questions.isEmpty()) {
        CenteredPage(720.dp) {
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

    val answered = results.size
    val allDone = answered == questions.size
    val correctCount = results.values.count { it.correct }
    val wrongCount = answered - correctCount
    val gainedTotal = results.values.fold(0) { acc, r -> acc + r.gained }

    fun writeSeq() {
        if (mode == QuizMode.SEQUENTIAL) {
            SeqStore.save(ctx, subject.id, results.values.map { Triple(it.q.id, maskOf(it.selected), it.gained) })
        }
    }

    fun submitFor(qq: Question, sel: Set<Int>) {
        if (results.containsKey(qq.id)) return
        val (ok, pts) = judge(qq, sel)
        results[qq.id] = AnswerRecord(qq, sel, ok, pts)
        pending.remove(qq.id)
        if (ok) SoundFx.playCorrect(soundOn) else SoundFx.playWrong(soundOn)
        scope.launch {
            if (ok) WrongRepo.markCorrected(ctx, qq.id) else WrongRepo.recordWrong(ctx, subject.id, qq.id)
        }
        writeSeq()
    }

    fun exitResult() {
        if (mode == QuizMode.SEQUENTIAL) SeqStore.clear(ctx, subject.id)
        onExit()
    }

    BackHandler { if (finished) exitResult() else showExitDialog = true }

    if (finished) {
        val wrongs = questions.mapNotNull { results[it.id] }.filter { !it.correct }
        val rawMax = questions.fold(0) { acc, qq -> acc + maxPoints(qq) }
        val accuracy = (correctCount * 100f / questions.size).roundToInt()
        val score = if (rawMax == 0) 0 else (gainedTotal * 100f / rawMax).roundToInt()
        CenteredPage(720.dp) {
            ResultView(
                subject = subject,
                mode = mode,
                questions = questions,
                wrongs = wrongs,
                score = score,
                rawScore = gainedTotal,
                rawMax = rawMax,
                accuracy = accuracy,
                correctCount = correctCount,
                wrongCount = wrongCount,
                onRetry = {
                    if (mode == QuizMode.SEQUENTIAL) SeqStore.clear(ctx, subject.id)
                    round += 1
                },
                onOpenWrongBook = onOpenWrongBook,
                onExit = { exitResult() },
            )
        }
        return
    }

    // ---- 答题界面：HorizontalPager 左右滑动；已答题只读回看，未答题可作答 ----
    // key(round)：重来/重新刷一遍时重建 PagerState（rememberPagerState 内部 rememberSaveable，不会随 round 自动重置）
    key(round) {
    val pager = rememberPagerState(initialPage = startPage.coerceIn(0, questions.lastIndex), pageCount = { questions.size })

    fun jumpToNextUnanswered() {
        val n = questions.size
        for (k in 1..n) {
            val j = (pager.currentPage + k) % n
            if (!results.containsKey(questions[j].id)) {
                scope.launch { pager.animateScrollToPage(j) }
                return
            }
        }
    }

    CenteredPage(720.dp) {
        Column(Modifier.fillMaxSize()) {
            TopBar(
                title = subject.name,
                subtitle = "第 ${pager.currentPage + 1} / ${questions.size} 题 · 已答对 $correctCount",
                onBack = { showExitDialog = true },
                actions = {
                    if (mode == QuizMode.SEQUENTIAL) {
                        Surface(
                            onClick = { showRestartDialog = true },
                            shape = RoundedCornerShape(R.box),
                            color = C.surface,
                        ) {
                            Box(Modifier.padding(horizontal = S.x3, vertical = 6.dp), contentAlignment = Alignment.Center) {
                                Text("重来", style = T.tiny.copy(fontWeight = FontWeight.SemiBold), color = C.ink2)
                            }
                        }
                    } else {
                        Badge("原始分 $gainedTotal", C.primaryTint, C.primaryInk)
                    }
                },
            )
            LinearProgressIndicator(
                progress = { answered.toFloat() / questions.size },
                modifier = Modifier.fillMaxWidth().padding(horizontal = S.x4).height(6.dp),
                color = C.primaryBar, trackColor = C.line,
            )

            HorizontalPager(
                state = pager,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                beyondViewportPageCount = 1,
            ) { pageIndex ->
                val pq = questions[pageIndex]
                val pres = results[pq.id]
                val judged = pres != null
                val shownSel = pres?.selected ?: (pending[pq.id] ?: emptySet())
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                        .padding(horizontal = S.x4).padding(top = S.x4, bottom = S.x6),
                ) {
                    Badge(
                        if (pq.type == QType.MULTI) "多选" else if (pq.type == QType.SINGLE) "单选" else "简答",
                        if (pq.type == QType.MULTI) C.warningTint else C.primaryTint,
                        if (pq.type == QType.MULTI) C.warningInk else C.primaryInk,
                    )
                    Spacer(Modifier.height(S.x3))
                    Text(pq.stem, style = T.h3.copy(fontSize = 19.sp, lineHeight = 29.sp, fontWeight = FontWeight.SemiBold))

                    Spacer(Modifier.height(S.x4))
                    pq.options.forEachIndexed { i, opt ->
                        val state = optionState(pq, i, shownSel, judged)
                        OptionRow(
                            letter = "ABCDE"[i].toString(),
                            text = opt,
                            state = state,
                            enabled = !judged,
                            onClick = {
                                if (judged) return@OptionRow
                                if (pq.type == QType.SINGLE) {
                                    submitFor(pq, setOf(i))
                                } else {
                                    val cur = pending[pq.id] ?: emptySet()
                                    pending[pq.id] = if (i in cur) cur - i else cur + i
                                }
                            },
                        )
                        Spacer(Modifier.height(S.x3))
                    }

                    if (pres != null) {
                        Spacer(Modifier.height(S.x1))
                        val partial = pq.type == QType.MULTI && !pres.correct && pres.gained == 1
                        FeedbackCard(correct = pres.correct, partial = partial, gained = pres.gained, q = pq, selected = pres.selected)
                    }
                }
            }

            // 底部主按钮：未判多选→确定；已判但未全答完→下一题（跳到下一道未答题）；全部答完→查看结果
            val curQ = questions[pager.currentPage.coerceIn(0, questions.lastIndex)]
            val curRes = results[curQ.id]
            val curPending = pending[curQ.id] ?: emptySet()
            val needBar = curRes != null || curQ.type == QType.MULTI
            if (needBar) {
                Box(Modifier.fillMaxWidth().padding(horizontal = S.x4, vertical = S.x3)) {
                    when {
                        curRes == null -> AppButton(
                            text = "确定",
                            onClick = { submitFor(curQ, curPending) },
                            enabled = curPending.isNotEmpty(),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        allDone -> AppButton(
                            text = "查看结果",
                            onClick = { finished = true },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        else -> AppButton(
                            text = "下一题",
                            onClick = { jumpToNextUnanswered() },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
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
                SeqStore.clear(ctx, subject.id)
                round += 1
            },
            onDismiss = { showRestartDialog = false },
        )
    }
}

enum class OptState { DEFAULT, SELECTED, CORRECT, WRONG_SELECTED, DIMMED }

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
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(R.box),
        color = bg,
        border = BorderStroke(borderW.dp, border),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            Modifier.padding(horizontal = S.x3, vertical = S.x3),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.size(28.dp).background(letterBg, CircleShape),
                contentAlignment = Alignment.Center,
            ) { Text(letter, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = letterFg) }
            Spacer(Modifier.width(S.x3))
            Text(text, style = T.body.copy(fontSize = 16.sp, lineHeight = 24.sp), color = textColor, modifier = Modifier.weight(1f))
            when (state) {
                OptState.CORRECT -> Icon(Icons.Default.Check, contentDescription = "正确", tint = C.success, modifier = Modifier.size(20.dp))
                OptState.WRONG_SELECTED -> Icon(Icons.Default.Close, contentDescription = "错误", tint = C.dangerFill, modifier = Modifier.size(20.dp))
                else -> {}
            }
        }
    }
}

@Composable
private fun FeedbackCard(correct: Boolean, partial: Boolean, gained: Int, q: Question, selected: Set<Int>) {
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
            Column(Modifier.padding(S.x3).weight(1f)) {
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
                    Spacer(Modifier.height(S.x2))
                    Text("逐项解析", style = T.tiny.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp), color = deep)
                    Spacer(Modifier.height(2.dp))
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
                        Spacer(Modifier.height(2.dp))
                    }
                }

                if (q.analysis.isNotBlank()) {
                    Spacer(Modifier.height(S.x1))
                    Text("解析", style = T.tiny.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp), color = deep)
                    Spacer(Modifier.height(2.dp))
                    Text(q.analysis, style = T.caption.copy(fontSize = 14.sp, lineHeight = 22.sp), color = deep)
                }
            }
        }
    }
}

@Composable
private fun ResultView(
    subject: Subject,
    mode: QuizMode,
    questions: List<Question>,
    wrongs: List<AnswerRecord>,
    score: Int,
    rawScore: Int,
    rawMax: Int,
    accuracy: Int,
    correctCount: Int,
    wrongCount: Int,
    onRetry: () -> Unit,
    onOpenWrongBook: () -> Unit,
    onExit: () -> Unit,
) {
    val passed = score >= 85
    val wrongMode = mode == QuizMode.WRONG
    Column(Modifier.fillMaxSize()) {
        TopBar(title = if (wrongMode) "刷错题结果" else "本次成绩", subtitle = subject.name, onBack = onExit)
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(horizontal = S.x4),
        ) {
            Spacer(Modifier.height(S.x2))
            WhiteCard(modifier = Modifier.fillMaxWidth(), padding = S.x6) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    if (wrongMode) {
                        Text("正确率", style = T.overline)
                        Spacer(Modifier.height(S.x2))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text("$accuracy", style = T.hero.copy(fontSize = 56.sp, lineHeight = 60.sp), color = if (accuracy >= 80) C.primaryInk else C.ink)
                            Text("%", style = T.h2, color = C.inkMuted, modifier = Modifier.padding(bottom = 8.dp))
                        }
                        Spacer(Modifier.height(S.x2))
                        Text("答对 $correctCount 题 / 共 ${questions.size} 题 · 答错 $wrongCount 题", style = T.caption)
                    } else {
                        Text("本次得分", style = T.overline)
                        Spacer(Modifier.height(S.x2))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text("$score", style = T.hero.copy(fontSize = 56.sp, lineHeight = 60.sp), color = if (passed) C.primaryInk else C.dangerInk)
                            Text("分", style = T.h2, color = C.inkMuted, modifier = Modifier.padding(bottom = 8.dp))
                        }
                        Spacer(Modifier.height(S.x2))
                        Badge(
                            if (passed) "及格" else "未及格（差 ${85 - score} 分）",
                            if (passed) C.successTint else C.dangerTint,
                            if (passed) C.successInk else C.dangerInk,
                        )
                        Spacer(Modifier.height(S.x3))
                        Text("答对 $correctCount 题 · 答错 $wrongCount 题 · 原始分 $rawScore / $rawMax", style = T.caption)
                    }
                }
            }

            Spacer(Modifier.height(S.x4))
            AppButton(if (mode == QuizMode.SEQUENTIAL) "重新刷一遍" else "再刷一组", onClick = onRetry, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(S.x3))
            AppButton("查看错题本", onClick = onOpenWrongBook, kind = BtnKind.SECONDARY, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(S.x1))
            AppButton("返回科目页", onClick = onExit, kind = BtnKind.TEXT, modifier = Modifier.fillMaxWidth())

            if (wrongs.isNotEmpty()) {
                Spacer(Modifier.height(S.x6))
                SectionLabel("答错 ${wrongs.size} 题（已存入错题本）")
                wrongs.forEach { rec ->
                    WhiteCard(modifier = Modifier.fillMaxWidth().padding(bottom = S.x3), padding = S.x3) {
                        Column {
                            Row(verticalAlignment = Alignment.Top) {
                                Badge(if (rec.q.type == QType.MULTI) "多选" else "单选", C.dangerTint, C.dangerInk)
                                Spacer(Modifier.width(S.x2))
                                Text(rec.q.stem, style = T.label.copy(lineHeight = 21.sp), color = C.ink, modifier = Modifier.weight(1f))
                            }
                            Spacer(Modifier.height(S.x2))
                            Text(
                                "正确答案：${lettersOf(rec.q.answer)} · 本题得 ${rec.gained} 分",
                                style = T.tiny, color = C.inkMuted,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(S.x6))
        }
    }
}
