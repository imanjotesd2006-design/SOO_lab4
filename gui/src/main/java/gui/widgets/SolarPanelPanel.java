package gui.widgets;

import eventbroker.Event;
import eventbroker.EventPublisher;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.Pane;
import org.json.JSONObject;

import java.io.IOException;

public class SolarPanelPanel extends WidgetPanel {

    @FXML
    private Label productieLabel;
    @FXML
    private ProgressBar rendementBar;
    @FXML
    private ToggleButton aanUitKnop;

    // het panel extends al WidgetPanel (maar één extends mogelijk) -> het HEEFT een publisher
    private final EventPublisher publisher = new EventPublisher();
    private String deviceId;

    @Override
    public WidgetPanel createWidgetPanel() {
        try {
            FXMLLoader loader = new FXMLLoader();
            // 'getClass()' zorgt ervoor dat hij zoekt in de package van de Appliance
            loader.setLocation(getClass().getResource("SolarPanel.fxml"));
            loader.setController(this);
            Pane pane = loader.load();
            setContent(pane);

            // actie verzoek naar smartmeter bij klik (zelfde als bij de wasmachine)
            aanUitKnop.setOnAction(e -> {
                if (deviceId == null) return;
                JSONObject json = new JSONObject();
                json.put("id", deviceId);
                json.put("command", "toggle");
                publisher.publishEvent(new Event("user-action", json.toString()));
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
        // state erbij tonen, zodat je Generating / Idle / Off kan onderscheiden
        productieLabel.setText(String.format("%s (%.0f W)", state, power));
        rendementBar.setProgress(power / 3000.0);
        boolean off = state.equals("Off");
        // simulatie gestopt: knop grijs
        aanUitKnop.setDisable(off);
        // ingedrukt zolang hij produceert (niet gestopt en niet Idle)
        aanUitKnop.setSelected(!off && !state.equals("Idle"));
    }
}
