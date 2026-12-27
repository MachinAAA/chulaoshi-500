package com.chjzh.quiz.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.chjzh.quiz.desktop.AppStore
import com.chjzh.quiz.desktop.Question
import com.chjzh.quiz.desktop.RegisterKeys
import com.chjzh.quiz.desktop.Subject
import com.chjzh.quiz.desktop.WrongEntity
import com.chjzh.quiz.desktop.lettersOf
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

/** 科目切换条：各科目错题数量 + 当前科目高亮。 */
@Composable
fun SubjectChips(subjects: List<Subject>, currentId: String, wrong: List<WrongEntity>, onSwitch: (String) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = S.x6),
        horizontalArrangement = Arrangement.spacedBy(S.x2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        subjects.forEach { s ->
            val n = wrong.count { it.subjectId == s.id }
            FilterChip("${s.name} $n", s.id == currentId) { if (s.id != currentId) onSwitch(s.id) }
        }
    }
}

/**
 * 错题本（桌面双栏）：上方科目切换 + 筛选，左侧错题列表，右侧选中题目详情（选项高亮 + 逐项解析 + 整题解析）。
 */
@Composable
fun WrongBookScreen(
    subject: Subject,
    wrong: List<WrongEntity>,
    subjects: List<Subject>,
    store: AppStore,
    onBack: () -> Unit,
    onStartQuiz: () -> Unit,
    onSwitchSubject: (String) -> Unit,
) {
    val qmap = remember(subject.id) { subject.questions.associateBy { it.id } }
    val rows = wrong.mapNotNull { e -> qmap[e.questionId]?.let { q -> e to q } }

    var filter by remember(subject.id) { mutableIntStateOf(0) }
    var selectedId by remember(subject.id) { mutableStateOf<String?>(null) }
    var showClear by remember { mutableStateOf(false) }

    val shown = rows.filter {
        when (filter) {
            1 -> !it.first.corrected
            2 -> it.first.corrected
            else -> true
        }
    }
    val selectedRow = shown.firstOrNull { it.first.questionId == selectedId }

    PagePane(1320.dp) {
        Column(Modifier.fillMaxSize()) {
            TopBar(
                title = "错题本",
                subtitle = "${subject.name} · 共 ${rows.size} 题（未订正 ${rows.count { !it.first.corrected }} · 已订正 ${rows.count { it.first.corrected }}）",
                onBack = onBack,
                actions = {
                    if (rows.isNotEmpty()) {
                        TextButton(onClick = { showClear = true }) {
                            Text("清空本科目错题", color = C.danger, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                },
            )
            SubjectChips(subjects, subject.id, wrong, onSwitchSubject)
            Spacer(Modifier.height(S.x2))

            if (rows.isEmpty()) {
                EmptyState(
                    title = "还没有错题",
                    desc = "答错的题会自动记入错题本。",
                    actionText = "开始刷题",
                    onAction = onStartQuiz,
                )
            } else {
                Row(
                    Modifier.weight(1f).fillMaxWidth().padding(start = S.x6, end = S.x6, top = S.x3),
                    horizontalArrangement = Arrangement.spacedBy(S.x6),
                ) {
                    // 左栏：筛选 + 列表
                    Column(Modifier.weight(0.40f).fillMaxHeight()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(S.x2)) {
                            val nAll = rows.size; val nTodo = rows.count { r -> !r.first.corrected }; val nDone = rows.count { r -> r.first.corrected }
                            FilterChip(text = "全部 $nAll", selected = filter == 0, onClick = { filter = 0 })
                            FilterChip(text = "未订正 $nTodo", selected = filter == 1, onClick = { filter = 1 })
                            FilterChip(text = "已订正 $nDone", selected = filter == 2, onClick = { filter = 2 })
                        }
                        Spacer(Modifier.height(S.x3))
                        if (shown.isEmpty()) {
                            Text(
                                if (filter == 1) "没有未订正的错题" else "还没有已订正的错题",
                                style = T.caption, modifier = Modifier.padding(vertical = S.x6),
                            )
                        } else {
                            LazyColumn(
                                Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(S.x3),
                                contentPadding = PaddingValues(bottom = S.x6),
                            ) {
                                items(shown, key = { it.first.questionId }) { (e, q) ->
                                    WrongRow(e, q, selected = selectedRow?.first?.questionId == e.questionId) { selectedId = e.questionId }
                                }
                            }
                        }
                    }
                    // 右栏：详情
                    Column(Modifier.weight(0.60f).fillMaxHeight().verticalScroll(rememberScrollState())) {
                        val sel = selectedRow ?: shown.firstOrNull()
                        if (sel != null) {
                            WhiteCard(modifier = Modifier.fillMaxWidth(), padding = S.x6) {
                                WrongDetailContent(
                                    e = sel.first, q = sel.second,
                                    onRemove = {
                                        store.removeWrong(sel.second.id)
                                        if (selectedId == sel.second.id) selectedId = null
                                    },
                                    onClose = null,
                                )
                            }
                        }
                        Spacer(Modifier.height(S.x6))
                    }
                }
            }
        }
    }

    if (showClear) {
        ConfirmDialog(
            title = "清空错题本？",
            text = "将删除「${subject.name}」错题本里的全部 ${rows.size} 道题，包括已订正记录，且无法恢复。",
            confirmText = "清空",
            destructive = true,
            onConfirm = {
                showClear = false
                store.clearSubject(subject.id)
            },
            onDismiss = { showClear = false },
        )
    }
}

@Composable
private fun WrongRow(e: WrongEntity, q: Question, selected: Boolean, onClick: () -> Unit) {
    val src = remember { MutableInteractionSource() }
    val hovered by src.collectIsHoveredAsState()
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(R.box),
        color = if (selected) C.primaryTint else C.surface,
        border = BorderStroke(
            if (selected) 1.5.dp else 1.dp,
            if (selected) C.primary else if (hovered) C.primaryBar else Color.Transparent,
        ),
        shadowElevation = if (hovered && !selected) 3.dp else 0.dp,
        modifier = Modifier.fillMaxWidth().pointerHoverIcon(PointerIcon.Hand),
        interactionSource = src,
    ) {
        Column(Modifier.padding(S.x4)) {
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

/** 错题详情：选项高亮 + 逐项解析 + 整题解析。 */
@Composable
private fun WrongDetailContent(e: WrongEntity, q: Question, onRemove: () -> Unit, onClose: (() -> Unit)?) {
    Column(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Badge("错题 ${e.wrongCount} 次", C.dangerTint, C.dangerInk)
            Spacer(Modifier.width(S.x2))
            if (e.corrected) Badge("已订正", C.successTint, C.successInk) else Badge("未订正", C.warningTint, C.warningInk)
            Spacer(Modifier.weight(1f))
            Text("最近答错 ${fmtTime(e.lastWrongAt)}", style = T.tiny, color = C.inkFaint)
        }
        Spacer(Modifier.height(S.x3))
        Text(q.stem, style = T.h3.copy(fontSize = 18.sp, lineHeight = 28.sp))
        Spacer(Modifier.height(S.x4))

        q.options.forEachIndexed { i, opt ->
            val isAns = i in q.answer
            val note = q.optionNotes.getOrNull(i).orEmpty()
            Column(Modifier.fillMaxWidth().padding(bottom = S.x3)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(26.dp).background(if (isAns) C.success else C.page, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) { Text("ABCDE"[i].toString(), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (isAns) Color.White else C.ink2) }
                    Spacer(Modifier.width(S.x2))
                    Text(
                        opt,
                        style = T.body.copy(
                            fontSize = 15.sp, lineHeight = 23.sp,
                            fontWeight = if (isAns) FontWeight.SemiBold else FontWeight.Normal,
                        ),
                        color = if (isAns) C.successDeep else C.ink,
                        modifier = Modifier.weight(1f),
                    )
                    if (isAns) Icon(Icons.Default.Check, contentDescription = null, tint = C.success, modifier = Modifier.size(17.dp))
                }
                if (note.isNotBlank()) {
                    Text(
                        (if (isAns) "✓ " else "✕ ") + note,
                        style = T.caption.copy(fontSize = 13.sp, lineHeight = 20.sp),
                        color = if (isAns) C.successInk else C.inkMuted,
                        modifier = Modifier.padding(start = 34.dp, top = 3.dp),
                    )
                }
            }
        }

        Spacer(Modifier.height(S.x1))
        Box(Modifier.fillMaxWidth().height(1.dp).background(C.line))
        Spacer(Modifier.height(S.x3))
        Text("正确答案：" + lettersOf(q.answer), style = T.label.copy(fontWeight = FontWeight.SemiBold), color = C.successInk)
        if (q.analysis.isNotBlank()) {
            Spacer(Modifier.height(S.x3))
            Text("解析", style = T.overline)
            Spacer(Modifier.height(3.dp))
            Text(q.analysis, style = T.body.copy(fontSize = 14.5.sp, lineHeight = 25.sp), color = C.ink2)
        }
        Spacer(Modifier.height(S.x6))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (onClose != null) {
                AppButton("移出错题本", onClick = onRemove, kind = BtnKind.DANGER, height = 42.dp, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(S.x2))
                AppButton("关闭", onClick = onClose, kind = BtnKind.TEXT, height = 42.dp, modifier = Modifier.weight(1f))
            } else {
                AppButton("移出错题本", onClick = onRemove, kind = BtnKind.DANGER, height = 42.dp)
            }
        }
    }
}

/* ================= 简答题特训 ================= */

/** 简答题特训：只展示题目 + 答案，不作答；←/→ 或右上角箭头切换卡片，Esc 返回。 */
@Composable
fun ShortAnswerScreen(subject: Subject, onBack: () -> Unit) {
    val shorts = subject.shorts
    val scope = rememberCoroutineScope()
    val pager = rememberPagerState(pageCount = { shorts.size.coerceAtLeast(1) })
    var pagerRef by remember { mutableStateOf<PagerState?>(null) }
    SideEffect { pagerRef = pager }

    RegisterKeys { ev ->
        if (ev.type != KeyEventType.KeyDown) return@RegisterKeys false
        val p = pagerRef ?: return@RegisterKeys false
        when (ev.key) {
            Key.DirectionLeft -> { if (p.currentPage > 0) scope.launch { p.animateScrollToPage(p.currentPage - 1) }; true }
            Key.DirectionRight -> { if (p.currentPage < shorts.lastIndex) scope.launch { p.animateScrollToPage(p.currentPage + 1) }; true }
            Key.Escape -> { onBack(); true }
            else -> false
        }
    }

    PagePane(960.dp) {
        Column(Modifier.fillMaxSize()) {
            if (shorts.isEmpty()) {
                TopBar(title = "简答题特训", subtitle = subject.name, onBack = onBack)
                EmptyState(
                    title = "本科目暂无简答题",
                    desc = "这个科目的题库里没有需要保留成简答题的内容。",
                    actionText = "返回科目页",
                    onAction = onBack,
                )
                return@PagePane
            }
            TopBar(
                title = "简答题特训",
                subtitle = "${subject.name} · 共 ${shorts.size} 张卡片",
                onBack = onBack,
                actions = {
                    NavSquareButton(left = true, enabled = pager.currentPage > 0) {
                        scope.launch { pager.animateScrollToPage(pager.currentPage - 1) }
                    }
                    Spacer(Modifier.width(6.dp))
                    Badge("${pager.currentPage + 1} / ${shorts.size}", C.primaryTint, C.primaryInk)
                    Spacer(Modifier.width(6.dp))
                    NavSquareButton(left = false, enabled = pager.currentPage < shorts.lastIndex) {
                        scope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
                    }
                },
            )
            HorizontalPager(
                state = pager,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = S.x6, vertical = S.x2),
                pageSpacing = S.x4,
            ) { page ->
                val q = shorts[page]
                Surface(
                    shape = RoundedCornerShape(R.sheet), color = C.surface,
                    border = BorderStroke(1.dp, C.line), modifier = Modifier.fillMaxSize(),
                ) {
                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(S.x8)) {
                        Badge("题目 ${page + 1}", C.primaryTint, C.primaryInk)
                        Spacer(Modifier.height(S.x3))
                        Text(q.stem, style = T.h2.copy(fontSize = 20.sp, lineHeight = 32.sp, fontWeight = FontWeight.SemiBold))
                        Spacer(Modifier.height(S.x6))
                        Box(Modifier.fillMaxWidth().height(1.dp).background(C.line))
                        Spacer(Modifier.height(S.x6))
                        Badge("答案", C.successTint, C.successInk)
                        Spacer(Modifier.height(S.x3))
                        val code = looksLikeCode(q.answerText)
                        Text(
                            q.answerText,
                            style = if (code) T.body.copy(fontSize = 14.5.sp, lineHeight = 25.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
                            else T.body.copy(fontSize = 16.sp, lineHeight = 29.sp),
                            color = C.ink,
                        )
                        Spacer(Modifier.height(S.x6))
                    }
                }
            }
            Spacer(Modifier.height(S.x2))
        }
    }
}

@Composable
private fun NavSquareButton(left: Boolean, enabled: Boolean, onClick: () -> Unit) {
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
                if (left) Icons.Default.KeyboardArrowLeft else Icons.Default.KeyboardArrowRight,
                contentDescription = if (left) "上一张" else "下一张",
                tint = if (enabled) C.ink2 else C.inkFaint, modifier = Modifier.size(20.dp),
            )
        }
    }
}
