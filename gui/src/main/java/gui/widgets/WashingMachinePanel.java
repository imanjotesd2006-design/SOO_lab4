package gui.widgets;

import eventbroker.EventPublisher;
import org.json.JSONObject;
import eventbroker.Event;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.Pane;

import java.io.IOException;

public class WashingMachinePanel extends WidgetPanel {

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
            // 'getClass()' zorgt ervoor dat hij zoekt in de package van de Appliance
            loader.setLocation(getClass().getResource("WashingMachine.fxml"));
            loader.setController(this);
            Pane pane = loader.load();
            setContent(pane);


            // Signaal sturen naar EnergySimulator op buttonpress
            aanUitKnop.setOnAction(e -> {
                if (deviceId == null) return;
                JSONObject json = new JSONObject();
                json.put("id", deviceId);
                json.put("command", "toggle");
                publisher.publishEvent(new Event("action", json.toString()));
            });
        } catch (IOException e) {
            e.printStackTrace();
        }
        return this;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    // Opgave 5
    public void updateData(String state, double power) {
        // toon fase en verbruik
        statusLabel.setText(String.format("%s (%.0f W)", state, power));
        //knop volgt cyclus: ingedrukt zolang hij bezig is
        aanUitKnop.setSelected(!state.equals("Idle"));
    }
}