package gui.dashboard;

import gui.widgets.WidgetPanel;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;



// Het model van het MVC-patroon
public class DashboardModel {
    // voor de status
    private final StringProperty statusMessage = new SimpleStringProperty("Dashboard ready");

    // Voor de widgets
    private final ObservableList<WidgetPanel> widgets = FXCollections.observableArrayList();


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
}