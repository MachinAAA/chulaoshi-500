package com.chjzh.quiz.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chjzh.quiz.data.Subject
import com.chjzh.quiz.study.AdjListMatrixDiagram
import com.chjzh.quiz.study.BinarySearchDiagram
import com.chjzh.quiz.study.DiagramKind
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
 * 学习页：手机/小平板为专题列表 → 详情页；大平板（≥840dp）为左列表 + 右详情双栏。
 */
@Composable
fun StudyScreen(subject: Subject, onBack: () -> Unit, onOpenTopic: (String) -> Unit) {
    val topics = StudyContent.topicsFor(subject.id)
    val look = subjectLook(subject.id)
    val wc = rememberWindowClass()

    if (wc == WindowClass.EXPANDED && topics.isNotEmpty()) {
        var selected by remember(subject.id) { mutableStateOf(topics.first().id) }
        CenteredPage(1240.dp) {
            Column(Modifier.fillMaxSize()) {
                TopBar(title = "学习页", subtitle = "${subject.name} · ${topics.size} 个专题", onBack = onBack)
                Row(Modifier.weight(1f).fillMaxWidth().padding(horizontal = S.x4, vertical = S.x2)) {
                    Column(Modifier.width(340.dp).fillMaxHeight().verticalScroll(rememberScrollState())) {
                        topics.forEachIndexed { i, topic ->
                            val active = topic.id == selected
                            Surface(
                                onClick = { selected = topic.id },
                                shape = RoundedCornerShape(R.box),
                                color = if (active) C.primaryTint else C.surface,
                                border = if (active) BorderStroke(1.5.dp, C.primary) else null,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(Modifier.padding(S.x3), verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        Modifier.size(40.dp).background(look.tint, RoundedCornerShape(12.dp)),
                                        contentAlignment = Alignment.Center,
                                    ) { Text((i + 1).toString().padStart(2, '0'), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = look.ink) }
                                    Spacer(Modifier.width(S.x3))
                                    Text(
                                        topic.title, style = T.label.copy(fontWeight = FontWeight.SemiBold),
                                        modifier = Modifier.weight(1f), maxLines = 2, lineHeight = 19.sp,
                                    )
                                    if (topic.diagram != null) {
                                        Spacer(Modifier.width(S.x1))
                                        Badge("示意图", C.primaryTint, C.primaryInk)
                                    }
                                }
                            }
                            Spacer(Modifier.height(S.x2))
                        }
                        Spacer(Modifier.height(S.x4))
                    }
                    Spacer(Modifier.width(S.x4))
                    Column(Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState())) {
                        val topic = topics.firstOrNull { it.id == selected } ?: topics.firstOrNull()
                        if (topic != null) StudyTopicBody(topic)
                        Spacer(Modifier.height(S.x8))
                    }
                }
            }
        }
        return
    }

    CenteredPage(760.dp) {
        Column(Modifier.fillMaxSize()) {
            TopBar(title = "学习页", subtitle = "${subject.name} · ${topics.size} 个专题", onBack = onBack)
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = S.x4),
            ) {
                Spacer(Modifier.height(S.x2))
                topics.forEachIndexed { i, topic ->
                    WhiteCard(modifier = Modifier.fillMaxWidth(), padding = S.x4, onClick = { onOpenTopic(topic.id) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(44.dp).background(look.tint, RoundedCornerShape(R.box)),
                                contentAlignment = Alignment.Center,
                            ) { Text((i + 1).toString().padStart(2, '0'), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = look.ink) }
                            Spacer(Modifier.width(S.x3))
                            Text(topic.title, style = T.h3, modifier = Modifier.weight(1f))
                            if (topic.diagram != null) {
                                Spacer(Modifier.width(S.x2))
                                Badge("示意图", C.primaryTint, C.primaryInk)
                            }
                            Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = C.inkFaint, modifier = Modifier.size(20.dp))
                        }
                    }
                    Spacer(Modifier.height(S.x3))
                }
                Spacer(Modifier.height(S.x4))
            }
        }
    }
}

@Composable
fun StudyTopicScreen(subject: Subject, topicId: String, onBack: () -> Unit) {
    val topic: StudyTopic? = StudyContent.topicsFor(subject.id).firstOrNull { it.id == topicId }
    CenteredPage(760.dp) {
        Column(Modifier.fillMaxSize()) {
            TopBar(title = "学习页", subtitle = topic?.title ?: "", onBack = onBack)
            if (topic == null) {
                EmptyState(title = "专题不存在", desc = "返回学习页重新选择。", actionText = "返回", onAction = onBack)
                return@CenteredPage
            }
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = S.x4),
            ) {
                Spacer(Modifier.height(S.x2))
                StudyTopicBody(topic)
                Spacer(Modifier.height(S.x8))
            }
        }
    }
}

/** 专题正文：标题 + 定义 + 示意图（若有）+ 各节要点。不带摘要卡与导语。 */
@Composable
private fun StudyTopicBody(topic: StudyTopic) {
    Column(Modifier.fillMaxWidth()) {
        Text(topic.title, style = T.h1.copy(fontSize = 26.sp, lineHeight = 34.sp))
        Spacer(Modifier.height(S.x4))
        Text(topic.intro, style = T.body.copy(fontSize = 16.sp, lineHeight = 28.sp), color = C.ink)

        if (topic.diagram != null) {
            Spacer(Modifier.height(S.x6))
            SectionLabel("示意图")
            WhiteCard(modifier = Modifier.fillMaxWidth(), padding = S.x3) {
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
            Text(sec.body, style = T.body.copy(fontSize = 15.5.sp, lineHeight = 27.sp), color = C.ink2)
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
