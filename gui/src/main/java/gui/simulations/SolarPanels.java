package gui.simulations;

import eventbroker.Event;
import eventbroker.EventBroker;
import eventbroker.EventListener;
import eventbroker.EventPublisher;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.util.Duration;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Random;

//extends -> erven publishEvent waardoor we berichten OP de broker zetten, implements -> verplicht ons handleEvent te schrijven zodat de broker berichten aan de zonnepanelen kan geven
public class SolarPanels extends EventPublisher implements EventListener {

    // momenteel constant -> aanpassen naar iets leukers?
    private static final int MAX_POWER_W = 3000;

    private final String id;
    private final Timeline timeline;
    private String currentState = "";
    private double currentPower = 0;
    // true tussen start() en stop(): enkel dan antwoorden de panelen op pulls
    private boolean running = false;
    // aan/uit via de knop in de widget, standaard aan
    private boolean switchedOn = true;
    // Random-generator als veld: één keer aanmaken volstaat
    private final Random random = new Random();

    public SolarPanels(String id) {
        this.id = id;

        // reageren op pulls
        EventBroker.getEventBroker().addEventListener(this);

        // Elke 200 ms, tot stop().
        timeline = new Timeline(new KeyFrame(Duration.millis(200), e -> tick()));
        timeline.setCycleCount(Timeline.INDEFINITE);
    }

    public void start() {
        running = true;
        timeline.play();
    }

    public void stop() {
        running = false;
        timeline.stop();
        // laatste melding: uit, 0 W -> SmartMeter en widget houden de oude waarde niet vast
        currentState = "Off";
        currentPower = 0;
        publishStatus();
    }

    private void tick() {
        String state;
        double power;
        if (!switchedOn) {
            // uitgezet met de knop: zelfde betekenis als "Idle" bij de verbruikers
            state = "Idle";
            power = 0;
        } else {
            // Willekeurige productie tussen 0 en MAX_POWER_W
            state = "Generating";
            power = random.nextInt(MAX_POWER_W);
        }
        boolean changed = !state.equals(currentState);   // andere status?
        currentState = state;
        currentPower = power;
        if (changed) publishStatus();                    // push bij verandering
    }

    // Verplicht door 'implements EventListener': antwoorden op pulls en acties van de SmartMeter
    @Override
    public void handleEvent(Event e) {
        if ("pull".equals(e.getType())) {
            Platform.runLater(() -> {
                if (running) publishStatus();   // gestopt apparaat antwoordt niet
            });
            return;
        }
        // verder enkel acties (zelfde opbouw als de wasmachine)
        if (!"action".equals(e.getType()) || e.getPayload() == null) return;
        JSONObject json;
        try {
            json = new JSONObject(e.getPayload());
        } catch (JSONException ex) {
            return;
        }
        // is de actie voor deze zonnepanelen?
        if (!id.equals(json.optString("id"))) return;

        String command = json.optString("command");

        // switchedOn wordt in tick() gelezen op de JavaFX-thread -> ook daar aanpassen
        Platform.runLater(() -> {
            if (!running) return;               // simulatie gestopt: knop doet niets
            if (command.equals("toggle")) {
                switchedOn = !switchedOn;       // aan <-> uit
                tick();                         // meteen pushen, niet wachten op de volgende tick
            }
        });
    }

    // Bouwt de JSON-payload en zet die op de broker, zelfde sleutels als de wasmachine
    private void publishStatus() {
        JSONObject json = new JSONObject();
        json.put("id", id);
        json.put("state", currentState);
        json.put("power", currentPower);
        json.put("timestamp", System.currentTimeMillis());

        // Type "device-data": zo kunnen ontvangers een meting onderscheiden van een actie.
        publishEvent(new Event("device-data", json.toString()));
    }
}
