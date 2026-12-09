package com.clairjour.app.domain

import android.content.Context
import kotlinx.datetime.LocalDate
import java.math.BigDecimal
import java.text.NumberFormat
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Currency
import java.util.Locale

object Formatters {
    private val EURO: Currency = Currency.getInstance("EUR")

    fun currency(amount: Double, context: Context): String {
        val locale = context.resources.configuration.locales.get(0) ?: Locale.getDefault()
        // Amounts are entered in euros; an in-app language without a country ("fr") has no currency.
        return NumberFormat.getCurrencyInstance(locale).apply { currency = EURO }.format(amount)
    }

    /**
     * Plain decimal text for an editable field: 10000000.0 gives "10000000" (not "1.0E7"),
     * 12.5 gives "12.5". Uses a dot, which the input fields accept alongside the comma.
     */
    fun editableNumber(value: Double): String =
        BigDecimal.valueOf(value).stripTrailingZeros().toPlainString()

    fun date(date: LocalDate, context: Context): String {
        val locale = context.resources.configuration.locales.get(0) ?: Locale.getDefault()
        val javaDate = java.time.LocalDate.of(date.year, date.monthNumber, date.dayOfMonth)
        return javaDate.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale))
    }
}
