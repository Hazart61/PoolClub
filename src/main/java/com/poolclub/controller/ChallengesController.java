package com.poolclub.controller;

import com.poolclub.repository.PlayerRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class ChallengesController extends BaseController {
    @FXML
    private Label result;

    @FXML
    private void reward() {
        new PlayerRepository().reward(50, 25);
        result.setText("Испытание отмечено как выполненное: +50 монет и +25 опыта!");
    }
}