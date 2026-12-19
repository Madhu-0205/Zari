package com.example.core

import kotlin.math.ceil

sealed interface RateLimitDecision {
    data class Allowed(val remainingInWindow: Int) : RateLimitDecision
    data class Blocked(
        val retryAfterMs: Long,
        val reason: RateLimitBlockReason
    ) : RateLimitDecision {
        val retryAfterSeconds: Int
            get() = ceil(retryAfterMs.coerceAtLeast(1L) / 1000.0).toInt().coerceAtLeast(1)
    }
}

enum class RateLimitBlockReason {
    TOO_FAST,
    WINDOW_QUOTA_EXCEEDED,
    SERVER_BACKOFF
}

class SlidingWindowRateLimiter(
    private val maxRequests: Int,
    private val windowMs: Long,
    private val minSpacingMs: Long = 0L,
    private val clockMs: () -> Long = { System.currentTimeMillis() }
) {
    init {
        require(maxRequests >= 1) { "maxRequests must be >= 1" }
        require(windowMs > 0L) { "windowMs must be positive" }
        require(minSpacingMs >= 0L) { "minSpacingMs must be non-negative" }
    }

    private val lock = Any()
    private val timestamps = ArrayDeque<Long>()
    private var cooldownUntilMs: Long = 0L

    fun tryAcquire(): RateLimitDecision = synchronized(lock) {
        val now = clockMs()
        if (now < cooldownUntilMs) {
            return RateLimitDecision.Blocked(
                retryAfterMs = cooldownUntilMs - now,
                reason = RateLimitBlockReason.SERVER_BACKOFF
            )
        }

        while (timestamps.isNotEmpty() && now - timestamps.first() >= windowMs) {
            timestamps.removeFirst()
        }

        val lastRequest = timestamps.lastOrNull()
        if (minSpacingMs > 0L && lastRequest != null) {
            val elapsed = now - lastRequest
            if (elapsed in 0 until minSpacingMs) {
                return RateLimitDecision.Blocked(
                    retryAfterMs = minSpacingMs - elapsed,
                    reason = RateLimitBlockReason.TOO_FAST
                )
            }
        }

        if (timestamps.size >= maxRequests) {
            val oldest = timestamps.first()
            val retryAfter = (oldest + windowMs - now).coerceAtLeast(1L)
            return RateLimitDecision.Blocked(
                retryAfterMs = retryAfter,
                reason = RateLimitBlockReason.WINDOW_QUOTA_EXCEEDED
            )
        }

        timestamps.addLast(now)
        RateLimitDecision.Allowed(remainingInWindow = (maxRequests - timestamps.size).coerceAtLeast(0))
    }

    fun recordServerBackoff(cooldownMs: Long) {
        if (cooldownMs <= 0L) return
        synchronized(lock) {
            val now = clockMs()
            cooldownUntilMs = maxOf(cooldownUntilMs, now + cooldownMs)
        }
    }

    fun remainingCooldownMs(): Long = synchronized(lock) {
        val now = clockMs()
        if (now < cooldownUntilMs) return cooldownUntilMs - now
        while (timestamps.isNotEmpty() && now - timestamps.first() >= windowMs) {
            timestamps.removeFirst()
        }
        val windowWait = if (timestamps.size >= maxRequests) {
            (timestamps.first() + windowMs - now).coerceAtLeast(0L)
        } else {
            0L
        }
        val spacingWait = if (minSpacingMs > 0L && timestamps.isNotEmpty()) {
            (timestamps.last() + minSpacingMs - now).coerceAtLeast(0L)
        } else {
            0L
        }
        maxOf(windowWait, spacingWait)
    }

    fun reset() {
        synchronized(lock) {
            timestamps.clear()
            cooldownUntilMs = 0L
        }
    }
}

class ZariRateLimitRegistry(
    clockMs: () -> Long = { System.currentTimeMillis() }
) {
    val aiChat = SlidingWindowRateLimiter(
        maxRequests = 8,
        windowMs = 60_000L,
        minSpacingMs = 1_200L,
        clockMs = clockMs
    )
    val aiVision = SlidingWindowRateLimiter(
        maxRequests = 5,
        windowMs = 60_000L,
        minSpacingMs = 2_000L,
        clockMs = clockMs
    )
    val aiBlouse = SlidingWindowRateLimiter(
        maxRequests = 6,
        windowMs = 60_000L,
        minSpacingMs = 1_500L,
        clockMs = clockMs
    )
    val aiColorHarmony = SlidingWindowRateLimiter(
        maxRequests = 8,
        windowMs = 60_000L,
        minSpacingMs = 1_500L,
        clockMs = clockMs
    )
    val authSignIn = SlidingWindowRateLimiter(
        maxRequests = 6,
        windowMs = 60_000L,
        minSpacingMs = 1_200L,
        clockMs = clockMs
    )
    val dataExport = SlidingWindowRateLimiter(
        maxRequests = 4,
        windowMs = 60_000L,
        minSpacingMs = 2_000L,
        clockMs = clockMs
    )
    val weatherRefresh = SlidingWindowRateLimiter(
        maxRequests = 12,
        windowMs = 60_000L,
        minSpacingMs = 1_500L,
        clockMs = clockMs
    )

    fun resetAll() {
        aiChat.reset()
        aiVision.reset()
        aiBlouse.reset()
        aiColorHarmony.reset()
        authSignIn.reset()
        dataExport.reset()
        weatherRefresh.reset()
    }
}

object AppRateLimits {
    val shared = ZariRateLimitRegistry()
}
