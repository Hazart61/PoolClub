package com.poolclub.model;

public class Ball {
    public double x, y, vx, vy;
    public final int number;
    public final double radius = 11;
    public boolean active = true;

    public Ball(int n, double x, double y) {
        number = n;
        this.x = x;
        this.y = y;
    }

    public boolean moving() {
        return Math.abs(vx) + Math.abs(vy) > 0.15;
    }
}