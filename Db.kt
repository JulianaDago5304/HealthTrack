package com.healthtrack.app

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class Record(
    val id: Long,
    val type: String,
    val value: Double,
    val note: String,
    val date: String,
    val done: Boolean
)

object Type {
    const val WATER = "WATER"
    const val EXERCISE = "EXERCISE"
    const val SLEEP = "SLEEP"
    val all = listOf(WATER, EXERCISE, SLEEP)

    fun label(t: String) = when (t) {
        WATER -> "Water Intake"
        EXERCISE -> "Exercise"
        else -> "Sleep"
    }

    fun unit(t: String) = when (t) {
        WATER -> "ml"
        EXERCISE -> "min"
        else -> "hrs"
    }

    fun hint(t: String) = when (t) {
        WATER -> "Amount of water (ml)"
        EXERCISE -> "Exercise duration (minutes)"
        else -> "Sleep duration (hours)"
    }

    fun goal(t: String) = when (t) {
        WATER -> 2000.0
        EXERCISE -> 30.0
        else -> 8.0
    }

    fun reminderText(t: String) = when (t) {
        WATER -> "Time to drink some water!"
        EXERCISE -> "Time to get moving – log your exercise."
        else -> "Wind down and get ready for a good night's sleep."
    }

    fun fmt(v: Double): String =
        if (v % 1.0 == 0.0) v.toLong().toString() else String.format("%.1f", v)
}

class Db(context: Context) : SQLiteOpenHelper(context, "healthtrack.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE records (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "type TEXT NOT NULL, " +
                "value REAL NOT NULL, " +
                "note TEXT, " +
                "date TEXT NOT NULL, " +
                "done INTEGER NOT NULL DEFAULT 0)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}

    private fun values(r: Record) = ContentValues().apply {
        put("type", r.type)
        put("value", r.value)
        put("note", r.note)
        put("date", r.date)
        put("done", if (r.done) 1 else 0)
    }

    fun insert(r: Record): Long = writableDatabase.insert("records", null, values(r))

    fun update(r: Record) {
        writableDatabase.update("records", values(r), "id = ?", arrayOf(r.id.toString()))
    }

    fun delete(id: Long) {
        writableDatabase.delete("records", "id = ?", arrayOf(id.toString()))
    }

    fun forDate(date: String): List<Record> {
        val out = mutableListOf<Record>()
        readableDatabase.rawQuery(
            "SELECT id, type, value, note, date, done FROM records WHERE date = ? ORDER BY id DESC",
            arrayOf(date)
        ).use { c ->
            while (c.moveToNext()) {
                out.add(
                    Record(
                        id = c.getLong(0),
                        type = c.getString(1),
                        value = c.getDouble(2),
                        note = c.getString(3) ?: "",
                        date = c.getString(4),
                        done = c.getInt(5) == 1
                    )
                )
            }
        }
        return out
    }
}
