package com.chjzh.quiz.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import kotlin.math.roundToInt

data class AnswerRecord(val q: Question, val selected: Set<Int>, val correct: Boolean, val gained: Int)

private fun drawPool(subject: Subject, wrongMode: Boolean, wrong: List<WrongEntity>): List<Question> {
    return if (!wrongMode) {
        val s = subject.singles.shuffled().take(25)
        val m = subject.multis.shuffled().take(7)
        (s + m).shuffled()
    } else {
        val ids = wrong.map { it.questionId }.toSet()
        subject.questions.filter { it.id in ids && it.type != QType.SHORT }.shuffled().take(32)
    }
}

/** 计分：单选满分 1 分；多选全对 2 分、漏选（只选了正确项但没选全）得一半 1 分、错选 0 分。 */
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

@Composable
fun QuizScreen(
    subject: Subject,
    wrongMode: Boolean,
    wrong: List<WrongEntity>,
    soundOn: Boolean,
    onExit: () -> Unit,
    onOpenWrongBook: () -> Unit,
) {
    val ctx = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    var round by remember { mutableIntStateOf(0) }
    val questions = remember(round) { drawPool(subject, wrongMode, wrong) }

    var idx by remember(round) { mutableIntStateOf(0) }
    var selected by remember(round) { mutableStateOf(setOf<Int>()) }
    var judged by remember(round) { mutableStateOf(false) }
    var wasCorrect by remember(round) { mutableStateOf(false) }
    var gainedTotal by remember(round) { mutableIntStateOf(0) }
    var correctCount by remember(round) { mutableIntStateOf(0) }
    var wrongCount by remember(round) { mutableIntStateOf(0) }
    var finished by remember(round) { mutableStateOf(false) }
    val records = remember(round) { mutableStateListOf<AnswerRecord>() }
    var showExitDialog by remember { mutableStateOf(false) }

    if (questions.isEmpty()) {
        Column(Modifier.fillMaxSize()) {
            TopBar(title = subject.name, subtitle = "刷错题", onBack = onExit)
            EmptyState(
                title = "还没有错题",
                desc = "先去“开始刷题”做一组，答错的题会自动收进这里。",
                actionText = "返回科目页",
                onAction = onExit,
            )
        }
        return
    }

    BackHandler { if (finished) onExit() else showExitDialog = true }

    val q = questions[idx.coerceAtMost(questions.lastIndex)]

    fun submit(sel: Set<Int>) {
        if (judged) return
        val (ok, pts) = judge(q, sel)
        wasCorrect = ok
        judged = true
        selected = sel
        gainedTotal += pts
        if (ok) {
            correctCount += 1
            SoundFx.playCorrect(soundOn)
        } else {
            wrongCount += 1
            SoundFx.playWrong(soundOn)
        }
        records.add(AnswerRecord(q, sel, ok, pts))
        scope.launch {
            if (ok) WrongRepo.markCorrected(ctx, q.id) else WrongRepo.recordWrong(ctx, subject.id, q.id)
        }
    }

    fun next() {
        if (idx + 1 < questions.size) {
            idx += 1
            selected = emptySet()
            judged = false
            wasCorrect = false
        } else {
            finished = true
        }
    }

    if (finished) {
        val rawMax = records.fold(0) { acc, rec ->
            acc + when (rec.q.type) { QType.SINGLE -> 1; QType.MULTI -> 2; else -> 0 }
        }
        val accuracy = if (questions.isEmpty()) 0 else (correctCount * 100f / questions.size).roundToInt()
        val score = if (rawMax == 0) 0 else (gainedTotal * 100f / rawMax).roundToInt()
        ResultView(
            subject = subject,
            wrongMode = wrongMode,
            questions = questions,
            records = records.toList(),
            score = score,
            rawScore = gainedTotal,
            rawMax = rawMax,
            accuracy = accuracy,
            correctCount = correctCount,
            wrongCount = wrongCount,
            onRetry = { round += 1 },
            onOpenWrongBook = onOpenWrongBook,
            onExit = onExit,
        )
        return
    }

    // ---- 答题界面 ----
    Column(Modifier.fillMaxSize()) {
        TopBar(
            title = subject.name,
            subtitle = "第 ${idx + 1} / ${questions.size} 题 · 已答对 $correctCount",
            onBack = { showExitDialog = true },
            actions = {
                if (!wrongMode) Badge("原始分 $gainedTotal", C.primaryTint, C.primaryInk)
            },
        )
        LinearProgressIndicator(
            progress = { (idx + if (judged) 1f else 0.35f) / questions.size },
            modifier = Modifier.fillMaxWidth().padding(horizontal = S.x4).height(6.dp),
            color = C.primaryBar, trackColor = C.line,
        )

        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(horizontal = S.x4).padding(top = S.x4, bottom = S.x6),
        ) {
            Badge(
                if (q.type == QType.MULTI) "多选" else if (q.type == QType.SINGLE) "单选" else "简答",
                if (q.type == QType.MULTI) C.warningTint else C.primaryTint,
                if (q.type == QType.MULTI) C.warningInk else C.primaryInk,
            )
            Spacer(Modifier.height(S.x3))
            Text(q.stem, style = T.h3.copy(fontSize = 19.sp, lineHeight = 29.sp, fontWeight = FontWeight.SemiBold))

            Spacer(Modifier.height(S.x4))
            q.options.forEachIndexed { i, opt ->
                val state = optionState(q, i, selected, judged, wasCorrect)
                OptionRow(
                    letter = "ABCDE"[i].toString(),
                    text = opt,
                    state = state,
                    enabled = !judged,
                    onClick = {
                        if (judged) return@OptionRow
                        if (q.type == QType.SINGLE) {
                            submit(setOf(i))
                        } else {
                            selected = if (i in selected) selected - i else selected + i
                        }
                    },
                )
                Spacer(Modifier.height(S.x3))
            }

            if (judged) {
                Spacer(Modifier.height(S.x1))
                val partial = q.type == QType.MULTI && !wasCorrect && records.lastOrNull()?.gained == 1
                FeedbackCard(
                    correct = wasCorrect,
                    partial = partial,
                    gained = records.lastOrNull()?.gained ?: 0,
                    q = q,
                    selected = selected,
                )
            }
        }

        // 底部主操作：多选待确认时显示“确定”，判题后显示“下一题”；单选未判时不显示提示文字
        val needBar = judged || (!judged && q.type == QType.MULTI)
        if (needBar) {
            Box(Modifier.fillMaxWidth().padding(horizontal = S.x4, vertical = S.x3)) {
                if (!judged) {
                    AppButton(
                        text = "确定",
                        onClick = { submit(selected) },
                        enabled = selected.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    AppButton(
                        text = if (idx + 1 < questions.size) "下一题" else "查看结果",
                        onClick = { next() },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }

    if (showExitDialog) {
        ConfirmDialog(
            title = "退出本次练习？",
            text = "已答错的题已自动记入错题本；本次进度和未提交的得分不会保留。",
            confirmText = "退出",
            destructive = true,
            onConfirm = { showExitDialog = false; onExit() },
            onDismiss = { showExitDialog = false },
        )
    }
}

enum class OptState { DEFAULT, SELECTED, CORRECT, WRONG_SELECTED, DIMMED }

private fun optionState(q: Question, i: Int, selected: Set<Int>, judged: Boolean, wasCorrect: Boolean): OptState {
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
                if (q.analysis.isNotBlank()) {
                    Spacer(Modifier.height(S.x1))
                    Text(q.analysis, style = T.caption.copy(fontSize = 14.sp, lineHeight = 22.sp), color = deep)
                }
            }
        }
    }
}

@Composable
private fun ResultView(
    subject: Subject,
    wrongMode: Boolean,
    questions: List<Question>,
    records: List<AnswerRecord>,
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

            // 主操作紧跟成绩卡：不用翻过整份错题回顾才够得到“再刷一组”
            Spacer(Modifier.height(S.x4))
            AppButton("再刷一组", onClick = onRetry, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(S.x3))
            AppButton("查看错题本", onClick = onOpenWrongBook, kind = BtnKind.SECONDARY, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(S.x1))
            AppButton("返回科目页", onClick = onExit, kind = BtnKind.TEXT, modifier = Modifier.fillMaxWidth())

            val wrongRecords = records.filter { !it.correct }
            if (wrongRecords.isNotEmpty()) {
                Spacer(Modifier.height(S.x6))
                SectionLabel("答错 ${wrongRecords.size} 题（已存入错题本）")
                wrongRecords.forEach { rec ->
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

        }
    }
}

