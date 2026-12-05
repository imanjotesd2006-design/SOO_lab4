package gui.logger;

import javafx.fxml.FXMLLoader;
import javafx.scene.layout.AnchorPane;

import java.io.IOException;
import java.io.UncheckedIOException;

// Laadt LogPane.fxml in en bewaart de 3 delen van de logger: view (content), controller en model
public class LogPanel {

    private AnchorPane content;
    private LogModel model;
    private LogController controller;

    // Vult DIT LogPanel-object in (zelfde aanpak als de widget-panels: createWidgetPanel() geeft 'this' terug).
    // Afwijking van het commentaar in de startcode ("maak een nieuw LogPanel-object"): zo bestaat er
    // exact één LogPanel-instantie, wat de opgave bij LogManager vraagt ("verwijder dubbele aanmaak").
    public LogPanel createLogPanel() {
        // maak een nieuwe FXMLLoader en stel de locatie van het FXML-bestand in
        // (LogPane.fxml staat in resources/gui/logger/, zelfde pad als de package gui.logger)
        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(LogPanel.class.getResource("LogPane.fxml"));

        // laad de AnchorPane (omring met try-catch voor IO-fouten)
        try {
            content = loader.load();
        } catch (IOException e) {
            // Zonder FXML is er geen logpaneel: duidelijk laten falen i.p.v. verder te gaan met null
            throw new UncheckedIOException("LogPane.fxml kon niet geladen worden", e);
        }

        // haal de controller op uit de loader (de FXMLLoader maakte hem aan via fx:controller)
        controller = loader.getController();

        // haal via de controller het model op (de controller maakte het aan in zijn constructor)
        model = controller.getLogModel();

        return this;
    }

    LogPanel() { }

    public AnchorPane getContent() { return content; }
    public void setContent(AnchorPane content) { this.content = content; }
    public LogModel getModel() { return model; }
    public LogController getController() { return controller; }
}
