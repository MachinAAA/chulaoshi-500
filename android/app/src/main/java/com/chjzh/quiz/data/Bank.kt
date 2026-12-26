package com.chjzh.quiz.data

import android.content.Context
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
}

@Immutable
class BankData(val subjects: List<Subject>) {
    private val map = subjects.associateBy { it.id }
    operator fun get(id: String): Subject? = map[id]
    val totalQuestions: Int get() = subjects.sumOf { it.questions.size }
}

/** 题库单例：启动时从 assets/questions.json 解析一次（537 题，约 180KB）。 */
object Bank {
    @Volatile
    private var cached: BankData? = null

    fun get(ctx: Context): BankData {
        cached?.let { return it }
        synchronized(this) {
            cached?.let { return it }
            val text = ctx.applicationContext.assets.open("questions.json")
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
                            id = q.getString("id"),
                            type = type,
                            stem = q.getString("stem"),
                            options = opts,
                            optionNotes = notes,
                            answer = ans,
                            answerText = q.optString("answerText", ""),
                            analysis = q.optString("analysis", ""),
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
