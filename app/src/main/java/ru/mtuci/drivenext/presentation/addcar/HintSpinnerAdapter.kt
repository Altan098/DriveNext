package ru.mtuci.drivenext.presentation.addcar

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.core.content.ContextCompat
import ru.mtuci.drivenext.R

/** Адаптер для Spinner, у которого первая строка — серая подсказка, выбрать её нельзя. */
class HintSpinnerAdapter(context: Context, items: List<String>) :
    ArrayAdapter<String>(context, R.layout.item_spinner, items) {

    init {
        setDropDownViewResource(R.layout.item_spinner_dropdown)
    }

    override fun isEnabled(position: Int): Boolean = position != 0

    // Закрытый Spinner
    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View =
        super.getView(position, convertView, parent).also { paint(it, position) }

    // Строка выпадающего списка
    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View =
        super.getDropDownView(position, convertView, parent).also { paint(it, position) }

    private fun paint(view: View, position: Int) {
        val color = if (position == 0) R.color.hint else R.color.text_primary
        (view as TextView).setTextColor(ContextCompat.getColor(context, color))
    }
}
