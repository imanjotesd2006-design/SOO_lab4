package gui.simulations;

import eventbroker.Event;
import eventbroker.EventBroker;
import eventbroker.EventListener;
import eventbroker.EventPublisher;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;
import org.json.JSONObject;

import java.util.Random;

//extends -> erven publishEvent waardoor we berichten OP de broker zetten, implements -> verplicht ons handleEvent te schrijven zodat de broker berichten aan de zonnepanelen kan geven
public class SolarPanels extends EventPublisher implements EventListener {

    // momenteel constant -> aanpassen naar iets leukers?
    private static final int MAX_POWER_W = 3000;

    private final String id;
    private final Timeline timeline;

    // Random-generator als veld: één keer aanmaken volstaat
    private final Random random = new Random();

    public SolarPanels(String id) {
        this.id = id;

        // We registreren ook hier, ook al reageren we (nog) op niets. Zo zijn alle apparaten gelijk opgebouwd, en kun je later makkelijk een actie toevoegen
        EventBroker.getEventBroker().addEventListener(this);

        // Elke 200 ms, tot stop().
        timeline = new Timeline(new KeyFrame(Duration.millis(200), e -> tick()));
        timeline.setCycleCount(Timeline.INDEFINITE);
    }

    public void start() { timeline.play(); }
    public void stop()  { timeline.stop(); }

    private void tick() {
        // Willekeurige productie tussen 0 en MAX_POWER_W
        double power = random.nextInt(MAX_POWER_W);
        sendStatus("Generating", power);
    }

    // Verplicht door 'implements EventListener'. De zonnepanelen hebben voorlopig geen acties, dus negeren we alles
    @Override
    public void handleEvent(Event e) {
        // (nog) geen acties
    }

    // Bouwt de JSON-payload en zet die op de broker, zelfde sleutels als de wasmachine
    private void sendStatus(String state, double power) {
        JSONObject json = new JSONObject();
        json.put("id", id);
        json.put("state", state);
        json.put("power", power);
        json.put("timestamp", System.currentTimeMillis());

        // Type "device-data": zo kunnen ontvangers een meting onderscheiden van een actie.
        publishEvent(new Event("device-data", json.toString()));
    }
}
