package com.example.moneyleakai.ui.components

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Shared currency/date formatting. Previously every screen (Dashboard, ExpenseList, Budget,
 * AddExpense) redeclared its own private `toInr()`/date formatters, with two slightly different
 * `Locale` constructions for the same "en-IN" locale (`Locale.forLanguageTag("en-IN")` vs.
 * `Locale("en", "IN")`) - functionally equivalent but a maintenance smell. Consolidated here.
 */
val IndianLocale: Locale = Locale.forLanguageTag("en-IN")

fun Long.toInrCurrency(): String =
    NumberFormat.getCurrencyInstance(IndianLocale).format(this / 100.0)

fun Long.toShortTime(): String =
    SimpleDateFormat("h:mm a", IndianLocale).format(Date(this))

fun Long.toShortDate(): String =
    SimpleDateFormat("dd MMM", IndianLocale).format(Date(this))

fun Long.toDisplayDate(): String =
    SimpleDateFormat("EEE, dd MMM yyyy", IndianLocale).format(Date(this))

fun Long.toGroupDateLabel(): String =
    SimpleDateFormat("EEE, dd MMM", IndianLocale).format(Date(this))

fun Long.toDayKey(): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(this))

fun Long.toMonthKey(): String =
    SimpleDateFormat("yyyy-MM", Locale.US).format(Date(this))

fun String.monthKeyToLabel(): String = runCatching {
    val date = SimpleDateFormat("yyyy-MM", Locale.US).parse(this)
    if (date == null) this else SimpleDateFormat("MMM yyyy", IndianLocale).format(date)
}.getOrDefault(this)
