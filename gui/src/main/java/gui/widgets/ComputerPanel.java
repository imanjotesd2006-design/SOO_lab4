package gui.widgets;

import eventbroker.Event;
import eventbroker.EventPublisher;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.Pane;
import org.json.JSONObject;

import java.io.IOException;

public class ComputerPanel extends WidgetPanel {

    @FXML
    private Label statusLabel;

    @FXML
    private ToggleButton aanUitKnop;

    private final EventPublisher publisher = new EventPublisher();
    private String deviceId;

    @Override
    public WidgetPanel createWidgetPanel() {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(getClass().getResource("Computer.fxml"));
            loader.setController(this);
            Pane pane = loader.load();
            setContent(pane);

            // vraag smartmeter om toggle, die stuurt via sendAction() naar computer
            aanUitKnop.setOnAction(e -> {
                if (deviceId == null) return;
                JSONObject json = new JSONObject();
                json.put("id", deviceId);
                json.put("command", "toggle");
                publisher.publishEvent(new Event("user-action", json.toString())); // user-action: de gebruiker vraagt iets. Alleen de SmartMeter luistert daarnaar
            });
        } catch (IOException e) {
            e.printStackTrace();
        }
        return this;
    }

    public void setDeviceId(String deviceId) {this.deviceId = deviceId;}

    public void updateData(String state, double power) {
        // Toon de game-naam en het verbruik
        statusLabel.setText(String.format("%s (%.0f W)", state, power));
        boolean off = state.equals("Off");
        // gestopt apparaat kan je niet bedienen
        aanUitKnop.setDisable(off);
        // Houd de knop ingedrukt als de computer aan staat (niet gestopt en niet "Idle")
        aanUitKnop.setSelected(!off && !state.equals("Idle"));
    }
}