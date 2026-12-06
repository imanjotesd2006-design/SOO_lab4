package gui.widgets;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;

import java.io.IOException;

public class SolarPanelPanel extends WidgetPanel {

    @FXML
    private Label productieLabel;
    @FXML
    private ProgressBar rendementBar;

    @Override
    public WidgetPanel createWidgetPanel() {
        try {
            FXMLLoader loader = new FXMLLoader();
            // 'getClass()' zorgt ervoor dat hij zoekt in de package van de Appliance
            loader.setLocation(getClass().getResource("SolarPanel.fxml"));
            loader.setController(this);
            Pane pane = loader.load();
            setContent(pane);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return this;
    }

    // Opgave 5
    public void updateData(String state, double power) {
        productieLabel.setText(String.format("%.2f W", power));
        rendementBar.setProgress(power / 3000.0);
    }
}