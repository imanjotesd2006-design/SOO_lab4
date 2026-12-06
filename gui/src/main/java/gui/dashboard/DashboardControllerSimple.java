package gui.dashboard;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

import java.net.URL;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;

public class DashboardControllerSimple implements Initializable {
    private DashboardModel dashboardModel;

    // @FXML zodat de FMXLLoader automatisch zijn statuslabel in deze var steekt
    @FXML
    private Label statusLabel;
    @FXML
    private Label totalLoadLabel;
    @FXML
    private Label pvGenerationLabel;
    @FXML
    private LineChart<Number, Number> energyChart;          // Volledige grafiek
    @FXML
    private HBox widgetsContainer;

    private XYChart.Series<Number, Number> loadSeries;      // Lijn met punten (grafieklijn)
    private int timeCounter = 0;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Grafiek opzetten (voorkomt dat de grafiek leeg blijft)
        loadSeries = new XYChart.Series<>();
        loadSeries.setName("Total Load");
        energyChart.getData().add(loadSeries);
        energyChart.setAnimated(false); // Voorkomt flikkeringen
    }

    // het model koppelen aan de controller, de binding staat HIER en niet in initialize(): initialize() draait al tijdens loader.load() en het model kan pas NA load() gegeven worden -> in initialize() zou dashboardModel nog null zijn.
    public void setDashboardModel(DashboardModel dashboardModel) {
        this.dashboardModel = dashboardModel;
        // Opgave 3b: label volgt automatisch de statusMessage van het model
        statusLabel.textProperty().bind(dashboardModel.statusMessageProperty());
    }

    public void updateTotals(double totalLoad, double pvGeneration) {
        totalLoadLabel.setText(String.format("Total load: %.2f W", totalLoad));
        pvGenerationLabel.setText(String.format("PV generation: %.2f W", pvGeneration));
    }

    public void addDataPointToChart(double load) {
        timeCounter++;
        loadSeries.getData().add(new XYChart.Data<>(timeCounter, load));

        // Houd de grafiek overzichtelijk (max 20 punten, schuif op)
        if (loadSeries.getData().size() > 20) {
            loadSeries.getData().remove(0);
        }
    }

    public HBox getWidgetsContainer() {
        return widgetsContainer;
    }

    // actie van de knop "Refresh status", enkel het MODEL aanpassen: het gebonden statusLabel volgt vanzelf.
    @FXML
    private void handleUpdateStatus() {
        String tijd = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        dashboardModel.setStatusMessage("Status bijgewerkt om " + tijd + " - "
                + dashboardModel.countActiveDevices() + " van " + dashboardModel.getWidgets().size()
                + " apparaten aan");
    }
}
