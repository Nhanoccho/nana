

package videoClient;

import com.github.sarxos.webcam.Webcam;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

public class VideoClient extends Thread {
    private Socket socket;
    private Webcam webcam;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private String ipAddress;
    private int port;
    private JPanel friendWebCam;
    private volatile boolean running = true;

    public VideoClient(String ipAddress, int port, Webcam webcam, JPanel friendWebCam) {
        this.ipAddress = ipAddress;
        this.port = port;
        this.webcam = webcam;
        this.friendWebCam = friendWebCam;
        System.out.println("VideoClient initialized with IP: " + ipAddress + ", Port: " + port);
    }

    @Override
    public void run() {
        try {
            System.out.println("Attempting to connect to " + ipAddress + ":" + port);
            socket = new Socket(ipAddress, port);
            System.out.println("Socket connected to " + socket.getInetAddress() + ":" + socket.getPort());
            out = new ObjectOutputStream(socket.getOutputStream());
            in = new ObjectInputStream(socket.getInputStream());
            System.out.println("Streams initialized successfully");

            // Thread gửi video
            new Thread(() -> {
                try {
                    while (running && webcam.isOpen()) {
                        BufferedImage image = webcam.getImage();
                        if (image != null) {
                            ByteArrayOutputStream baos = new ByteArrayOutputStream();
                            ImageIO.write(image, "jpg", baos);
                            byte[] imageData = baos.toByteArray();
                            out.writeObject(imageData);
                            out.flush();
                        }
                        Thread.sleep(33); // ~30 FPS
                    }
                } catch (Exception e) {
                    System.err.println("Video send error: " + e.toString());
                } finally {
                    closeOutput();
                }
            }).start();

            // Thread nhận video
            new Thread(() -> {
    JLabel videoLabel = new JLabel();
    friendWebCam.setLayout(new java.awt.BorderLayout());
    friendWebCam.add(videoLabel, java.awt.BorderLayout.CENTER);
    friendWebCam.revalidate();
    friendWebCam.repaint();

    while (running) {
        try {
            Object obj = in.readObject();
            if (obj instanceof byte[]) {
                byte[] imageData = (byte[]) obj;
                BufferedImage image = ImageIO.read(new ByteArrayInputStream(imageData));
                if (image != null) {
                    java.awt.EventQueue.invokeLater(() -> {
                        videoLabel.setIcon(new ImageIcon(image));
                        friendWebCam.revalidate();
                        friendWebCam.repaint();
                    });
                } else {
                    System.err.println("Received null image data");
                }
            }
        } catch (java.io.EOFException e) {
            System.err.println("End of stream reached: " + e.getMessage());
            break;
        } catch (java.net.SocketException e) {
            System.err.println("Socket error: " + e.getMessage());
            break;
        } catch (Exception e) {
            System.err.println("Video receive error: " + e.toString() + " - Details: " + e.getMessage());
            if (running) {
                System.err.println("Error details: " + e.getStackTrace());
            }
            break;
        }
    }
}).start();

        } catch (Exception e) {
            System.err.println("Video client error: " + e.toString()); // Log stack trace
            if (running) {
                JOptionPane.showMessageDialog(null, "Video client error: " + (e.getMessage() != null ? e.getMessage() : e.toString()), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void closeOutput() {
        try {
            if (out != null) out.close();
        } catch (IOException e) {
            // Ignore
        }
    }

    public void close() {
        running = false;
        try {
            if (in != null) in.close();
            if (socket != null && !socket.isClosed()) socket.close();
            if (webcam != null) webcam.close();
        } catch (IOException e) {
            // Ignore
        }
        interrupt();
    }
}