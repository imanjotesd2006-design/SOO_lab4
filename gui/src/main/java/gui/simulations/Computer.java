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

//extends -> erven publishEvent waardoor we berichten OP de broker zetten, implements -> verplicht ons handleEvent te schrijven zodat de broker berichten aan de computer kan geven
public class Computer extends EventPublisher implements EventListener {

    // Games als "fases" van de computer, net zoals de wasmachine zijn wascyclus heeft
    private enum Game {
        // label, verbruik, duur
        GTAVI("GTAVI", 450, 15),
        CYBERPUNK_77("Cyperbunk", 400, 15),
        FORTNITE("Fortnite", 350, 15),
        FOR_HONOR("For Honor", 300, 15),
        OVERWATCH("Overwatch", 250, 15),
        DESTINY_2("Destiny 2", 200, 15),
        TITANFALL_2("Titanfall 2", 150, 15),
        MINECRAFT("Minecraft", 100, 15),
        RANDOM_IDLE("Desktop", 15, 30),
        BITCOIN_MINER("Bitcoin", 10000, 15),

        //Als persoon gaat gaan slapen
        SLEEP_IDLE("Idle", 0, 90);

        final String label;      // tekst die in de widget verschijnt
        final double power;      // gemiddeld verbruik in deze game
        final int durationTicks; // hoe lang de game duurt (1 tick = 1 gesimuleerde minuut)

        Game(String label, double power, int durationTicks) {
            this.label = label;
            this.power = power;
            this.durationTicks = durationTicks;
        }
    }
    private final String id;
    private final Timeline timeline;
    private final Random random = new Random();
    // bepalen in welke game we zitten (null = computer staat uit)
    private Game currentGame = null;
    // hvl ticks in huidige game (of idle state)
    private int ticksInGame = 0;

    private String currentState = "";   // leeg i.p.v. "Idle": zo pusht de eerste tick() meteen
    private double currentPower = 0;

    // true tussen start() en stop(): enkel dan reageert de computer op pulls en acties
    private boolean running = false;

    // Opstartpiek
    private int bootTicksLeft = 0;  // variabele die beslits hoelang de boot duurt
    private boolean turnedOffByUser = false; // true = gebruiker zette hem uit, dan niet vanzelf opstarten

    public Computer(String id) {
        this.id = id;
        // aanmelden bij broker (nodig om handleEvent() op te roepen, al gebruiken we die hier niet)
        EventBroker.getEventBroker().addEventListener(this);
        // elke 200ms tot stop() (1 tick = 1 minuut)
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
        // Bepaal state en power
        String state;
        double power;
        if (currentGame == null && bootTicksLeft == 0) {
            // Computer staat uit: wacht 90 ticks, tenzij de gebruiker hem uitzette
            if (!turnedOffByUser) { ticksInGame++; }

            if (ticksInGame >= 90) {
                bootTicksLeft = 10;     // Was oorsprongelijk 3 (laag), maar vnwege race-conditie met SmartMeter data opvraging nu hoog
                ticksInGame = 0;
                state = "Booting";
                power = 1500;
            } else {
                state = "Idle";
                power = 0;
            }
        } else if (bootTicksLeft > 0) {
            // Tijdens de opstartpiek
            state = "Booting";
            power = 1500;
            bootTicksLeft--;
            if (bootTicksLeft == 0) {
                do {
                    currentGame = Game.values()[random.nextInt(Game.values().length)];
                } while (currentGame == Game.SLEEP_IDLE);
                ticksInGame = 0;
            }
        } else {
            // Computer is aan
            state = currentGame.label;
            power = currentGame.power;
            if (power > 0) {
                power *= (0.95 + random.nextDouble() * 0.1);
            }
            ticksInGame++;
            if (ticksInGame >= currentGame.durationTicks) {
                if (currentGame == Game.SLEEP_IDLE) {
                    currentGame = null;
                    ticksInGame = 0;
                } else {
                    if (random.nextInt(100) < 5) {      // 5% kans om bewust te gaan slapen; samen met de kans dat else hieronder SLEEP_IDLE kiest (1/11) is dat ~14%
                        currentGame = Game.SLEEP_IDLE;
                    } else {
                        currentGame = Game.values()[random.nextInt(Game.values().length)];
                    }
                    ticksInGame = 0;
                }
            }
        }

        // Enkel sturen als de state verandert (exact zoals de wasmachine)
        boolean changed = !state.equals(currentState);
        currentState = state;
        currentPower = power;
        if (changed) publishStatus();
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
        //kijken of actie voor computer is
        if (!id.equals(json.optString("id"))) return;

        String command = json.optString("command");

        //handleEvent op broker-thread, tick op javaFX thread -> gebruik dus javaFX-thread zodat er nooit twee tegelijk lopen (beiden gebruiken currentGame en ticksInGame
        Platform.runLater(() -> {
            if (!running) return;               // gestopt: de knop doet niets
            if (command.equals("toggle")) {
                if (bootTicksLeft == 0 && (currentGame == null || currentGame == Game.SLEEP_IDLE)) {
                    // Uit of slapend -> opstarten
                    turnedOffByUser = false;
                    currentGame = null;
                    bootTicksLeft = 10;
                    ticksInGame = 0;
                } else {
                    // Bezig -> de cyclus onderbreken.
                    turnedOffByUser = true;
                    currentGame = null;
                    bootTicksLeft = 0;
                    ticksInGame = 0;
                }
                tick(); // state verandert (Idle <-> Booting), dus tick() pusht meteen
            }
        });
    }

    private void publishStatus() {
        JSONObject json = new JSONObject();
        json.put("id", id);
        json.put("state", currentState);
        json.put("power", currentPower);
        json.put("timestamp", System.currentTimeMillis());

        publishEvent(new Event("device-data", json.toString()));

    }
}

