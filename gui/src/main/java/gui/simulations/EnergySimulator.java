package gui.simulations;

public class EnergySimulator {

    private final WashingMachine washingMachine = new WashingMachine("washing-machine-1");
    private final Computer computer = new Computer("computer-1");
    private final SolarPanels solarPanels = new SolarPanels("solar-panels-1");
    private final WindTurbine windTurbine = new WindTurbine("wind-turbine-1");
    private final Battery battery = new Battery("battery-1");

    public void startSimulation() {
        washingMachine.start();
        computer.start();
        solarPanels.start();
        windTurbine.start();
        battery.start();
    }

    public void stopSimulation() {
        washingMachine.stop();
        computer.stop();
        solarPanels.stop();
        windTurbine.stop();
        battery.stop();
    }
}