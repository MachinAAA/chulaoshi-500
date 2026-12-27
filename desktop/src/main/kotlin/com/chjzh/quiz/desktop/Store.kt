package com.chjzh.quiz.desktop

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip

data class WrongEntity(
    val questionId: String,
    val subjectId: String,
    val wrongCount: Int,
    val lastWrongAt: Long,
    val corrected: Boolean,
    val lastCorrectAt: Long,
)

/** 本地数据（%APPDATA%/Chulaoshi500/data.json）：音效开关、错题本、顺序刷题按题存档。 */
class AppStore {
    val soundOn = mutableStateOf(true)
    val wrongs = mutableStateListOf<WrongEntity>()
    /** 顺序刷题存档（按科目 id）；用 StateMap 以便设置页统计随存档变化刷新。 */
    val seqs = mutableStateMapOf<String, List<Triple<String, Int, Int>>>()
    private val dir = File(
        System.getenv("APPDATA")?.takeIf { it.isNotBlank() } ?: System.getProperty("user.home"),
        "Chulaoshi500",
    )
    private val file = File(dir, "data.json")

    val dataFilePath: String get() = file.absolutePath

    init {
        load()
    }

    private fun load() {
        try {
            if (!file.exists()) return
            val o = JSONObject(file.readText(Charsets.UTF_8))
            soundOn.value = o.optBoolean("soundOn", true)
            val wa = o.optJSONArray("wrongs") ?: JSONArray()
            for (i in 0 until wa.length()) {
                val w = wa.getJSONObject(i)
                wrongs.add(
                    WrongEntity(
                        w.getString("qid"), w.getString("sid"), w.optInt("n", 1), w.optLong("at", 0L),
                        w.optBoolean("fixed", false), w.optLong("fixedAt", 0L),
                    )
                )
            }
            val so = o.optJSONObject("seq") ?: JSONObject()
            val keys = so.keys()
            while (keys.hasNext()) {
                val sid = keys.next()
                val arr = so.optJSONArray(sid) ?: continue
                val recs = ArrayList<Triple<String, Int, Int>>()
                for (i in 0 until arr.length()) {
                    val p = arr.getJSONArray(i)
                    recs.add(Triple(p.getString(0), p.getInt(1), p.getInt(2)))
                }
                seqs[sid] = recs
            }
        } catch (_: Exception) {
        }
    }

    private fun persist() {
        try {
            val o = JSONObject()
            o.put("soundOn", soundOn.value)
            val wa = JSONArray()
            wrongs.forEach { w ->
                wa.put(
                    JSONObject()
                        .put("qid", w.questionId).put("sid", w.subjectId).put("n", w.wrongCount)
                        .put("at", w.lastWrongAt).put("fixed", w.corrected).put("fixedAt", w.lastCorrectAt)
                )
            }
            o.put("wrongs", wa)
            val so = JSONObject()
            seqs.forEach { (sid, recs) ->
                val arr = JSONArray()
                recs.forEach { (qid, mask, gained) -> arr.put(JSONArray().put(qid).put(mask).put(gained)) }
                so.put(sid, arr)
            }
            o.put("seq", so)
            dir.mkdirs()
            file.writeText(o.toString(), Charsets.UTF_8)
        } catch (_: Exception) {
        }
    }

    fun toggleSound() {
        soundOn.value = !soundOn.value
        persist()
    }

    fun wrongsOf(sid: String): List<WrongEntity> = wrongs.filter { it.subjectId == sid }

    fun recordWrong(sid: String, qid: String) {
        val idx = wrongs.indexOfFirst { it.questionId == qid }
        val now = System.currentTimeMillis()
        if (idx >= 0) {
            val cur = wrongs[idx]
            wrongs[idx] = cur.copy(wrongCount = cur.wrongCount + 1, lastWrongAt = now, corrected = false)
        } else {
            wrongs.add(WrongEntity(qid, sid, 1, now, false, 0L))
        }
        persist()
    }

    fun markCorrected(qid: String) {
        val idx = wrongs.indexOfFirst { it.questionId == qid }
        if (idx >= 0 && !wrongs[idx].corrected) {
            wrongs[idx] = wrongs[idx].copy(corrected = true, lastCorrectAt = System.currentTimeMillis())
            persist()
        }
    }

    fun removeWrong(qid: String) {
        wrongs.removeAll { it.questionId == qid }
        persist()
    }

    fun clearSubject(sid: String) {
        wrongs.removeAll { it.subjectId == sid }
        persist()
    }

    fun seqLoad(sid: String): List<Triple<String, Int, Int>>? = seqs[sid]

    fun seqSave(sid: String, recs: List<Triple<String, Int, Int>>) {
        seqs[sid] = recs
        persist()
    }

    fun seqClear(sid: String) {
        seqs.remove(sid)
        persist()
    }

    fun clearAllWrongs() {
        wrongs.clear()
        persist()
    }

    fun clearAllSeqs() {
        seqs.clear()
        persist()
    }
}

/** 桌面音效：JDK 自带 javax.sound 播放 wav 资源。 */
object SoundEngine {
    private var correct: Clip? = null
    private var wrongClip: Clip? = null
    private var ready = false

    fun init() {
        if (ready) return
        try {
            correct = load("/sfx_correct.wav")
            wrongClip = load("/sfx_wrong.wav")
            ready = true
        } catch (_: Exception) {
        }
    }

    private fun load(path: String): Clip? {
        val url = SoundEngine::class.java.getResource(path) ?: return null
        val stream = AudioSystem.getAudioInputStream(url)
        val c = AudioSystem.getClip()
        c.open(stream)
        return c
    }

    private fun play(c: Clip?) {
        try {
            c?.stop()
            c?.framePosition = 0
            c?.start()
        } catch (_: Exception) {
        }
    }

    fun playCorrect(on: Boolean) {
        if (on) play(correct)
    }

    fun playWrong(on: Boolean) {
        if (on) play(wrongClip)
    }
}
