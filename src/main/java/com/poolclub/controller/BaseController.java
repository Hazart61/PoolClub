package com.poolclub.controller;

import com.poolclub.util.Navigator;
import javafx.fxml.FXML;

public class BaseController {
    @FXML
    protected void menu() {
        Navigator.go("menu");
    }

    @FXML
    protected void shop() {
        Navigator.go("shop");
    }

    @FXML
    protected void profile() {
        Navigator.go("profile");
    }

    @FXML
    protected void stats() {
        Navigator.go("stats");
    }

    @FXML
    protected void challenges() {
        Navigator.go("challenges");
    }

    @FXML
    protected void settings() {
        Navigator.go("settings");
    }
}