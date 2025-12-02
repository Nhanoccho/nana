
package server;

import controller.MessageController;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.sql.SQLException;
import java.util.List;
import java.util.StringTokenizer;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.SwingUtilities;

public class SocketThread implements Runnable{
    
    // Properties
    Socket socket;
    ServerMainForm serverMainForm;
    DataInputStream dataInputStream;
    StringTokenizer stringTokenizer;
    String client, filesharing_username;
    
    // Constant value
    private final int BUFFER_SIZE = 8192;

    public SocketThread(Socket socket, ServerMainForm serverMainForm){
        this.serverMainForm = serverMainForm;
        this.socket = socket;
        
        try {
            dataInputStream = new DataInputStream(socket.getInputStream());
        } catch (IOException iOException) {
            serverMainForm.appendMessage("[SocketThreadIOException]: " + iOException.getMessage());
        }
    }
    private void createConnection(String receiver, String sender, String filename) {
    try {
        serverMainForm.appendMessage("[createConnection]: creating file sharing connection.");
        Socket s = serverMainForm.getClientList(receiver);
        if (s != null) {
            DataOutputStream dosS = new DataOutputStream(s.getOutputStream());
            String format = "CMD_FILE_XD " + sender + " " + receiver + " " + filename;
            dosS.writeUTF(format);
            serverMainForm.appendMessage("[createConnection]: " + format);
        } else {
            DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
            dos.writeUTF("CMD_SENDFILEERROR Client '" + receiver + "' not found.");
        }
    } catch (IOException e) {
        serverMainForm.appendMessage("[createConnection]: " + e.getLocalizedMessage());
    }
}
    
    @Override
    public void run() {
        try {
            while(true){
                /** Get Client Data **/
                String data = dataInputStream.readUTF();
                stringTokenizer = new StringTokenizer(data);
                String CMD = stringTokenizer.nextToken();
                /** Check CMD **/
                switch(CMD){
                    case "CMD_JOIN":
                        /** CMD_JOIN [clientUsername] **/
                        System.out.println(data);
                        String clientUsername = stringTokenizer.nextToken();
                        client = clientUsername;
                        serverMainForm.setClientList(clientUsername);
                        serverMainForm.setSocketList(socket);
                        SwingUtilities.invokeLater(() -> {
                            serverMainForm.appendMessage("[Client]: " + clientUsername + " joins the chatroom!");
                            serverMainForm.appendMessage("[Client]: " + clientUsername + " at " + socket.getInetAddress().toString() + " on port " + socket.getPort());
                        });
                        break;
                        
                        case "CMD_SENDFILE":
                            String filename = stringTokenizer.nextToken();
                            long fileSize = Long.parseLong(stringTokenizer.nextToken());
                            String receiver = stringTokenizer.nextToken();
                            String sender = stringTokenizer.nextToken();

                            serverMainForm.appendMessage("[CMD_SENDFILE]: File '" + filename + "' from " + sender + " to " + receiver);

                            Socket receiverSocket = serverMainForm.getClientList(receiver); // Sử dụng socket chính thay vì file sharing
                            if (receiverSocket != null) {
                                try {
                                    DataOutputStream dos = new DataOutputStream(receiverSocket.getOutputStream());
                                    dos.writeUTF("CMD_SENDFILE " + sender + " " + receiver + " " + filename + " " + fileSize); // Gửi thông tin file

                                    // Đọc và gửi dữ liệu file
                                    InputStream is = socket.getInputStream();
                                    byte[] buffer = new byte[BUFFER_SIZE];
                                    long bytesRead = 0;
                                    while (bytesRead < fileSize) {
                                        int count = is.read(buffer, 0, (int)Math.min(BUFFER_SIZE, fileSize - bytesRead));
                                        if (count == -1) break;
                                        dos.write(buffer, 0, count);
                                        bytesRead += count;
                                    }
                                    dos.flush();

                                    // Lưu file vào cơ sở dữ liệu
                                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                                    is = socket.getInputStream(); // Đọc lại để đảm bảo dữ liệu đầy đủ
                                    bytesRead = 0;
                                    while (bytesRead < fileSize) {
                                        int count = is.read(buffer, 0, (int)Math.min(BUFFER_SIZE, fileSize - bytesRead));
                                        if (count == -1) break;
                                        baos.write(buffer, 0, count);
                                        bytesRead += count;
                                    }
                                    byte[] fileBytes = baos.toByteArray();
                                    MessageController messageController = new MessageController();
                                    messageController.addMessage(
                                        messageController.getUserIdByUsername(sender),
                                        messageController.getUserIdByUsername(receiver),
                                        "File: " + filename,
                                        fileBytes,
                                        "file",
                                        0 // groupId = 0 cho tin nhắn riêng
                                    );

                                    serverMainForm.appendMessage("[CMD_SENDFILE]: File forwarded to " + receiver);
                                    DataOutputStream senderDos = new DataOutputStream(socket.getOutputStream());
                                    senderDos.writeUTF("CMD_SENDFILE_SUCCESS File '" + filename + "' sent to " + receiver);
                                } catch (IOException | SQLException e) {
                                    DataOutputStream senderDos = new DataOutputStream(socket.getOutputStream());
                                    senderDos.writeUTF("CMD_SENDFILEERROR Error forwarding file to " + receiver + ": " + e.getMessage());
                                    serverMainForm.appendMessage("[CMD_SENDFILE]: Error forwarding to " + receiver + ": " + e.getMessage());
                                }
                            } else {
                                DataOutputStream senderDos = new DataOutputStream(socket.getOutputStream());
                                senderDos.writeUTF("CMD_SENDFILEERROR Receiver '" + receiver + "' is not available.");
                                serverMainForm.appendMessage("[CMD_SENDFILE]: Receiver '" + receiver + "' not available.");
                            }
                            break;
                        
                    case "CMD_CHAT":
                        /** CMD_CHAT [from] [sendTo] [message] **/
                        String from = stringTokenizer.nextToken();
                        String sendTo = stringTokenizer.nextToken();
                        String msg = "";
                        while(stringTokenizer.hasMoreTokens()){
                            msg = msg + " " + stringTokenizer.nextToken();
                        }
                        Socket tsoc = serverMainForm.getClientList(sendTo);
                        try {
                            DataOutputStream dataOutputStream = new DataOutputStream(tsoc.getOutputStream());
                            /** CMD_MESSAGE **/
                            String content = from + ": " + msg;
                            dataOutputStream.writeUTF("CMD_MESSAGE " + content);
                            serverMainForm.appendMessage("[Message]: From " + from + " To " + sendTo + " : " + msg);
                        } catch (IOException iOException) {  
                            System.out.println(iOException.getMessage());
                            serverMainForm.appendMessage("[IOException]: Unable to send message to " + sendTo); 
                        }
                        break;
                        
                        case "CMD_GET_GROUP_CHAT":
                            String groupId = stringTokenizer.nextToken();
                            try {
                                MessageController messageController = new MessageController();
                                List<MessageController.Message> messages = messageController.getGroupMessages(Integer.parseInt(groupId));

                                DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
                                for (MessageController.Message msg2 : messages) {
                                    String content = msg2.getContent();
                                    String type = msg2.getType();
                                    from = messageController.getUsernameById(msg2.getSenderId()); 
                                    if (type.equals("file") && msg2.getFileContent() != null) {
                                        dos.writeUTF("CMD_GROUP " + groupId + " File: " + content);
                                        dos.writeUTF("CMD_SENDFILE " + content + " " + msg2.getFileContent() + " " + from);
                                        dos.write(msg2.getFileContent());
                                    } else {
                                        dos.writeUTF("CMD_GROUP_MESSAGE " + groupId + " " + content);
                                    }
                                }
                                serverMainForm.appendMessage("[CMD_GET_GROUP_CHAT]: Sent group history for group " + groupId);
                            } catch (SQLException | IOException e) {
                                serverMainForm.appendMessage("[CMD_GET_GROUP_CHAT]: Error: " + e.getMessage());
                            }
                            break;
                    
                    case "CMD_CHATALL":
                        /** CMD_CHATALL [from] [message] **/
                        String chatall_from = stringTokenizer.nextToken();
                        String chatall_msg = "";
                        while(stringTokenizer.hasMoreTokens()){
                            chatall_msg = chatall_msg + " " + stringTokenizer.nextToken();
                        }
                        String chatall_content = chatall_from + " " + chatall_msg;
                        for(int i = 0; i < serverMainForm.clientList.size(); i++){
                            if(!serverMainForm.clientList.elementAt(i).equals(chatall_from)){
                                try {
                                    Socket tsoc2 = (Socket) serverMainForm.socketList.elementAt(i);
                                    DataOutputStream dataOutputStream2 = new DataOutputStream(tsoc2.getOutputStream());
                                    dataOutputStream2.writeUTF("CMD_MESSAGE " + chatall_content);
                                } catch (IOException iOException) {
                                    serverMainForm.appendMessage("[CMD_CHATALL]: " + iOException.getMessage());
                                }
                            }
                        }
                        serverMainForm.appendMessage("[CMD_CHATALL]: "+ chatall_content);
                        break;
                        
                        case "CMD_GET_CHAT_HISTORY":
                            sender = stringTokenizer.nextToken();
                            receiver = stringTokenizer.nextToken();
                            try {
                                MessageController messageController = new MessageController();
                                int senderId = messageController.getUserIdByUsername(sender);
                                int receiverId = messageController.getUserIdByUsername(receiver);
                                List<MessageController.Message> messages = messageController.getPrivateMessages(senderId, receiverId);

                                DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
                                for (MessageController.Message msg3 : messages) {
                                    String content = msg3.getContent();
                                    String type = msg3.getType();
                                    from = messageController.getUsernameById(msg3.getSenderId()); // Sử dụng getUsernameById
                                    if (type.equals("file") && msg3.getFileContent() != null) {
                                        dos.writeUTF("CMD_CHAT_HISTORY " + from + " " + receiver + " File: " + content);
                                        dos.writeUTF("CMD_SENDFILE " + content + " " + msg3.getFileContent().length + " " + from);
                                        dos.write(msg3.getFileContent());
                                    } else {
                                        dos.writeUTF("CMD_CHAT_MESSAGE " + from + " " + receiver + " " + content);
                                    }
                                }
                                serverMainForm.appendMessage("[CMD_GET_CHAT_HISTORY]: Sent history to " + sender);
                            } catch (SQLException | IOException e) {
                                serverMainForm.appendMessage("[CMD_GET_CHAT_HISTORY]: Error: " + e.getMessage());
                            }
                            break;
                    
                    case "CMD_SHARINGSOCKET":
                        String file_sharing_username = stringTokenizer.nextToken();
                        filesharing_username = file_sharing_username;
                        serverMainForm.setClientFileSharingSocket(file_sharing_username, socket);
                        serverMainForm.appendMessage("CMD_SHARINGSOCKET : Username: " + file_sharing_username);
                        serverMainForm.appendMessage("CMD_SHARINGSOCKET : File sharing is now open");
                        break;
                        
                    // Format:  CMD_SEND_FILE_ACCEPT [receiver] [Message]
                    case "CMD_SEND_FILE_ACCEPT":
                        String aReceiver = stringTokenizer.nextToken();
                        String aMsg = "";
                        while (stringTokenizer.hasMoreTokens()) {
                            aMsg = aMsg + " " + stringTokenizer.nextToken();
                        }
                        Socket aSock = serverMainForm.getClientFileSharingSocket(aReceiver);
                        if (aSock != null) {
                            DataOutputStream aDataOutputStream = new DataOutputStream(aSock.getOutputStream());
                            aDataOutputStream.writeUTF("CMD_SEND_FILE_ACCEPT " + aMsg);
                            serverMainForm.appendMessage("[CMD_SEND_FILE_ACCEPT]: Sent to " + aReceiver);
                        }
                        break;
                        
                        case "CMD_SEND_FILE_ERROR":
                        String eReceiver = stringTokenizer.nextToken();
                        String eMsg = "";
                        while (stringTokenizer.hasMoreTokens()) {
                            eMsg = eMsg + " " + stringTokenizer.nextToken();
                        }
                        Socket eSock = serverMainForm.getClientFileSharingSocket(eReceiver);
                        if (eSock != null) {
                            DataOutputStream eDataOutputStream = new DataOutputStream(eSock.getOutputStream());
                            eDataOutputStream.writeUTF("CMD_SEND_FILE_ERROR " + eMsg);
                            serverMainForm.appendMessage("[CMD_SEND_FILE_ERROR]: Sent to " + eReceiver);
                        }
                        break;
                        
                        case "CMD_INVITE":
                            String groupName = stringTokenizer.nextToken();
                            String inviter = stringTokenizer.nextToken();
                            String invitee = stringTokenizer.nextToken();
                            Socket inviteeSocket = serverMainForm.getClientList(invitee);
                            if (inviteeSocket != null) {
                                try {
                                    DataOutputStream dos = new DataOutputStream(inviteeSocket.getOutputStream());
                                    dos.writeUTF("CMD_INVITE_GROUP " + groupName + " " + inviter);
                                    serverMainForm.appendMessage("[CMD_INVITE]: Sent invite from " + inviter + " to " + invitee + " for group " + groupName);
                                } catch (IOException e) {
                                    serverMainForm.appendMessage("[CMD_INVITE]: Error sending invite to " + invitee + ": " + e.getMessage());
                                }
                            } else {
                                serverMainForm.appendMessage("[CMD_INVITE]: Client " + invitee + " not found.");
                            }
                            break;
                    
                    case "CMD_VOICE_CHAT":
                        break;
                        
                    case "CMD_VIDEO_CHAT":
                        break;
                        
                    default: 
                        serverMainForm.appendMessage("[CMDException]: Unknown Command " + CMD);
                    break;
                }
            }
        } catch (IOException iOException) {
            /*   this is for chatting client, remove if it is exists..   */
            System.out.println(client);
            System.out.println("File Sharing: " + filesharing_username);
            System.out.println(iOException.getMessage());
            serverMainForm.removeFromTheList(client);
            if(filesharing_username != null){
                serverMainForm.removeClientFileSharing(filesharing_username);
            }
            serverMainForm.appendMessage("[SocketThread]: Client connection closed..!");
        }
    }
    
}
