package com.poolclub.controller;

import com.poolclub.util.Navigator;
import javafx.fxml.FXML;

public class MenuController extends BaseController {
    @FXML
    private void two() {
        GameController.nextMode = "TWO_PLAYERS";
        Navigator.go("game");
    }

    @FXML
    private void practice() {
        GameController.nextMode = "PRACTICE";
        Navigator.go("game");
    }

    @FXML
    private void challenge() {
        GameController.nextMode = "CHALLENGE";
        Navigator.go("game");
    }
}