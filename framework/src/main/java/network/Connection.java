package network;

import eventbroker.Event;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

// Eén socketverbinding met een andere instantie: versturen en ontvangen van Events.
public class Connection {

    private final Socket socket;
    private final ObjectInputStream input;
    private final ObjectOutputStream output;
    private final Network network;
    private volatile boolean closed = false;

    // Gooit IOException als de streams niet opgezet kunnen worden.
    public Connection(Socket socket, Network network) throws IOException {
        this.socket = socket;
        this.network = network;
        // Eerst de OutputStream aanmaken en flushen: de ObjectInputStream-constructor
        // blokkeert tot de header van de andere kant binnen is (anders deadlock).
        this.output = new ObjectOutputStream(socket.getOutputStream());
        this.output.flush();
        this.input = new ObjectInputStream(socket.getInputStream());
    }

    // Verstuurt een event. Synchronized: meerdere draden kunnen tegelijk versturen.
    public synchronized void send(Event e) {
        if (closed) {
            return;
        }
        try {
            output.writeObject(e);
            output.flush();
            output.reset();     // anders stuurt de stream bij een hergebruikt object enkel een referentie
        } catch (IOException ex) {
            // Andere kant is weg: verbinding opruimen
            close();
        }
    }

    // Start een draad die binnenkomende events doorgeeft aan het Network.
    public void receive() {
        Thread receiver = new Thread(this::receiveLoop, "Connection-" + socket.getRemoteSocketAddress());
        receiver.setDaemon(true);
        receiver.start();
    }

    private void receiveLoop() {
        try {
            while (!closed) {
                Object inp = input.readObject();
                if (inp instanceof Event e) {
                    network.received(e, this);
                }
            }
        } catch (IOException | ClassNotFoundException e) {
            // EOF / socket gesloten: normale beëindiging van de verbinding
        } finally {
            close();
        }
    }

    public void close() {
        synchronized (this) {
            if (closed) {
                return;
            }
            closed = true;
        }
        network.removeConnection(this);
        try {
            socket.close();     // sluit ook de input- en outputstream
        } catch (IOException ignored) {
        }
    }

    public boolean isClosed() {
        return closed;
    }
}
