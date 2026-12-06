package gui.logger;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import java.util.ArrayList;
import java.util.List;

public class LogModel {

    // "Houd een lijst bij van alle ontvangen LogMessages."
    private final List<LogMessage> messages = new ArrayList<>();

    // "Gebruik een StringProperty om de logtekst bij te houden (voor binding aan de GUI)."
    // Begint als lege tekst.
    private final StringProperty logText = new SimpleStringProperty("");

    public void addMessage(LogMessage message) {
        // "Voeg message toe aan history"
        messages.add(message);

        // "Werk logTextProperty bij met nieuwe regel"
        // = huidige tekst + het nieuwe bericht + een newline
        //logText.set(logText.get() + message + "\n");
        logText.set(message + "\n" + logText.get());
    }

    public List<LogMessage> getMessages() {
        return messages;
    }

    public StringProperty logTextProperty() {
        return logText;
    }
}