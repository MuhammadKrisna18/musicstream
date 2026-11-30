package com.example.p5.ui.home

import org.junit.Assert.assertEquals
import org.junit.Test

class HomeGreetingResolverTest {

    @Test
    fun resolvePeriod_returnsMorningForHours5To10() {
        for (hour in 5..10) {
            assertEquals(HomeGreetingPeriod.MORNING, HomeGreetingResolver.resolvePeriod(hour))
        }
    }

    @Test
    fun resolvePeriod_returnsAfternoonForHours11To14() {
        for (hour in 11..14) {
            assertEquals(HomeGreetingPeriod.AFTERNOON, HomeGreetingResolver.resolvePeriod(hour))
        }
    }

    @Test
    fun resolvePeriod_returnsEveningForHours15To17() {
        for (hour in 15..17) {
            assertEquals(HomeGreetingPeriod.EVENING, HomeGreetingResolver.resolvePeriod(hour))
        }
    }

    @Test
    fun resolvePeriod_returnsNightForHours18To23And0To4() {
        for (hour in 18..23) {
            assertEquals(HomeGreetingPeriod.NIGHT, HomeGreetingResolver.resolvePeriod(hour))
        }
        for (hour in 0..4) {
            assertEquals(HomeGreetingPeriod.NIGHT, HomeGreetingResolver.resolvePeriod(hour))
        }
    }
}
