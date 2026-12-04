package gui.widgets;

import javafx.fxml.FXMLLoader;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;

import java.io.IOException;

public class SolarPanelPanel extends WidgetPanel {

    @Override
    public WidgetPanel createWidgetPanel() {
        try {
            FXMLLoader loader = new FXMLLoader();
            // 'getClass()' zorgt ervoor dat hij zoekt in de package van de Appliance
            loader.setLocation(getClass().getResource("SolarPanel.fxml"));
            Pane pane = loader.load();
            setContent(pane);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return this;
    }
}