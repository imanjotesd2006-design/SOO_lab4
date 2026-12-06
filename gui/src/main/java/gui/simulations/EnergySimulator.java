package gui.simulations;

import eventbroker.Event;
import eventbroker.EventPublisher;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;
import org.json.JSONObject;

import java.util.Random;

public class EnergySimulator extends EventPublisher {

    private boolean isWashingMachineOn = false;
    private final double BATTERY_CAPACITY_KWH = 10.0;
    private final double HOURS_PER_TICK = 1.0/60.0; // 1 tick (200ms) = 1 minuut van een gesimuleerd uur
    private double batteryLevel = 0.5; // Start halfvol
    private final double MAX_BATTERY_POWER_W = 3000; // max laad-/ontlaadvermogen

    private Timeline timeline;
    private final Random random = new Random();

    public EnergySimulator() {
        // om de x=200 miliseconden een tick/update
        timeline = new Timeline(new KeyFrame(Duration.millis(200), e -> simulateTick()));
        timeline.setCycleCount(Timeline.INDEFINITE);
    }

    public void startSimulation() {
        timeline.play();
    }

    public void stopSimulation() {
        timeline.stop();
    }

    public void toggleWashingMachine() {
        isWashingMachineOn = !isWashingMachineOn;

        // Als hij nu aan staat, is het 2000W. Als hij uit staat, is het 0W.
        double huidigPower;
        if (isWashingMachineOn) {
            huidigPower = 2000;
        } else {
            huidigPower = 0;
        }

        // Stuur direct het juiste verbruik mee naar de GUI
        stuurStatus("washing-machine-1", isWashingMachineOn ? "Running" : "Idle", huidigPower, 0);
    }

    private void simulateTick() {
        // Zonnepanelen (randomized Tussen 0 en 3000W vanwege bewolking jaja)
        double solarPower = random.nextInt(3000);

        // Wasmachine (Verbruikt 2000W als hij aan staat)
        double washerPower;
        if (isWashingMachineOn) {
            washerPower = 2000;
        } else {
            washerPower = 0;
        }

        // Batterij Logica
        double netPower = solarPower - washerPower; // + bij overschot, - bij tekort
        // Hvl kan de batterij deze tick nog opnemen?
        double ruimtekWh = (1-batteryLevel) * BATTERY_CAPACITY_KWH;
        double inhoudkWh = batteryLevel * BATTERY_CAPACITY_KWH;
        double maxLaadW = Math.min(MAX_BATTERY_POWER_W, ruimtekWh / HOURS_PER_TICK * 1000);
        double maxOntlaadW = Math.min(MAX_BATTERY_POWER_W, inhoudkWh / HOURS_PER_TICK * 1000);
        // batteryPower: + = laden, - = ontladen (begrensd door de limieten hierboven)
        double batteryPower = Math.max(-maxOntlaadW, Math.min(maxLaadW, netPower));
        // Laadniveau aanpassen: W -> kW x uren = kWh, gedeeld door capaciteit
        batteryLevel += (batteryPower / 1000.0) * HOURS_PER_TICK / BATTERY_CAPACITY_KWH;
        // Houd batterij tussen 0 en 1 (oftewel 0% en 100%)
        batteryLevel = Math.max(0, Math.min(1, batteryLevel));
        // status?
        String batteryState;
        if (batteryPower > 0) batteryState = "Charging";
        else if (batteryPower < 0) batteryState = "Discharging";
        else if (batteryLevel >= 1) batteryState = "Full";
        else if (batteryLevel <= 0) batteryState = "Empty";
        else batteryState = "Idle";

        // Events naar de broker sturen
        stuurStatus("solar-panels-1", "Generating", solarPower, solarPower);
        stuurStatus("washing-machine-1", isWashingMachineOn ? "Running" : "Idle", washerPower, 0);
        stuurStatus("battery-1", batteryState, batteryPower, batteryLevel);
    }

    // Hulpmethode om JSON te maken en te publiceren
    private void stuurStatus(String id, String state, double power, double value) {
        JSONObject json = new JSONObject();
        json.put("id", id);
        json.put("state", state);
        json.put("power", power);
        json.put("value", value); // Voor batterij (0.0 tot 1.0)
        json.put("timestamp", System.currentTimeMillis());

        publishEvent(new Event("device-data", json.toString()));
    }
}