package com.example.schoolwidget

import java.time.DayOfWeek
import java.time.LocalTime

data class Lesson(
    val number: Int?,
    val title: String,
    val start: LocalTime,
    val end: LocalTime
)

object ScheduleData {
    private fun l(n: Int?, title: String, start: String, end: String) =
        Lesson(n, title, LocalTime.parse(start), LocalTime.parse(end))

    val week: Map<DayOfWeek, List<Lesson>> = mapOf(
        DayOfWeek.MONDAY to listOf(
            l(1, "Разговоры о важном", "08:00", "08:40"),
            l(2, "География", "08:50", "09:30"),
            l(3, "Русский язык", "09:50", "10:30"),
            l(4, "Алгебра", "10:50", "11:30"),
            l(5, "Геометрия", "11:50", "12:30"),
            l(6, "История", "12:40", "13:20"),
            l(7, "Английский язык", "13:30", "14:10")
        ),
        DayOfWeek.TUESDAY to listOf(
            l(1, "Информатика", "08:00", "08:40"),
            l(2, "Английский язык", "08:50", "09:30"),
            l(3, "Алгебра", "09:50", "10:30"),
            l(4, "Русский язык", "10:50", "11:30"),
            l(5, "Вероятность и статистика", "11:50", "12:30"),
            l(6, "Литература", "12:40", "13:20"),
            l(7, "Физическая культура", "13:30", "14:10"),
            l(null, "Трудные вопросы физики", "14:20", "15:00"),
            l(null, "Волейбол", "15:00", "15:45")
        ),
        DayOfWeek.WEDNESDAY to listOf(
            l(1, "Труд (технология)", "08:00", "08:40"),
            l(2, "Труд (технология)", "08:50", "09:30"),
            l(3, "География", "09:50", "10:30"),
            l(4, "Геометрия", "10:50", "11:30"),
            l(5, "ИЗО", "11:50", "12:30"),
            l(6, "Русский язык", "12:40", "13:20"),
            l(7, "Биология", "13:30", "14:10")
        ),
        DayOfWeek.THURSDAY to listOf(
            l(2, "Физика", "08:50", "09:30"),
            l(3, "Физическая культура", "09:50", "10:30"),
            l(4, "Алгебра", "10:50", "11:30"),
            l(5, "Геометрия", "11:50", "12:30"),
            l(6, "История", "12:40", "13:20"),
            l(7, "Литература", "13:30", "14:10"),
            l(null, "Россия — мои горизонты", "15:10", "15:50"),
            l(null, "Волейбол", "16:30", "17:15")
        ),
        DayOfWeek.FRIDAY to listOf(
            l(1, "Русский язык", "08:00", "08:40"),
            l(2, "Алгебра", "08:50", "09:30"),
            l(3, "Музыка", "09:50", "10:30"),
            l(4, "Английский язык", "10:50", "11:30"),
            l(5, "Физика", "11:50", "12:30"),
            l(6, "История", "12:40", "13:20"),
            l(7, "Программирование на Python", "13:50", "14:30")
        )
    )

    fun dayName(day: DayOfWeek): String = when (day) {
        DayOfWeek.MONDAY -> "ПОНЕДЕЛЬНИК"
        DayOfWeek.TUESDAY -> "ВТОРНИК"
        DayOfWeek.WEDNESDAY -> "СРЕДА"
        DayOfWeek.THURSDAY -> "ЧЕТВЕРГ"
        DayOfWeek.FRIDAY -> "ПЯТНИЦА"
        DayOfWeek.SATURDAY -> "СУББОТА"
        DayOfWeek.SUNDAY -> "ВОСКРЕСЕНЬЕ"
    }
}
