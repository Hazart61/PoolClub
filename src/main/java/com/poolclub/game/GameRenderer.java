
package com.poolclub.game;

import com.poolclub.model.Ball;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.shape.StrokeLineCap;

import java.util.List;

public class GameRenderer {

    private final Canvas canvas;

    // 1 — Classic, 2 — Ocean, 3 — Royal
    private final int cueId;

    public GameRenderer(Canvas canvas, int cueId) {
        this.canvas = canvas;
        this.cueId = cueId;
    }

    public void draw(
            List<Ball> balls,
            double aimX,
            double aimY,
            boolean aiming,
            double power
    ) {

        GraphicsContext g = canvas.getGraphicsContext2D();

        // Фон
        g.setFill(Color.web("#171b1a"));
        g.fillRect(0, 0, 900, 520);

        // Бортики
        g.setFill(Color.web("#5b351f"));
        g.fillRoundRect(35, 25, 830, 460, 24, 24);

        // Игровое поле
        g.setFill(Color.web("#087346"));
        g.fillRoundRect(55, 45, 790, 420, 14, 14);

        g.setStroke(Color.web("#b9a17b"));
        g.setLineWidth(3);
        g.strokeRoundRect(65, 55, 770, 400, 8, 8);

        // Лузы
        g.setFill(Color.web("#080909"));

        for (double x : new double[]{65, 450, 835}) {
            g.fillOval(x - 15, 40, 30, 30);
            g.fillOval(x - 15, 440, 30, 30);
        }

        // Направляющая и кий
        if (aiming && !balls.isEmpty() && balls.get(0).active) {

            Ball cueBall = balls.get(0);

            double dx = aimX - cueBall.x;
            double dy = aimY - cueBall.y;

            double length = Math.sqrt(dx * dx + dy * dy);

            if (length > 1) {

                dx /= length;
                dy /= length;

                drawGuideline(g, balls, cueBall, dx, dy);
                drawCue(g, cueBall, dx, dy, power);
            }
        }

        // Шары
        for (Ball b : balls) {

            if (!b.active) {
                continue;
            }

            // Тень
            g.setFill(Color.rgb(0, 0, 0, 0.35));

            g.fillOval(
                    b.x - b.radius + 3,
                    b.y - b.radius + 5,
                    b.radius * 2,
                    b.radius * 2
            );

            Color ballColor = color(b.number);

            // Объём и блик
            g.setFill(new RadialGradient(
                    0, 0,
                    b.x - 4, b.y - 5,
                    b.radius * 1.5,
                    false,
                    CycleMethod.NO_CYCLE,
                    new Stop(0, Color.WHITE),
                    new Stop(0.25, ballColor.brighter()),
                    new Stop(1, ballColor.darker())
            ));

            g.fillOval(
                    b.x - b.radius,
                    b.y - b.radius,
                    b.radius * 2,
                    b.radius * 2
            );

            // Номер шара
            if (b.number != 0) {

                g.setFill(Color.WHITE);
                g.fillOval(b.x - 5, b.y - 5, 10, 10);

                g.setFill(Color.BLACK);
                g.setFont(Font.font("Arial", 8));

                g.fillText(
                        String.valueOf(b.number),
                        b.x - 2.7,
                        b.y + 2.8
                );
            }
        }
    }

    // Направляющая и прогноз столкновения
    private void drawGuideline(
            GraphicsContext g,
            List<Ball> balls,
            Ball cueBall,
            double dx,
            double dy
    ) {

        double maxDistance = 450;
        double nearestDistance = maxDistance;
        Ball targetBall = null;

        for (Ball ball : balls) {

            if (!ball.active || ball == cueBall) {
                continue;
            }

            double bx = ball.x - cueBall.x;
            double by = ball.y - cueBall.y;

            double projection = bx * dx + by * dy;

            if (projection <= 0) {
                continue;
            }

            double perpendicularSquared =
                    bx * bx + by * by - projection * projection;

            double combinedRadius = cueBall.radius + ball.radius;

            if (perpendicularSquared > combinedRadius * combinedRadius) {
                continue;
            }

            double offset = Math.sqrt(
                    combinedRadius * combinedRadius - perpendicularSquared
            );

            double collisionDistance = projection - offset;

            if (collisionDistance > 0
                    && collisionDistance < nearestDistance) {

                nearestDistance = collisionDistance;
                targetBall = ball;
            }
        }

        double endX = cueBall.x + dx * nearestDistance;
        double endY = cueBall.y + dy * nearestDistance;

        g.save();

        // Пунктирная линия
        g.setStroke(Color.rgb(255, 255, 255, 0.85));
        g.setLineWidth(1.7);
        g.setLineDashes(7, 6);
        g.strokeLine(cueBall.x, cueBall.y, endX, endY);
        g.setLineDashes();

        // Подсветка цели
        if (targetBall != null) {

            g.setStroke(Color.web("#ffe58a"));
            g.setLineWidth(2);

            g.strokeOval(
                    targetBall.x - targetBall.radius - 4,
                    targetBall.y - targetBall.radius - 4,
                    targetBall.radius * 2 + 8,
                    targetBall.radius * 2 + 8
            );
        }

        g.restore();
    }

    // Отрисовка выбранного кия
    private void drawCue(
            GraphicsContext g,
            Ball cueBall,
            double dx,
            double dy,
            double power
    ) {

        double retreat = 12 + power * 0.35;

        double tipDistance = cueBall.radius + retreat;
        double handleDistance = tipDistance + 155;

        double tipX = cueBall.x - dx * tipDistance;
        double tipY = cueBall.y - dy * tipDistance;

        double handleX = cueBall.x - dx * handleDistance;
        double handleY = cueBall.y - dy * handleDistance;

        // Цвета выбранного кия
        Color mainColor;
        Color lightColor;
        Color gripColor;
        Color detailColor;

        switch (cueId) {

            case 2:
                // Ocean
                mainColor = Color.web("#087eb5");
                lightColor = Color.web("#64d9ff");
                gripColor = Color.web("#123b63");
                detailColor = Color.web("#d7f6ff");
                break;

            case 3:
                // Royal
                mainColor = Color.web("#d6a52c");
                lightColor = Color.web("#ffe58a");
                gripColor = Color.web("#56351b");
                detailColor = Color.web("#fff0bb");
                break;

            default:
                // Classic
                mainColor = Color.web("#a96c35");
                lightColor = Color.web("#f0c98b");
                gripColor = Color.web("#59351f");
                detailColor = Color.web("#e8e1d2");
                break;
        }

        g.save();
        g.setLineCap(StrokeLineCap.ROUND);

        // Тень
        g.setStroke(Color.rgb(0, 0, 0, 0.35));
        g.setLineWidth(10);

        g.strokeLine(
                handleX + 2, handleY + 3,
                tipX + 2, tipY + 3
        );

        // Основная часть кия
        g.setStroke(mainColor);
        g.setLineWidth(7);

        g.strokeLine(
                handleX, handleY,
                tipX, tipY
        );

        // Светлая сторона
        g.setStroke(lightColor);
        g.setLineWidth(2);

        g.strokeLine(
                handleX - dy * 1.5,
                handleY + dx * 1.5,
                tipX - dy * 1.5,
                tipY + dx * 1.5
        );

        // Декоративные кольца
        drawCueBand(
                g,
                cueBall,
                dx,
                dy,
                tipDistance + 30,
                detailColor
        );

        drawCueBand(
                g,
                cueBall,
                dx,
                dy,
                tipDistance + 42,
                detailColor
        );

        // Рукоятка
        double gripX = handleX + dx * 25;
        double gripY = handleY + dy * 25;

        g.setStroke(gripColor);
        g.setLineWidth(9);

        g.strokeLine(
                handleX, handleY,
                gripX, gripY
        );

        // Наконечник
        g.setStroke(detailColor);
        g.setLineWidth(4);

        g.strokeLine(
                tipX, tipY,
                tipX + dx * 7,
                tipY + dy * 7
        );

        g.restore();
    }

    // Декоративное кольцо на кии
    private void drawCueBand(
            GraphicsContext g,
            Ball cueBall,
            double dx,
            double dy,
            double distance,
            Color color
    ) {

        double x = cueBall.x - dx * distance;
        double y = cueBall.y - dy * distance;

        g.setStroke(color);
        g.setLineWidth(2);

        g.strokeLine(
                x - dy * 5,
                y + dx * 5,
                x + dy * 5,
                y - dx * 5
        );
    }

    // Цвета шаров
    private Color color(int number) {

        return switch (number) {

            case 0 -> Color.WHITE;
            case 8 -> Color.BLACK;

            case 1, 9 -> Color.YELLOW;
            case 2, 10 -> Color.BLUE;
            case 3, 11 -> Color.RED;
            case 4, 12 -> Color.PURPLE;
            case 5, 13 -> Color.ORANGE;
            case 6, 14 -> Color.GREEN;

            default -> Color.MAROON;
        };
    }
}
