package com.poolclub.game;

import com.poolclub.model.Ball;
import com.poolclub.model.GameMode;

import java.util.ArrayList;
import java.util.List;

/**
 * Basic 8-ball turn and group state. Call finishTurn once after each shot stops.
 */
public class GameSession {
    public enum Group {UNASSIGNED, SOLIDS, STRIPES}

    public enum Result {PLAYING, PLAYER_ONE_WON, PLAYER_TWO_WON, PLAYER_ONE_LOST, PLAYER_TWO_LOST}

    private final List<Ball> balls = new ArrayList<>();
    private final PhysicsEngine physics;
    private GameMode mode = GameMode.TWO_PLAYERS;
    private int turn = 1, shots = 0;
    private boolean paused = false, shotStarted = false;
    private Group playerOne = Group.UNASSIGNED, playerTwo = Group.UNASSIGNED;
    private Result result = Result.PLAYING;
    private boolean foul;

    public GameSession() {
        reset();
        physics = new PhysicsEngine(balls);
    }

    public void reset() {
        balls.clear();
        balls.add(new Ball(0, 240, 255));
        int n = 1;
        for (int row = 0; row < 5; row++)
            for (int col = 0; col <= row; col++) balls.add(new Ball(n++, 590 + row * 20, 245 - row * 11 + col * 22));
        shots = 0;
        turn = 1;
        paused = false;
        shotStarted = false;
        playerOne = Group.UNASSIGNED;
        playerTwo = Group.UNASSIGNED;
        result = Result.PLAYING;
        foul = false;
    }

    public List<Ball> balls() {
        return balls;
    }

    public PhysicsEngine physics() {
        return physics;
    }

    public int turn() {
        return turn;
    }

    public int shots() {
        return shots;
    }

    public void setMode(GameMode m) {
        mode = m;
        reset();
    }

    public GameMode mode() {
        return mode;
    }

    public boolean paused() {
        return paused;
    }

    public void togglePause() {
        paused = !paused;
    }

    public Group groupForPlayer(int p) {
        return p == 1 ? playerOne : playerTwo;
    }

    public Result result() {
        return result;
    }

    public boolean foul() {
        return foul;
    }

    public void shoot(double dx, double dy, double power) {
        if (paused || result != Result.PLAYING || !physics.allStopped()) return;
        Ball cue = balls.get(0);
        double len = Math.hypot(dx, dy);
        if (len < 1) return;
        cue.vx = dx / len * power;
        cue.vy = dy / len * power;
        shots++;
        shotStarted = true;
        foul = false;
    }

    public void finishTurn() {
        if (!shotStarted || !physics.allStopped() || result != Result.PLAYING) return;
        int pocketed = physics.consumePocketedCount();
        boolean scratch = physics.consumeCueScratch();
        foul = scratch;
        if (mode != GameMode.TWO_PLAYERS) {
            shotStarted = false;
            return;
        }
        int eightPocketed = balls.stream().anyMatch(b -> b.number == 8 && !b.active) ? 1 : 0;
        Group mine = groupForPlayer(turn);
        if (eightPocketed == 1) {
            boolean cleared = mine != Group.UNASSIGNED && countGroup(mine) == 0;
            result = (turn == 1) == cleared ? (turn == 1 ? Result.PLAYER_ONE_WON : Result.PLAYER_TWO_WON) : (turn == 1 ? Result.PLAYER_ONE_LOST : Result.PLAYER_TWO_LOST);
            shotStarted = false;
            return;
        }
        if (mine == Group.UNASSIGNED && pocketed > 0 && !scratch) {
            for (Ball b : balls)
                if (!b.active && b.number != 0 && b.number != 8) {
                    Group g = (b.number >= 1 && b.number <= 7) ? Group.SOLIDS : Group.STRIPES;
                    if (turn == 1) {
                        playerOne = g;
                        playerTwo = opposite(g);
                    } else {
                        playerTwo = g;
                        playerOne = opposite(g);
                    }
                    break;
                }
        }
        if (scratch || pocketed == 0) turn = turn == 1 ? 2 : 1;
        shotStarted = false;
    }

    private Group opposite(Group g) {
        return g == Group.SOLIDS ? Group.STRIPES : Group.SOLIDS;
    }

    private int countGroup(Group g) {
        int count = 0;
        for (Ball b : balls)
            if (b.active && ((g == Group.SOLIDS && b.number >= 1 && b.number <= 7) || (g == Group.STRIPES && b.number >= 9 && b.number <= 15)))
                count++;
        return count;
    }

    public int remainingBalls() {
        return (int) balls.stream().filter(b -> b.active && b.number != 0).count();
    }
}
