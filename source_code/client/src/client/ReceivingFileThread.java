
package client;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.Socket;
import java.text.DecimalFormat;
import java.util.StringTokenizer;
import javax.swing.JOptionPane;
import javax.swing.ProgressMonitorInputStream;
import javax.swing.SwingUtilities;

public class ReceivingFileThread implements Runnable {
    
   protected Socket socket;
    protected DataInputStream dataInputStream;
    protected DataOutputStream dataOutputStream;
    protected ClientMainForm main;
    protected StringTokenizer stringTokenizer;
    private final int BUFFER_SIZE = 100;
    
    public ReceivingFileThread(Socket socket, ClientMainForm mainForm) {
        this.socket = socket;
        this.main = mainForm;
        try {
            dataOutputStream = new DataOutputStream(socket.getOutputStream());
            dataInputStream = new DataInputStream(socket.getInputStream());
        } catch (IOException iOException) {
            System.out.println("[ReceivingFileThread]: " + iOException.getMessage());
        }
    }

    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                String data = dataInputStream.readUTF();
                stringTokenizer = new StringTokenizer(data);
                String CMD = stringTokenizer.nextToken();
                
                switch (CMD) {
                    case "CMD_SENDFILE":
    String consignee = null;
    try {
        String filename = stringTokenizer.nextToken();
        long fileSize = Long.parseLong(stringTokenizer.nextToken());
        consignee = stringTokenizer.nextToken();
        main.setMyTitle("Downloading File...");
        System.out.println("Downloading File...");
        System.out.println("From: " + consignee);
        String path = main.getMyDownloadFolder() + filename;

        File downloadDir = new File(main.getMyDownloadFolder());
        if (!downloadDir.exists()) {
            downloadDir.mkdirs();
        }

        try (FileOutputStream fos = new FileOutputStream(path)) {
            InputStream input = socket.getInputStream();
            ProgressMonitorInputStream pmis = new ProgressMonitorInputStream(main, "Downloading file...", input);
            BufferedInputStream bis = new BufferedInputStream(pmis);
            byte[] buffer = new byte[BUFFER_SIZE];
            long totalBytesRead = 0;
            int count;

            while ((count = bis.read(buffer)) != -1) {
                totalBytesRead += count;
                int percentage = (int) ((totalBytesRead * 100) / fileSize);
                main.setMyTitle("Downloading File " + percentage + "%");
                fos.write(buffer, 0, count);
            }
            fos.flush();
        }

        main.setMyTitle("you are logged in as: " + main.getMyUsername());
        // Thêm file vào dòng chat
        main.appendFileMessage(filename, consignee, false);
        JOptionPane.showMessageDialog(main, "File has been downloaded to \n'" + path + "'", "Success", JOptionPane.INFORMATION_MESSAGE);
        System.out.println("File was saved: " + path);
    } catch (IOException iOException) {
        DataOutputStream eDos = new DataOutputStream(socket.getOutputStream());
        eDos.writeUTF("CMD_SENDFILERESPONSE " + consignee + " Connection was lost, please try again later!");
        System.out.println(iOException.getMessage());
        main.setMyTitle("you are logged in as: " + main.getMyUsername());
        JOptionPane.showMessageDialog(main, "Error downloading file: " + iOException.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    } finally {
        try {
            socket.close();
        } catch (IOException e) {
            System.out.println("[ReceiveFile]: Error closing socket: " + e.getMessage());
        }
    }
    break;
                }
            }
        } catch (IOException iOException) {
            System.out.println("[ReceivingFileThread]: " + iOException.getMessage());
        }
    }
}