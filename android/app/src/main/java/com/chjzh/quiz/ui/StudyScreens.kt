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
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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

/** 学习页：只列专题（序号 + 标题），不放导语和一句式摘要。 */
@Composable
fun StudyScreen(subject: Subject, onBack: () -> Unit, onOpenTopic: (String) -> Unit) {
    val topics = StudyContent.topicsFor(subject.id)
    val look = subjectLook(subject.id)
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

/** 专题详情：标题 + 定义/要点 + 示意图（若有）。不出现“一句话记住”等总结卡片。 */
@Composable
fun StudyTopicScreen(subject: Subject, topicId: String, onBack: () -> Unit) {
    val topic: StudyTopic? = StudyContent.topicsFor(subject.id).firstOrNull { it.id == topicId }
    Column(Modifier.fillMaxSize()) {
        TopBar(title = "学习页", subtitle = topic?.title ?: "", onBack = onBack)
        if (topic == null) {
            EmptyState(title = "专题不存在", desc = "返回学习页重新选择。", actionText = "返回", onAction = onBack)
            return@Column
        }
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = S.x4),
        ) {
            Spacer(Modifier.height(S.x2))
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

            Spacer(Modifier.height(S.x8))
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
