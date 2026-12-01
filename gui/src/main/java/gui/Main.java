package gui;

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
        // Grid
        GridPane grid = new GridPane();
//        grid.setAlignment(Pos.CENTER);    // Als je de grid wil centreren, maar ik vind dit minder aantrekkelijk
        grid.setHgap(10);                   // Bepaalt horizontal gap tussen kolommen van de grid
        grid.setVgap(10);                   // Bepaalt vertical gap tussen rijen van de grid
        grid.setPadding(new Insets(25, 25, 25, 25));    // Witruimte tussen de randen

        // Label + tekstveld voor poortnummer
        Label poortLabel = new Label("Poortnummer:");
        poortField = new TextField();                       // Textfield() maakt invoervakje aan
        poortField.setPromptText("0 - 65535");

        // Start-knop
        Button startButton = new Button("Start");

        // Layout: label links, veld rechts, knop eronder
        grid.add(poortLabel, 0, 0);
        grid.add(poortField, 1, 0);
        grid.add(startButton, 1, 1);

        // Startknop-logica
        startButton.setOnAction(event -> verwerkStart());

        Scene scene = new Scene(grid, 350, 150);    // grootte window
        primaryStage.setTitle("Energiebeheer - Login");         // Titel window
        primaryStage.setScene(scene);                           // De geschreven gui/opmaak op een lege window (arg) projecteren
        primaryStage.show();                                    // Toon de window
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