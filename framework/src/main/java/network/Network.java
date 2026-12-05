package network;

import eventbroker.Event;
import eventbroker.EventBroker;
import eventbroker.EventListener;
import eventbroker.EventPublisher;

import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

// Koppelt de lokale EventBroker aan andere instanties via sockets (labo 3).
// - Lokale events (via de broker) worden naar alle verbindingen gestuurd.
// - Events die binnenkomen via een verbinding worden lokaal gepubliceerd en
//  doorgestuurd naar alle ANDERE verbindingen. (centrum van een sternetwerk)
// Lussen worden vermeden: de broker stuurt een event nooit terug naar zijn bron (deze Network),
// en een binnenkomend event gaat niet terug naar de verbinding waar het vandaan kwam.
public class Network extends EventPublisher implements EventListener {

    private final Set<Connection> connections = new CopyOnWriteArraySet<>();
    private ConnectionListener listener;

    // Start een Network dat luistert op de gegeven poort.
    // Gooit IOException als de poort niet beschikbaar is zodat de GUI een foutboodschap kan tonen.
    public Network(int serverPort) throws IOException {
        // Eerst de ServerSocket openen: faalt dit, dan wordt er niets geregistreerd.
        this.listener = new ConnectionListener(this, serverPort);
        EventBroker.getEventBroker().addEventListener(this);
        this.listener.start();
    }

    // Network zonder eigen serverpoort: kan enkel zelf verbinden met een andere instantie.
    public Network() {
        EventBroker.getEventBroker().addEventListener(this);
    }

    // Verbind met een andere instantie.
    // Gooit IOException als de verbinding niet opgezet kan worden.
    public Connection connect(InetAddress address, int port) throws IOException {
        return connect(new Socket(address, port));
    }

    // Neemt een socket op als verbinding en begint te ontvangen.
    public Connection connect(Socket socket) throws IOException {
        Connection connection = new Connection(socket, this);
        connections.add(connection);
        connection.receive();
        return connection;
    }

    // De poort waarop geluisterd wordt, of -1 als dit Network geen server is.
    public int getPort() {
        return listener == null ? -1 : listener.getPort();
    }

    public int getConnectionCount() {
        return connections.size();
    }

    // Opgeroepen door een Connection wanneer er een event binnenkomt.
    void received(Event e, Connection source) {
        // Ster: doorsturen naar alle andere verbindingen
        for (Connection c : connections) {
            if (c != source) {
                c.send(e);
            }
        }
        // Lokaal publiceren (de broker stuurt het niet terug naar deze Network)
        publishEvent(e);
    }

    // Opgeroepen door een Connection die gesloten werd.
    void removeConnection(Connection connection) {
        connections.remove(connection);
    }

    // Lokaal event: naar alle verbonden instanties sturen.
    @Override
    public void handleEvent(Event e) {
        for (Connection c : connections) {
            c.send(e);
        }
    }

    // Stopt met luisteren en sluit alle verbindingen netjes af.
    public void terminate() {
        EventBroker.getEventBroker().removeEventListener(this);
        if (listener != null) {
            listener.terminate();
        }
        for (Connection c : connections) {
            c.close();
        }
        connections.clear();
    }
}
