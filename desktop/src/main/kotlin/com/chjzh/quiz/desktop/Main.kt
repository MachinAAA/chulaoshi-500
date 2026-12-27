package com.chjzh.quiz.desktop

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.chjzh.quiz.study.StudyContent
import com.chjzh.quiz.ui.Badge
import com.chjzh.quiz.ui.HomeScreen
import com.chjzh.quiz.ui.OverviewScreen
import com.chjzh.quiz.ui.QuizScreen
import com.chjzh.quiz.ui.SettingsScreen
import com.chjzh.quiz.ui.ShortAnswerScreen
import com.chjzh.quiz.ui.StudyScreen
import com.chjzh.quiz.ui.SubjectScreen
import com.chjzh.quiz.ui.SubjectTile
import com.chjzh.quiz.ui.WrongBookScreen
import com.chjzh.quiz.ui.subjectLook
import com.chjzh.quiz.ui.theme.AppFont
import com.chjzh.quiz.ui.theme.C
import com.chjzh.quiz.ui.theme.QuizTheme
import com.chjzh.quiz.ui.theme.R
import com.chjzh.quiz.ui.theme.T
import java.awt.Dimension

fun main() = application {
    val state = rememberWindowState(size = DpSize(1340.dp, 860.dp), position = WindowPosition(Alignment.Center))
    val router = remember { KeyRouter() }
    Window(
        onCloseRequest = ::exitApplication,
        title = "褚老师精选500题",
        icon = painterResource("icon.png"),
        state = state,
        onPreviewKeyEvent = { ev -> router.handler?.invoke(ev) ?: false },
    ) {
        SideEffect { window.minimumSize = Dimension(1120, 740) }
        QuizTheme { CompositionLocalProvider(LocalKeyRouter provides router) { DesktopApp() } }
    }
}

sealed interface Nav {
    data object Home : Nav
    data class Subject(val id: String) : Nav
    data class Quiz(val id: String, val mode: QuizMode) : Nav
    data class WrongBook(val id: String) : Nav
    data class ShortAnswer(val id: String) : Nav
    data class Overview(val id: String) : Nav
    data class Study(val id: String) : Nav
    data object Settings : Nav
}

private enum class RootTab(val label: String, val glyph: String) {
    HOME("首页", "首"), STUDY("学习页", "学"), WRONG("错题本", "错"), SETTINGS("设置", "设")
}

@Composable
fun DesktopApp() {
    val store = remember { AppStore() }
    LaunchedEffect(Unit) { SoundEngine.init() }
    val bank = remember { Bank.get() }
    val stack = remember { mutableStateListOf<Nav>(Nav.Home) }
    var currentSubject by remember { mutableStateOf(bank.subjects.first().id) }
    var forward by remember { mutableStateOf(true) }

    fun push(n: Nav) { forward = true; stack.add(n) }
    fun pop() { if (stack.size > 1) { forward = false; stack.removeAt(stack.lastIndex) } }
    fun replaceTop(n: Nav) { forward = true; stack[stack.lastIndex] = n }
    fun openRoot(tab: RootTab) {
        forward = false
        stack.clear()
        stack.add(
            when (tab) {
                RootTab.HOME -> Nav.Home
                RootTab.STUDY -> Nav.Study(currentSubject)
                RootTab.WRONG -> Nav.WrongBook(currentSubject)
                RootTab.SETTINGS -> Nav.Settings
            }
        )
    }
    fun switchRootSubject(id: String, tab: RootTab) {
        currentSubject = id
        forward = false
        stack.clear()
        stack.add(if (tab == RootTab.STUDY) Nav.Study(id) else Nav.WrongBook(id))
    }
    fun backOrHome() {
        if (stack.size > 1) pop() else openRoot(RootTab.HOME)
    }

    val rootTab = when (stack.first()) {
        Nav.Home -> RootTab.HOME
        is Nav.Study -> RootTab.STUDY
        is Nav.WrongBook -> RootTab.WRONG
        Nav.Settings -> RootTab.SETTINGS
        else -> RootTab.HOME
    }
    val activeSubject = bank[currentSubject] ?: bank.subjects.first()

    Row(Modifier.fillMaxSize().background(C.page)) {
        Sidebar(
            active = rootTab,
            currentSubject = activeSubject,
            soundOn = store.soundOn.value,
            wrongCount = store.wrongs.size,
            onTab = { openRoot(it) },
            onToggleSound = { store.toggleSound() },
            onCurrentSubject = { openRoot(RootTab.HOME) },
        )
        Box(Modifier.width(1.dp).fillMaxHeight().background(C.line))
        Box(Modifier.weight(1f).fillMaxHeight()) {
            AnimatedContent(
                targetState = stack.last(),
                transitionSpec = {
                    val dir = if (forward) 1 else -1
                    (slideInHorizontally(tween(220)) { it / 14 * dir } + fadeIn(tween(200))) togetherWith fadeOut(tween(120))
                },
                label = "nav",
            ) { nav ->
                when (nav) {
                    Nav.Home -> HomeScreen(
                        bank = bank,
                        wrongAll = store.wrongs,
                        onOpenSubject = { currentSubject = it; push(Nav.Subject(it)) },
                    )

                    is Nav.Subject -> {
                        val subject = bank[nav.id] ?: bank.subjects.first()
                        SubjectScreen(
                            subject = subject,
                            wrong = store.wrongsOf(nav.id),
                            onBack = { pop() },
                            onStartQuiz = { push(Nav.Quiz(nav.id, QuizMode.RANDOM)) },
                            onSequential = { push(Nav.Quiz(nav.id, QuizMode.SEQUENTIAL)) },
                            onWrongPractice = { push(Nav.Quiz(nav.id, QuizMode.WRONG)) },
                            onWrongBook = { push(Nav.WrongBook(nav.id)) },
                            onShortAnswer = { push(Nav.ShortAnswer(nav.id)) },
                            onOverview = { push(Nav.Overview(nav.id)) },
                            onStudy = { push(Nav.Study(nav.id)) },
                            studyTopicCount = StudyContent.topicsFor(nav.id).size,
                        )
                    }

                    is Nav.Quiz -> {
                        val subject = bank[nav.id] ?: bank.subjects.first()
                        QuizScreen(
                            subject = subject,
                            mode = nav.mode,
                            wrong = store.wrongsOf(nav.id),
                            store = store,
                            onExit = { pop() },
                            onOpenWrongBook = { replaceTop(Nav.WrongBook(nav.id)) },
                        )
                    }

                    is Nav.WrongBook -> {
                        val subject = bank[nav.id] ?: bank.subjects.first()
                        WrongBookScreen(
                            subject = subject,
                            wrong = store.wrongsOf(nav.id),
                            subjects = bank.subjects,
                            store = store,
                            onBack = { backOrHome() },
                            onStartQuiz = { replaceTop(Nav.Quiz(nav.id, QuizMode.RANDOM)) },
                            onSwitchSubject = { switchRootSubject(it, RootTab.WRONG) },
                        )
                    }

                    is Nav.ShortAnswer -> {
                        val subject = bank[nav.id] ?: bank.subjects.first()
                        ShortAnswerScreen(subject = subject, onBack = { pop() })
                    }

                    is Nav.Overview -> {
                        val subject = bank[nav.id] ?: bank.subjects.first()
                        OverviewScreen(subject = subject, onBack = { pop() })
                    }

                    is Nav.Study -> {
                        val subject = bank[nav.id] ?: bank.subjects.first()
                        StudyScreen(
                            subject = subject,
                            subjects = bank.subjects,
                            wrong = store.wrongs,
                            onBack = { backOrHome() },
                            onSwitchSubject = { switchRootSubject(it, RootTab.STUDY) },
                        )
                    }

                    Nav.Settings -> SettingsScreen(store = store, bank = bank)
                }
            }
        }
    }
}

@Composable
private fun Sidebar(
    active: RootTab,
    currentSubject: Subject,
    soundOn: Boolean,
    wrongCount: Int,
    onTab: (RootTab) -> Unit,
    onToggleSound: () -> Unit,
    onCurrentSubject: () -> Unit,
) {
    Column(Modifier.width(236.dp).fillMaxHeight().background(C.surface)) {
        Row(
            Modifier.fillMaxWidth().padding(start = 20.dp, end = 14.dp, top = 22.dp, bottom = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(40.dp).background(C.primary, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                Text("褚", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = AppFont)
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text("褚老师精选500题", style = T.bodyStrong.copy(fontSize = 15.sp, lineHeight = 20.sp), color = C.ink, maxLines = 1)
                Spacer(Modifier.height(1.dp))
                Text("桌面版", style = T.tiny, color = C.inkMuted)
            }
        }
        Text("导航", style = T.overline, modifier = Modifier.padding(start = 22.dp, bottom = 8.dp))
        RootTab.entries.forEach { tab ->
            SidebarItem(
                tab = tab,
                active = active == tab,
                badge = if (tab == RootTab.WRONG && wrongCount > 0) wrongCount.toString() else null,
                onClick = { onTab(tab) },
            )
            Spacer(Modifier.height(4.dp))
        }
        Spacer(Modifier.weight(1f))

        Text("当前科目", style = T.overline, modifier = Modifier.padding(start = 22.dp, bottom = 8.dp))
        val subjSrc = remember { MutableInteractionSource() }
        val subjHover by subjSrc.collectIsHoveredAsState()
        Surface(
            onClick = onCurrentSubject,
            shape = RoundedCornerShape(R.box),
            color = if (subjHover) C.primaryTint.copy(alpha = 0.6f) else C.page,
            modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth().pointerHoverIcon(PointerIcon.Hand),
            interactionSource = subjSrc,
        ) {
            Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                SubjectTile(subjectLook(currentSubject.id), 30.dp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(currentSubject.name, style = T.label.copy(fontWeight = FontWeight.SemiBold), color = C.ink, maxLines = 1)
                    Text("${currentSubject.questions.size} 题 · 点击回首页", style = T.tiny.copy(fontSize = 11.sp), color = C.inkMuted, maxLines = 1)
                }
            }
        }
        Spacer(Modifier.height(10.dp))

        val sndSrc = remember { MutableInteractionSource() }
        val sndHover by sndSrc.collectIsHoveredAsState()
        Surface(
            onClick = onToggleSound,
            shape = RoundedCornerShape(R.box),
            color = if (sndHover) C.page else C.surface,
            border = BorderStroke(1.dp, C.line),
            modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth().pointerHoverIcon(PointerIcon.Hand),
            interactionSource = sndSrc,
        ) {
            Row(Modifier.padding(horizontal = 12.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(8.dp).background(if (soundOn) C.primaryBar else C.inkFaint, CircleShape))
                Spacer(Modifier.width(8.dp))
                Text("答题音效", style = T.label, color = C.ink, modifier = Modifier.weight(1f))
                Text(if (soundOn) "开" else "关", style = T.label.copy(fontWeight = FontWeight.SemiBold), color = if (soundOn) C.primaryInk else C.inkMuted)
            }
        }
        Text("v1.0.0 · 5 科 666 题", style = T.tiny.copy(fontSize = 11.sp), color = C.inkFaint, modifier = Modifier.padding(start = 20.dp, top = 14.dp, bottom = 16.dp))
    }
}

@Composable
private fun SidebarItem(tab: RootTab, active: Boolean, badge: String?, onClick: () -> Unit) {
    val src = remember { MutableInteractionSource() }
    val hovered by src.collectIsHoveredAsState()
    Box(Modifier.padding(horizontal = 12.dp).fillMaxWidth()) {
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(R.box),
            color = if (active) C.primaryTint else if (hovered) C.page else Color.Transparent,
            modifier = Modifier.fillMaxWidth().pointerHoverIcon(PointerIcon.Hand),
            interactionSource = src,
        ) {
            Row(Modifier.padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(30.dp).background(if (active) C.primary else C.page, RoundedCornerShape(9.dp)),
                    contentAlignment = Alignment.Center,
                ) { Text(tab.glyph, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = if (active) Color.White else C.ink2, fontFamily = AppFont) }
                Spacer(Modifier.width(10.dp))
                Text(
                    tab.label,
                    style = T.body.copy(fontSize = 15.sp, fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium),
                    color = if (active) C.primaryInk else C.ink,
                    modifier = Modifier.weight(1f),
                )
                if (badge != null) Badge(badge, C.dangerTint, C.dangerInk)
            }
        }
    }
}
