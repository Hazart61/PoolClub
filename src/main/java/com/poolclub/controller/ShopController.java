
package com.poolclub.controller;

import com.poolclub.repository.Database;
import com.poolclub.repository.PlayerRepository;
import com.poolclub.shop.CuePreview;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class ShopController extends BaseController {

    @FXML private Label coins;
    @FXML private Label message;

    @FXML private StackPane classicPreview;
    @FXML private StackPane oceanPreview;
    @FXML private StackPane royalPreview;

    @FXML private Button classicButton;
    @FXML private Button oceanButton;
    @FXML private Button royalButton;

    private final PlayerRepository repo = new PlayerRepository();

    @FXML
    public void initialize() {
        Database.initialize();
        repo.ensureDefault();

        classicPreview.getChildren().setAll(
                CuePreview.create("Classic", 220, 70)
        );

        oceanPreview.getChildren().setAll(
                CuePreview.create("Ocean", 220, 70)
        );

        royalPreview.getChildren().setAll(
                CuePreview.create("Royal", 220, 70)
        );

        refresh();
    }

    private void refresh() {
        coins.setText("Монеты: " + repo.coins());

        updateCueButton(classicButton, 1);
        updateCueButton(oceanButton, 2);
        updateCueButton(royalButton, 3);
    }

    private void updateCueButton(Button button, int cueId) {

        if (!repo.ownsCue(cueId)) {
            button.setText(cueId == 1 ? "Получить" : "Купить");
            button.setDisable(false);
            return;
        }

        if (repo.selectedCue() == cueId) {
            button.setText("Выбран");
            button.setDisable(true);
        } else {
            button.setText("Выбрать");
            button.setDisable(false);
        }
    }

    @FXML
    private void getMoney() {
        try {
            repo.addCoins(50);
            message.setText("Получено 50 монет!");
            refresh();
        } catch (Exception e) {
            message.setText("Не удалось начислить монеты.");
            e.printStackTrace();
        }
    }

    @FXML
    private void buyClassic() {
        handleCue(1, 0);
    }

    @FXML
    private void buyOcean() {
        handleCue(2, 250);
    }

    @FXML
    private void buyRoyal() {
        handleCue(3, 500);
    }

    private void handleCue(int cueId, int price) {
        try {
            if (repo.ownsCue(cueId)) {

                if (repo.selectedCue() == cueId) {
                    message.setText("Этот кий уже выбран!");
                } else {
                    repo.equipCue(cueId);
                    message.setText("Кий успешно выбран!");
                }

            } else {
                repo.buyCue(cueId, price);
                message.setText("Кий куплен и выбран!");
            }

        } catch (Exception e) {
            message.setText(
                    "Не удалось выполнить действие. Проверь баланс."
            );
            e.printStackTrace();
        }

        refresh();
    }
}
