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
    private double batteryLevel = 1; // Start op max capaciteit
    private final double BATTERY_CAPACITY_KWH = 10.0;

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
        double netPower = solarPower - washerPower;
        if (netPower > 0) {
            // Overschot: batterij laadt op
            batteryLevel += (netPower / 1000.0) / 3600.0; // 1 uur simuleren = 1 sec
        } else {
            // Tekort: batterij loopt leeg
            batteryLevel -= (Math.abs(netPower) / 1000.0) / 3600.0;
        }

        // Houd batterij tussen 0 en 1 (oftewel 0% en 100%)
        batteryLevel = Math.max(0, Math.min(1, batteryLevel));

        // Events naar de broker sturen
        stuurStatus("solar-panels-1", "Generating", solarPower, solarPower);
        stuurStatus("washing-machine-1", isWashingMachineOn ? "Running" : "Idle", washerPower, 0);
        stuurStatus("battery-1", batteryLevel > 0.1 ? "Discharging/Charging" : "Empty", 0, batteryLevel);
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