package gui.simulations;

public class EnergySimulator {

    private final WashingMachine washingMachine = new WashingMachine("washing-machine-1");
    private final SolarPanels solarPanels = new SolarPanels("solar-panels-1");
    private final Battery battery = new Battery("battery-1");

    public void startSimulation() {
        washingMachine.start();
        solarPanels.start();
        battery.start();
    }

    public void stopSimulation() {
        washingMachine.stop();
        solarPanels.stop();
        battery.stop();
    }
}