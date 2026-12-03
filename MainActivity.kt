package com.example.schoolwidget

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 32, 28, 32)
            setBackgroundColor(Color.rgb(8, 10, 16))
        }
        val title = TextView(this).apply {
            text = "Расписание 7В"
            textSize = 26f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        val info = TextView(this).apply {
            text = "Виджет готов к добавлению на главный экран.\n\nЗажми пустое место на рабочем столе Samsung → Виджеты → Расписание школы → выбери размер и добавь его.\n\nРасписание работает по местному времени телефона. Для обновления данных открой это приложение или дождись автоматического обновления."
            textSize = 16f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 24, 0, 0)
        }
        root.addView(title)
        root.addView(info)
        setContentView(root)
        ScheduleWidgetProvider.updateAll(this)
    }
}
