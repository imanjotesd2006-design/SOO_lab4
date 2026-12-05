package network;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

// Luistert op een serverpoort naar binnenkomende verbindingen en geeft ze door aan het Network.
public class ConnectionListener extends Thread {

    private final Network network;
    private final ServerSocket serverSocket;

    // Zolang running = true blijft de thread actief
    private volatile boolean running = true;

    // Gooit IOException als de serverpoort niet geopend kan worden (bv. al in gebruik).
    // De thread wordt pas gestart via start().
    public ConnectionListener(Network network, int serverPort) throws IOException {
        super("ConnectionListener-" + serverPort);
        this.network = network;
        this.serverSocket = new ServerSocket(serverPort);
        setDaemon(true);    // houdt de applicatie niet in leven bij afsluiten
    }

    public int getPort() {
        return serverSocket.getLocalPort();
    }

    @Override
    public void run() {
        while (running) {
            Socket clientSocket;
            try {
                clientSocket = serverSocket.accept();
            } catch (IOException e) {
                // accept() faalt normaal enkel wanneer terminate() de serversocket sluit
                running = false;
                break;
            }
            try {
                network.connect(clientSocket);
            } catch (IOException e) {
                // Opzetten van deze ene verbinding mislukt: socket sluiten, blijven luisteren
                try {
                    clientSocket.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    public void terminate() {
        running = false;
        try {
            serverSocket.close();   // deblokkeert accept()
        } catch (IOException ignored) {
        }
    }
}
