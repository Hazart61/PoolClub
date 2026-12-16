
package com.poolclub.controller;

import com.poolclub.repository.Database;
import com.poolclub.repository.PlayerRepository;
import com.poolclub.shop.CuePreview;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

import java.util.List;

public class ProfileController extends BaseController {

    @FXML
    private Label info;

    @FXML
    private Label selectedCueInfo;

    @FXML
    private Label ownedCuesInfo;

    @FXML
    private Label message;

    @FXML
    private StackPane cuePreview;

    private final PlayerRepository repo = new PlayerRepository();

    @FXML
    public void initialize() {
        Database.initialize();
        repo.ensureDefault();

        refreshProfile();
    }

    // Обновление информации профиля
    private void refreshProfile() {

        info.setText(
                "Игрок\n" +
                        "Монеты: " + repo.coins()
        );

        int selectedId = repo.selectedCue();

        String cueName = getCueName(selectedId);

        selectedCueInfo.setText("Текущий кий: " + cueName);

        cuePreview.getChildren().setAll(
                CuePreview.create(cueName, 250, 80)
        );

        List<Integer> owned = repo.ownedCues();

        StringBuilder result = new StringBuilder(
                "Коллекция киев:\n"
        );

        for (int id : owned) {
            String name = getCueName(id);

            if (id == selectedId) {
                result.append("✓ ")
                        .append(name)
                        .append(" — выбран\n");
            } else {
                result.append("• ")
                        .append(name)
                        .append('\n');
            }
        }

        ownedCuesInfo.setText(result.toString());
    }

    // Названия киев
    private String getCueName(int id) {

        switch (id) {
            case 1:
                return "Classic";

            case 2:
                return "Ocean";

            case 3:
                return "Royal";

            default:
                return "Неизвестный кий";
        }
    }
}
