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

    // Opstartpiek
    private int bootTicksLeft = 0;

    public Computer(String id) {
        this.id = id;
        // aanmelden bij broker (nodig om handleEvent() op te roepen, al gebruiken we die hier niet)
        EventBroker.getEventBroker().addEventListener(this);
        // elke 200ms tot stop() (1 tick = 1 minuut)
        timeline = new Timeline(new KeyFrame(Duration.millis(200), e -> tick()));
        timeline.setCycleCount(Timeline.INDEFINITE);
    }

    public void start() { timeline.play(); }
    public void stop() { timeline.stop(); }

    private void tick() {
        // 1. Als de computer nog nooit is aangezet, of net randomly is uitgezet (currentGame == null)
        if (currentGame == null && bootTicksLeft == 0) {
            // We tellen hoe lang hij al uit staat
            ticksInGame++;
            if (ticksInGame >= 90) {
                // Na 90 ticks gaat hij automatisch weer aan
                bootTicksLeft = 2;
                ticksInGame = 0;
                sendStatus("Booting", 1500);
            } else {
                sendStatus("Idle", 0);
            }
            return;
        }

        // 2. Tijdens de opstartpiek (Booting)
        if (bootTicksLeft > 0) {
            sendStatus("Booting", 1500);
            bootTicksLeft--;
            if (bootTicksLeft == 0) {
                // Na het opstarten kiest hij een willekeurige game of idle
                do {
                    currentGame = Game.values()[random.nextInt(Game.values().length)];
                } while (currentGame == Game.SLEEP_IDLE);

                ticksInGame = 0;
            }
            return;
        }

        // 3. De computer is aan (hij is in een Game, of in een IDLE fase)
        double power = currentGame.power;
        if (power > 0) {
            power *= (0.95 + random.nextDouble() * 0.1); // Alleen ruis als hij echt aan het gamen is
        }
        sendStatus(currentGame.label, power);

        ticksInGame++;

        // 4. Kijk of de huidige fase voorbij is
        if (ticksInGame >= currentGame.durationTicks) {
            if (currentGame == Game.SLEEP_IDLE) {
                // De grote slaapstand is voorbij -> zet de computer uit (naar null)
                // Dan pakt hij bij de volgende tick de 'if (currentGame == null)' check weer op.
                currentGame = null;
                ticksInGame = 0;
            } else {
                // De game of korte idle is voorbij.
                // 10% kans op de lange slaapstand, anders een willekeurige nieuwe game of korte pauze.
                if (random.nextInt(100) < 10) {
                    currentGame = Game.SLEEP_IDLE;
                } else {
                    currentGame = Game.values()[random.nextInt(Game.values().length)];
                }
                ticksInGame = 0;
            }
        }
    }

    @Override
    public void handleEvent(Event e) {
        // We willen enkel naar acties kijken
        if (!"action".equals(e.getType()) || e.getPayload() == null) return;
        JSONObject json;
        try {
            json = new JSONObject(e.getPayload());
        } catch(JSONException ex) {
            return;
        }
        //kijken of actie voor de computer is
        if (!id.equals(json.optString("id"))) return;

        String command = json.optString("command");

        //handleEvent op broker-thread, tick op javaFX thread -> gebruik dus javaFX-thread zodat er nooit twee tegelijk lopen
        Platform.runLater(() -> {
            if (command.equals("toggle")) {
                if (currentGame == null && bootTicksLeft == 0) {
                    // Uit -> zet aan
                    bootTicksLeft = 3;
                    ticksInGame = 0;
                } else {
                    // Aan -> zet uit
                    currentGame = null;
                    bootTicksLeft = 0;
                    ticksInGame = 0;
                }
                tick(); // meteen de nieuwe toestand sturen, niet wachten op de volgende tick
            }
        });
    }

    // Bouwt de JSON-payload en zet die op de broker.
    private void sendStatus(String state, double power) {
        JSONObject json = new JSONObject();
        json.put("id", id);
        json.put("state", state);
        json.put("power", power);
        json.put("timestamp", System.currentTimeMillis());

        publishEvent(new Event("device-data", json.toString()));
    }
}