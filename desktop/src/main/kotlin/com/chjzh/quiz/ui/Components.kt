package com.chjzh.quiz.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chjzh.quiz.ui.theme.C
import com.chjzh.quiz.ui.theme.R
import com.chjzh.quiz.ui.theme.S
import com.chjzh.quiz.ui.theme.T

enum class BtnKind { PRIMARY, SECONDARY, TEXT, DANGER }

@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    kind: BtnKind = BtnKind.PRIMARY,
    height: Dp = 46.dp,
) {
    val shape = RoundedCornerShape(R.box)
    val m = modifier.height(height).pointerHoverIcon(if (enabled) PointerIcon.Hand else PointerIcon.Default)
    when (kind) {
        BtnKind.PRIMARY -> Button(
            onClick = onClick, enabled = enabled, modifier = m, shape = shape,
            contentPadding = PaddingValues(horizontal = S.x6),
            colors = ButtonDefaults.buttonColors(
                containerColor = C.primary, contentColor = C.onPrimary,
                disabledContainerColor = C.line, disabledContentColor = C.inkMuted,
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 1.dp, pressedElevation = 0.dp, hoveredElevation = 2.dp, disabledElevation = 0.dp),
        ) { Text(text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = if (enabled) Color.White else C.inkMuted) }

        BtnKind.SECONDARY -> OutlinedButton(
            onClick = onClick, enabled = enabled, modifier = m, shape = shape,
            contentPadding = PaddingValues(horizontal = S.x6),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = C.ink),
            border = BorderStroke(1.dp, C.line),
        ) { Text(text, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = if (enabled) C.ink else C.inkFaint) }

        BtnKind.DANGER -> Button(
            onClick = onClick, enabled = enabled, modifier = m, shape = shape,
            contentPadding = PaddingValues(horizontal = S.x6),
            colors = ButtonDefaults.buttonColors(containerColor = C.dangerFill, contentColor = Color.White),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp, hoveredElevation = 1.dp),
        ) { Text(text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color.White) }

        BtnKind.TEXT -> TextButton(onClick = onClick, enabled = enabled, modifier = m, shape = shape) {
            Text(text, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = if (enabled) C.primaryInk else C.inkFaint)
        }
    }
}

/** 白卡：鼠标悬停时上浮（浅色描边 + 轻微投影），可点击的卡片自动带手型光标。 */
@Composable
fun WhiteCard(
    modifier: Modifier = Modifier,
    padding: Dp = S.x4,
    onClick: (() -> Unit)? = null,
    selected: Boolean = false,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(R.box)
    if (onClick != null) {
        val src = remember { MutableInteractionSource() }
        val hovered by src.collectIsHoveredAsState()
        Surface(
            onClick = onClick,
            modifier = modifier.pointerHoverIcon(PointerIcon.Hand),
            shape = shape,
            color = if (selected) C.primaryTint else C.surface,
            border = BorderStroke(1.dp, if (selected) C.primary else if (hovered) C.primaryBar else Color.Transparent),
            shadowElevation = if (hovered && !selected) 4.dp else 0.dp,
            interactionSource = src,
        ) { Box(Modifier.padding(padding)) { content() } }
    } else {
        Surface(
            modifier = modifier, shape = shape, color = C.surface,
            border = if (selected) BorderStroke(1.5.dp, C.primary) else null,
        ) { Box(Modifier.padding(padding)) { content() } }
    }
}

@Composable
fun BackButton(onClick: () -> Unit) {
    val src = remember { MutableInteractionSource() }
    val hovered by src.collectIsHoveredAsState()
    Surface(
        onClick = onClick, shape = CircleShape, color = if (hovered) C.primaryTint else C.surface,
        modifier = Modifier.size(38.dp).pointerHoverIcon(PointerIcon.Hand), interactionSource = src,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(Icons.Default.ArrowBack, contentDescription = "返回", tint = C.ink, modifier = Modifier.size(19.dp))
        }
    }
}

@Composable
fun TopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    subtitle: String? = null,
    actions: @Composable () -> Unit = {},
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = S.x6, vertical = S.x4),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            BackButton(onBack); Spacer(Modifier.width(S.x3))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = T.h2, maxLines = 1)
            if (subtitle != null) Text(subtitle, style = T.caption, color = C.inkMuted, maxLines = 1)
        }
        actions()
    }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(text, style = T.overline, modifier = modifier.padding(bottom = S.x2))
}

@Composable
fun Badge(text: String, bg: Color, fg: Color) {
    Box(
        Modifier.background(bg, RoundedCornerShape(8.dp)).padding(horizontal = S.x2, vertical = 3.dp),
        contentAlignment = Alignment.Center,
    ) { Text(text, style = T.tiny.copy(fontWeight = FontWeight.SemiBold), color = fg) }
}

@Composable
fun EmptyState(
    title: String,
    desc: String,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    tint: Color = C.primaryTint,
    tintInk: Color = C.primaryInk,
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = S.x8, vertical = S.x12),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(72.dp).background(tint, CircleShape),
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Default.CheckCircle, contentDescription = null, tint = tintInk, modifier = Modifier.size(34.dp)) }
        Spacer(Modifier.height(S.x4))
        Text(title, style = T.h3, textAlign = TextAlign.Center)
        Spacer(Modifier.height(S.x1))
        Text(desc, style = T.caption, textAlign = TextAlign.Center)
        if (actionText != null && onAction != null) {
            Spacer(Modifier.height(S.x6))
            AppButton(actionText, onAction, modifier = Modifier.width(200.dp))
        }
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    text: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    destructive: Boolean = false,
    dismissText: String = "取消",
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = C.surface,
        shape = RoundedCornerShape(R.sheet),
        title = { Text(title, style = T.h3) },
        text = { Text(text, style = T.caption.copy(fontSize = 14.sp, lineHeight = 22.sp), color = C.ink2) },
        confirmButton = {
            if (destructive) AppButton(confirmText, onConfirm, kind = BtnKind.DANGER, height = 42.dp) else AppButton(confirmText, onConfirm, height = 42.dp)
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(dismissText, color = C.inkMuted, fontSize = 15.sp) } },
    )
}

/** 科目视觉：每种科目一个色阶（色块 + 字），颜色不是唯一信号——还有字形与名称。 */
data class SubjectLook(val tint: Color, val ink: Color, val bar: Color, val glyph: String)

fun subjectLook(id: String): SubjectLook = when (id) {
    "db" -> SubjectLook(C.infoTint, C.infoInk, C.infoBar, "库")
    "ds" -> SubjectLook(C.primaryTint, C.primaryInk, C.primaryBar, "构")
    "iot" -> SubjectLook(C.warningTint, C.warningInk, C.warningBar, "物")
    "la" -> SubjectLook(C.roseTint, C.roseInk, C.roseBar, "代")
    else -> SubjectLook(C.successTint, C.successInk, C.successBar, "网")
}

@Composable
fun SubjectTile(look: SubjectLook, size: Dp = 48.dp) {
    Box(
        Modifier.size(size).background(look.tint, RoundedCornerShape(size * 0.3f)),
        contentAlignment = Alignment.Center,
    ) { Text(look.glyph, fontSize = (size.value * 0.42f).sp, fontWeight = FontWeight.Bold, color = look.ink) }
}

@Composable
fun FilterChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val src = remember { MutableInteractionSource() }
    val hovered by src.collectIsHoveredAsState()
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(R.box),
        color = if (selected) C.primaryTint else if (hovered) C.primaryTint.copy(alpha = 0.55f) else C.surface,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) C.primary else C.line),
        modifier = Modifier.height(34.dp).pointerHoverIcon(PointerIcon.Hand),
        interactionSource = src,
    ) {
        Row(Modifier.padding(horizontal = S.x3), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text,
                style = T.tiny.copy(fontSize = 13.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium),
                color = if (selected) C.primaryInk else if (hovered) C.ink else C.ink2,
            )
        }
    }
}

/** 响应式等宽栅格：按可用宽度与最小卡片宽度自动决定列数，每行末尾用空位补齐。 */
@Composable
fun <T> GridColumns(
    items: List<T>,
    minItemWidth: Dp,
    spacing: Dp,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit,
) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val cols = ((maxWidth + spacing) / (minItemWidth + spacing)).toInt().coerceAtLeast(1)
        Column(verticalArrangement = Arrangement.spacedBy(spacing)) {
            items.chunked(cols).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing)) {
                    row.forEach { item -> Box(Modifier.weight(1f)) { content(item) } }
                    repeat(cols - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

private val CODE_LINE = Regex(
    "^\\s*(import\\s+\\w|from\\s+\\w+\\s+import|def\\s+\\w+\\s*\\(|class\\s+\\w+|return\\b|if\\b.*:|elif\\b.*:|else\\s*:|for\\b.*:|while\\b.*:|print\\(|#include|#\\s|//|public\\s|private\\s|static\\s|void\\s|int\\s+\\w+|char\\s+\\w+|float\\s+\\w+|unsigned\\s|sbit\\s|System\\.out|console\\.log|SELECT\\b|CREATE\\b)"
)

/** 判断一段答案文本是否像代码（≥2 行以常见代码关键字开头），用于简答卡片与总览改用等宽字体。 */
fun looksLikeCode(text: String): Boolean = text.lines().count { CODE_LINE.containsMatchIn(it) } >= 2
