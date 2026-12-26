package com.chjzh.quiz

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chjzh.quiz.data.AppDatabase
import com.chjzh.quiz.data.Bank
import com.chjzh.quiz.data.BankData
import com.chjzh.quiz.data.SoundFx
import com.chjzh.quiz.study.StudyContent
import com.chjzh.quiz.ui.HomeScreen
import com.chjzh.quiz.ui.OverviewScreen
import com.chjzh.quiz.ui.QuizMode
import com.chjzh.quiz.ui.QuizScreen
import com.chjzh.quiz.ui.ShortAnswerScreen
import com.chjzh.quiz.ui.StudyScreen
import com.chjzh.quiz.ui.StudyTopicScreen
import com.chjzh.quiz.ui.SubjectScreen
import com.chjzh.quiz.ui.WrongBookScreen
import com.chjzh.quiz.ui.theme.C
import com.chjzh.quiz.ui.theme.QuizTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        SoundFx.init(applicationContext)
        setContent {
            QuizTheme { QuizApp() }
        }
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
    data class StudyTopic(val id: String, val topicId: String) : Nav
}

@Composable
fun QuizApp() {
    val ctx = LocalContext.current.applicationContext
    // 题库在 IO 线程解析，避免首帧主线程解析 JSON 造成启动卡顿
    val bankState = produceState<BankData?>(initialValue = null) {
        value = withContext(Dispatchers.IO) { Bank.get(ctx) }
    }
    val prefs = remember { ctx.getSharedPreferences("quiz_prefs", Context.MODE_PRIVATE) }
    var soundOn by remember { mutableStateOf(prefs.getBoolean("sound_on", true)) }
    val wrongAll by remember { AppDatabase.get(ctx).wrongDao().observeAll() }
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val bank = bankState.value
    if (bank == null) {
        Box(Modifier.fillMaxSize().background(C.page))
        return
    }
    val stack = remember { mutableStateListOf<Nav>(Nav.Home) }
    var forward by remember { mutableStateOf(true) }

    fun push(n: Nav) { forward = true; stack.add(n) }
    fun pop() { if (stack.size > 1) { forward = false; stack.removeAt(stack.lastIndex) } }
    fun replaceTop(n: Nav) { forward = true; stack.removeAt(stack.lastIndex); stack.add(n) }

    BackHandler(enabled = stack.size > 1) { pop() }

    Box(Modifier.fillMaxSize().background(C.page).windowInsetsPadding(WindowInsets.safeDrawing)) {
        AnimatedContent(
            targetState = stack.last(),
            transitionSpec = {
                val dir = if (forward) 1 else -1
                (slideInHorizontally(tween(240)) { it / 8 * dir } + fadeIn(tween(220))) togetherWith fadeOut(tween(140))
            },
            label = "nav",
        ) { nav ->
            when (nav) {
                is Nav.Home -> HomeScreen(
                    bank = bank,
                    wrongAll = wrongAll,
                    soundOn = soundOn,
                    onToggleSound = {
                        soundOn = !soundOn
                        prefs.edit().putBoolean("sound_on", soundOn).apply()
                    },
                    onOpenSubject = { push(Nav.Subject(it)) },
                )

                is Nav.Subject -> {
                    val subject = bank[nav.id] ?: bank.subjects.first()
                    val wrong = wrongAll.filter { it.subjectId == nav.id }
                    SubjectScreen(
                        subject = subject,
                        wrong = wrong,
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
                    val wrong = wrongAll.filter { it.subjectId == nav.id }
                    QuizScreen(
                        subject = subject,
                        mode = nav.mode,
                        wrong = wrong,
                        soundOn = soundOn,
                        onExit = { pop() },
                        onOpenWrongBook = { replaceTop(Nav.WrongBook(nav.id)) },
                    )
                }

                is Nav.WrongBook -> {
                    val subject = bank[nav.id] ?: bank.subjects.first()
                    val wrong = wrongAll.filter { it.subjectId == nav.id }
                    WrongBookScreen(
                        subject = subject,
                        wrong = wrong,
                        onBack = { pop() },
                        onStartQuiz = { replaceTop(Nav.Quiz(nav.id, QuizMode.RANDOM)) },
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
                    StudyScreen(subject = subject, onBack = { pop() }, onOpenTopic = { push(Nav.StudyTopic(nav.id, it)) })
                }

                is Nav.StudyTopic -> {
                    val subject = bank[nav.id] ?: bank.subjects.first()
                    StudyTopicScreen(subject = subject, topicId = nav.topicId, onBack = { pop() })
                }
            }
        }
    }
}
