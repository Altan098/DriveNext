package ru.mtuci.drivenext.presentation.common

import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import androidx.fragment.app.FragmentManager
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointBackward
import com.google.android.material.datepicker.MaterialDatePicker
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * Маска ДД/ММ/ГГГГ: при вводе цифр слэши подставляются автоматически.
 * Слэш добавляется только перед следующей цифрой, поэтому удаление работает естественно.
 */
class DateMaskWatcher(private val editText: EditText) : TextWatcher {

    private var selfChange = false

    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit

    override fun afterTextChanged(s: Editable?) {
        if (selfChange || s == null) return
        val digits = s.filter { it.isDigit() }.take(8)
        val formatted = buildString {
            digits.forEachIndexed { index, c ->
                if (index == 2 || index == 4) append('/')
                append(c)
            }
        }
        if (formatted != s.toString()) {
            selfChange = true
            editText.setText(formatted)
            editText.setSelection(formatted.length)
            selfChange = false
        }
    }
}

/**
 * Открывает MaterialDatePicker. Выбрать можно только дату не позже сегодняшней.
 * Пикер возвращает полночь выбранного дня в UTC (миллисекунды), поэтому переводим с ZoneOffset.UTC.
 */
fun FragmentManager.showDatePicker(
    title: String,
    initial: LocalDate?,
    tag: String,
    onPicked: (LocalDate) -> Unit
) {
    val selection = (initial ?: LocalDate.now().minusYears(20))
        .atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

    val picker = MaterialDatePicker.Builder.datePicker()
        .setTitleText(title)
        .setSelection(selection)
        .setCalendarConstraints(
            CalendarConstraints.Builder()
                .setValidator(DateValidatorPointBackward.now())
                .build()
        )
        .build()

    picker.addOnPositiveButtonClickListener { selectedDateUtcMillis ->
        onPicked(Instant.ofEpochMilli(selectedDateUtcMillis).atZone(ZoneOffset.UTC).toLocalDate())
    }
    picker.show(this, tag)
}
