package gui.dashboard;

import javafx.fxml.FXMLLoader;
import javafx.scene.layout.AnchorPane;

//import java.beans.PropertyChangeEvent;
//import java.beans.PropertyChangeListener;
import java.io.IOException;


// De View van het MVC patroon
public class DashboardPanel {
    private DashboardController controller;     //   Momenteel error want 3b en
    private DashboardModel model;               //   3c nog niet gemaakt
    private AnchorPane content;


    public void createDashboardPanel() {
        try {
            FXMLLoader loader = new FXMLLoader();
            // Deze keer is het een anchorpane ipv een gridpane in de fxml
            loader.setLocation(DashboardPanel.class.getResource("DashboardPane.fxml"));
            content = loader.load();

            // Voegt de widget met het corresponderende label toe aan het Model
            // Zoekt het label StatusLabel in de fxml file van de widget
            javafx.scene.control.Label statusLabel = (javafx.scene.control.Label) content.lookup("#statusLabel");
            if (statusLabel != null && model != null) {
                statusLabel.textProperty().bind(model.statusMessageProperty());
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public AnchorPane getContent() {
        return content;
    }
    public void setContent(AnchorPane content) {
        this.content = content;
    }

    public DashboardController getController() {
        return controller;
    }
    public void setController(DashboardController controller) {
        this.controller = controller;
    }

    public DashboardModel getModel() {
        return model;
    }
    public void setModel(DashboardModel model) {
        this.model = model;
    }
}
