package gui.widgets;

import javafx.fxml.FXMLLoader;
import javafx.scene.layout.GridPane;

import java.io.IOException;

public class WashingMachinePanel extends WidgetPanel {

    @Override
    public WidgetPanel createWidgetPanel() {
        loadFxml("WashingMachinePanel.fxml");
        return this;
    }
}