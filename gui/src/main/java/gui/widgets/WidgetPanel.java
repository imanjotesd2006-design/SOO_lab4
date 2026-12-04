package gui.widgets;

import javafx.fxml.FXMLLoader;
import javafx.scene.layout.Pane;

import java.io.IOException;

/** Basis voor widgets: bewaart de geladen JavaFX-layout die in het dashboard wordt geplaatst. */
public class WidgetPanel {
    // Wordt opgevuld door de appliance panels
    Pane content = null;

    public WidgetPanel createWidgetPanel() {
        return null;
    }

    public Pane getContent() {
        return content;
    }

    // De layout opslaan/setten
    public void setContent(Pane content) {
        this.content = content;
    }
}