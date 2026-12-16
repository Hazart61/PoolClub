package com.poolclub.controller;

import com.poolclub.repository.Database;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class StatsController extends BaseController {
    @FXML
    private Label summary;
    @FXML
    private BarChart<String, Number> chart;

    @FXML
    public void initialize() {
        Database.initialize();
        try (Connection c = Database.open(); PreparedStatement p = c.prepareStatement("SELECT mode,COUNT(*),SUM(won),AVG(shots) FROM game_result WHERE player_id=? GROUP BY mode ORDER BY COUNT(*) DESC")) {
            p.setInt(1, 1);
            ResultSet r = p.executeQuery();
            XYChart.Series<String, Number> s = new XYChart.Series<>();
            int total = 0, wins = 0;
            while (r.next()) {
                s.getData().add(new XYChart.Data<>(r.getString(1), r.getInt(2)));
                total += r.getInt(2);
                wins += r.getInt(3);
            }
            chart.getData().add(s);
            summary.setText("Всего партий: " + total + " | Побед: " + wins);
        } catch (Exception e) {
            summary.setText("Не удалось загрузить статистику");
        }
    }
}