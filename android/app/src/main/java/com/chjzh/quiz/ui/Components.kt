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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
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
    height: Dp = 52.dp,
) {
    val shape = RoundedCornerShape(R.box)
    val m = modifier.height(height)
    when (kind) {
        BtnKind.PRIMARY -> Button(
            onClick = onClick, enabled = enabled, modifier = m, shape = shape,
            contentPadding = PaddingValues(horizontal = S.x6),
            colors = ButtonDefaults.buttonColors(
                containerColor = C.primary, contentColor = C.onPrimary,
                disabledContainerColor = C.line, disabledContentColor = C.inkMuted,
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp, pressedElevation = 0.dp, disabledElevation = 0.dp),
        ) { Text(text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.White) }

        BtnKind.SECONDARY -> OutlinedButton(
            onClick = onClick, enabled = enabled, modifier = m, shape = shape,
            contentPadding = PaddingValues(horizontal = S.x6),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = C.ink),
            border = androidx.compose.foundation.BorderStroke(1.dp, C.line),
        ) { Text(text, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = C.ink) }

        BtnKind.DANGER -> Button(
            onClick = onClick, enabled = enabled, modifier = m, shape = shape,
            contentPadding = PaddingValues(horizontal = S.x6),
            colors = ButtonDefaults.buttonColors(containerColor = C.dangerFill, contentColor = Color.White),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
        ) { Text(text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.White) }

        BtnKind.TEXT -> TextButton(onClick = onClick, enabled = enabled, modifier = m, shape = shape) {
            Text(text, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = if (enabled) C.primaryInk else C.inkFaint)
        }
    }
}

@Composable
fun WhiteCard(
    modifier: Modifier = Modifier,
    padding: Dp = S.x4,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(R.box)
    val base = if (onClick != null) modifier.clickable(onClick = onClick) else modifier
    Surface(modifier = base, shape = shape, color = C.surface) {
        Box(Modifier.padding(padding)) { content() }
    }
}

@Composable
fun BackButton(onClick: () -> Unit) {
    Surface(onClick = onClick, shape = CircleShape, color = C.surface, modifier = Modifier.size(40.dp)) {
        Box(contentAlignment = Alignment.Center) {
            Icon(Icons.Default.ArrowBack, contentDescription = "返回", tint = C.ink, modifier = Modifier.size(20.dp))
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
        modifier = Modifier.fillMaxWidth().padding(horizontal = S.x4, vertical = S.x2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            BackButton(onBack); Spacer(Modifier.width(S.x3))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = T.h3, maxLines = 1)
            if (subtitle != null) Text(subtitle, style = T.tiny, color = C.inkMuted, maxLines = 1)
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
            AppButton(actionText, onAction, modifier = Modifier.fillMaxWidth())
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
        text = { Text(text, style = T.caption.copy(fontSize = 14.sp, lineHeight = 21.sp), color = C.ink2) },
        confirmButton = {
            if (destructive) AppButton(confirmText, onConfirm, kind = BtnKind.DANGER, height = 44.dp) else AppButton(confirmText, onConfirm, height = 44.dp)
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(dismissText, color = C.inkMuted, fontSize = 15.sp) } },
    )
}

/** 科目视觉：每种科目一个色阶（色块+字），颜色不是唯一信号——还有字形与名称。 */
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
        Modifier.size(size).background(look.tint, RoundedCornerShape(R.box)),
        contentAlignment = Alignment.Center,
    ) { Text(look.glyph, fontSize = (size.value * 0.42f).sp, fontWeight = FontWeight.Bold, color = look.ink) }
}

/** 顶部大标题区（页面头），统一左右 16 边距。 */
@Composable
fun ScreenColumn(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(modifier = modifier.fillMaxWidth().padding(horizontal = S.x4)) { content() }
}

/** 窗口宽度断点：<600dp 手机、600–839dp 小平板/折叠屏、≥840dp 大平板。 */
enum class WindowClass { COMPACT, MEDIUM, EXPANDED }

@Composable
fun rememberWindowClass(): WindowClass {
    val w = LocalConfiguration.current.screenWidthDp
    return when {
        w >= 840 -> WindowClass.EXPANDED
        w >= 600 -> WindowClass.MEDIUM
        else -> WindowClass.COMPACT
    }
}

/** 居中限宽页面容器：宽屏下内容不超过 maxWidth 并水平居中，手机（< maxWidth）保持全宽。 */
@Composable
fun CenteredPage(maxWidth: Dp = 840.dp, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Box(Modifier.widthIn(max = maxWidth).fillMaxSize()) { content() }
    }
}

@Composable
fun FilterChip(text: String, selected: Boolean, onClick: () -> Unit) {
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
