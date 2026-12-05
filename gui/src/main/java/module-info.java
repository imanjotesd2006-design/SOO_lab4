module gui {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;

    opens gui to javafx.fxml;           // Voor opgave 2
    opens gui.widgets to javafx.fxml;   // "
    opens gui.dashboard to javafx.fxml; // Voor opgave 3c

    exports gui;
    exports gui.widgets;
}