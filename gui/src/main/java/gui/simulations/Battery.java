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

//extends -> erven publishEvent waardoor we berichten OP de broker zetten, implements -> verplicht ons handleEvent te schrijven zodat de broker berichten aan de batterij kan geven
public class Battery extends EventPublisher implements EventListener {

    //Id van de SmartMeter: van hem halen we het totale verbruik en de productie.
    private static final String SMART_METER_ID = "smart-meter-1";

    //Batterijconstanten
    private final double BATTERY_CAPACITY_KWH = 10.0;
    private final double HOURS_PER_TICK = 1.0 / 60.0;   // 1 tick (200 ms) = 1 gesimuleerde minuut
    private final double MAX_BATTERY_POWER_W = 3000;    // max laad-/ontlaadvermogen

    private final String id;
    private final Timeline timeline;

    private double batteryLevel = 0.5; // fractie 0.0 - 1.0, start halfvol

    // ontvangen waarden van de broker
    private double lastLoad = 0;
    private double lastPv = 0;
    private String currentState = "";
    private double currentPower = 0;

    // true tussen start() en stop(): enkel dan antwoordt de batterij op pulls
    private boolean running = false;

    public Battery(String id) {
        this.id = id;

        //Aanmelden bij de broker, anders ontvangen we de berichten van de SmartMeter niet.
        EventBroker.getEventBroker().addEventListener(this);

        // Elke 200 ms tick(); blijven herhalen tot stop().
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
        // (het laadniveau 'value' gaat mee, zodat de widget het blijft tonen)
        currentState = "Off";
        currentPower = 0;
        publishStatus();
    }

    private void tick() {
        //netPower komt nu uit de SmartMeter-gegevens.
        double netPower = lastPv - lastLoad; // + = overschot, - = tekort

        // Hoeveel kan de batterij deze tick nog opnemen / afgeven?
        double ruimtekWh = (1 - batteryLevel) * BATTERY_CAPACITY_KWH;
        double inhoudkWh = batteryLevel * BATTERY_CAPACITY_KWH;
        double maxLaadW = Math.min(MAX_BATTERY_POWER_W, ruimtekWh / HOURS_PER_TICK * 1000);
        double maxOntlaadW = Math.min(MAX_BATTERY_POWER_W, inhoudkWh / HOURS_PER_TICK * 1000);

        // + = laden, - = ontladen, begrensd door de limieten hierboven
        double batteryPower = Math.max(-maxOntlaadW, Math.min(maxLaadW, netPower));

        // W -> kW x uren = kWh, gedeeld door de capaciteit = verandering van de fractie
        batteryLevel += (batteryPower / 1000.0) * HOURS_PER_TICK / BATTERY_CAPACITY_KWH;
        batteryLevel = Math.max(0, Math.min(1, batteryLevel)); // afrondingsfouten opvangen

        String batteryState;
        if (batteryPower > 0) batteryState = "Charging";
        else if (batteryPower < 0) batteryState = "Discharging";
        else if (batteryLevel >= 1) batteryState = "Full";
        else if (batteryLevel <= 0) batteryState = "Empty";
        else batteryState = "Idle";

        // enkel sturen als de status verandert
        boolean changed = !batteryState.equals(currentState);
        currentState = batteryState;
        currentPower = batteryPower;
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
        // De batterij luistert naar metingen ("device-data"), ipv acties
        if (!"device-data".equals(e.getType()) || e.getPayload() == null) return;

        JSONObject json;
        try {
            json = new JSONObject(e.getPayload());
        } catch (JSONException ex) {
            return;
        }

        //naar de SmartMeter met totalen.
        if (!SMART_METER_ID.equals(json.optString("id")) || !json.has("totalLoad")) return;

        // Uitlezen op de broker-thread (json is lokaal, dus dat mag)
        double load = json.optDouble("totalLoad", 0);
        double pv = json.optDouble("pvGeneration", 0);

        //VELDEN aanpassen op de JavaFX-thread, waar tick() ze leest (zelfde reden als bij de wasmachine: geen twee threads tegelijk op dezelfde velden.)
        Platform.runLater(() -> {
            lastLoad = load;
            lastPv = pv;
        });
    }

    // Bouwt de JSON-payload en zet die op de broker, extra 'value' (het laadniveau), want DashboardManager leest json.optDouble("value") om de batterijwidget te vullen.
    private void publishStatus() {
        JSONObject json = new JSONObject();
        json.put("id", id);
        json.put("state", currentState);
        json.put("power", currentPower);
        json.put("value", batteryLevel);
        json.put("timestamp", System.currentTimeMillis());

        //type "device-data": zo kunnen ontvangers een meting onderscheiden van een actie.
        publishEvent(new Event("device-data", json.toString()));
    }
}
