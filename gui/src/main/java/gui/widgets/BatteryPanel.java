package gui.widgets;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;

import java.io.IOException;

public class BatteryPanel extends WidgetPanel {

    @FXML
    private Label laadNiveauLabel;

    @Override
    public WidgetPanel createWidgetPanel() {
        try {
            FXMLLoader loader = new FXMLLoader();
            // 'getClass()' zorgt ervoor dat hij zoekt in de package van de Appliance
            loader.setLocation(getClass().getResource("Battery.fxml"));
            loader.setController(this);
            Pane pane = loader.load();
            setContent(pane);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return this;
    }

    @FXML
    private Label statuslabel;
    // Opgave 5
    public void updateData(String state, double power, double value) {
        // 'value' is een getal tussen 0.0 en 1.0
        laadNiveauLabel.setText(String.format("Laadniveau: %.0f%%", value * 100));
        statuslabel.setText(String.format("%s (%.0f W)", state, power));
    }
}