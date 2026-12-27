package com.chjzh.quiz.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chjzh.quiz.desktop.QType
import com.chjzh.quiz.desktop.Question
import com.chjzh.quiz.desktop.Subject
import com.chjzh.quiz.desktop.lettersOf
import com.chjzh.quiz.ui.theme.C
import com.chjzh.quiz.ui.theme.S
import com.chjzh.quiz.ui.theme.T

/** 题目总览：一页内用 LazyColumn 按原序展示本科目全部题目、正确答案、逐项解析与整题解析。 */
@Composable
fun OverviewScreen(subject: Subject, onBack: () -> Unit) {
    var filter by remember { mutableIntStateOf(0) }
    val total = subject.questions.size
    val nSingle = remember(subject.id) { subject.questions.count { it.type == QType.SINGLE } }
    val nMulti = remember(subject.id) { subject.questions.count { it.type == QType.MULTI } }
    val nShort = remember(subject.id) { subject.questions.count { it.type == QType.SHORT } }
    val ordinal = remember(subject.id) { subject.questions.withIndex().associate { it.value.id to it.index + 1 } }
    val list = remember(subject.id, filter) {
        when (filter) {
            1 -> subject.questions.filter { it.type == QType.SINGLE }
            2 -> subject.questions.filter { it.type == QType.MULTI }
            3 -> subject.questions.filter { it.type == QType.SHORT }
            else -> subject.questions
        }
    }

    PagePane(1000.dp) {
        Column(Modifier.fillMaxSize()) {
            TopBar(
                title = "题目总览",
                subtitle = "${subject.name} · 共 $total 题（单选 $nSingle · 多选 $nMulti · 简答 $nShort）",
                onBack = onBack,
            )
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                    .padding(horizontal = S.x6, vertical = S.x3),
                horizontalArrangement = Arrangement.spacedBy(S.x2),
            ) {
                FilterChip("全部 $total", filter == 0) { filter = 0 }
                FilterChip("单选 $nSingle", filter == 1) { filter = 1 }
                FilterChip("多选 $nMulti", filter == 2) { filter = 2 }
                FilterChip("简答 $nShort", filter == 3) { filter = 3 }
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = S.x6, end = S.x6, top = S.x2, bottom = S.x8),
                verticalArrangement = Arrangement.spacedBy(S.x3),
            ) {
                itemsIndexed(list, key = { _, q -> q.id }) { _, q ->
                    OverviewCard(ordinal[q.id] ?: 0, q)
                }
            }
        }
    }
}

@Composable
private fun OverviewCard(ord: Int, q: Question) {
    WhiteCard(modifier = Modifier.fillMaxWidth(), padding = S.x6) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("#${ord.toString().padStart(3, '0')}", style = T.tiny.copy(fontWeight = FontWeight.SemiBold), color = C.primaryInk)
                Spacer(Modifier.width(S.x2))
                Badge(
                    if (q.type == QType.MULTI) "多选" else if (q.type == QType.SINGLE) "单选" else "简答",
                    if (q.type == QType.MULTI) C.warningTint else C.primaryTint,
                    if (q.type == QType.MULTI) C.warningInk else C.primaryInk,
                )
                Spacer(Modifier.weight(1f))
                if (q.type != QType.SHORT) {
                    Text("答案 ${lettersOf(q.answer)}", style = T.tiny.copy(fontWeight = FontWeight.SemiBold), color = C.successInk)
                }
            }
            Spacer(Modifier.height(S.x2))
            Text(q.stem, style = T.h3.copy(fontSize = 16.sp, lineHeight = 25.sp))
            Spacer(Modifier.height(S.x2))

            if (q.type == QType.SHORT) {
                val code = looksLikeCode(q.answerText)
                Text(
                    q.answerText,
                    style = if (code) T.body.copy(fontSize = 13.5.sp, lineHeight = 23.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
                    else T.body.copy(fontSize = 14.5.sp, lineHeight = 25.sp),
                    color = C.ink2,
                )
            } else {
                q.options.forEachIndexed { i, opt ->
                    val isAns = i in q.answer
                    val note = q.optionNotes.getOrNull(i).orEmpty()
                    Column(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                        Row(verticalAlignment = Alignment.Top) {
                            Box(
                                Modifier.size(20.dp).background(if (isAns) C.success else C.page, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text("ABCDE"[i].toString(), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isAns) Color.White else C.ink2)
                            }
                            Spacer(Modifier.width(S.x2))
                            Text(
                                opt,
                                style = T.label.copy(fontSize = 14.5.sp, lineHeight = 22.sp, fontWeight = if (isAns) FontWeight.SemiBold else FontWeight.Normal),
                                color = if (isAns) C.successDeep else C.ink,
                                modifier = Modifier.weight(1f),
                            )
                            if (isAns) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = C.success, modifier = Modifier.size(16.dp))
                            }
                        }
                        if (note.isNotBlank()) {
                            Text(
                                (if (isAns) "✓ " else "✕ ") + note,
                                style = T.tiny.copy(fontSize = 12.5.sp, lineHeight = 18.sp),
                                color = if (isAns) C.successInk else C.inkMuted,
                                modifier = Modifier.padding(start = 28.dp, top = 2.dp),
                            )
                        }
                    }
                }
                if (q.analysis.isNotBlank()) {
                    Spacer(Modifier.height(S.x2))
                    Box(Modifier.fillMaxWidth().height(1.dp).background(C.line))
                    Spacer(Modifier.height(S.x2))
                    Text("解析", style = T.overline)
                    Spacer(Modifier.height(2.dp))
                    Text(q.analysis, style = T.body.copy(fontSize = 14.sp, lineHeight = 23.sp), color = C.ink2)
                }
            }
        }
    }
}
