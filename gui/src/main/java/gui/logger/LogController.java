package gui.logger;

import eventbroker.Event;
import javafx.beans.value.ChangeListener;      // JavaFX-versie van een "listener"
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.scene.control.TextArea;

// Startcode: "implements PropertyChangeListener" → vervangen door ChangeListener<Event>,
// omdat de Grabber een JavaFX-property gebruikt (geen PropertyChangeSupport)
public final class LogController implements ChangeListener<Event> {

    LogModel model;                       // letterlijk uit de startcode

    @FXML private TextArea logArea;       // wordt door de FXMLLoader ingevuld (fx:id="logArea")

    public LogController() {
        // "initialiseer het model"
        model = new LogModel();
    }

    @FXML
    private void initialize() {
        // "bind de TextArea aan de property van het model"
        logArea.textProperty().bind(model.logTextProperty());
    }

    public LogModel getLogModel() { return model; }

    // Vervangt propertyChange(PropertyChangeEvent evt) uit de startcode.
    // Wordt automatisch opgeroepen telkens de event-property van de Grabber verandert.
    @Override
    public void changed(ObservableValue<? extends Event> observable, Event oldEvent, Event newEvent) {
        // "verwerk het event en voeg toe aan het model"
        if (newEvent != null) {
            model.addMessage(LogMessage.createLogMessageFromEvent(newEvent));
        }
    }
}