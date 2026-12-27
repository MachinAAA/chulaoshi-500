package com.chjzh.quiz.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.chjzh.quiz.desktop.Subject
import com.chjzh.quiz.desktop.WrongEntity
import com.chjzh.quiz.study.DiagramKind
import com.chjzh.quiz.study.AdjListMatrixDiagram
import com.chjzh.quiz.study.BinarySearchDiagram
import com.chjzh.quiz.study.GraphMatrixDiagram
import com.chjzh.quiz.study.HashTableDiagram
import com.chjzh.quiz.study.HuffmanDiagram
import com.chjzh.quiz.study.MstDiagram
import com.chjzh.quiz.study.StudyContent
import com.chjzh.quiz.study.StudyTopic
import com.chjzh.quiz.study.ThreadedTreeDiagram
import com.chjzh.quiz.ui.theme.C
import com.chjzh.quiz.ui.theme.R
import com.chjzh.quiz.ui.theme.S
import com.chjzh.quiz.ui.theme.T

/**
 * 学习页（桌面双栏）：上方科目切换，左侧专题列表，右侧专题正文（定义、示意图、各节要点）。
 */
@Composable
fun StudyScreen(
    subject: Subject,
    subjects: List<Subject>,
    wrong: List<WrongEntity>,
    onBack: () -> Unit,
    onSwitchSubject: (String) -> Unit,
) {
    val topics = StudyContent.topicsFor(subject.id)
    val look = subjectLook(subject.id)
    var selected by remember(subject.id) { mutableStateOf(topics.firstOrNull()?.id) }

    PagePane(1340.dp) {
        Column(Modifier.fillMaxSize()) {
            TopBar(title = "学习页", subtitle = "${subject.name} · ${topics.size} 个专题", onBack = onBack)
            SubjectChips(subjects, subject.id, wrong, onSwitchSubject)
            Spacer(Modifier.height(S.x2))

            if (topics.isEmpty()) {
                EmptyState(title = "本科目暂无学习专题", desc = "换一个科目看看。", actionText = "返回", onAction = onBack)
                return@PagePane
            }

            Row(
                Modifier.weight(1f).fillMaxWidth().padding(start = S.x6, end = S.x6, top = S.x3),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(S.x6),
            ) {
                // 左栏：专题列表
                Column(Modifier.width(320.dp).fillMaxHeight().verticalScroll(rememberScrollState())) {
                    topics.forEachIndexed { i, topic ->
                        val active = topic.id == selected
                        val src = remember(topic.id) { MutableInteractionSource() }
                        val hovered by src.collectIsHoveredAsState()
                        Surface(
                            onClick = { selected = topic.id },
                            shape = RoundedCornerShape(R.box),
                            color = if (active) C.primaryTint else if (hovered) C.primaryTint.copy(alpha = 0.5f) else C.surface,
                            border = BorderStroke(
                                if (active) 1.5.dp else 1.dp,
                                if (active) C.primary else if (hovered) C.primaryBar else Color.Transparent,
                            ),
                            shadowElevation = if (hovered && !active) 2.dp else 0.dp,
                            modifier = Modifier.fillMaxWidth().pointerHoverIcon(PointerIcon.Hand),
                            interactionSource = src,
                        ) {
                            Row(Modifier.padding(S.x3), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    Modifier.size(38.dp).background(look.tint, RoundedCornerShape(11.dp)),
                                    contentAlignment = Alignment.Center,
                                ) { Text((i + 1).toString().padStart(2, '0'), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = look.ink) }
                                Spacer(Modifier.width(S.x3))
                                Text(
                                    topic.title,
                                    style = T.label.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (active) C.primaryInk else C.ink,
                                    modifier = Modifier.weight(1f), maxLines = 2, lineHeight = 20.sp,
                                )
                                if (topic.diagram != null) {
                                    Spacer(Modifier.width(S.x1))
                                    Badge("示意图", if (active) C.surface else C.primaryTint, C.primaryInk)
                                }
                            }
                        }
                        Spacer(Modifier.height(S.x2))
                    }
                    Spacer(Modifier.height(S.x4))
                }
                // 右栏：正文
                Column(Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState())) {
                    val topic = topics.firstOrNull { it.id == selected } ?: topics.first()
                    StudyTopicBody(topic)
                    Spacer(Modifier.height(S.x12))
                }
            }
        }
    }
}

/** 专题正文：标题 + 定义 + 示意图（若有）+ 各节要点。 */
@Composable
private fun StudyTopicBody(topic: StudyTopic) {
    Column(Modifier.fillMaxWidth()) {
        Text(topic.title, style = T.h1.copy(fontSize = 26.sp, lineHeight = 34.sp))
        Spacer(Modifier.height(S.x4))
        Text(topic.intro, style = T.body.copy(fontSize = 16.sp, lineHeight = 28.sp), color = C.ink)

        if (topic.diagram != null) {
            Spacer(Modifier.height(S.x6))
            SectionLabel("示意图")
            WhiteCard(modifier = Modifier.fillMaxWidth(), padding = S.x4) {
                DiagramByKind(topic.diagram)
            }
            if (topic.diagramCaption.isNotBlank()) {
                Spacer(Modifier.height(S.x2))
                Text(topic.diagramCaption, style = T.caption.copy(fontSize = 12.5.sp, lineHeight = 19.sp), color = C.inkMuted)
            }
        }

        topic.sections.forEach { sec ->
            Spacer(Modifier.height(S.x6))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(width = 4.dp, height = 18.dp).background(C.primaryBar, RoundedCornerShape(2.dp)))
                Spacer(Modifier.width(S.x2))
                Text(sec.heading, style = T.h3.copy(fontSize = 17.sp))
            }
            Spacer(Modifier.height(S.x2))
            Text(sec.body, style = T.body.copy(fontSize = 15.5.sp, lineHeight = 28.sp), color = C.ink2)
        }
    }
}

@Composable
private fun DiagramByKind(kind: DiagramKind) {
    when (kind) {
        DiagramKind.BINARY_SEARCH -> BinarySearchDiagram()
        DiagramKind.HASH_TABLE -> HashTableDiagram()
        DiagramKind.ADJ_LIST_MATRIX -> AdjListMatrixDiagram()
        DiagramKind.HUFFMAN -> HuffmanDiagram()
        DiagramKind.THREADED_TREE -> ThreadedTreeDiagram()
        DiagramKind.GRAPH_MATRIX -> GraphMatrixDiagram()
        DiagramKind.MST -> MstDiagram()
    }
}
