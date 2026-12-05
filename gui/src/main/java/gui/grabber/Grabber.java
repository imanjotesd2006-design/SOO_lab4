package gui.grabber;

import org.json.JSONObject;
import eventbroker.Event;
import eventbroker.EventBroker;
import eventbroker.EventListener;
import javafx.application.Platform;                  // voor Platform.runLater
import javafx.beans.property.ObjectProperty;          // het type van de property
import javafx.beans.property.SimpleObjectProperty;    // de klasse die je aanmaakt

public class Grabber implements EventListener { // de broker kan handleEvent() oproepen

    private final ObjectProperty<Event> event = new SimpleObjectProperty<>();

    public Grabber() {
		// Register with the EventBroker
        EventBroker.getEventBroker().addEventListener(this);
    }
    // Wordt opgeroepen door de broker, op de thread van de broker
    @Override
    public void handleEvent(Event e){
        // Naar de JavaFX-thread verhuizen, want daar mag de GUI aangepast worden
        Platform.runLater(() -> {
            analyseEvent(e);
            setEvent(e);
        });
    }

	// This method analyses an incoming event and registers its content in an inventory to keep track of the devices 
	// (entitiez) that have been detected in the energy platform.
    private void analyseEvent(Event e) {
        JSONObject obj = new JSONObject(e.getPayload()); // JSON-tekst → object
        String id = (String)obj.get("id"); // waarde van "id" ophalen
        Entity entity = new Entity();
        entity.setId(id);
        Inventory.getInstance().addEntity(entity); // dubbels worden genegeerd
    }

    public Event getEvent() {
        return event.get();          // wat zit er nu in de doos?
    }

    public void setEvent(Event value) {
        event.set(value);            // nieuw event in het doosje → listeners worden verwittigd
    }

    public ObjectProperty<Event> eventProperty() {
        return event;                // de doos zelf, zodat anderen addListener() kunnen doen
    }
}
