package com.poolclub.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class BallTest {
    @Test
    void newBallHasExpectedNumber() {
        Ball b = new Ball(8, 10, 20);
        assertEquals(8, b.number);
        assertEquals(10, b.x);
    }

    @Test
    void stationaryBallIsNotMoving() {
        assertFalse(new Ball(1, 0, 0).moving());
    }
}