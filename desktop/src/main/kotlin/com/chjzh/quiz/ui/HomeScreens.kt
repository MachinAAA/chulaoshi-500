package com.chjzh.quiz.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chjzh.quiz.desktop.AppStore
import com.chjzh.quiz.desktop.BankData
import com.chjzh.quiz.desktop.QType
import com.chjzh.quiz.desktop.Subject
import com.chjzh.quiz.desktop.WrongEntity
import com.chjzh.quiz.ui.theme.C
import com.chjzh.quiz.ui.theme.R
import com.chjzh.quiz.ui.theme.S
import com.chjzh.quiz.ui.theme.T

/** 页面区居中容器：内容不超过 maxWidth 且水平居中，超出高度由内部滚动。 */
@Composable
fun PagePane(maxWidth: androidx.compose.ui.unit.Dp, content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Box(Modifier.widthIn(max = maxWidth).fillMaxSize()) { content() }
    }
}

/* ================= 首页 ================= */

@Composable
fun HomeScreen(
    bank: BankData,
    wrongAll: List<WrongEntity>,
    onOpenSubject: (String) -> Unit,
) {
    val totalWrong = wrongAll.size
    PagePane(1160.dp) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = S.x8, vertical = S.x6),
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                Column(Modifier.weight(1f)) {
                    Text("褚老师精选500题", style = T.h1.copy(fontSize = 28.sp, lineHeight = 36.sp))
                    Spacer(Modifier.height(S.x1))
                    Text("5 个科目 · ${bank.totalQuestions} 道题 · 选择科目开始练习", style = T.caption)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("错题本合计", style = T.tiny, color = C.inkMuted)
                    Spacer(Modifier.height(2.dp))
                    Text("$totalWrong 题", style = T.h2, color = if (totalWrong > 0) C.dangerInk else C.inkMuted)
                }
            }

            Spacer(Modifier.height(S.x6))
            WhiteCard(modifier = Modifier.fillMaxWidth(), padding = S.x6) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Stat(Modifier.weight(1f), bank.subjects.size.toString(), "科目")
                    VDivider()
                    Stat(Modifier.weight(1f), bank.totalQuestions.toString(), "题目总数")
                    VDivider()
                    val objective = bank.subjects.sumOf { it.objectiveCount }
                    Stat(Modifier.weight(1f), objective.toString(), "选择与判断题")
                    VDivider()
                    Stat(Modifier.weight(1f), bank.subjects.sumOf { it.shorts.size }.toString(), "简答题")
                }
            }

            Spacer(Modifier.height(S.x8))
            SectionLabel("选择科目")
            GridColumns(items = bank.subjects, minItemWidth = 360.dp, spacing = S.x4) { subject ->
                SubjectCard(subject, wrongAll.count { it.subjectId == subject.id }) { onOpenSubject(subject.id) }
            }
            Spacer(Modifier.height(S.x8))
        }
    }
}

@Composable
private fun VDivider() {
    Box(Modifier.width(1.dp).height(40.dp).background(C.line))
}

@Composable
private fun Stat(modifier: Modifier, value: String, label: String) {
    Column(modifier.padding(horizontal = S.x4)) {
        Text(value, style = T.h1.copy(fontSize = 26.sp, lineHeight = 32.sp), color = C.ink)
        Spacer(Modifier.height(2.dp))
        Text(label, style = T.caption)
    }
}

@Composable
private fun SubjectCard(subject: Subject, wrongCount: Int, onClick: () -> Unit) {
    val look = subjectLook(subject.id)
    WhiteCard(modifier = Modifier.fillMaxWidth(), padding = S.x4, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SubjectTile(look, 52.dp)
            Spacer(Modifier.width(S.x4))
            Column(Modifier.weight(1f)) {
                Text(subject.name, style = T.h3.copy(fontSize = 18.sp))
                Spacer(Modifier.height(3.dp))
                Text(
                    "单选 ${subject.singles.size} · 多选 ${subject.multis.size} · 简答 ${subject.shorts.size}",
                    style = T.caption, color = C.inkMuted, maxLines = 1,
                )
            }
            Spacer(Modifier.width(S.x3))
            Column(horizontalAlignment = Alignment.End) {
                Text("${subject.questions.size} 题", style = T.tiny.copy(fontWeight = FontWeight.SemiBold), color = C.ink2)
                if (wrongCount > 0) {
                    Spacer(Modifier.height(S.x1))
                    Badge("错题 $wrongCount", C.dangerTint, C.dangerInk)
                }
            }
            Spacer(Modifier.width(S.x2))
            Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = C.inkFaint, modifier = Modifier.size(22.dp))
        }
    }
}

/* ================= 科目页 ================= */

private data class EntryItem(val glyph: String, val title: String, val trailing: String, val onClick: () -> Unit)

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
    PagePane(1120.dp) {
        Column(Modifier.fillMaxSize()) {
            TopBar(
                title = subject.name,
                subtitle = "共 ${subject.questions.size} 题 · 单选 ${subject.singles.size} · 多选 ${subject.multis.size} · 简答 ${subject.shorts.size}",
                onBack = onBack,
            )
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                    .padding(start = S.x6, end = S.x6, top = S.x2, bottom = S.x8),
            ) {
                StartCard(look, onClick = onStartQuiz)
                Spacer(Modifier.height(S.x6))
                SectionLabel("其他练习")
                GridColumns(items = entries, minItemWidth = 300.dp, spacing = S.x4) { e ->
                    EntryCard(look, e.glyph, e.title, e.trailing, e.onClick)
                }
            }
        }
    }
}

@Composable
private fun StartCard(look: SubjectLook, onClick: () -> Unit) {
    val src = remember { MutableInteractionSource() }
    val hovered by src.collectIsHoveredAsState()
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(R.box),
        color = if (hovered) C.primaryPressed else C.primary,
        shadowElevation = if (hovered) 6.dp else 1.dp,
        modifier = Modifier.fillMaxWidth().pointerHoverIcon(PointerIcon.Hand),
        interactionSource = src,
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = S.x8, vertical = S.x6),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("随机组卷", style = T.overline.copy(color = Color.White.copy(alpha = 0.8f)))
                Spacer(Modifier.height(S.x1))
                Text("开始刷题", style = T.h1.copy(fontSize = 28.sp, lineHeight = 36.sp), color = Color.White)
                Spacer(Modifier.height(S.x1))
                Text("随机抽取 25 道单选 + 7 道多选，共 32 题", style = T.label, color = Color.White.copy(alpha = 0.92f))
                Spacer(Modifier.height(S.x4))
                Row(horizontalArrangement = Arrangement.spacedBy(S.x2)) {
                    Pill("满分 100")
                    Pill("85 分及格")
                    Pill("单选 1 分 / 多选 2 分")
                }
            }
            Spacer(Modifier.width(S.x6))
            Box(
                Modifier.size(56.dp).background(Color.White.copy(alpha = 0.18f), CircleShape),
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp)) }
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
private fun EntryCard(look: SubjectLook, glyph: String, title: String, trailing: String, onClick: () -> Unit) {
    WhiteCard(modifier = Modifier.fillMaxWidth(), padding = S.x4, onClick = onClick) {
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

/* ================= 设置 ================= */

@Composable
fun SettingsScreen(store: AppStore, bank: BankData) {
    var confirm by remember { mutableStateOf<String?>(null) }
    PagePane(920.dp) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = S.x8, vertical = S.x6),
        ) {
            Text("设置", style = T.h1.copy(fontSize = 28.sp, lineHeight = 36.sp))
            Spacer(Modifier.height(S.x1))
            Text("音效、本地数据与键盘操作", style = T.caption)
            Spacer(Modifier.height(S.x6))

            SectionLabel("音效")
            WhiteCard(modifier = Modifier.fillMaxWidth(), padding = S.x4) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("答题音效", style = T.h3)
                        Spacer(Modifier.height(2.dp))
                        Text("答对、答错时播放提示音", style = T.caption)
                    }
                    Text(
                        if (store.soundOn.value) "已开启" else "已关闭",
                        style = T.label.copy(fontWeight = FontWeight.SemiBold),
                        color = if (store.soundOn.value) C.primaryInk else C.inkMuted,
                    )
                    Spacer(Modifier.width(S.x3))
                    TogglePill(on = store.soundOn.value) { store.toggleSound() }
                }
            }

            Spacer(Modifier.height(S.x6))
            SectionLabel("数据与存储")
            WhiteCard(modifier = Modifier.fillMaxWidth(), padding = S.x4) {
                Column(Modifier.fillMaxWidth()) {
                    InfoRow("数据文件", store.dataFilePath)
                    HDivider()
                    InfoRow("错题本", "${store.wrongs.size} 题（${bank.subjects.count { s -> store.wrongs.any { it.subjectId == s.id } }} 个科目）")
                    HDivider()
                    InfoRow("顺序刷题存档", "${store.seqs.size} 个科目")
                    Spacer(Modifier.height(S.x4))
                    Row(horizontalArrangement = Arrangement.spacedBy(S.x3)) {
                        AppButton(
                            "清空全部错题", { confirm = "wrong" }, kind = BtnKind.DANGER,
                            enabled = store.wrongs.isNotEmpty(), height = 42.dp,
                        )
                        AppButton(
                            "清空顺序刷题存档", { confirm = "seq" }, kind = BtnKind.SECONDARY,
                            enabled = store.seqs.isNotEmpty(), height = 42.dp,
                        )
                    }
                    Spacer(Modifier.height(S.x2))
                    Text("错题本与存档只保存在本机，不会上传；清除后无法恢复。", style = T.tiny, color = C.inkMuted)
                }
            }

            Spacer(Modifier.height(S.x6))
            SectionLabel("键盘快捷键")
            WhiteCard(modifier = Modifier.fillMaxWidth(), padding = S.x4) {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(S.x3)) {
                    ShortcutRow(listOf("1", "2", "3", "4"), "作答当前题：单选直接判题，多选切换勾选（再按 Enter 或点“确定”提交）")
                    ShortcutRow(listOf("←", "→"), "上一题 / 下一题：可回看已答题目，也可跳过未答题目")
                    ShortcutRow(listOf("Enter"), "确定 / 下一题 / 查看结果（全部答完后才会出成绩）")
                    ShortcutRow(listOf("Esc"), "退出练习；弹窗打开时关闭弹窗")
                    Text("鼠标点击选项、按钮和答题卡同样有效。", style = T.tiny, color = C.inkMuted)
                }
            }

            Spacer(Modifier.height(S.x6))
            SectionLabel("关于")
            WhiteCard(modifier = Modifier.fillMaxWidth(), padding = S.x4) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(48.dp).background(C.primary, RoundedCornerShape(R.box)), contentAlignment = Alignment.Center) {
                        Text("褚", style = T.h2.copy(fontSize = 22.sp), color = Color.White)
                    }
                    Spacer(Modifier.width(S.x4))
                    Column(Modifier.weight(1f)) {
                        Text("褚老师精选500题 · 桌面版", style = T.h3)
                        Spacer(Modifier.height(2.dp))
                        Text("版本 1.0.0 · ${bank.subjects.size} 科 · ${bank.totalQuestions} 题", style = T.caption)
                        Text("与手机端功能一致：题库、错题本、顺序刷题存档各自保存在本机。", style = T.caption)
                    }
                }
            }
            Spacer(Modifier.height(S.x8))
        }
    }

    if (confirm != null) {
        val wrongMode = confirm == "wrong"
        ConfirmDialog(
            title = if (wrongMode) "清空全部错题？" else "清空顺序刷题存档？",
            text = if (wrongMode) "将删除全部 ${store.wrongs.size} 道错题及订正记录，且无法恢复。"
            else "将清除 ${store.seqs.size} 个科目的顺序刷题进度与得分，已记入错题本的错题不受影响。",
            confirmText = "清空",
            destructive = true,
            onConfirm = {
                if (wrongMode) store.clearAllWrongs() else store.clearAllSeqs()
                confirm = null
            },
            onDismiss = { confirm = null },
        )
    }
}

@Composable
private fun HDivider() {
    Box(Modifier.fillMaxWidth().padding(vertical = S.x2).height(1.dp).background(C.line))
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = S.x2), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = T.label, color = C.ink2, modifier = Modifier.width(120.dp))
        Text(value, style = T.label, color = C.ink, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun ShortcutRow(keys: List<String>, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.width(130.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            keys.forEach { k ->
                Box(
                    Modifier.height(26.dp).background(C.page, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center,
                ) { Text(k, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = C.ink2) }
            }
        }
        Text(text, style = T.label, color = C.ink, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun TogglePill(on: Boolean, onToggle: () -> Unit) {
    val src = remember { MutableInteractionSource() }
    Surface(
        onClick = onToggle,
        shape = RoundedCornerShape(999.dp),
        color = if (on) C.primaryBar else C.line,
        modifier = Modifier.size(48.dp, 28.dp).pointerHoverIcon(PointerIcon.Hand),
        interactionSource = src,
    ) {
        Box(Modifier.fillMaxSize().padding(3.dp), contentAlignment = if (on) Alignment.CenterEnd else Alignment.CenterStart) {
            Box(Modifier.size(22.dp).background(Color.White, CircleShape))
        }
    }
}
