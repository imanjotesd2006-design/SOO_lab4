package gui.logger;                          // was: technology.idlab.ser.gui.logger

import eventbroker.Event;                    // was: technology.idlab.ser.core.eventbroker.Event

public class LogMessage extends Event {      // een LogMessage IS een Event (overerving)

    // Vast type voor berichten die de logger zelf maakt (bv. "Netwerk gestart")
    public static final String TYPE_LOG = "LOG";

    // Constructor: geeft type en payload gewoon door aan de constructor van Event
    public LogMessage(String type, String payload) {
        super(type, payload);
    }

    // "Fabrieksmethode": maakt van een gewoon Event een LogMessage met hetzelfde type en dezelfde payload
    public static LogMessage createLogMessageFromEvent(Event e) {
        return new LogMessage(e.getType(), e.getPayload());
    }
}