package com.poolclub.controller;

import com.poolclub.repository.Database;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class SettingsController extends BaseController {
    @FXML
    private CheckBox animations, sound;

    @FXML
    public void initialize() {
        Database.initialize();
        try (Connection c = Database.open(); Statement s = c.createStatement(); ResultSet r = s.executeQuery("SELECT animations,sound FROM settings WHERE id=1")) {
            if (r.next()) {
                animations.setSelected(r.getInt(1) == 1);
                sound.setSelected(r.getInt(2) == 1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void save() {
        try (Connection c = Database.open(); PreparedStatement p = c.prepareStatement("UPDATE settings SET animations=?,sound=? WHERE id=1")) {
            p.setInt(1, animations.isSelected() ? 1 : 0);
            p.setInt(2, sound.isSelected() ? 1 : 0);
            p.executeUpdate();
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Не удалось сохранить настройки").showAndWait();
        }
    }
}