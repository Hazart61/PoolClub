
package com.poolclub.controller;

import com.poolclub.game.*;
import com.poolclub.model.*;
import com.poolclub.repository.*;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.animation.AnimationTimer;
import javafx.scene.input.MouseEvent;

public class GameController extends BaseController {

    public static String nextMode = "TWO_PLAYERS";

    @FXML
    private Canvas table;

    @FXML
    private Label status;

    @FXML
    private Slider power;

    private GameSession game;
    private GameRenderer renderer;

    private long last;
    private double mx;
    private double my;

    private boolean aiming;
    private boolean shotInProgress;

    private AnimationTimer timer;

    @FXML
    public void initialize() {

        Database.initialize();

        PlayerRepository playerRepository = new PlayerRepository();
        playerRepository.ensureDefault();

        // Создаём игровую сессию
        game = new GameSession();
        game.setMode(GameMode.valueOf(nextMode));

        // Получаем выбранный кий из базы данных
        int selectedCue = playerRepository.selectedCue();

        // Передаём выбранный кий отрисовщику
        renderer = new GameRenderer(table, selectedCue);

        // Отслеживание мыши
        table.setOnMouseMoved(e -> {
            mx = e.getX();
            my = e.getY();
            aiming = true;
        });

        table.setOnMouseExited(e -> aiming = false);

        // Обработка удара
        table.setOnMouseClicked(this::shoot);

        // Игровой цикл
        timer = new AnimationTimer() {

            @Override
            public void handle(long now) {

                double dt = last == 0
                        ? 0
                        : (now - last) / 1e9;

                last = now;

                if (!game.paused()) {

                    game.physics().step(dt);

                    if (shotInProgress && game.physics().allStopped()) {
                        game.finishTurn();
                        shotInProgress = false;
                    }
                }

                // Отрисовка игрового стола
                renderer.draw(
                        game.balls(),
                        mx,
                        my,
                        aiming,
                        power.getValue()
                );

                status.setText(
                        "Режим: " + game.mode()
                                + "   Ход игрока: " + game.turn()
                                + "   Удары: " + game.shots()
                                + (game.paused() ? "   ПАУЗА" : "")
                );
            }
        };

        timer.start();
    }

    // Удар по битку
    private void shoot(MouseEvent e) {

        if (game.physics().allStopped()
                && !game.paused()
                && !shotInProgress) {

            Ball cue = game.balls().get(0);

            double dx = e.getX() - cue.x;
            double dy = e.getY() - cue.y;

            if (Math.sqrt(dx * dx + dy * dy) < 1) {
                return;
            }

            game.shoot(
                    dx,
                    dy,
                    power.getValue() * 5 + 100
            );

            shotInProgress = true;
        }
    }

    // Пауза
    @FXML
    private void pause() {
        game.togglePause();
    }

    // Перезапуск
    @FXML
    private void restart() {
        game.reset();
        shotInProgress = false;
        last = 0;
    }

    // Возврат в меню
    @FXML
    private void leave() {
        timer.stop();
        menu();
    }
}
