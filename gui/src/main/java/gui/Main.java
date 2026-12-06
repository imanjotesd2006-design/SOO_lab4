package gui;

import eventbroker.Event;
import eventbroker.EventBroker;
import eventbroker.EventPublisher;
import gui.dashboard.DashboardManager;
import gui.dashboard.DashboardModel;
import gui.dashboard.DashboardPanel;
import gui.grabber.Grabber;
import gui.logger.LogManager;
import gui.simulations.EnergySimulator;
import gui.simulations.SmartMeter;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import network.Network;

import java.io.IOException;

public class Main extends javafx.application.Application {

    private static final int MIN_POORT = 0;
    private static final int MAX_POORT = 65535; // 2^16 - 1

    private TextField poortField;

    @Override
    public void start(Stage primaryStage) {
        // --- LOGIN SCHERM (Opgave 1) ---
        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(25, 25, 25, 25));

        Label poortLabel = new Label("Poortnummer:");      // Login scherm
        TextField poortField = new TextField();
        Button startButton = new Button("Start");

        grid.add(poortLabel, 0, 0);         // Login scherm
        grid.add(poortField, 1, 0);
        grid.add(startButton, 1, 1);

        poortField.setOnAction(e -> startButton.fire()); // Zodat de enter-toets ook werkt

        startButton.setOnAction(e -> {
            try {
                int poort = Integer.parseInt(poortField.getText());
                if (poort < MIN_POORT || poort > MAX_POORT) throw new NumberFormatException();

                // Start het energiebeheer scherm
                startApplication(poort, primaryStage);

            } catch (NumberFormatException ex) {
                // Zeg de gebruiker WAT er mis is
                Alert alert = new Alert(Alert.AlertType.ERROR,
                        "\"" + poortField.getText() + "\" is geen geldig poortnummer.\n"
                        + "Geef een geheel getal tussen " + MIN_POORT + " en " + MAX_POORT + ".");
                alert.showAndWait();
                //bij ongeldige invoer het veld wissen en wachten op nieuwe invoer
                poortField.clear();
            }
        });

        Scene scene = new Scene(grid, 300, 150);
        primaryStage.setTitle("Energiebeheer - Login");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void startApplication(int poort, Stage loginStage) {
        EventBroker.getEventBroker().start();
        Network network;

        try {
            network = new Network(poort);
        } catch (IOException ex) {
            // Broker draait al, maar de app start niet: weer stoppen, anders blijft zijn draad het programma in leven houden.
            EventBroker.getEventBroker().stop();
            Alert alert = new Alert(Alert.AlertType.ERROR, "Poort " + poort + " is al in gebruik!");
            alert.showAndWait();
            return; // Stop met de opstart
        }

        // Initialiseer Managers en andere dingen
        Grabber grabber = new Grabber();
        SmartMeter smartMeter = new SmartMeter();
        // De SmartMeter is het centrum van het systeem: altijd laten lopen, ook als er geen apparaten actief zijn
        smartMeter.start();
        EnergySimulator simulator = new EnergySimulator();
        LogManager logManager = new LogManager(grabber);
        DashboardManager dashboardManager = new DashboardManager(grabber);

        // Menubar maken - voor aparte menu om de simulations op te starten en themes
        MenuBar menuBar = new MenuBar();

        // Menu Simulation - De start/stop knoppen voor de simulaties
        Menu simulationMenu = new Menu("Simulation");
        MenuItem startDemoItem = new MenuItem("Start demo devices");
        startDemoItem.setOnAction(e -> simulator.startSimulation());

        MenuItem stopDemoItem = new MenuItem("Stop demo devices");
        stopDemoItem.setOnAction(e -> simulator.stopSimulation());

        simulationMenu.getItems().addAll(startDemoItem, stopDemoItem);

        // Menu theme - lightmode of darkmode
        Menu themeMenu = new Menu("Theme");
        MenuItem themeItem = new MenuItem("Toggle Light/Dark mode");
        themeMenu.getItems().add(themeItem);

        menuBar.getMenus().addAll(themeMenu, simulationMenu);

        // BorderPane bouwen
        BorderPane root = new BorderPane();
        // Dashboard in het midden
        root.setCenter(dashboardManager.getDashboardPanel().getContent());
        // Log onderaan
        root.setBottom(logManager.getLogPanel().getContent());
        //Menu vanboven
        root.setTop(menuBar);

        // Hoofdwindow opmaak
        Scene mainScene = new Scene(root, 1180, 720);
        Stage mainStage = new Stage();
        mainStage.setTitle("Energy manager — listening on port " + poort);
        mainStage.setScene(mainScene);

        // Beide thema's inladen, maar standaard starten we in lightmode
        String lightTheme = getClass().getResource("/gui/themes/lightmode.css").toExternalForm();
        String darkTheme = getClass().getResource("/gui/themes/darkmode.css").toExternalForm();
        mainScene.getStylesheets().add(lightTheme);

        // Theme Toggle knop
        themeItem.setOnAction(e -> {
            // Kijk welk thema nu actief is en wissel
            if (mainScene.getStylesheets().contains(lightTheme)) {
                mainScene.getStylesheets().remove(lightTheme);
                mainScene.getStylesheets().add(darkTheme);
            } else {
                mainScene.getStylesheets().remove(darkTheme);
                mainScene.getStylesheets().add(lightTheme);
            }
        });

        // Correcte terminatie van alles bij afsluiting
        mainStage.setOnCloseRequest(event -> {
            EventBroker.getEventBroker().stop();
            network.terminate();
            Platform.exit();
            System.exit(0);
        });

        mainStage.show();
        loginStage.close(); // Sluit het inlogscherm
    }

    public static void main(String[] args) {
        launch(args);
    }
}