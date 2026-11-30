package com.example.p5.ui.home

import java.util.Calendar

enum class HomeGreetingPeriod {
    MORNING,
    AFTERNOON,
    EVENING,
    NIGHT
}

object HomeGreetingResolver {

    fun resolvePeriod(hourOfDay: Int = currentHourOfDay()): HomeGreetingPeriod {
        return when (hourOfDay) {
            in 5..10 -> HomeGreetingPeriod.MORNING
            in 11..14 -> HomeGreetingPeriod.AFTERNOON
            in 15..17 -> HomeGreetingPeriod.EVENING
            else -> HomeGreetingPeriod.NIGHT
        }
    }

    private fun currentHourOfDay(): Int {
        return Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    }
}
