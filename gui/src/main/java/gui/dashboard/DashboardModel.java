package gui.dashboard;

import gui.widgets.WidgetPanel;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.HashMap;
import java.util.Map;


// Het model van het MVC-patroon
public class DashboardModel {
    // voor de status
    private final StringProperty statusMessage = new SimpleStringProperty("Dashboard ready");

    // Voor de widgets
    private final ObservableList<WidgetPanel> widgets = FXCollections.observableArrayList();

    // Laatste status per apparaat (id -> state), om te tellen hoeveel er aan staan
    private final Map<String, String> deviceStates = new HashMap<>();


    public StringProperty statusMessageProperty() {
        return statusMessage;
    }

    public String getStatusMessage() {
        return statusMessage.get();
    }
    public void setStatusMessage(String newMessage) {
        statusMessage.set(newMessage);
    }

    // Lijst van widgets
    public ObservableList<WidgetPanel> getWidgets() {
        return widgets;
    }

    // Laatste status van een apparaat onthouden (put overschrijft de vorige waarde van dat id)
    public void setDeviceState(String id, String state) {
        deviceStates.put(id, state);
    }

    // Aantal apparaten dat aan staat: alles behalve "Off" (simulatie gestopt) en "Idle" (uitgezet)
    public int countActiveDevices() {
        int count = 0;
        for (String state : deviceStates.values()) {
            if (!state.equals("Off") && !state.equals("Idle")) {
                count++;
            }
        }
        return count;
    }
}