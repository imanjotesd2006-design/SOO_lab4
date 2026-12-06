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

//extends -> erven publishEvent waardoor we berichten OP de broker zetten, implements -> verplicht ons handleEvent te schrijven zodat de broker berichten aan de wasmachine kan geven
public class WashingMachine extends EventPublisher implements EventListener {
    // wascyclus: vaste lijst die wordt doorlopen voor verbruik van de wasmachine
    private enum Phase {
        //label, verbruik, duur
        FILLING("Filling", 100, 10),
        HEATING("Heating", 2000, 25),
        WASHING("Washing", 400, 40),
        RINSING("Rinsing", 300, 20),
        SPINNING("Spinning", 800, 15);

        final String label;      // tekst die in de widget verschijnt
        final double power;      // gemiddeld verbruik in deze fase
        final int durationTicks; // hoe lang de fase duurt (1 tick = 1 gesimuleerde minuut)

        Phase(String label, double power, int durationTicks) {
            this.label = label;
            this.power = power;
            this.durationTicks = durationTicks;
        }
    }
    private final String id;
    private final Timeline timeline;
    private final Random random = new Random();
    // bepalen in welke fase we zitten
    private Phase currentPhase = null;
    // hvl ticks in huidige fase
    private int ticksInPhase = 0;

    private String currentState = "";
    private double currentPower = 0;

    // true tussen start() en stop(): enkel dan reageert de machine op pulls en acties
    private boolean running = false;

    public WashingMachine(String id) {
        this.id = id;
        // aanmelden bij broker (nodig om handleEvent() op te roepen)
        EventBroker.getEventBroker().addEventListener(this);
        // elke 200ms tot stop()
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
        //bepaal state en power
        String state;
        double power;
        if (currentPhase == null) {
            // machine uit: geen verbruik
            state = "Idle";
            power = 0;
        } else {
            // verbruik van huidige fase met +-10% random schommeling
            state = currentPhase.label;
            power = currentPhase.power * (0.9 + random.nextDouble() * 0.2);
            // tijd laten lopen, bij einde fase naar de volgende
            ticksInPhase++;
            if (ticksInPhase >= currentPhase.durationTicks) {
                goToNextPhase();
            }
        }

        // enkel sturen als de state verandert
        boolean changed = !state.equals(currentState);
        currentState = state;
        currentPower = power;
        if (changed) publishStatus();
    }

    private void goToNextPhase() {
        // values geeft fase in volgorde van enum, ordinal geeft positie van huidige fase
        Phase[] phases = Phase.values();
        int next = currentPhase.ordinal() +1;
        if (next < phases.length) {
            currentPhase = phases[next];   // er is nog een volgende fase
        } else {
            currentPhase = phases[0];      // laatste fase voorbij -> opnieuw beginnen bij FILLING
        }
        ticksInPhase = 0; //nieuwe fase start bij 0 ticks
    }

    @Override
    public void handleEvent(Event e) {
        // pull van de SmartMeter: huidige toestand sturen
        if ("pull".equals(e.getType())) {
            Platform.runLater(() -> {
                if (running) publishStatus();   // gestopt apparaat antwoordt niet
            });
            return;
        }
        // we willen enkel naar acties kijken
        if (!"action".equals(e.getType()) || e.getPayload() == null) return;
        JSONObject json;
        try {
            json = new JSONObject(e.getPayload());
        } catch(JSONException ex) {
            return;
        }
        //kijken of actie voor wasmachine is
        if (!id.equals(json.optString("id"))) return;

        String command = json.optString("command");

        //handleEvent op broker-thread, tick op javaFX thread -> gebruik dus javaFX-thread zodat er nooit twee tegelijk lopen (beiden gebruiken CurrentPhase en TicksInPhase
        Platform.runLater(() -> {
            if (!running) return;               // gestopt: de knop doet niets
            if (command.equals("toggle")) {
                if (currentPhase == null) {
                    // Uit -> een nieuwe cyclus starten bij de eerste fase.
                    currentPhase = Phase.values()[0];
                    ticksInPhase = 0;
                } else {
                    // Bezig -> de cyclus onderbreken.
                    currentPhase = null;
                }
                tick(); // state verandert (Idle <-> Filling), dus tick() pusht metee
            }
        });
    }
    // Bouwt de JSON-payload en zet die op de broker.
    // De sleutels moeten overeenkomen met wat DashboardManager en SmartMeter uitlezen.
    private void publishStatus() {
        JSONObject json = new JSONObject();
        json.put("id", id);
        json.put("state", currentState);
        json.put("power", currentPower);
        json.put("timestamp", System.currentTimeMillis());

        publishEvent(new Event("device-data", json.toString()));

    }
}

