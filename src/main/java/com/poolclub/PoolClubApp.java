package com.poolclub;

import com.poolclub.util.Navigator;
import javafx.application.Application;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class PoolClubApp extends Application {
    @Override
    public void start(Stage stage) {
        try {
            Navigator.init(stage);
            Navigator.go("menu");
            stage.setTitle("Pool Club");
            stage.setMinWidth(1000);
            stage.setMinHeight(700);
            stage.setOnCloseRequest(e -> {
                Alert a = new Alert(Alert.AlertType.CONFIRMATION, "Выйти из Pool Club?");
                a.setHeaderText("Завершение игры");
                if (a.showAndWait().orElse(null) != javafx.scene.control.ButtonType.OK) e.consume();
            });
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}