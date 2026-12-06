package gui.dashboard;

import eventbroker.Event;
import gui.grabber.Grabber;

public class DashboardManager {
    private final Grabber grabber;
    private final DashboardPanel dashboardPanel;
    private final DashboardModel dashboardModel;
    private final DashboardControllerSimple dashboardController;

    public DashboardManager(Grabber grabber) {
        this.grabber = grabber;

        // 1. Maak Model en Controller aan
        this.dashboardModel = new DashboardModel();
        this.dashboardController = new DashboardControllerSimple();

        // 2. Maak het Panel aan en laad de FXML
        this.dashboardPanel = new DashboardPanel();
        this.dashboardPanel.setModel(dashboardModel);
        this.dashboardPanel.setController(dashboardController); // Als je deze methode hebt

        // (Zorg dat DashboardPanel de controller uit de FXML haalt
        // en dat je het model in de controller stopt, zoals je in 3c deed).

        // 3. Koppel de Grabber aan het Dashboard (Zodat de GUI updates ontvangt)
        // In een volgende stap zal de controller luisteren naar grabber.eventProperty()
        // en de JSON verwerken naar de widgets.
        grabber.eventProperty().addListener((observable, oldEvent, newEvent) -> {
            if (newEvent != null) {
                // Omdat de Grabber al op de JavaFX-thread zit (Platform.runLater in handleEvent),
                // mogen we hier direct de GUI aanpassen.
                verwerkEventVoorDashboard(newEvent);
            }
        });
    }

    private void verwerkEventVoorDashboard(Event event) {
        // Hier komt de logica om de JSON uit te pakken en je widgets (BatteryPanel, etc.) te updaten.
        // Bijvoorbeeld:
        // String jsonPayload = event.getPayload();
        // JSONObject obj = new JSONObject(jsonPayload);
        // String id = obj.getString("id");
        // double power = obj.getDouble("power");
        //
        // if (id.equals("washing-machine-1")) {
        //     dashboardModel.setStatusMessage("Wasmachine verbruikt: " + power + "W");
        // }
    }

    public DashboardPanel getDashboardPanel() {
        return dashboardPanel;
    }
}