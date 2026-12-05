package gui.logger;

import gui.grabber.Grabber;

// Facade: één klasse die de volledige logger opbouwt en koppelt aan de Grabber.
// Gebruik (Opgave 5): new LogManager(grabber).getLogPanel().getContent() → onderaan in de BorderPane
public class LogManager {

    private final Grabber grabber;
    private final LogPanel logPanel;

    public LogManager(Grabber grabber) {
        // constructor: initialiseer grabber en logPanel (exact één LogPanel-instantie)
        this.grabber = grabber;
        this.logPanel = new LogPanel().createLogPanel();

        // registreer controller van logPanel als listener bij grabber
        // (LogController is een ChangeListener<Event>, dus hij kan rechtstreeks op de property luisteren)
        grabber.eventProperty().addListener(logPanel.getController());
    }

    public LogPanel getLogPanel() { return logPanel; }
}
