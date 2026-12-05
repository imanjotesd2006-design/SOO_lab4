module gui {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;
    requires framework;                 // eigen EventBroker + network (vanaf opgave 4)
    requires org.json;

    opens gui to javafx.fxml;           // Voor opgave 2
    opens gui.widgets to javafx.fxml;   // "
    opens gui.logger to javafx.fxml;    // Opgave 4: FXMLLoader moet @FXML-velden van LogController invullen
    opens gui.dashboard to javafx.fxml; // Voor opgave 3c

    exports gui;
    exports gui.widgets;
}