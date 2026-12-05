package com.example.myapp

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.lang.String
import kotlin.Array
import kotlin.Int
import kotlin.arrayOf

/** Data source: local SQLite database, seeded with sample tasks from arrays.  */
class DatabaseHelper(c: Context?) : SQLiteOpenHelper(c, DB_NAME, null, DB_VERSION) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE tasks (id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "title TEXT NOT NULL, description TEXT, done INTEGER DEFAULT 0)"
        )
        for (i in SEED_TITLES.indices) {
            val v = ContentValues()
            v.put("title", SEED_TITLES[i])
            v.put("description", SEED_DESCS[i])
            v.put("done", if (i == 3) 1 else 0)
            db.insert("tasks", null, v)
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, o: Int, n: Int) {
        db.execSQL("DROP TABLE IF EXISTS tasks")
        onCreate(db)
    }

    /** filter: -1 = all, 0 = pending, 1 = completed  */
    fun getTasks(filter: Int): MutableList<Task?> {
        val list: MutableList<Task?> = ArrayList<Task?>()
        val sel = if (filter == -1) null else "done=?"
        val args: Array<String?>? = if (filter == -1) null else arrayOf<String>(filter.toString())
        val c = getReadableDatabase().query("tasks", null, sel, args, null, null, "id DESC")
        while (c.moveToNext()) {
            list.add(Task(c.getInt(0), c.getString(1), c.getString(2), c.getInt(3) == 1))
        }
        c.close()
        return list
    }

    fun insert(title: String?, desc: String?) {
        val v = ContentValues()
        v.put("title", title)
        v.put("description", desc)
        v.put("done", 0)
        getWritableDatabase().insert("tasks", null, v)
    }

    fun update(t: Task) {
        val v = ContentValues()
        v.put("title", t.getTitle())
        v.put("description", t.getDescription())
        v.put("done", if (t.isDone()) 1 else 0)
        getWritableDatabase().update(
            "tasks",
            v,
            "id=?",
            arrayOf<String?>(String.valueOf(t.getId()))
        )
    }

    fun delete(id: Int) {
        getWritableDatabase().delete("tasks", "id=?", arrayOf<kotlin.String>(id.toString()))
    }

    fun deleteCompleted() {
        getWritableDatabase().delete("tasks", "done=1", null)
    }

    companion object {
        private const val DB_NAME = "tasks.db"
        private const val DB_VERSION = 1

        private val SEED_TITLES = arrayOf<kotlin.String?>(
            "Finish MAD assignment", "Study for Quiz", "Push project to GitHub",
            "Buy groceries", "Read Android docs", "Gym session"
        )
        private val SEED_DESCS = arrayOf<kotlin.String?>(
            "Adapters, menus, tabs and drawer", "Chapters 4 and 5", "Update README.md",
            "Milk, eggs, bread", "RecyclerView guide", "Leg day"
        )
    }
}