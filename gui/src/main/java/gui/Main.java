package gui;

import gui.dashboard.DashboardModel;
import gui.dashboard.DashboardPanel;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class Main extends javafx.application.Application {

    private static final int MIN_POORT = 0;
    private static final int MAX_POORT = 65535; // 2^16 - 1

    private TextField poortField;

    @Override
    public void start(Stage primaryStage) {
        // Opgave 3a test
        DashboardPanel dashboard = new DashboardPanel();
        DashboardModel model = new DashboardModel();
        dashboard.setModel(model);      // Data op de anchorpane zetten als er is
        dashboard.createDashboardPanel();

        Scene scene = new Scene(dashboard.getContent(), 800, 600);
        primaryStage.setScene(scene);
        primaryStage.show();

        // Test om te checken of 3b code werkt:
        // De view past zich aan aan een gewijzigd Model
        dashboard.getModel().setStatusMessage("Widget toegevoegd");
    }

    private void verwerkStart() {
        String invoer = poortField.getText();

        Integer poort = parsePoort(invoer);

        if (poort == null) {
            // Ongeldig: veld wissen en wachten op nieuwe invoer
            poortField.clear();
            return;
        }


        System.out.println("Geldige poort: " + poort);
    }

    /**
     * Geeft het poortnummer terug als het een geldig geheel getal is
     * binnen 0..65535, anders null.
     */
    private Integer parsePoort(String invoer) {
        if (invoer == null || invoer.isBlank()) {
            System.out.println("Geef een poort in");
            return null;
        }
        try {
            int waarde = Integer.parseInt(invoer.trim());
            if (waarde < MIN_POORT || waarde > MAX_POORT) {
                System.out.println("Geef een geldige poort in");
                return null;
            }
            return waarde;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}