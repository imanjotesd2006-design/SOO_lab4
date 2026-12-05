package gui.dashboard;

import javafx.fxml.FXMLLoader;
import javafx.scene.layout.AnchorPane;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.IOException;

public class DashboardPanel implements PropertyChangeListener {
    private DashboardController controller;     //   Momenteel error want 3b en
    private DashboardModel model;               //   3c nog niet gemaakt
    private AnchorPane content;


    public void createDashboardPanel() {
        try {
            FXMLLoader loader = new FXMLLoader();
            // Deze keer is het een anchorpane ipv een gridpane in de fxml
            loader.setLocation(DashboardPanel.class.getResource("DashboardPane.fxml"));
            content = loader.load();

            // Registreer deze klasse als Listener bij het Model
            // Deze klasse (View in MVC) leest de data uit de Model indien hij bestaat
            if (model != null) {
                model.addPropertyChangeListener(this);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        // Hier zal je later de GUI updaten wanneer het model verandert
        System.out.println("CHANGE VIEW!!!!");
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
