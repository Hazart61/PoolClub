package com.poolclub.game;

import com.poolclub.model.Ball;

import java.util.List;

/**
 * Physics with six pockets. Pocketed balls become inactive.
 */
public class PhysicsEngine {
    public static final double LEFT = 65, RIGHT = 835, TOP = 55, BOTTOM = 455;
    private static final double POCKET_RADIUS = 21;
    private static final double POCKET_CLEARANCE = 38;
    private final List<Ball> balls;
    private boolean cueScratch;
    private int pocketedThisShot;

    public PhysicsEngine(List<Ball> balls) {
        this.balls = balls;
    }

    public void step(double dt) {
        dt = Math.min(Math.max(dt, 0), 0.035);
        for (Ball b : balls)
            if (b.active) {
                b.x += b.vx * dt;
                b.y += b.vy * dt;
                double friction = Math.pow(0.985, dt * 60);
                b.vx *= friction;
                b.vy *= friction;
                if (Math.abs(b.vx) < 2) b.vx = 0;
                if (Math.abs(b.vy) < 2) b.vy = 0;
                if (checkPocket(b)) continue;
                if (b.x < LEFT + b.radius || b.x > RIGHT - b.radius) {
                    if (!nearPocket(b.x, b.y)) {
                        b.vx = -b.vx * 0.92;
                        b.x = Math.max(LEFT + b.radius, Math.min(RIGHT - b.radius, b.x));
                    }
                }
                if (b.y < TOP + b.radius || b.y > BOTTOM - b.radius) {
                    if (!nearPocket(b.x, b.y)) {
                        b.vy = -b.vy * 0.92;
                        b.y = Math.max(TOP + b.radius, Math.min(BOTTOM - b.radius, b.y));
                    }
                }
                checkPocket(b);
            }
        for (int i = 0; i < balls.size(); i++)
            for (int j = i + 1; j < balls.size(); j++) collide(balls.get(i), balls.get(j));
    }

    private boolean checkPocket(Ball b) {
        double[][] p = {{65, 55}, {450, 55}, {835, 55}, {65, 455}, {450, 455}, {835, 455}};
        for (double[] q : p)
            if (Math.hypot(b.x - q[0], b.y - q[1]) < POCKET_RADIUS) {
                if (b.number == 0) {
                    cueScratch = true;
                    b.x = 240;
                    b.y = 255;
                } else {
                    b.active = false;
                    pocketedThisShot++;
                }
                b.vx = 0;
                b.vy = 0;
                return true;
            }
        return false;
    }

    private boolean nearPocket(double x, double y) {
        double[][] p = {{65, 55}, {450, 55}, {835, 55}, {65, 455}, {450, 455}, {835, 455}};
        for (double[] q : p) if (Math.hypot(x - q[0], y - q[1]) < POCKET_CLEARANCE) return true;
        return false;
    }

    private void collide(Ball a, Ball b) {
        if (!a.active || !b.active) return;
        double dx = b.x - a.x, dy = b.y - a.y, d = Math.hypot(dx, dy), min = a.radius + b.radius;
        if (d == 0 || d >= min) return;
        double nx = dx / d, ny = dy / d, overlap = min - d;
        a.x -= nx * overlap / 2;
        a.y -= ny * overlap / 2;
        b.x += nx * overlap / 2;
        b.y += ny * overlap / 2;
        double rel = (b.vx - a.vx) * nx + (b.vy - a.vy) * ny;
        if (rel < 0) {
            double impulse = -rel * 0.96;
            a.vx -= impulse * nx;
            a.vy -= impulse * ny;
            b.vx += impulse * nx;
            b.vy += impulse * ny;
        }
    }

    public boolean allStopped() {
        return balls.stream().filter(b -> b.active).noneMatch(Ball::moving);
    }

    public boolean consumeCueScratch() {
        boolean v = cueScratch;
        cueScratch = false;
        return v;
    }

    public int consumePocketedCount() {
        int v = pocketedThisShot;
        pocketedThisShot = 0;
        return v;
    }
}
