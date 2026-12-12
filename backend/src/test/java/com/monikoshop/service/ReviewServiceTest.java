package com.monikoshop.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReviewServiceTest {

    @Test
    void displayNameKeepsOnlyFirstNameAndInitial() {
        assertEquals("سپهر م.", ReviewService.displayName("سپهر میرزانژاد فرد"));
        assertEquals("سارا", ReviewService.displayName("سارا"));
        assertEquals("سارا", ReviewService.displayName("  سارا  "));
    }

    @Test
    void displayNameFallsBackWhenBlank() {
        assertEquals("کاربر مونا بیوتی", ReviewService.displayName(null));
        assertEquals("کاربر مونا بیوتی", ReviewService.displayName("   "));
    }

    @Test
    void averageIsRoundedToOneDecimal() {
        assertEquals(4.7, ReviewService.round1(4.666666));
        assertEquals(4.5, ReviewService.round1(4.5));
        assertEquals(3.0, ReviewService.round1(2.96));
    }
}
