package gui.dashboard;

import gui.widgets.WidgetPanel;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.AnchorPane;

import java.io.IOException;


// De View van het MVC patroon
public class DashboardPanel {
    private DashboardControllerSimple controller;
    private DashboardModel model;
    private AnchorPane content;


    // FXML inladen, controller en model koppelen en luisteren naar het model, het model moet VOOR deze methode gezet zijn (setModel), want we gebruiken het hieronder meteen.
    public void createDashboardPanel() {
        try {
            FXMLLoader loader = new FXMLLoader();
            // Deze keer is het een anchorpane ipv een gridpane in de fxml
            loader.setLocation(DashboardPanel.class.getResource("DashboardPane.fxml"));
            content = loader.load();

            // Haal de controller op die door de fxml file gemaakt is
            this.controller = loader.getController();

            // Controller en model koppelen (de controller bindt daar het statuslabel)
            controller.setDashboardModel(model);

            // De cast is nodig omdat addListener ook een InvalidationListener-versie heeft.
            model.getWidgets().addListener((ListChangeListener<WidgetPanel>) change -> {
                // één change kan meerdere wijzigingen bundelen: next() gaat naar de volgende
                while (change.next()) {
                    for (WidgetPanel widget : change.getAddedSubList()) {
                        controller.getWidgetsContainer().getChildren().add(widget.getContent());
                    }
                }
            });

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
