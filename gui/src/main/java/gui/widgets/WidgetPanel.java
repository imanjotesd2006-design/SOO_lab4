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

    // laadt de fxml's van de appliances (subklassen) in
    protected void loadFxml(String bestandsnaam) {
        try {
            FXMLLoader loader = new FXMLLoader();
            // 'getClass()' zorgt ervoor dat hij zoekt in de package van de Appliance
            loader.setLocation(getClass().getResource(bestandsnaam));
            Pane pane = loader.load();
            setContent(pane);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}