package com.chjzh.quiz.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.compose.runtime.Immutable
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

/**
 * 错题记录：一道题在错题本里只占一行，记错误次数、最后答错时间、是否已订正。
 * 规则（与用户确认）：答错 → 进错题本/错误次数 +1/标为未订正；答对 → 只标“已订正”，不自动移除，可手动移出。
 */
@Immutable
@Entity(tableName = "wrong_questions")
data class WrongEntity(
    @PrimaryKey val questionId: String,
    val subjectId: String,
    val wrongCount: Int,
    val lastWrongAt: Long,
    val corrected: Boolean,
    val lastCorrectAt: Long,
)

@Dao
interface WrongDao {
    @Query("SELECT * FROM wrong_questions ORDER BY lastWrongAt DESC")
    fun observeAll(): Flow<List<WrongEntity>>

    @Query("SELECT * FROM wrong_questions WHERE subjectId = :sid ORDER BY lastWrongAt DESC")
    fun observeBySubject(sid: String): Flow<List<WrongEntity>>

    @Query("SELECT * FROM wrong_questions WHERE questionId = :qid LIMIT 1")
    suspend fun find(qid: String): WrongEntity?

    @Query("SELECT * FROM wrong_questions WHERE subjectId = :sid ORDER BY lastWrongAt DESC")
    suspend fun listBySubject(sid: String): List<WrongEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(e: WrongEntity)

    @Query("DELETE FROM wrong_questions WHERE questionId = :qid")
    suspend fun delete(qid: String)

    @Query("DELETE FROM wrong_questions WHERE subjectId = :sid")
    suspend fun clearSubject(sid: String)

    @Query("DELETE FROM wrong_questions")
    suspend fun clearAll()
}

@Database(entities = [WrongEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun wrongDao(): WrongDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        fun get(ctx: Context): AppDatabase =
            INSTANCE ?: synchronized(AppDatabase::class.java) {
                INSTANCE ?: Room.databaseBuilder(
                    ctx.applicationContext, AppDatabase::class.java, "quiz.db"
                ).build().also { INSTANCE = it }
            }
    }
}

object WrongRepo {
    private fun dao(ctx: Context) = AppDatabase.get(ctx).wrongDao()

    suspend fun recordWrong(ctx: Context, subjectId: String, qid: String) {
        val d = dao(ctx)
        val cur = d.find(qid)
        val now = System.currentTimeMillis()
        d.upsert(
            WrongEntity(
                questionId = qid,
                subjectId = subjectId,
                wrongCount = (cur?.wrongCount ?: 0) + 1,
                lastWrongAt = now,
                corrected = false,
                lastCorrectAt = cur?.lastCorrectAt ?: 0L,
            )
        )
    }

    suspend fun markCorrected(ctx: Context, qid: String) {
        val d = dao(ctx)
        val cur = d.find(qid) ?: return
        if (!cur.corrected) d.upsert(cur.copy(corrected = true, lastCorrectAt = System.currentTimeMillis()))
    }

    suspend fun remove(ctx: Context, qid: String) = dao(ctx).delete(qid)
    suspend fun clearSubject(ctx: Context, sid: String) = dao(ctx).clearSubject(sid)
    suspend fun list(ctx: Context, sid: String) = dao(ctx).listBySubject(sid)
}
