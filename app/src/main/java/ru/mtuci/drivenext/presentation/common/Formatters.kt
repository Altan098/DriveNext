package ru.mtuci.drivenext.presentation.common

import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Форматирование денег и дат для экранов лабы 4. */
object Formatters {

    private val russian = Locale("ru")
    private val fullDate = DateTimeFormatter.ofPattern("d MMMM yyyy", russian)
    private val shortDate = DateTimeFormatter.ofPattern("dd.MM.yyyy", russian)

    /** 12500 -> «12 500» (с пробелом между тысячами). */
    fun money(value: Int): String = NumberFormat.getIntegerInstance(russian).format(value)

    /** 2026-11-12 -> «12 ноября 2026». */
    fun fullDate(date: LocalDate): String = date.format(fullDate)

    /** 2026-11-12 -> «12.11.2026». */
    fun shortDate(date: LocalDate): String = date.format(shortDate)

    /** Номер бронирования с ведущими нулями: 7 -> «000007». */
    fun bookingNumber(id: Long): String = id.toString().padStart(6, '0')
}
