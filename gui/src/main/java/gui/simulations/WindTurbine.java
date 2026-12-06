package gui.simulations;

import eventbroker.Event;
import eventbroker.EventBroker;
import eventbroker.EventListener;
import eventbroker.EventPublisher;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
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

    private String currentState = "";
    private double currentPower = 0;

    // true tussen start() en stop(): enkel dan antwoordt de windturbine op pulls
    private boolean running = false;

    public WindTurbine(String id) {
        this.id = id;

        // We registreren ook hier, ook al reageren we (nog) op niets. Zo zijn alle apparaten gelijk opgebouwd.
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
        currentWindFactor += (random.nextDouble() - 0.5) * 0.1;
        currentWindFactor = Math.max(0.1, Math.min(1.0, currentWindFactor));

        double power = MAX_POWER_W * currentWindFactor;
        power += random.nextInt(50) - 25;
        power = Math.max(0, power);

        String state = "Generating";

        boolean changed = !state.equals(currentState);
        currentState = state;
        currentPower = power;
        if (changed) publishStatus();
    }

    // Verplicht door 'implements EventListener'. De windmolen heeft voorlopig geen acties, dus negeren we alles.
    @Override
    public void handleEvent(Event e) {
        if ("pull".equals(e.getType())) {
            Platform.runLater(() -> {
                if (running) publishStatus();   // gestopt apparaat antwoordt niet
            });
        }
    }

    // Bouwt de JSON-payload en zet die op de broker, zelfde sleutels als de zonnepanelen en wasmachine
    private void publishStatus() {
        JSONObject json = new JSONObject();
        json.put("id", id);
        json.put("state", currentState);
        json.put("power", currentPower);
        json.put("timestamp", System.currentTimeMillis());
        publishEvent(new Event("device-data", json.toString()));
    }
}