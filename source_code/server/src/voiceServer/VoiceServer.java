

package voiceServer;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.Enumeration;
import org.teleal.cling.UpnpService;
import org.teleal.cling.UpnpServiceImpl;
import org.teleal.cling.support.igd.PortMappingListener;
import org.teleal.cling.support.model.PortMapping;
import server.ServerMainForm;

public class VoiceServer {
   private ServerSocket serverSocket;
    private ArrayList<ClientConnection> clients = new ArrayList<>();
    private boolean running = true;

    public VoiceServer(String ipAddress, int port, boolean upnp, server.ServerMainForm parentFrame) throws IOException {
        serverSocket = new ServerSocket(port, 50, java.net.InetAddress.getByName(ipAddress));
    }

    public ServerSocket getServerSocket() {
        return serverSocket;
    }

    public void addToClients(ClientConnection client) {
        clients.add(client);
    }

    public void stop() throws IOException {
        running = false;
        for (ClientConnection client : clients) {
            client.close();
        }
        clients.clear();
        if (serverSocket != null && !serverSocket.isClosed()) {
            serverSocket.close();
        }
    }

    public class ClientConnection extends Thread {
        private Socket socket;
        private ObjectInputStream in;
        private ObjectOutputStream out;

        public ClientConnection(VoiceServer server, Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try {
                out = new ObjectOutputStream(socket.getOutputStream());
                in = new ObjectInputStream(socket.getInputStream());
                while (running) {
                    Object data = in.readObject();
                    if (data instanceof VoiceMessage) {
                        for (ClientConnection other : clients) {
                            if (other != this && other.out != null) {
                                other.out.writeObject(data);
                                other.out.flush();
                            }
                        }
                    }
                }
            } catch (Exception e) {
                // Log error if needed
            } finally {
                close();
            }
        }

        public void close() {
            try {
                if (out != null) out.close();
                if (in != null) in.close();
                if (socket != null && !socket.isClosed()) socket.close();
            } catch (IOException e) {
                // Ignore
            }
            clients.remove(this);
        }
    }
}