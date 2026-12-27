package com.chjzh.quiz.desktop

import androidx.compose.runtime.Immutable
import org.json.JSONObject

enum class QType { SINGLE, MULTI, SHORT }

@Immutable
data class Question(
    val id: String,
    val type: QType,
    val stem: String,
    val options: List<String>,
    val optionNotes: List<String>,
    val answer: List<Int>,
    val answerText: String,
    val analysis: String,
    val source: String,
)

@Immutable
data class Subject(
    val id: String,
    val name: String,
    val desc: String,
    val questions: List<Question>,
) {
    val singles: List<Question> get() = questions.filter { it.type == QType.SINGLE }
    val multis: List<Question> get() = questions.filter { it.type == QType.MULTI }
    val shorts: List<Question> get() = questions.filter { it.type == QType.SHORT }
    val objectiveCount: Int get() = questions.count { it.type != QType.SHORT }
}

class BankData(val subjects: List<Subject>) {
    private val map = subjects.associateBy { it.id }
    operator fun get(id: String): Subject? = map[id]
    val totalQuestions: Int get() = subjects.sumOf { it.questions.size }
}

object Bank {
    @Volatile
    private var cached: BankData? = null

    fun get(): BankData {
        cached?.let { return it }
        synchronized(this) {
            cached?.let { return it }
            val text = Bank::class.java.getResourceAsStream("/questions.json")!!
                .bufferedReader(Charsets.UTF_8).use { it.readText() }
            val root = JSONObject(text)
            val arr = root.getJSONArray("subjects")
            val subjects = ArrayList<Subject>(arr.length())
            for (i in 0 until arr.length()) {
                val s = arr.getJSONObject(i)
                val qa = s.getJSONArray("questions")
                val qs = ArrayList<Question>(qa.length())
                for (j in 0 until qa.length()) {
                    val q = qa.getJSONObject(j)
                    val type = when (q.getString("type")) {
                        "multi" -> QType.MULTI
                        "short" -> QType.SHORT
                        else -> QType.SINGLE
                    }
                    val opts = q.optJSONArray("options")?.let { a -> List(a.length()) { a.getString(it) } } ?: emptyList()
                    val notes = q.optJSONArray("optionNotes")?.let { a -> List(a.length()) { a.getString(it) } } ?: emptyList()
                    val ans = q.optJSONArray("answer")?.let { a -> List(a.length()) { a.getInt(it) } } ?: emptyList()
                    qs.add(
                        Question(
                            id = q.getString("id"), type = type, stem = q.getString("stem"),
                            options = opts, optionNotes = notes, answer = ans,
                            answerText = q.optString("answerText", ""), analysis = q.optString("analysis", ""),
                            source = q.optString("src", ""),
                        )
                    )
                }
                subjects.add(Subject(s.getString("id"), s.getString("name"), s.optString("desc", ""), qs))
            }
            return BankData(subjects).also { cached = it }
        }
    }
}

enum class QuizMode { RANDOM, WRONG, SEQUENTIAL }

data class AnswerRecord(val q: Question, val selected: Set<Int>, val correct: Boolean, val gained: Int)

fun drawPool(subject: Subject, mode: QuizMode, wrong: List<WrongEntity>): List<Question> = when (mode) {
    QuizMode.RANDOM -> (subject.singles.shuffled().take(25) + subject.multis.shuffled().take(7)).shuffled()
    QuizMode.WRONG -> {
        val ids = wrong.map { it.questionId }.toSet()
        subject.questions.filter { it.id in ids && it.type != QType.SHORT }.shuffled().take(32)
    }
    QuizMode.SEQUENTIAL -> subject.questions.filter { it.type != QType.SHORT }
}

fun maxPoints(q: Question): Int = when (q.type) {
    QType.SINGLE -> 1
    QType.MULTI -> 2
    else -> 0
}

/** 计分：单选满分 1 分；多选全对 2 分、漏选（只选了正确项但没选全）得 1 分、错选 0 分。 */
fun judge(q: Question, sel: Set<Int>): Pair<Boolean, Int> {
    val ans = q.answer.toSet()
    return when (q.type) {
        QType.SINGLE -> {
            val ok = sel == ans
            ok to (if (ok) 1 else 0)
        }
        QType.MULTI -> when {
            sel == ans -> true to 2
            sel.isNotEmpty() && ans.containsAll(sel) -> false to 1
            else -> false to 0
        }
        else -> false to 0
    }
}

fun lettersOf(idx: Collection<Int>): String = idx.sorted().joinToString("、") { "ABCDE"[it].toString() }

fun maskOf(sel: Set<Int>): Int = sel.fold(0) { acc, i -> acc or (1 shl i) }
