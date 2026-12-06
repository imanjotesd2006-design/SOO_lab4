package gui.simulations;

import eventbroker.Event;
import eventbroker.EventBroker;
import eventbroker.EventListener;
import eventbroker.EventPublisher;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

//de SmartMeter is het centrum van het sternetwerk: luister naar alle berichten op broker en kan zelf berichten sturen
public class SmartMeter extends EventPublisher implements EventListener {

    private final String ID = "smart-meter-1";
    // Hoe vaak de SmartMeter rapporteert en data opvraagt, trager dan de apparaten
    private static final int PERIOD_MS = 1000;

    //Power van elk toestel bijhouden op naam, concurrenthashmap nodig indien 2 threads tegelijk kunnen lopen
    //handleEvent -> broker-thread, de timer -> JavaFX-thread
    private final Map<String, Double> currentPowers = new ConcurrentHashMap<>();

    //klok van de SmartMeter: elke PERIOD_MS tick()
    private final Timeline timeline;

    public SmartMeter() {
        // Luistert naar de broker
        EventBroker.getEventBroker().addEventListener(this);

        // Timer aanmaken, maar nog niet starten: dat beslist Main via start()
        timeline = new Timeline(new KeyFrame(Duration.millis(PERIOD_MS), e -> tick()));
        timeline.setCycleCount(Timeline.INDEFINITE);
    }

    public void start() { timeline.play(); }
    public void stop()  { timeline.stop(); }

    // Elke periode: eerst publiceren, dan pas nieuwe data opvragen, de broker is asynchroon: de antwoorden op collectData() komen pas LATER binnen.
    private void tick() {
        publishTotals();
        collectData();
    }

    @Override
    public void handleEvent(Event e) {
        // Negeer lege berichten
        if (e.getPayload() == null) return;

        JSONObject json;
        try {
            json = new JSONObject(e.getPayload());
        } catch (JSONException ex) {
            return; // Geen geldige JSON, negeren
        }

        String id = json.optString("id");

        // Negeer eigen berichten
        if (id.equals(ID)) return;

        // Een knop in de GUI vraagt een actie -> doorsturen naar het apparaat, elke actie loopt langs smartmeter
        if ("user-action".equals(e.getType())) {
            sendAction(id, json.optString("command"));
            return;
        }

        // Een meting van een apparaat (push of antwoord op een pull): enkel opslaan. Publiceren gebeurt nu enkel in tick()
        if ("device-data".equals(e.getType()) && json.has("power")) {
            currentPowers.put(id, json.optDouble("power", 0));
        }
    }

    // Pull: vraag alle apparaten om hun huidige toestand, "id" -> nodig vr grabber in analyseEvent()
    private void collectData() {
        JSONObject json = new JSONObject();
        json.put("id", ID);
        publishEvent(new Event("pull", json.toString()));
    }

    // Stuur een actie naar één apparaat. Het formaat ("id" + "command", type "action") is precies wat WashingMachine.handleEvent() verwacht.
    public void sendAction(String deviceId, String command) {
        JSONObject json = new JSONObject();
        json.put("id", deviceId);
        json.put("command", command);
        publishEvent(new Event("action", json.toString()));
    }

    // Totalen berekenen en naar het dashboard sturen.
    private void publishTotals() {
        double totalLoad = getTotalLoad();
        double pvGeneration = getPVGeneration();
        double batteryPower = getBatteryPower();

        // wat het net moet leveren: + = afname van net, - = teruglevering aan net
        double gridPower = totalLoad + batteryPower - pvGeneration;

        // Bouw het JSON bericht voor het dashboard
        JSONObject payload = new JSONObject();
        payload.put("id", ID);
        payload.put("deviceType", "SmartMeter");
        payload.put("state", "Online");
        payload.put("totalLoad", totalLoad);
        payload.put("pvGeneration", pvGeneration);
        payload.put("batteryPower", batteryPower);
        payload.put("gridPower", gridPower);

        // Stuur het de EventBroker in!
        publishEvent(new Event("device-data", payload.toString()));
    }

    // De batterij telt NIET mee (terugkoppeling)
    public double getTotalLoad() {
        double total = 0;
        for (Map.Entry<String, Double> entry : currentPowers.entrySet()) {
            String id = entry.getKey();
            if (!id.contains("solar") && !id.contains("battery") && !id.contains("wind")) {
                total += entry.getValue();
            }
        }
        return total;
    }

    // Totale productie van de zonnepanelen.
    public double getPVGeneration() {
        double total = 0;
        for (Map.Entry<String, Double> entry : currentPowers.entrySet()) {
            if (entry.getKey().contains("solar") || entry.getKey().contains("wind")) {
                total += entry.getValue();
            }
        }
        return total;
    }

    // Vermogen van de batterij: + = laden, - = ontladen.
    public double getBatteryPower() {
        double total = 0;
        for (Map.Entry<String, Double> entry : currentPowers.entrySet()) {
            if (entry.getKey().contains("battery")) {
                total += entry.getValue();
            }
        }
        return total;
    }
}
