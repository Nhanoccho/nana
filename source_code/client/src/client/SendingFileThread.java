
package client;

import java.io.BufferedInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.text.DecimalFormat;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class SendingFileThread implements Runnable {   
    protected Socket socket;
    private DataOutputStream dos;
    protected ClientMainForm mainForm;
    protected String file;
    protected String receiver;
    protected String sender;
    private final int BUFFER_SIZE = 8192;
    private final String fileId;
    
    public SendingFileThread(Socket socket, String file, String receiver, String sender, ClientMainForm mainForm) {
        this.socket = socket;
        this.file = file;
        this.receiver = receiver;
        this.sender = sender;
        this.mainForm = mainForm;
        this.fileId = sender + "_" + new File(file).getName() + "_" + System.currentTimeMillis();
    }

    @Override
    public void run() {
        try {
            dos = new DataOutputStream(socket.getOutputStream());
            File fileToSend = new File(file);
            long fileSize = fileToSend.length();
            String clean_filename = fileToSend.getName();
            dos.writeUTF("CMD_SENDFILE "
                    + clean_filename.replace(" ", "_")
                    + " " + fileSize
                    + " " + receiver
                    + " " + sender);

            mainForm.appendFileMessage(clean_filename, sender, true);

            InputStream input = new FileInputStream(fileToSend);
            try (OutputStream output = socket.getOutputStream()) {
                BufferedInputStream bis = new BufferedInputStream(input);
                byte[] buffer = new byte[BUFFER_SIZE];
                long totalBytesSent = 0;
                int count;

                while ((count = bis.read(buffer)) > 0) {
                    totalBytesSent += count;
                    int percentage = (int) ((totalBytesSent * 100) / fileSize);
                    mainForm.updateFileProgress(fileId, percentage);
                    output.write(buffer, 0, count);
                }
                mainForm.updateFileProgress(fileId, 100);
                JOptionPane.showMessageDialog(mainForm, "File successfully sent!", "Success", JOptionPane.INFORMATION_MESSAGE);
                output.flush();
            }
        } catch (IOException iOException) {
            mainForm.updateFileProgress(fileId, 0);
            JOptionPane.showMessageDialog(mainForm, "Error sending file: " + iOException.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            try {
                socket.close();
            } catch (IOException e) {
                System.out.println("[SendFile]: Error closing socket: " + e.getMessage());
            }
        }
    }
}