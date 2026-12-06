package ir.nicetime.app

import androidx.compose.runtime.compositionLocalOf
import java.time.LocalDate
import java.time.Month
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

class S(
    val all: String, val empty: String, val newTask: String, val editTask: String,
    val titleHint: String, val noteHint: String, val save: String, val confirm: String,
    val cancel: String, val add: String, val newGroup: String, val groupHint: String,
    val dateTitle: String, val timeTitle: String, val plusNew: String, val language: String,
    val done: String, val today: String, val tomorrow: String,
    val catPay: String, val catWork: String, val catPersonal: String,
    val once: String, val daily: String, val weekly: String, val monthly: String, val yearly: String,
    val back: String, val delete: String,
    val dueNow: String, val snooze: String, val alertHeader: String, val channel: String,
    val upcoming: (Int) -> String, val days: (Int) -> String, val overdue: (Int) -> String
) {
    fun cat(key: String): String = when (key) {
        "قسط" -> catPay
        "کار" -> catWork
        "شخصی" -> catPersonal
        else -> key
    }
}

val Fa = S(
    all = "همه", empty = "هنوز برنامه‌ای نداری.\nبا دکمه + شروع کن.", newTask = "برنامه جدید",
    editTask = "ویرایش برنامه", titleHint = "عنوان برنامه", noteHint = "یادداشت یا مبلغ، اختیاری",
    save = "ذخیره", confirm = "تأیید", cancel = "لغو", add = "افزودن", newGroup = "گروه جدید",
    groupHint = "مثلاً خانواده", dateTitle = "تاریخ", timeTitle = "ساعت", plusNew = "+ جدید",
    language = "زبان", done = "انجام شد", today = "امروز", tomorrow = "فردا",
    catPay = "قسط", catWork = "کار", catPersonal = "شخصی",
    once = "یک‌بار", daily = "روزانه", weekly = "هفتگی", monthly = "ماهانه", yearly = "سالانه",
    back = "بازگشت", delete = "حذف", dueNow = "الان موعدشه", snooze = "۱ ساعت بعد",
    alertHeader = "Nicetime · الان", channel = "یادآوری برنامه‌ها",
    upcoming = { "${faDigits(it.toString())} برنامه پیش‌رو" },
    days = { "${faDigits(it.toString())} روز" },
    overdue = { "${faDigits(it.toString())} روز گذشته" }
)

val En = S(
    all = "All", empty = "No plans yet.\nTap + to start.", newTask = "New plan",
    editTask = "Edit plan", titleHint = "Title", noteHint = "Note or amount, optional",
    save = "Save", confirm = "OK", cancel = "Cancel", add = "Add", newGroup = "New group",
    groupHint = "e.g. Family", dateTitle = "Date", timeTitle = "Time", plusNew = "+ New",
    language = "Language", done = "Done", today = "Today", tomorrow = "Tomorrow",
    catPay = "Installments", catWork = "Work", catPersonal = "Personal",
    once = "Once", daily = "Daily", weekly = "Weekly", monthly = "Monthly", yearly = "Yearly",
    back = "Back", delete = "Delete", dueNow = "It's time", snooze = "In 1 hour",
    alertHeader = "Nicetime · now", channel = "Plan reminders",
    upcoming = { "$it upcoming" },
    days = { if (it == 1) "1 day" else "$it days" },
    overdue = { if (it == 1) "1 day overdue" else "$it days overdue" }
)

val De = S(
    all = "Alle", empty = "Noch keine Termine.\nTippe auf +, um zu starten.", newTask = "Neuer Termin",
    editTask = "Termin bearbeiten", titleHint = "Titel", noteHint = "Notiz oder Betrag, optional",
    save = "Speichern", confirm = "OK", cancel = "Abbrechen", add = "Hinzufügen", newGroup = "Neue Gruppe",
    groupHint = "z. B. Familie", dateTitle = "Datum", timeTitle = "Uhrzeit", plusNew = "+ Neu",
    language = "Sprache", done = "Erledigt", today = "Heute", tomorrow = "Morgen",
    catPay = "Rate", catWork = "Arbeit", catPersonal = "Privat",
    once = "Einmalig", daily = "Täglich", weekly = "Wöchentlich", monthly = "Monatlich", yearly = "Jährlich",
    back = "Zurück", delete = "Löschen", dueNow = "Es ist soweit", snooze = "In 1 Std.",
    alertHeader = "Nicetime · jetzt", channel = "Termin-Erinnerungen",
    upcoming = { "$it anstehend" },
    days = { if (it == 1) "1 Tag" else "$it Tage" },
    overdue = { if (it == 1) "1 Tag überfällig" else "$it Tage überfällig" }
)

fun sFor(lang: String): S = when (lang) {
    "en" -> En
    "de" -> De
    else -> Fa
}

val LocalS = compositionLocalOf { Fa }
val LocalLang = compositionLocalOf { "fa" }

object Fmt {
    fun locale(lang: String): Locale = if (lang == "de") Locale.GERMAN else Locale.ENGLISH

    fun date(d: LocalDate, lang: String, forceYear: Boolean = true): String {
        if (lang == "fa") return Jalali.format(d)
        val withYear = forceYear || d.year != LocalDate.now().year
        val pattern = if (lang == "de") (if (withYear) "d. MMM yyyy" else "d. MMM") else (if (withYear) "MMM d, yyyy" else "MMM d")
        return d.format(DateTimeFormatter.ofPattern(pattern, locale(lang)))
    }

    fun monthNames(lang: String): List<String> =
        (1..12).map { Month.of(it).getDisplayName(TextStyle.SHORT, locale(lang)) }
}
