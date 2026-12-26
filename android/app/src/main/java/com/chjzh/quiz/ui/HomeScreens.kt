package com.chjzh.quiz.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chjzh.quiz.data.BankData
import com.chjzh.quiz.data.QType
import com.chjzh.quiz.data.Subject
import com.chjzh.quiz.data.WrongEntity
import com.chjzh.quiz.ui.theme.C
import com.chjzh.quiz.ui.theme.R
import com.chjzh.quiz.ui.theme.S
import com.chjzh.quiz.ui.theme.T

/**
 * 首页：标题 + 音效开关 + 总览卡 + 科目列表。
 * 平板适配：内容居中限宽 1000dp；宽屏（≥600dp）科目卡 2 列，手机单列。
 */
@Composable
fun HomeScreen(
    bank: BankData,
    wrongAll: List<WrongEntity>,
    soundOn: Boolean,
    onToggleSound: () -> Unit,
    onOpenSubject: (String) -> Unit,
) {
    val wc = rememberWindowClass()
    val totalWrong = wrongAll.size
    CenteredPage(1000.dp) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .padding(horizontal = S.x4, vertical = S.x4),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("褚老师精选500题", style = T.h1.copy(fontSize = 25.sp, lineHeight = 32.sp), maxLines = 1)
                    Spacer(Modifier.height(S.x1))
                    Text("5 科 · ${bank.totalQuestions} 题", style = T.caption)
                }
                Spacer(Modifier.width(S.x2))
                SoundToggle(soundOn, onToggleSound)
            }

            Spacer(Modifier.height(S.x6))

            WhiteCard(modifier = Modifier.fillMaxWidth(), padding = S.x4) {
                Row(Modifier.fillMaxWidth()) {
                    Stat(Modifier.weight(1f), bank.subjects.size.toString(), "科目")
                    Stat(Modifier.weight(1f), bank.totalQuestions.toString(), "题目总数")
                    Stat(Modifier.weight(1f), totalWrong.toString(), "错题")
                }
            }

            Spacer(Modifier.height(S.x6))
            SectionLabel("选择科目")

            val cards: @Composable (Subject) -> Unit = { subject ->
                val count = wrongAll.count { it.subjectId == subject.id }
                SubjectCard(subject, count) { onOpenSubject(subject.id) }
            }
            if (wc == WindowClass.COMPACT) {
                bank.subjects.forEach {
                    cards(it)
                    Spacer(Modifier.height(S.x3))
                }
            } else {
                Column(verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(S.x3)) {
                    bank.subjects.chunked(2).forEach { row ->
                        Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(S.x3)) {
                            row.forEach { s -> Box(Modifier.weight(1f)) { cards(s) } }
                            if (row.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
            Spacer(Modifier.height(S.x4))
        }
    }
}

@Composable
private fun Stat(modifier: Modifier, value: String, label: String) {
    Column(modifier) {
        Text(value, style = T.h2, color = C.ink)
        Spacer(Modifier.height(2.dp))
        Text(label, style = T.caption)
    }
}

@Composable
private fun SoundToggle(soundOn: Boolean, onToggle: () -> Unit) {
    Surface(
        onClick = onToggle,
        shape = RoundedCornerShape(R.box),
        color = if (soundOn) C.primaryTint else C.surface,
        modifier = Modifier.height(36.dp),
    ) {
        Row(
            Modifier.padding(horizontal = S.x3),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.size(8.dp).background(if (soundOn) C.primaryBar else C.inkFaint, CircleShape)
            )
            Spacer(Modifier.width(S.x2))
            Text(
                if (soundOn) "音效 开" else "音效 关",
                style = T.tiny.copy(fontWeight = FontWeight.SemiBold),
                color = if (soundOn) C.primaryInk else C.inkMuted,
            )
        }
    }
}

@Composable
private fun SubjectCard(subject: Subject, wrongCount: Int, onClick: () -> Unit) {
    val look = subjectLook(subject.id)
    WhiteCard(modifier = Modifier.fillMaxWidth(), padding = S.x4, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SubjectTile(look)
            Spacer(Modifier.width(S.x3))
            Text(subject.name, style = T.h3, modifier = Modifier.weight(1f))
            Column(horizontalAlignment = Alignment.End) {
                Text("${subject.questions.size} 题", style = T.tiny.copy(fontWeight = FontWeight.SemiBold), color = C.ink2)
                if (wrongCount > 0) {
                    Spacer(Modifier.height(S.x1))
                    Badge("错题 $wrongCount", C.dangerTint, C.dangerInk)
                }
            }
            Spacer(Modifier.width(S.x1))
            Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = C.inkFaint, modifier = Modifier.size(20.dp))
        }
    }
}

private data class EntryItem(val glyph: String, val title: String, val trailing: String, val onClick: () -> Unit)

/** 科目页：主操作“开始刷题”实心主色卡；其余 6 项为白卡入口（标题 + 数量），宽屏 2 列。 */
@Composable
fun SubjectScreen(
    subject: Subject,
    wrong: List<WrongEntity>,
    onBack: () -> Unit,
    onStartQuiz: () -> Unit,
    onSequential: () -> Unit,
    onWrongPractice: () -> Unit,
    onWrongBook: () -> Unit,
    onShortAnswer: () -> Unit,
    onOverview: () -> Unit,
    onStudy: () -> Unit,
    studyTopicCount: Int,
) {
    val wc = rememberWindowClass()
    val look = subjectLook(subject.id)
    val objectiveCount = subject.questions.count { it.type != QType.SHORT }
    val entries = listOf(
        EntryItem("顺", "顺序刷题", "$objectiveCount 题", onSequential),
        EntryItem("刷", "刷错题", "${wrong.size} 题", onWrongPractice),
        EntryItem("本", "错题本", "${wrong.size} 题", onWrongBook),
        EntryItem("答", "简答题特训", "${subject.shorts.size} 张", onShortAnswer),
        EntryItem("览", "题目总览", "${subject.questions.size} 题", onOverview),
        EntryItem("学", "学习页", "$studyTopicCount 个专题", onStudy),
    )
    CenteredPage(1000.dp) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Spacer(Modifier.height(S.x2))
            TopBar(title = subject.name, onBack = onBack)
            Column(Modifier.padding(horizontal = S.x4)) {
                Spacer(Modifier.height(S.x2))
                StartCard(onClick = onStartQuiz)

                Spacer(Modifier.height(S.x6))
                SectionLabel("其他练习")
                if (wc == WindowClass.COMPACT) {
                    entries.forEach { e ->
                        EntryCard(look, e.glyph, e.title, e.trailing, e.onClick)
                        Spacer(Modifier.height(S.x3))
                    }
                } else {
                    Column(verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(S.x3)) {
                        entries.chunked(2).forEach { row ->
                            Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(S.x3)) {
                                row.forEach { e ->
                                    Box(Modifier.weight(1f)) {
                                        EntryCard(look, e.glyph, e.title, e.trailing, e.onClick, Modifier.fillMaxWidth())
                                    }
                                }
                                if (row.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
                Spacer(Modifier.height(S.x6))
            }
        }
    }
}

@Composable
private fun StartCard(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(R.box),
        color = C.primary,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            Modifier.padding(horizontal = S.x6, vertical = S.x4).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("开始刷题", style = T.h2, color = Color.White)
                Spacer(Modifier.height(S.x1))
                Text("随机 32 题 · 25 单选 + 7 多选", style = T.label, color = Color.White.copy(alpha = 0.92f))
                Spacer(Modifier.height(S.x3))
                Row {
                    Pill("满分 100")
                    Spacer(Modifier.width(S.x2))
                    Pill("85 及格")
                }
            }
            Box(
                Modifier.size(44.dp).background(Color.White.copy(alpha = 0.18f), CircleShape),
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp)) }
        }
    }
}

@Composable
private fun Pill(text: String) {
    Box(
        Modifier.background(Color.White.copy(alpha = 0.18f), RoundedCornerShape(8.dp))
            .padding(horizontal = S.x2, vertical = 3.dp)
    ) { Text(text, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color.White) }
}

@Composable
fun EntryCard(
    look: SubjectLook,
    glyph: String,
    title: String,
    trailing: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    WhiteCard(modifier = modifier.fillMaxWidth(), padding = S.x4, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(44.dp).background(look.tint, RoundedCornerShape(R.box)),
                contentAlignment = Alignment.Center,
            ) { Text(glyph, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = look.ink) }
            Spacer(Modifier.width(S.x3))
            Text(title, style = T.h3, modifier = Modifier.weight(1f), maxLines = 1)
            Spacer(Modifier.width(S.x1))
            Text(trailing, style = T.tiny.copy(fontWeight = FontWeight.SemiBold), color = C.ink2, maxLines = 1)
            Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = C.inkFaint, modifier = Modifier.size(20.dp))
        }
    }
}
