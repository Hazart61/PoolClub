
package com.poolclub.util;

import javafx.animation.FadeTransition;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Duration;

public final class Navigator {

    private static Stage stage;
    private static Scene scene;

    private Navigator() {
    }

    public static void init(Stage s) {
        stage = s;
    }

    public static void go(String page) {
        try {
            Parent root = FXMLLoader.load(
                    Navigator.class.getResource(
                            "/com/poolclub/view/" + page + ".fxml"
                    )
            );

            if (scene == null) {
                scene = new Scene(root, 1100, 760);

                scene.getStylesheets().add(
                        Navigator.class.getResource(
                                "/com/poolclub/css/style.css"
                        ).toExternalForm()
                );

                stage.setScene(scene);

            } else {
                scene.setRoot(root);
            }

            FadeTransition fade = new FadeTransition(
                    Duration.millis(250), root
            );

            fade.setFromValue(0);
            fade.setToValue(1);
            fade.play();

        } catch (Exception e) {
            throw new RuntimeException(
                    "Не удалось открыть экран: " + page, e
            );
        }
    }
}
