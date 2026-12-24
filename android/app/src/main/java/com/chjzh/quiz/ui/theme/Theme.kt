package com.chjzh.quiz.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 设计系统：由 refactoring-ui-skill Workflow A 生成。
 * 色阶来自 scripts/generate_palette.py（base: #0d9488 / cool grey / #16a34a / #dc2626 / #d97706 / #2563eb / #db2777），
 * 文字对已用 scripts/check_contrast.py 校验（普通文字 ≥ 4.5:1）。
 * 约束：三档文字色（深/中/弱）、两档字重（400+600/700）、间距取自 4 的阶、圆角统一 14dp、卡片只用“白底浮在灰底上”一种分隔方式。
 */
object Ramp {
    // primary（teal）
    val p100 = Color(0xFFEBFFFF); val p300 = Color(0xFF5BEAE4); val p400 = Color(0xFF28CBC0)
    val p500 = Color(0xFF0D9488); val p600 = Color(0xFF098B75); val p700 = Color(0xFF058163)
    val p800 = Color(0xFF017852); val p900 = Color(0xFF006B41)
    // neutral（cool grey）
    val n50 = Color(0xFFFAFDFF); val n100 = Color(0xFFF6FBFD); val n200 = Color(0xFFD3DEE4)
    val n300 = Color(0xFFB1C0C8); val n400 = Color(0xFF919EAC); val n500 = Color(0xFF707A8F)
    val n600 = Color(0xFF5C6479); val n700 = Color(0xFF494E62); val n800 = Color(0xFF35394C)
    val n900 = Color(0xFF222435)
    // success（green）
    val g100 = Color(0xFFEBFFF9); val g600 = Color(0xFF10963C); val g700 = Color(0xFF0A882F)
    val g800 = Color(0xFF047B22); val g900 = Color(0xFF006B17)
    // danger（red）
    val r100 = Color(0xFFFFEBF1); val r500 = Color(0xFFDC2626); val r600 = Color(0xFFC41818)
    val r700 = Color(0xFFAA0D0D); val r800 = Color(0xFF8F0101); val r900 = Color(0xFF6B0000)
    // warning（amber）
    val a100 = Color(0xFFFFFCEB); val a200 = Color(0xFFFFF3A8); val a500 = Color(0xFFD97706)
    val a600 = Color(0xFFC25A00); val a700 = Color(0xFFA54100); val a800 = Color(0xFF6B1C00)
    // info（blue）
    val b100 = Color(0xFFEBF8FF); val b600 = Color(0xFF1246D5); val b700 = Color(0xFF052CB8); val b800 = Color(0xFF001994)
    // rose（pink）
    val k100 = Color(0xFFFFEBFA); val k600 = Color(0xFFC3195A); val k700 = Color(0xFFA90D3E); val k800 = Color(0xFF8F0225)
}

object C {
    val page = Ramp.n100
    val surface = Color(0xFFFFFFFF)
    val sunken = Ramp.n100
    val line = Ramp.n200
    val ink = Ramp.n900
    val ink2 = Ramp.n700
    val inkMuted = Ramp.n600
    val inkFaint = Ramp.n400
    val primary = Ramp.p700
    val primaryPressed = Ramp.p800
    val primaryTint = Ramp.p100
    val primaryInk = Ramp.p900
    val primaryBar = Ramp.p500
    val onPrimary = Color.White
    val success = Ramp.g700
    val successInk = Ramp.g800
    val successDeep = Ramp.g900
    val successTint = Ramp.g100
    val successBar = Ramp.g600
    val danger = Ramp.r700
    val dangerInk = Ramp.r800
    val dangerDeep = Ramp.r900
    val dangerTint = Ramp.r100
    val dangerFill = Ramp.r600
    val dangerBar = Ramp.r500
    val warningInk = Ramp.a800
    val warningDeep = Ramp.a700
    val warningTint = Ramp.a100
    val warningBar = Ramp.a500
    val infoInk = Ramp.b800
    val infoTint = Ramp.b100
    val infoBar = Ramp.b600
    val roseInk = Ramp.k800
    val roseTint = Ramp.k100
    val roseBar = Ramp.k600
}

/** 4dp 阶：4 / 8 / 12 / 16 / 24 / 32 / 48 */
object S {
    val x1 = 4.dp; val x2 = 8.dp; val x3 = 12.dp; val x4 = 16.dp
    val x6 = 24.dp; val x8 = 32.dp; val x12 = 48.dp
}

/** 统一圆角：14dp（卡片 / 按钮 / 输入 / 选项 / 弹窗），大容器 20dp */
object R { val box = 14.dp; val sheet = 20.dp }

/** 三档文字色 × 两档字重（400/500 + 600/700） */
object T {
    val hero = TextStyle(fontSize = 30.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold, color = C.ink)
    val h1 = TextStyle(fontSize = 24.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold, color = C.ink)
    val h2 = TextStyle(fontSize = 20.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold, color = C.ink)
    val h3 = TextStyle(fontSize = 17.sp, lineHeight = 25.sp, fontWeight = FontWeight.SemiBold, color = C.ink)
    val body = TextStyle(fontSize = 16.sp, lineHeight = 26.sp, fontWeight = FontWeight.Normal, color = C.ink)
    val bodyStrong = TextStyle(fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold, color = C.ink)
    val label = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium, color = C.ink2)
    val caption = TextStyle(fontSize = 13.sp, lineHeight = 19.sp, fontWeight = FontWeight.Normal, color = C.inkMuted)
    val overline = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold, color = C.inkMuted, letterSpacing = 1.sp)
    val tiny = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium, color = C.inkMuted)
}

private val QuizColors = lightColorScheme(
    primary = C.primary,
    onPrimary = C.onPrimary,
    primaryContainer = C.primaryTint,
    onPrimaryContainer = C.primaryInk,
    secondary = C.ink2,
    onSecondary = Color.White,
    background = C.page,
    onBackground = C.ink,
    surface = C.surface,
    onSurface = C.ink,
    surfaceVariant = Ramp.n100,
    onSurfaceVariant = C.inkMuted,
    outline = Ramp.n300,
    outlineVariant = Ramp.n200,
    error = Ramp.r600,
    onError = Color.White,
    errorContainer = C.dangerTint,
    onErrorContainer = C.dangerInk,
)

/** M3 组件（Button/AlertDialog 等）从 Typography 取样式；颜色必须留空，才会跟随 LocalContentColor（否则主按钮文字会变成墨色）。 */
private fun TextStyle.plain(): TextStyle = copy(color = Color.Unspecified)

private val QuizType = Typography(
    displayLarge = T.hero.plain(), displayMedium = T.hero.plain(), displaySmall = T.hero.plain(),
    headlineLarge = T.h1.plain(), headlineMedium = T.h2.plain(), headlineSmall = T.h3.plain(),
    titleLarge = T.h2.plain(), titleMedium = T.h3.plain(), titleSmall = T.h3.plain(),
    bodyLarge = T.body.plain(), bodyMedium = T.label.plain(), bodySmall = T.caption.plain(),
    labelLarge = T.label.plain(), labelMedium = T.caption.plain(), labelSmall = T.tiny.plain(),
)

@Composable
fun QuizTheme(content: @Composable () -> Unit) {
    // 用户偏好浅色主题：不跟随系统暗色。
    MaterialTheme(colorScheme = QuizColors, typography = QuizType, content = content)
}
