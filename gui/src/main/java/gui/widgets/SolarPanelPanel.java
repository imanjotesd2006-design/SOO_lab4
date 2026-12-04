package gui.widgets;

import javafx.fxml.FXMLLoader;
import javafx.scene.layout.GridPane;

import java.io.IOException;

public class SolarPanelPanel extends WidgetPanel {

    @Override
    public WidgetPanel createWidgetPanel() {
        loadFxml("SolarPanelPanel.fxml");
        return this;
    }
}