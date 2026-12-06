package gui.dashboard;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

import java.net.URL;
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

//    public void setDashboardModel(DashboardModel dashboardModel) {
//        this.dashboardModel = dashboardModel;
//        initialize(null, null);
//
//        // Als later in de initialize() methode extra funcitonaliteitn heeft,
//        // verwijder je de initialize() in deze methode, en voeg je enkel dit gedeelte toe:
////        if (dashboardModel != null && statusLabel != null) {
////            statusLabel.textProperty().bind(dashboardModel.statusMessageProperty());
////        }
//    }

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

    @FXML
    private void handleUpdateStatus() {
        dashboardModel.setStatusMessage("Status updated at " + System.
                currentTimeMillis());
    }
}
