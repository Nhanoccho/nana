
package client;

import java.awt.Color;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.text.DecimalFormat;
import java.util.StringTokenizer;
import java.util.Vector;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class ClientThread implements Runnable {
    
     private static final int BUFFER_SIZE = 8192;
    Socket socket;
    DataInputStream dis;
    DataOutputStream dos;
    ClientMainForm main;
    StringTokenizer st;
    protected DecimalFormat df = new DecimalFormat("##,#00");

    public ClientThread(Socket socket, ClientMainForm main) {
        this.main = main;
        this.socket = socket;
        try {
            dis = new DataInputStream(socket.getInputStream());
        } catch (IOException iOException) {
            main.appendMessage("[IOException]: " + iOException.getMessage(), "Error");
        }
    }

    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                String data = dis.readUTF();
                st = new StringTokenizer(data);
                String CMD = st.nextToken();
                switch (CMD) {
                    case "CMD_MESSAGE":
                        SoundEffect.MessageReceive.play();
                        String frm = st.nextToken();
                        String msg = "";
                        while (st.hasMoreTokens()) {
                            msg = msg + " " + st.nextToken();
                        }
                        main.appendMessage(msg, frm);
                        break;

                    case "CMD_ONLINE":
                        Vector online = new Vector();
                        while (st.hasMoreTokens()) {
                            String list = st.nextToken();
                            if (!list.equalsIgnoreCase(main.username)) {
                                online.add(list);
                            }
                        }
                        main.appendOnlineList(online);
                        break;

                    case "CMD_FILE_XD":
    String sender = st.nextToken();
    String receiver = st.nextToken();
    String fname = st.nextToken();

    if (receiver.equals("ALL") || receiver.equals(main.username)) {
        int confirm = JOptionPane.showConfirmDialog(main,
            "Người gửi: " + sender + "\nTập tin: " + fname + "\nBạn có muốn tải không?",
            "Tải tập tin", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            dos = new DataOutputStream(socket.getOutputStream());
            dos.writeUTF("CMD_SEND_FILE_ACCEPT " + sender + " accepted");
            receiveFile(sender, fname); // Lúc này mới thực hiện nhận file
        } else {
            dos = new DataOutputStream(socket.getOutputStream());
            dos.writeUTF("CMD_SEND_FILE_ERROR " + sender + " Người nhận đã từ chối.");
        }
    }
    break;

                    case "CMD_SENDFILE":
                        String senderName = st.nextToken();
                        String receiverName = st.nextToken();
                        String fileName = st.nextToken();
                        int fileSize = Integer.parseInt(st.nextToken());

                        byte[] fileBytes = new byte[fileSize];
                    dis.readFully(fileBytes);

                    File saveDir = new File(main.getMyDownloadFolder());
                    if (!saveDir.exists()) saveDir.mkdirs();
                    File file = new File(saveDir, fileName);
                    try (FileOutputStream fos = new FileOutputStream(file)) {
                    fos.write(fileBytes);
    }

//                    main.appendMessage("Bạn đã nhận file '" + fileName + "' từ " + senderName, "File");
//                    JOptionPane.showMessageDialog(main, "File lưu tại: " + file.getAbsolutePath(), "Đã nhận file", JOptionPane.INFORMATION_MESSAGE);
                    SwingUtilities.invokeLater(() -> {
        if (isImageFile(fileName)) {
            main.appendImageMessage(file, senderName); // Hiển thị ảnh
        } else {
            main.appendFileMessage(fileName, senderName, false); // Hiển thị file thông thường
        }
    });
    JOptionPane.showMessageDialog(main, "File saved at: " + file.getAbsolutePath(), "File Received", JOptionPane.INFORMATION_MESSAGE);
                break;
                
                case "CMD_INVITE_GROUP":
                        String groupName = st.nextToken();
                        String inviter = st.nextToken();
                        int response = JOptionPane.showConfirmDialog(main, inviter + " đã mời bạn vào nhóm " + groupName + ". Bạn có đồng ý?", "Lời mời tham gia nhóm", JOptionPane.YES_NO_OPTION);
                        boolean accepted = (response == JOptionPane.YES_OPTION);
                        dos.writeUTF("CMD_INVITE_RESPONSE " + groupName + " " + main.getMyUsername() + " " + inviter + " " + accepted);
                        break;

                    default:
                        main.appendMessage("Unknown command: " + CMD, "Error");
                        break;
                }
            }
        } catch (IOException iOException) {
            main.appendMessage(" Server Connection was lost, please try again later.!", "Error");
            System.out.println(iOException.getMessage());
        }
    }

    private void receiveFile(String sender, String fname) throws IOException {
        Socket fileSocket = new Socket(main.getMyHost(), main.getMyPort());
        DataInputStream fileDis = new DataInputStream(fileSocket.getInputStream());
        DataOutputStream fileDos = new DataOutputStream(fileSocket.getOutputStream());

        fileDos.writeUTF("CMD_SHARINGSOCKET " + main.getMyUsername());

        long fileSize = fileDis.readLong();
        byte[] fileBytes = new byte[(int) fileSize];
        fileDis.readFully(fileBytes);

        File saveDir = new File(main.getMyDownloadFolder());
        if (!saveDir.exists()) saveDir.mkdirs();
        File saveFile = new File(saveDir, fname);
        try (FileOutputStream fos = new FileOutputStream(saveFile)) {
            fos.write(fileBytes);
        }

//        main.appendMessage("File received: " + fname + " from " + sender, "System");
//        JOptionPane.showMessageDialog(main, "File saved to: " + saveFile.getAbsolutePath(), "File Received", JOptionPane.INFORMATION_MESSAGE);
//        fileSocket.close();
//    }
    SwingUtilities.invokeLater(() -> {
        if (isImageFile(fname)) {
            main.appendImageMessage(saveFile, sender); // Hiển thị ảnh
        } else {
            main.appendFileMessage(fname, sender, false); // Hiển thị file thông thường
        }
    });
    JOptionPane.showMessageDialog(main, "File saved to: " + saveFile.getAbsolutePath(), "File Received", JOptionPane.INFORMATION_MESSAGE);
    fileSocket.close();
}
    
    private boolean isImageFile(String fileName) {
    String name = fileName.toLowerCase();
    return name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png") || name.endsWith(".gif");
}
}