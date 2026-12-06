package gui.dashboard;

import eventbroker.Event;
import gui.grabber.Grabber;
import gui.widgets.*;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class DashboardManager {
    private final DashboardPanel dashboardPanel;
    // toestand van het dashboard (statusbericht + lijst van widgets)
    private final DashboardModel dashboardModel = new DashboardModel();
    private final DashboardControllerSimple dashboardController;

    // Snel een widget terugvinden op id
    private final Map<String, WidgetPanel> activeWidgets = new HashMap<>();

    public DashboardManager(Grabber grabber) {

        // Initialize de Panel (dit laat toe de FXML in te laden)
        this.dashboardPanel = new DashboardPanel();
        // Model VOOR createDashboardPanel() zetten: die koppelt het meteen aan controller en view
        this.dashboardPanel.setModel(dashboardModel);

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
        //acties hebben ook id, dus check nodig om actie niet als statusupdate te nemen
        if (!"device-data".equals(event.getType())) return;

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
                if (id.contains("solar")) {
                    // ook de producenten hebben nu een knop -> id meegeven
                    SolarPanelPanel solar = new SolarPanelPanel();
                    solar.setDeviceId(id);
                    widget = solar;
                }
                else if (id.contains("wind")) {
                    WindTurbinePanel wind = new WindTurbinePanel();
                    wind.setDeviceId(id);
                    widget = wind;
                }
                else if (id.contains("washing")) {
                    // De widget moet het id kennen om acties naar het juiste apparaat te sturen
                    WashingMachinePanel washer = new WashingMachinePanel();
                    washer.setDeviceId(id);
                    widget = washer;
                }
                else if (id.contains("computer")) {
                    // NIEUW: De computer widget aanmaken en het id meegeven
                    ComputerPanel computer = new ComputerPanel();
                    computer.setDeviceId(id);
                    widget = computer;
                }
                else if (id.contains("battery")) widget = new BatteryPanel();

                if (widget != null) {
                    widget.createWidgetPanel();
                    activeWidgets.put(id, widget);
                    // Enkel het model aanpassen: de view (DashboardPanel) luistert naar deze lijst en toont de widget
                    dashboardModel.getWidgets().add(widget);
                }
            }
            // Update de data van de widget
            if (widget != null) {
                String state = json.optString("state", "Unknown");
                double power = json.optDouble("power", 0.0);

                // state ook in het model bewaren, zodat de Refresh-knop kan tellen hoeveel apparaten aan staan
                dashboardModel.setDeviceState(id, state);

                if (widget instanceof SolarPanelPanel) {
                    ((SolarPanelPanel) widget).updateData(state, power);
                } else if (widget instanceof WindTurbinePanel) {
                    ((WindTurbinePanel) widget).updateData(state, power);
                } else if (widget instanceof WashingMachinePanel) {
                    ((WashingMachinePanel) widget).updateData(state, power);
                } else if (widget instanceof ComputerPanel) {
                    ((ComputerPanel) widget).updateData(state, power);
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