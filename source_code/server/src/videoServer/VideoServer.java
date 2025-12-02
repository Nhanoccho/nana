/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package videoServer;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Collections;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.JFrame;

public class VideoServer {
    private ServerSocket serverSocket;
    private String ipAddress;
    private int port;
    private JFrame parentFrame;
    private boolean isRunning;
    private List<ClientConnection> clients = Collections.synchronizedList(new java.util.ArrayList<>());

    public VideoServer(String ipAddress, int port, JFrame parentFrame) throws IOException {
        this.ipAddress = ipAddress;
        this.port = port;
        this.parentFrame = parentFrame;
        this.isRunning = false;
        serverSocket = new ServerSocket(port, 50, InetAddress.getByName(ipAddress));
    }

    public ServerSocket getServerSocket() {
        return serverSocket;
    }

    public void start() throws IOException {
        if (!isRunning) {
            isRunning = true;
            new Thread(() -> {
                try {
                    while (isRunning) {
                        Socket clientSocket = serverSocket.accept();
                        ClientConnection client = new ClientConnection(this, clientSocket);
                        client.start();
                        clients.add(client);
                        if (parentFrame instanceof server.ServerMainForm) {
                            server.ServerMainForm mainForm = (server.ServerMainForm) parentFrame;
                            mainForm.appendMessageVideoChatConsole("New video client connected: " + clientSocket.getInetAddress() + ":" + clientSocket.getPort());
                        }
                    }
                } catch (IOException e) {
                    if (isRunning) {
                        if (parentFrame instanceof server.ServerMainForm) {
                            server.ServerMainForm mainForm = (server.ServerMainForm) parentFrame;
                            mainForm.appendMessageVideoChatConsole("[Error]: Failed to accept video client - " + e.getMessage());
                        }
                    }
                }
            }).start();
        }
    }

    public void stop() throws IOException {
        isRunning = false;
        for (ClientConnection client : clients) {
            client.close();
        }
        clients.clear();
        if (serverSocket != null && !serverSocket.isClosed()) {
            try {
                serverSocket.close();
            } catch (IOException e) {
                if (parentFrame instanceof server.ServerMainForm) {
                    server.ServerMainForm mainForm = (server.ServerMainForm) parentFrame;
                    mainForm.appendMessageVideoChatConsole("[Error]: Failed to close server socket - " + e.getMessage());
                }
            }
        }
    }

    public boolean isRunning() {
        return isRunning;
    }

    private class ClientConnection extends Thread {
        private Socket socket;
        private ObjectInputStream in;
        private ObjectOutputStream out;

        public ClientConnection(VideoServer server, Socket socket) {
            this.socket = socket;
        }

        @Override
public void run() {
    try {
        out = new ObjectOutputStream(socket.getOutputStream());
        in = new ObjectInputStream(socket.getInputStream());
        while (!isInterrupted()) {
            Object data = in.readObject();
            if (data instanceof byte[]) {
                byte[] imageData = (byte[]) data;
                synchronized (clients) {
                    for (ClientConnection other : clients) {
                        if (other != this && other.out != null) {
                            try {
                                other.out.writeObject(imageData);
                                other.out.flush();
                            } catch (IOException e) {
                                System.err.println("Failed to send frame to " + other.socket.getInetAddress() + ": " + e.getMessage());
                                other.close(); // Ngắt kết nối client lỗi
                            }
                        }
                    }
                }
            }
        }
    } catch (Exception e) {
        if (parentFrame instanceof server.ServerMainForm) {
            server.ServerMainForm mainForm = (server.ServerMainForm) parentFrame;
            mainForm.appendMessageVideoChatConsole("Video client error: " + e.getMessage());
        }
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