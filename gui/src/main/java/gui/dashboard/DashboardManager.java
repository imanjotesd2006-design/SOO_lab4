package gui.dashboard;

import eventbroker.Event;
import gui.grabber.Grabber;
import gui.simulations.EnergySimulator;
import gui.widgets.BatteryPanel;
import gui.widgets.SolarPanelPanel;
import gui.widgets.WashingMachinePanel;
import gui.widgets.WidgetPanel;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class DashboardManager {
    private final DashboardPanel dashboardPanel;
    //private final DashboardModel dashboardModel;
    private final DashboardControllerSimple dashboardController;

    private final Map<String, WidgetPanel> activeWidgets = new HashMap<>();

    private final EnergySimulator simulator;

    public DashboardManager(Grabber grabber, EnergySimulator simulator) {
        //this.dashboardModel = new DashboardModel();
        this.simulator = simulator;

        // Initialize de Panel (dit laat toe de FXML in te laden)
        this.dashboardPanel = new DashboardPanel();
        //this.dashboardPanel.setModel(dashboardModel);

        // Laad de FXML (en laat de FXMLLoader de controller aanmaken)
        this.dashboardPanel.createDashboardPanel();

        // get de controller die door de fxml loader is aangemaakt
        this.dashboardController = dashboardPanel.getController();

        // Koppel de Grabber aan het Dashboard (Zodat de GUI updates ontvangt)
        grabber.eventProperty().addListener((observable, oldEvent, newEvent) -> {
            if (newEvent != null) {
                verwerkEventVoorDashboard(newEvent);
            }
        });
    }

    private void verwerkEventVoorDashboard(Event event) {
        if (event.getPayload() == null) return;

        JSONObject json = new JSONObject(event.getPayload());
        String id = json.optString("id");

        // Smartmeter events verwerken - De SmartMeter stuurt de totalen, dus die gebruiken we voor de labels en de grafiek
        if (id.equals("smart-meter-1") && json.has("totalLoad")) {
            // Update de labels
            dashboardController.updateTotals(json.getDouble("totalLoad"), json.getDouble("pvGeneration"));
            // Voeg een punt toe aan de grafiek
            dashboardController.addDataPointToChart(json.getDouble("totalLoad"));
            return;
        }

        // Update of maak de widget aan voor apparaten
        if (!id.isEmpty()) {
            WidgetPanel widget = activeWidgets.get(id);

            // Als we de widget nog niet hebben, maken we hem aan
            if (widget == null) {
                if (id.contains("solar")) widget = new SolarPanelPanel();
                else if (id.contains("washing")) {
                    // We geven de simulator aan de widget
                    // Zodat de knop IN de widget de simulator kan aanpassen
                    WashingMachinePanel washer = new WashingMachinePanel();
                    washer.setSimulator(this.simulator);
                    widget = washer;
                }
                else if (id.contains("battery")) widget = new BatteryPanel();
                //TODO - MOGELIJKS IETS TOE TE VOEGEN?

                if (widget != null) {
                    widget.createWidgetPanel();
                    activeWidgets.put(id, widget);
                    // Voeg de widget toe aan de HBox in de FXML (via de controller)
                    dashboardController.getWidgetsContainer().getChildren().add(widget.getContent());
                }
            }
            // Update de data van de widget
            if (widget != null) {
                String state = json.optString("state", "Unknown");
                double power = json.optDouble("power", 0.0);

                if (widget instanceof SolarPanelPanel) {
                    ((SolarPanelPanel) widget).updateData(state, power);
                } else if (widget instanceof WashingMachinePanel) {
                    ((WashingMachinePanel) widget).updateData(state, power);
                } else if (widget instanceof BatteryPanel) {
                    // Voor de batterij sturen we misschien een percentage mee in plaats van 'power'
                    double value = json.optDouble("value", 0.0);
                    ((BatteryPanel) widget).updateData(state, power, value);
                }
            }
        }
    }

    public DashboardPanel getDashboardPanel() {
        return dashboardPanel;
    }
}