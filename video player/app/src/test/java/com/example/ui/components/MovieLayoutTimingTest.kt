package com.example.ui.components

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MovieLayoutTimingTest {
    @Test fun waitsForTheSwipeToFinishBeforeGoingLandscape() = assertFalse(movieLayoutActive(isMovieMode = true, pagerScrolling = true))
    @Test fun goesLandscapeOnceTheFeedIsAtRest() = assertTrue(movieLayoutActive(isMovieMode = true, pagerScrolling = false))
    @Test fun neverLandscapeWhenMovieModeIsOff() = assertFalse(movieLayoutActive(isMovieMode = false, pagerScrolling = false))
}
