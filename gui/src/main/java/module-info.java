module gui {
    requires javafx.controls;
    requires javafx.fxml;

    opens gui to javafx.fxml;           // Voor opgave 2
    opens gui.widgets to javafx.fxml;   // "

    exports gui;
    exports gui.widgets;
}