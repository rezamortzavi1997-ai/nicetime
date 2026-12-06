package ir.nicetime.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

data class Task(
    val id: Long,
    val title: String,
    val category: String,
    val date: LocalDate,
    val hour: Int,
    val minute: Int,
    val repeat: String,   // once | daily | weekly | monthly | yearly
    val note: String,
    val done: Boolean
)

object Store {
    private fun sp(c: Context) = c.getSharedPreferences("nicetime", Context.MODE_PRIVATE)

    fun load(c: Context): List<Task> {
        val a = JSONArray(sp(c).getString("tasks", "[]"))
        return (0 until a.length()).map {
            val o = a.getJSONObject(it)
            Task(
                o.getLong("id"), o.getString("title"), o.getString("cat"),
                LocalDate.ofEpochDay(o.getLong("date")), o.getInt("h"), o.getInt("m"),
                o.getString("rep"), o.getString("note"), o.getBoolean("done")
            )
        }
    }

    fun save(c: Context, list: List<Task>) {
        val a = JSONArray()
        list.forEach {
            a.put(
                JSONObject().put("id", it.id).put("title", it.title).put("cat", it.category)
                    .put("date", it.date.toEpochDay()).put("h", it.hour).put("m", it.minute)
                    .put("rep", it.repeat).put("note", it.note).put("done", it.done)
            )
        }
        sp(c).edit().putString("tasks", a.toString()).apply()
    }

    fun lang(c: Context): String {
        val v = sp(c).getString("lang", null)
        if (v != null) return v
        val sys = java.util.Locale.getDefault().language
        return if (sys == "en" || sys == "de") sys else "fa"
    }
    fun setLang(c: Context, v: String) = sp(c).edit().putString("lang", v).apply()

    fun dark(c: Context): Boolean = sp(c).getBoolean("dark", false)
    fun setDark(c: Context, v: Boolean) = sp(c).edit().putBoolean("dark", v).apply()

    fun categories(c: Context): List<String> =
        sp(c).getString("cats", "قسط|کار|شخصی")!!.split("|").filter { it.isNotBlank() }
    fun setCategories(c: Context, v: List<String>) = sp(c).edit().putString("cats", v.joinToString("|")).apply()

    fun askedExact(c: Context): Boolean = sp(c).getBoolean("askedExact", false)
    fun setAskedExact(c: Context) = sp(c).edit().putBoolean("askedExact", true).apply()
}
