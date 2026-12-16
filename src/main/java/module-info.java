module com.poolclub {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    opens com.poolclub.controller to javafx.fxml;
    exports com.poolclub;
}