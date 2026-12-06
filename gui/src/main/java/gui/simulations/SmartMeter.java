package gui.simulations;

import eventbroker.Event;
import eventbroker.EventBroker;
import eventbroker.EventListener;
import eventbroker.EventPublisher;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

// De SmartMeter luistert naar de broker (EventListener)
// en kan ook zelf berichten sturen (EventPublisher).
// Werkt ster-achtig?
public class SmartMeter extends EventPublisher implements EventListener {

    private final String ID = "smart-meter-1";

    // Huidige Power van elk device bihouden op naam
    private final Map<String, Double> currentPowers = new HashMap<>();

    public SmartMeter() {
        // Luistert naar de broker
        EventBroker.getEventBroker().addEventListener(this);
    }

    @Override
    public void handleEvent(Event e) {
        // Negeer lege berichten
        if (e.getPayload() == null) return;

        try {
            JSONObject json = new JSONObject(e.getPayload());
            String id = json.optString("id");

            // Negeer eigen berichten, anders oneindige loop
            if (id.equals(ID)) return;

            // Als het een apparaat is dat stroom gebruikt/opwekt, sla de stand op
            if (json.has("power")) {
                currentPowers.put(id, json.getDouble("power"));
                publishTotals(); // Herbereken de totalen en stuur ze door!
            }
        } catch (Exception ex) {
            // Geen geldige JSON, negeren
        }
    }

    private void publishTotals() {
        double totalLoad = 0;
        double pvGeneration = 0;
        double batteryPower = 0;

        for (Map.Entry<String, Double> entry : currentPowers.entrySet()) {
            String id = entry.getKey();
            double power = entry.getValue();

            // Zonnepanelen leveren stroom (+),
            // andere apparaten verbruiken stroom (-=).
                // (Momenteel) enkel wasmachine
            if (id.contains("solar")) {
                pvGeneration += power;
            } else if (id.contains("battery")) {
                batteryPower += power; // + = laden, - = ontlade
            } else {
                totalLoad += power;
            }
        }
        // wat het net moet leveren: + = afname van net, - = opname van net
        double gridPower = totalLoad + batteryPower - pvGeneration;
        // Bouw het JSON bericht voor het dashboard
        JSONObject payload = new JSONObject();
        payload.put("id", ID);
        payload.put("deviceType", "SmartMeter");
        payload.put("state", "Online");
        payload.put("totalLoad", totalLoad);
        payload.put("pvGeneration", pvGeneration);
        payload.put("batterPower", batteryPower);
        payload.put("gridPower", gridPower);

        // Stuur het de EventBroker in!
        publishEvent(new Event("device-data", payload.toString()));
    }
}