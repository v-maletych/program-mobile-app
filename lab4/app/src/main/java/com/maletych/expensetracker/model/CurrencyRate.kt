package com.maletych.expensetracker.model

/** Курс валюти: 1 [code] = [rate] UAH. */
data class CurrencyRate(
    val code: String,
    val name: String,
    val rate: Double,
    val exchangeDate: String,
    val cachedAt: Long
)
