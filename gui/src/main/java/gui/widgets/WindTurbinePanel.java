package gui.widgets;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.Pane;

import java.io.IOException;

public class WindTurbinePanel extends WidgetPanel {

    @FXML
    private Label productieLabel;
    @FXML
    private ProgressBar rendementBar;

    @Override
    public WidgetPanel createWidgetPanel() {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(getClass().getResource("WindTurbine.fxml"));
            loader.setController(this);
            Pane pane = loader.load();
            setContent(pane);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return this;
    }

    public void updateData(String state, double power) {
        productieLabel.setText(String.format("%.2f W", power));
        // De windmolen heeft een max van 2500W in de simulatie
        double maxPower = 2500.0;
        double progress = power / maxPower;
        progress = Math.max(0.0, Math.min(1.0, progress));
        rendementBar.setProgress(progress);
    }
}