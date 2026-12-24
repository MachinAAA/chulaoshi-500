package com.chjzh.quiz.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.window.Dialog
import com.chjzh.quiz.data.Question
import com.chjzh.quiz.data.Subject
import com.chjzh.quiz.data.WrongEntity
import com.chjzh.quiz.data.WrongRepo
import com.chjzh.quiz.ui.theme.C
import com.chjzh.quiz.ui.theme.R
import com.chjzh.quiz.ui.theme.S
import com.chjzh.quiz.ui.theme.T
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun fmtTime(ts: Long): String =
    if (ts <= 0) "—" else SimpleDateFormat("MM-dd HH:mm", Locale.CHINA).format(Date(ts))

/** 错题本：空状态与有内容两种形态；卡片只做一种分隔（白卡浮在浅底上）。 */
@Composable
fun WrongBookScreen(
    subject: Subject,
    wrong: List<WrongEntity>,
    onBack: () -> Unit,
    onStartQuiz: () -> Unit,
) {
    val ctx = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    val qmap = remember(subject.id) { subject.questions.associateBy { it.id } }
    val rows = wrong.mapNotNull { e -> qmap[e.questionId]?.let { q -> e to q } }

    var filter by remember { mutableStateOf(0) }
    var detail by remember { mutableStateOf<Pair<WrongEntity, Question>?>(null) }
    var showClear by remember { mutableStateOf(false) }

    val shown = rows.filter {
        when (filter) {
            1 -> !it.first.corrected
            2 -> it.first.corrected
            else -> true
        }
    }

    Column(Modifier.fillMaxSize()) {
        TopBar(
            title = "错题本",
            subtitle = "${subject.name} · 共 ${rows.size} 题",
            onBack = onBack,
            actions = {
                if (rows.isNotEmpty()) {
                    TextButton(onClick = { showClear = true }) {
                        Text("清空", color = C.danger, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            },
        )

        if (rows.isEmpty()) {
            EmptyState(
                title = "还没有错题",
                desc = "答错的题会自动记入错题本。",
                actionText = "开始刷题",
                onAction = onStartQuiz,
            )
        } else {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = S.x4),
            ) {
                Row {
                    FilterChip("全部 ${rows.size}", filter == 0) { filter = 0 }
                    Spacer(Modifier.width(S.x2))
                    FilterChip("未订正 ${rows.count { !it.first.corrected }}", filter == 1) { filter = 1 }
                    Spacer(Modifier.width(S.x2))
                    FilterChip("已订正 ${rows.count { it.first.corrected }}", filter == 2) { filter = 2 }
                }
                Spacer(Modifier.height(S.x3))
                if (shown.isEmpty()) {
                    EmptyState(
                        title = if (filter == 1) "没有未订正的错题" else "还没有已订正的错题",
                        desc = "切回“全部”看看其它错题。",
                        tint = C.successTint, tintInk = C.successInk,
                    )
                } else {
                    shown.forEach { (e, q) ->
                        WrongRow(e, q) { detail = e to q }
                        Spacer(Modifier.height(S.x3))
                    }
                }
                Spacer(Modifier.height(S.x4))
            }
        }
    }

    detail?.let { (e, q) ->
        WrongDetailDialog(
            e = e, q = q,
            onDismiss = { detail = null },
            onRemove = {
                scope.launch { WrongRepo.remove(ctx, q.id) }
                detail = null
            },
        )
    }

    if (showClear) {
        ConfirmDialog(
            title = "清空错题本？",
            text = "将删除「${subject.name}」错题本里的全部 ${rows.size} 道题，包括已订正记录，且无法恢复。",
            confirmText = "清空",
            destructive = true,
            onConfirm = {
                showClear = false
                scope.launch { WrongRepo.clearSubject(ctx, subject.id) }
            },
            onDismiss = { showClear = false },
        )
    }
}

@Composable
private fun FilterChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(R.box),
        color = if (selected) C.primaryTint else C.surface,
        border = if (selected) androidx.compose.foundation.BorderStroke(1.5.dp, C.primary) else null,
        modifier = Modifier.height(36.dp),
    ) {
        Row(Modifier.padding(horizontal = S.x3), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text,
                style = T.tiny.copy(fontSize = 13.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium),
                color = if (selected) C.primaryInk else C.inkMuted,
            )
        }
    }
}

@Composable
private fun WrongRow(e: WrongEntity, q: Question, onClick: () -> Unit) {
    WhiteCard(modifier = Modifier.fillMaxWidth(), padding = S.x4, onClick = onClick) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Badge("错题 ${e.wrongCount} 次", C.dangerTint, C.dangerInk)
                Spacer(Modifier.width(S.x2))
                if (e.corrected) Badge("已订正", C.successTint, C.successInk) else Badge("未订正", C.warningTint, C.warningInk)
                Spacer(Modifier.weight(1f))
                Text(fmtTime(e.lastWrongAt), style = T.tiny, color = C.inkFaint)
            }
            Spacer(Modifier.height(S.x2))
            Text(q.stem, style = T.label.copy(fontSize = 15.sp, lineHeight = 23.sp), color = C.ink, maxLines = 2)
        }
    }
}

@Composable
private fun WrongDetailDialog(e: WrongEntity, q: Question, onDismiss: () -> Unit, onRemove: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(R.sheet), color = C.surface, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(S.x4).verticalScroll(rememberScrollState())) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Badge("错题 ${e.wrongCount} 次", C.dangerTint, C.dangerInk)
                    Spacer(Modifier.width(S.x2))
                    if (e.corrected) Badge("已订正", C.successTint, C.successInk) else Badge("未订正", C.warningTint, C.warningInk)
                    Spacer(Modifier.weight(1f))
                    Text(fmtTime(e.lastWrongAt), style = T.tiny, color = C.inkFaint)
                }
                Spacer(Modifier.height(S.x3))
                Text(q.stem, style = T.h3.copy(fontSize = 17.sp, lineHeight = 26.sp))
                Spacer(Modifier.height(S.x3))
                q.options.forEachIndexed { i, opt ->
                    val isAns = i in q.answer
                    Row(
                        Modifier.fillMaxWidth().padding(bottom = S.x2)
                            .background(if (isAns) C.successTint else C.surface, RoundedCornerShape(R.box))
                            .padding(horizontal = S.x3, vertical = S.x2),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            Modifier.size(24.dp).background(if (isAns) C.success else C.page, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) { Text("ABCDE"[i].toString(), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (isAns) Color.White else C.ink2) }
                        Spacer(Modifier.width(S.x2))
                        Text(opt, style = T.caption.copy(fontSize = 14.sp, lineHeight = 21.sp), color = if (isAns) C.successDeep else C.ink, modifier = Modifier.weight(1f))
                        if (isAns) androidx.compose.material3.Icon(Icons.Default.Check, contentDescription = null, tint = C.success, modifier = Modifier.size(16.dp))
                    }
                }
                Spacer(Modifier.height(S.x1))
                Box(Modifier.fillMaxWidth().height(1.dp).background(C.line))
                Spacer(Modifier.height(S.x3))
                Text("正确答案：" + lettersOf(q.answer), style = T.label.copy(fontWeight = FontWeight.SemiBold), color = C.successInk)
                if (q.analysis.isNotBlank()) {
                    Spacer(Modifier.height(S.x2))
                    Text(q.analysis, style = T.caption.copy(fontSize = 14.sp, lineHeight = 22.sp), color = C.ink2)
                }
                Spacer(Modifier.height(S.x4))
                Row {
                    AppButton("移出错题本", onClick = onRemove, kind = BtnKind.DANGER, height = 44.dp, modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(S.x2))
                    AppButton("关闭", onClick = onDismiss, kind = BtnKind.TEXT, height = 44.dp, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

/** 简答题特训：只展示题目 + 答案，不作答，左右滑动切换。 */
@Composable
fun ShortAnswerScreen(subject: Subject, onBack: () -> Unit) {
    val shorts = subject.shorts
    Column(Modifier.fillMaxSize()) {
        if (shorts.isEmpty()) {
            TopBar(title = "简答题特训", subtitle = subject.name, onBack = onBack)
            EmptyState(
                title = "本科目暂无简答题",
                desc = "这个科目的题库里没有需要保留成简答题的内容，直接刷选择题就好。",
                actionText = "返回科目页",
                onAction = onBack,
            )
            return@Column
        }
        val pager = rememberPagerState(pageCount = { shorts.size })
        TopBar(
            title = "简答题特训",
            subtitle = "${subject.name} · 共 ${shorts.size} 张卡片",
            onBack = onBack,
            actions = {
                Badge("${pager.currentPage + 1} / ${shorts.size}", C.primaryTint, C.primaryInk)
            },
        )
        HorizontalPager(
            state = pager,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = S.x4),
            pageSpacing = S.x3,
        ) { page ->
            val q = shorts[page]
            Surface(shape = RoundedCornerShape(R.sheet), color = C.surface, modifier = Modifier.fillMaxSize()) {
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(S.x6),
                ) {
                    Badge("题目", C.primaryTint, C.primaryInk)
                    Spacer(Modifier.height(S.x3))
                    Text(q.stem, style = T.h3.copy(fontSize = 18.sp, lineHeight = 29.sp))
                    Spacer(Modifier.height(S.x4))
                    Box(Modifier.fillMaxWidth().height(1.dp).background(C.line))
                    Spacer(Modifier.height(S.x4))
                    Badge("答案", C.successTint, C.successInk)
                    Spacer(Modifier.height(S.x3))
                    Text(q.answerText, style = T.body.copy(fontSize = 15.5.sp, lineHeight = 27.sp), color = C.ink)
                    Spacer(Modifier.height(S.x6))
                }
            }
        }
    }
}
