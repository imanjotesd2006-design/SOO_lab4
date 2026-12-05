package gui.dashboard;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;

import java.net.URL;
import java.util.ResourceBundle;

public class DashboardControllerSimple implements Initializable {
    private DashboardModel dashboardModel;

    // @FXML zodat de FMXLLoader automatisch zijn statuslabel in deze var steekt
    @FXML
    private Label statusLabel;

    public void setDashboardModel(DashboardModel dashboardModel) {
        this.dashboardModel = dashboardModel;
        initialize(null, null);

        // Als later in de initialize() methode extra funcitonaliteitn heeft,
        // verwijder je de initialize() in deze methode, en voeg je enkel dit gedeelte toe:
//        if (dashboardModel != null && statusLabel != null) {
//            statusLabel.textProperty().bind(dashboardModel.statusMessageProperty());
//        }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        if (dashboardModel != null && statusLabel != null) {
            statusLabel.textProperty().bind(dashboardModel.statusMessageProperty());
        }
    }

    @FXML
    private void handleUpdateStatus() {
        dashboardModel.setStatusMessage("Status updated at " + System.
                currentTimeMillis());
    }
}
