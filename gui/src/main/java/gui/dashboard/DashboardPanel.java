package gui.dashboard;

import javafx.fxml.FXMLLoader;
import javafx.scene.layout.AnchorPane;

//import java.beans.PropertyChangeEvent;
//import java.beans.PropertyChangeListener;
import java.io.IOException;


// De View van het MVC patroon
public class DashboardPanel {
    private DashboardControllerSimple controller;
    private DashboardModel model;
    private AnchorPane content;


    public void createDashboardPanel() {
        try {
            FXMLLoader loader = new FXMLLoader();
            // Deze keer is het een anchorpane ipv een gridpane in de fxml
            loader.setLocation(DashboardPanel.class.getResource("DashboardPane.fxml"));
            content = loader.load();

            DashboardControllerSimple controller = loader.getController();
            if (controller != null && model != null) {
                controller.setDashboardModel(model);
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

    public DashboardControllerSimple getController() {
        return controller;
    }
    public void setController(DashboardControllerSimple controller) {
        this.controller = controller;
    }

    public DashboardModel getModel() {
        return model;
    }
    public void setModel(DashboardModel model) {
        this.model = model;
    }
}
