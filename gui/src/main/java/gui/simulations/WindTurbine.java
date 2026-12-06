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

//extends -> erven publishEvent waardoor we berichten OP de broker zetten, implements -> verplicht ons handleEvent te schrijven zodat de broker berichten aan de windmolen kan geven
public class WindTurbine extends EventPublisher implements EventListener {

    private static final int MAX_POWER_W = 2500;

    private final String id;
    private final Timeline timeline;

    // Random-generator als veld: één keer aanmaken volstaat
    private final Random random = new Random();

    // Houdt de huidige windkracht bij (schommelt tussen 0.0 en 1.0)
    private double currentWindFactor = 0.5;

    public WindTurbine(String id) {
        this.id = id;

        // We registreren ook hier, ook al reageren we (nog) op niets. Zo zijn alle apparaten gelijk opgebouwd.
        EventBroker.getEventBroker().addEventListener(this);

        // Elke 200 ms, tot stop().
        timeline = new Timeline(new KeyFrame(Duration.millis(200), e -> tick()));
        timeline.setCycleCount(Timeline.INDEFINITE);
    }

    public void start() { timeline.play(); }
    public void stop()  { timeline.stop(); }

    private void tick() {
        // De wind is soms sterker, soms minder. We tellen een willekeurige waarde op of af bij de huidige windkracht.
        currentWindFactor += (random.nextDouble() - 0.5) * 0.1;

        // Zorg dat de windkracht altijd tussen 10% (0.1) en 100% (1.0) blijft
        currentWindFactor = Math.max(0.1, Math.min(1.0, currentWindFactor));

        // Bereken het vermogen op basis van de windkracht en voeg wat ruis toe
        double power = MAX_POWER_W * currentWindFactor;
        power += random.nextInt(50) - 25; // +/- 25W ruis
        power = Math.max(0, power);       // Vermogen kan nooit negatief zijn

        sendStatus("Generating", power);
    }

    // Verplicht door 'implements EventListener'. De windmolen heeft voorlopig geen acties, dus negeren we alles.
    @Override
    public void handleEvent(Event e) {
        // (nog) geen acties
    }

    // Bouwt de JSON-payload en zet die op de broker, zelfde sleutels als de zonnepanelen en wasmachine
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