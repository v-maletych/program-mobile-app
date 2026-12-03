package com.maletych.expensetracker.data.remote

import com.maletych.expensetracker.data.local.RateEntity

/**
 * Безпечний мапер DTO -> Room Entity (згенеровано AI).
 * Повертає null, якщо обов'язкові поля відсутні або курс некоректний (<= 0),
 * щоб «биті» записи не потрапили в кеш.
 */
fun NbuRateDto.toEntityOrNull(now: Long = System.currentTimeMillis()): RateEntity? {
    val safeCode = code?.trim()?.uppercase()?.takeIf { it.length == 3 } ?: return null
    val safeRate = rate?.takeIf { it > 0.0 && !it.isNaN() && !it.isInfinite() } ?: return null
    return RateEntity(
        code = safeCode,
        name = name?.trim().orEmpty().ifEmpty { safeCode },
        rate = safeRate,
        exchangeDate = exchangeDate.orEmpty(),
        cachedAt = now
    )
}

fun List<NbuRateDto>.toEntities(now: Long = System.currentTimeMillis()): List<RateEntity> =
    mapNotNull { it.toEntityOrNull(now) }
