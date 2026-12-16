package com.poolclub.shop;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

/**
 * Small visual cue preview that can be placed in a shop card.
 */
public final class CuePreview {
    private CuePreview() {
    }

    public static Canvas create(String skin, double width, double height) {
        Canvas canvas = new Canvas(width, height);
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.setFill(Color.web("#18352b"));
        g.fillRoundRect(0, 0, width, height, 12, 12);
        Color wood = switch (skin.toLowerCase()) {
            case "ocean" -> Color.web("#35a6c8");
            case "royal" -> Color.web("#b99a45");
            default -> Color.web("#c58b4b");
        };
        double y = height / 2, x1 = width * 0.12, x2 = width * 0.88;
        g.setLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
        g.setStroke(Color.rgb(0, 0, 0, .35));
        g.setLineWidth(10);
        g.strokeLine(x1, y + 3, x2, y + 3);
        g.setStroke(wood);
        g.setLineWidth(7);
        g.strokeLine(x1, y, x2, y);
        g.setStroke(Color.web("#f1dfbd"));
        g.setLineWidth(2);
        g.strokeLine(x1, y - 2, x2, y - 2);
        g.setStroke(Color.web("#e8e1d2"));
        g.setLineWidth(4);
        g.strokeLine(x2 - 5, y, x2, y);
        g.setFill(Color.WHITE);
        g.setFont(Font.font(12));
        g.fillText(skin + " cue", 10, height - 9);
        return canvas;
    }
}
