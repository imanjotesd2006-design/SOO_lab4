package gui.widgets;

import gui.simulations.EnergySimulator;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;

import java.io.IOException;

public class WashingMachinePanel extends WidgetPanel {

    @FXML
    private Label statusLabel;

    @FXML
    private ToggleButton aanUitKnop;

    private EnergySimulator simulator;


    @Override
    public WidgetPanel createWidgetPanel() {
        try {
            FXMLLoader loader = new FXMLLoader();
            // 'getClass()' zorgt ervoor dat hij zoekt in de package van de Appliance
            loader.setLocation(getClass().getResource("WashingMachine.fxml"));
            loader.setController(this);
            Pane pane = loader.load();
            setContent(pane);


            // Signaal sturen naar EnergySimulator op buttonpress
            aanUitKnop.setOnAction(e -> {
                if (simulator != null) {
                    simulator.toggleWashingMachine();
                }
            });

        } catch (IOException e) {
            e.printStackTrace();
        }
        return this;
    }
    // Opgave 5 - Om de Aan/Uit knop in de widget te laten werken
    public void setSimulator(EnergySimulator simulator) {
        this.simulator = simulator;
    }

    // Opgave 5
    public void updateData(String state, double power) {
        statusLabel.setText(state); // "Idle" of "Running"
    }
}