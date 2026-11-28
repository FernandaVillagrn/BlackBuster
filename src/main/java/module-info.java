module com.fer.blackbuster {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.fer.blackbuster to javafx.fxml;
    exports com.fer.blackbuster;
}