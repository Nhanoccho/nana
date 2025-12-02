
package client;

import db.DatabaseConnection;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.HeadlessException;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.Socket;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.event.HyperlinkEvent;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import net.miginfocom.swing.MigLayout;
import videoClient.ClientVideoChatForm;
import voiceClient.ClientVoiceChatBroadCastForm;
import voiceClient.ClientVoiceChatForm;

public class ClientMainForm extends javax.swing.JFrame {
    String username;
    String host;
    int port;
    Socket socket;
    DataOutputStream dos;
    public boolean attachmentOpen = false;
    private boolean isConnected = false;
    private String mydownloadfolder = "D:\\";
    private int halfPanelWidth;
    private String currentReceiver;
    private Map<String, ChatItem> fileChatItems = new HashMap<>();
    private StyledDocument doc;
    private boolean isGroupChat = false;
    private Map<String, List<ChatItem>> chatHistory = new HashMap<>();
    public GroupManager groupManager;
    private JPanel groupSettingsPanel;
    private JTextField groupNameField;
    private JButton addMemberButton;
    private int myUserId;

    public ClientMainForm() {
        initComponents();
        menuButton_11.setIconSimple(new javax.swing.ImageIcon(getClass().getResource("/icons/mesage1.png")));
        menuButton_11.setIconSelected(new javax.swing.ImageIcon(getClass().getResource("/icons/message_selected1.png")));
        menuButton_12.setIconSimple(new javax.swing.ImageIcon(getClass().getResource("/icons/group.png")));
        menuButton_12.setIconSelected(new javax.swing.ImageIcon(getClass().getResource("/icons/group_selected1.png")));
        
        menuButton_11.addActionListener(e -> {
        menuButton_11.setSelected(true);
        menuButton_12.setSelected(false);
        setCurrentReceiver(null); // Chuyển về chế độ không chat riêng
        resetChatArea();
        });
        menuButton_12.addActionListener(e -> {
        menuButton_12.setSelected(true);
        menuButton_11.setSelected(false);
        isGroupChat = true; // Chuyển sang chế độ chat nhóm
        currentReceiver = null; // Không cần receiver khi chat nhóm
        resetChatArea();
        showGroupSettings();
        jTextPaneOnlineList.setVisible(false);
        requestOnlineListFromServer();
    });
        
        jLayeredPaneEmoji.setVisible(false);
        doc = jTextPaneOnlineList.getStyledDocument();
        jTextPaneOnlineList.setContentType("text/html"); // Enable HTML support
        jTextPaneOnlineList.setEditable(false); // Prevent editing
        addHyperlinkListenerToOnlineList();
        groupManager = new GroupManager(this);
        
        try {
        myUserId = DatabaseConnection.getDatabaseConnection().getUserIdByUsername(username);
        startInviteChecker();
    } catch (SQLException e) {
        appendMessage("Error initializing user ID: " + e.getMessage(), "Error");
    }
    }
    
    private void startInviteChecker() {
    new Thread(() -> {
        while (true) {
            try {
                Thread.sleep(5000); // Kiểm tra mỗi 5 giây
                checkForInvites();
            } catch (InterruptedException | SQLException e) {
                appendMessage("Lỗi khi kiểm tra lời mời: " + e.getMessage(), "Lỗi");
            }
        }
    }).start();
}

private void checkForInvites() throws SQLException {
    if (myUserId != 0) {
        try (var conn = DatabaseConnection.getDatabaseConnection().getConnection();
             var stmt = conn.prepareStatement("SELECT group_id FROM invites WHERE user_id = ? AND status = 'pending'")) {
            stmt.setInt(1, myUserId);
            try (var rs = stmt.executeQuery()) {
                while (rs.next()) {
                    int groupId = rs.getInt("group_id");
                    appendMessage("Bạn có lời mời từ nhóm với groupId: " + groupId, "Hệ thống");
                    // Thêm một prompt cho người dùng chấp nhận hoặc từ chối lời mời
                    SwingUtilities.invokeLater(() -> {
                        int choice = JOptionPane.showConfirmDialog(this, "Chấp nhận lời mời từ nhóm " + groupId + "?", "Lời mời", JOptionPane.YES_NO_OPTION);
                        groupManager.processInviteResponse(myUserId, choice == JOptionPane.YES_OPTION);
                    });
                }
            }
        }
    }
}
    
    private void requestOnlineListFromServer() {
    if (isConnected && dos != null) {
        try {
            dos.writeUTF("CMD_GETONLINE"); // Giả định server có lệnh này
            appendMessage("Requesting online list...", "Status");
        } catch (IOException e) {
            appendMessage("Error requesting online list: " + e.getMessage(), "Error");
        }
    }
}
    
    public void setCurrentReceiver(String receiver) {
    this.currentReceiver = receiver;
    System.out.println("[ClientMainForm] Current receiver set to: " + receiver);
}
    private void addHyperlinkListenerToOnlineList() {
}
    
    public void init() {
//        jPanel2.setLayout(new MigLayout("fillx"));
        jPanel2.setLayout(new MigLayout("fillx, wrap", "[grow, fill]", "[]"));
        jPanel2.setOpaque(true); // Đảm bảo jPanel2 có màu nền
        jPanel2.setBackground(new Color(236, 236, 236));
        jScrollPane1.setOpaque(false);
        jScrollPane1.getViewport().setOpaque(false);
    jPanel2.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                updateChatWidths();
            }
        });
        updateChatWidths(); // Cập nhật lần đầu
    }
    
    public void initFrame(String username, String host, int port){
        this.username = username;
        this.host = host;
        this.port = port;
        setTitle("You are logged in as: " + username);
        init();
        loadMyAvatar();
        connect();
    }
    
    public void connect(){
        appendMessage(" Connecting...", "Status");
        try {
            socket = new Socket(host, port);
            dos = new DataOutputStream(socket.getOutputStream());
            /** Send our username **/
            dos.writeUTF("CMD_JOIN " + username);
            appendMessage(" Connected", "Status");
            appendMessage(" Type your message now.!", "Status");
            
            /** Start Client Thread **/
            new Thread(new ClientThread(socket, this)).start();
            jButtonSendMessage.setEnabled(true);
            // were now connected
            isConnected = true;
            
        }
        catch(IOException iOException) {
            isConnected = false;
            JOptionPane.showMessageDialog(this, "Unable to Connect to Server, please try again later.!","Connection Failed",JOptionPane.ERROR_MESSAGE);
            appendMessage("[IOException]: " + iOException.getMessage(), "Error");
        }
    }

    public boolean isConnected(){
        return this.isConnected;
    }
    
      private void loadMyAvatar() {
    try {
        DatabaseConnection dbConn = DatabaseConnection.getDatabaseConnection();
        String avatarPath = dbConn.getAvatarPath(this.username); // Lấy đường dẫn ảnh của người dùng hiện tại
        ImageIcon avatarIcon = (avatarPath != null && !avatarPath.isEmpty()) 
            ? getRoundedAvatarFromFile(avatarPath) 
            : getDefaultRoundedAvatar();
        
        // Đặt kích thước phù hợp cho jLabel6 (ví dụ: 32x32)
        Image img = avatarIcon.getImage().getScaledInstance(32, 32, Image.SCALE_SMOOTH);
        avatarIcon = new ImageIcon(img);
        jLabel6.setIcon(avatarIcon);
        jLabel6.setHorizontalAlignment(SwingConstants.CENTER); // Căn giữa biểu tượng
    } catch (SQLException e) {
        System.err.println("Error retrieving avatar for " + this.username + ": " + e.getMessage());
        jLabel6.setIcon(getDefaultRoundedAvatar()); // Sử dụng ảnh mặc định nếu có lỗi
    }
}
    
    public void appendMessage(String msg, String header){
        ChatItem item = new ChatItem(false, halfPanelWidth, this); // Tin nhắn của người khác, bên trái
        item.setHeader(header);
        item.setText(msg);
        item.setTime(new java.text.SimpleDateFormat("HH:mm").format(new java.util.Date()));
        jPanel2.add(item, "wrap, al left, wmax " + halfPanelWidth + ", hmax 100%");
        
        // Lưu vào lịch sử
        String key = (currentReceiver == null) ? "group" : currentReceiver;
        chatHistory.computeIfAbsent(key, k -> new ArrayList<>()).add(item);
        
        if (msg.startsWith("File: ")) {
        String fileName = msg.substring(6).trim();
        String fileId = header + "_" + fileName + "_" + System.currentTimeMillis();
        fileChatItems.put(fileId, item);
    }
        jPanel2.repaint();
        jPanel2.revalidate();
        SwingUtilities.invokeLater(() -> {
            jScrollPane1.getVerticalScrollBar().setValue(jScrollPane1.getVerticalScrollBar().getMaximum());
        });
    }
    
    public void appendMyMessage(String msg, String header){    
    ChatItem item = new ChatItem(true, halfPanelWidth, this); // Tin nhắn của bạn, bên phải
        item.setHeader(header);
        item.setText(msg);
        item.setTime(new java.text.SimpleDateFormat("HH:mm").format(new java.util.Date()));
//        jPanel2.add(item, "wrap, al right");
        jPanel2.add(item, "wrap, al right, wmax " + halfPanelWidth + ", hmax 100%");
        
        // Lưu vào lịch sử
        String key = (currentReceiver == null) ? "group" : currentReceiver;
        chatHistory.computeIfAbsent(key, k -> new ArrayList<>()).add(item);
        
        if (msg.startsWith("File: ")) {
        String fileName = msg.substring(6).trim();
        String fileId = header + "_" + fileName + "_" + System.currentTimeMillis();
        fileChatItems.put(fileId, item);
    }
        jPanel2.repaint();
        jPanel2.revalidate();
        SwingUtilities.invokeLater(() -> {
            jScrollPane1.getVerticalScrollBar().setValue(jScrollPane1.getVerticalScrollBar().getMaximum());
        });
    }
    
    public void appendImageMessage(File imageFile, String header) {
    ChatItem item = new ChatItem(false, halfPanelWidth, this); // Tin nhắn của người khác, bên trái
    item.setHeader(header);
    item.setImage(imageFile); // Hiển thị ảnh
    item.setTime(new java.text.SimpleDateFormat("HH:mm").format(new java.util.Date()));
    jPanel2.add(item, "wrap, al left, wmax " + halfPanelWidth + ", hmax 100%");

    // Lưu vào lịch sử
    String key = (currentReceiver == null) ? "group" : currentReceiver;
    chatHistory.computeIfAbsent(key, k -> new ArrayList<>()).add(item);

    jPanel2.repaint();
    jPanel2.revalidate();
    SwingUtilities.invokeLater(() -> {
        jScrollPane1.getVerticalScrollBar().setValue(jScrollPane1.getVerticalScrollBar().getMaximum());
    });
}
    
    public void appendMyImageMessage(File imageFile, String header) {
    ChatItem item = new ChatItem(true, halfPanelWidth, this); // Tin nhắn của bạn, bên phải
    item.setHeader(header);
    item.setImage(imageFile); // Gọi phương thức mới trong ChatItem để hiển thị ảnh
    item.setTime(new java.text.SimpleDateFormat("HH:mm").format(new java.util.Date()));
    jPanel2.add(item, "wrap, al right, wmax " + halfPanelWidth + ", hmax 100%");

    // Lưu vào lịch sử
    String key = (currentReceiver == null) ? "group" : currentReceiver;
    chatHistory.computeIfAbsent(key, k -> new ArrayList<>()).add(item);

    jPanel2.repaint();
    jPanel2.revalidate();
    SwingUtilities.invokeLater(() -> {
        jScrollPane1.getVerticalScrollBar().setValue(jScrollPane1.getVerticalScrollBar().getMaximum());
    });
}
    
    // Add method to update progress
public void updateFileProgress(String fileId, int percentage) {
    ChatItem item = fileChatItems.get(fileId);
    if (item != null) {
        item.updateProgress(percentage);
        if (percentage == 100 || percentage == 0) {
            fileChatItems.remove(fileId);
        }
    }
}

public void appendFileMessage(String filename, String sender, boolean isMyMessage) {
    String message = "File: " + filename;
    if (isMyMessage) {
        appendMyMessage(message, sender);
    } else {
        appendMessage(message, sender);
    }
}
    private void updateChatWidths() {
        halfPanelWidth = jPanel2.getWidth() / 2;
        Component[] components = jPanel2.getComponents();
        for (Component comp : components) {
            if (comp instanceof ChatItem) {
                ChatItem chat = (ChatItem) comp;
                chat.setFixedWidth(halfPanelWidth);
            }
        }
        jPanel2.revalidate();
        jPanel2.repaint();
    }

    public void appendOnlineList(Vector list){
         // showOnLineList(list);  // -  Original Method()
        SwingUtilities.invokeLater(() -> sampleOnlineList(list));
    }
    
    public void updateOnlineList(String[] users) {
    try {
        StringBuilder html = new StringBuilder("<html>");
        for (String user : users) {
            html.append("<a href=\"").append(user).append("\">").append(user).append("</a><br>");
        }
        html.append("</html>");
        jTextPaneOnlineList.setText(html.toString());
    } catch (Exception e) {
        System.err.println("[Error] Failed to update online list: " + e.getMessage());
    }
}
    public String[] getOnlineUsers() {
    Vector<String> users = new Vector<>();
    String text = jTextPaneOnlineList.getText();
    if (text != null && !text.isEmpty()) {
        String[] lines = text.split("<br>");
        for (String line : lines) {
            String user = line.replaceAll("<[^>]+>", "").trim();
            if (!user.isEmpty() && !user.equals(username)) {
                users.add(user);
            }
        }
    }
    return users.toArray(new String[0]);
}
    
    private void resetChatArea() {
    jPanel2.removeAll(); // Xóa tất cả các thành phần (tin nhắn) trong jPanel2
    fileChatItems.clear(); // Xóa danh sách file chat
    jPanel2.revalidate();
    jPanel2.repaint();
   
//    // Hiển thị lại lịch sử chat nếu có
    String key = (currentReceiver == null) ? "group" : currentReceiver;
    List<ChatItem> history = chatHistory.get(key);
    if (history != null) {
        for (ChatItem item : history) {
         jPanel2.add(item, item.isMyMessage() ? "wrap, al right, wmax " + halfPanelWidth + ", hmax 100%" : "wrap, al left, wmax " + halfPanelWidth + ", hmax 100%");
     }
}
    jPanel4.removeAll(); // Xóa nội dung cũ trong jPanel4
    if (currentReceiver != null && !currentReceiver.trim().isEmpty()) {
        ImageIcon receiverAvatar = null;
        try {
            DatabaseConnection dbConn = DatabaseConnection.getDatabaseConnection();
            String avatarPath = dbConn.getAvatarPath(currentReceiver);
            if (avatarPath != null && !avatarPath.isEmpty()) {
                receiverAvatar = getRoundedAvatarFromFile(avatarPath);
            } else {
                receiverAvatar = getDefaultRoundedAvatar();
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving avatar for " + currentReceiver + ": " + e.getMessage());
            receiverAvatar = getDefaultRoundedAvatar();
        }

        if (receiverAvatar != null) {
            JLabel avatarLabel = new JLabel(receiverAvatar);
            JLabel nameLabel = new JLabel(currentReceiver);
            nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));

            // Sử dụng layout để hiển thị avatar và tên
            jPanel4.setLayout(new FlowLayout(FlowLayout.LEFT));
            jPanel4.add(avatarLabel);
            jPanel4.add(nameLabel);
        }
    }

        jPanel4.revalidate();
    jPanel4.repaint();

      jPanel2.revalidate();
       jPanel2.repaint();
    }  
    
//    private void sampleOnlineList(Vector list){
//        jTextPaneOnlineList.setEditable(true);
//        jTextPaneOnlineList.removeAll();
//        jTextPaneOnlineList.setText("");
//        Iterator i = list.iterator();
//    while (i.hasNext()) {
//        String username = i.next().toString();
//
//        // Tạo panel cho mỗi người dùng
//        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
//        panel.setBackground(Color.white);
//        panel.setBorder(BorderFactory.createLineBorder(Color.gray, 1)); // Thêm viền để tách biệt
//        
//        ImageIcon avatarIcon = null;
//        try {
//            DatabaseConnection dbConn = DatabaseConnection.getDatabaseConnection();
//            String avatarPath = dbConn.getAvatarPath(username);
//            if (avatarPath != null && !avatarPath.isEmpty()) {
//                avatarIcon = getRoundedAvatarFromFile(avatarPath);
//            } else {
//                avatarIcon = getDefaultRoundedAvatar();
//            }
//        } catch (SQLException e) {
//            System.err.println("Error retrieving avatar for user " + username + ": " + e.getMessage());
//            avatarIcon = getDefaultRoundedAvatar(); // Dùng ảnh mặc định nếu có lỗi
//        }
//        JLabel avatarLabel = new JLabel(avatarIcon);
//        panel.add(avatarLabel);       
//        // Thêm logo trạng thái
////        ImageIcon statusIcon = new ImageIcon(getClass().getResource("/icons/icons8-active-state-24.png"));
////        JLabel statusLabel = new JLabel(statusIcon);
////        panel.add(statusLabel);
//        // Tạo button thay vì label để người dùng có thể nhấn vào
//        JButton userButton = new JButton(username);
//        userButton.setBackground(Color.white);
//        userButton.setBorderPainted(false); // Bỏ viền button để trông tự nhiên hơn
//        userButton.setHorizontalAlignment(SwingConstants.LEFT);
//
//        // Thêm sự kiện khi nhấn vào button
//        userButton.addActionListener(e -> {
//            setCurrentReceiver(username); // Đặt người nhận hiện tại
//            resetChatArea(); // Reset phần chat
//            System.out.println("Selected user: " + username);
//        });
//
//        panel.add(userButton);
//
//        int len = jTextPaneOnlineList.getDocument().getLength();
//        jTextPaneOnlineList.setCaretPosition(len);
//        jTextPaneOnlineList.insertComponent(panel);
//
//        sampleAppend();
//    }
//    jTextPaneOnlineList.setEditable(false);
//    jTextPaneOnlineList.revalidate();
//    jTextPaneOnlineList.repaint();
//}
    
    private void sampleOnlineList(Vector list) {
    jTextPaneOnlineList.setEditable(true);
    jTextPaneOnlineList.setText("");
    Iterator i = list.iterator();
    while (i.hasNext()) {
        String username = i.next().toString();
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBackground(Color.white);
        panel.setBorder(BorderFactory.createLineBorder(Color.gray, 1));

        ImageIcon avatarIcon = null;
        try {
            DatabaseConnection dbConn = DatabaseConnection.getDatabaseConnection();
            String avatarPath = dbConn.getAvatarPath(username);
            avatarIcon = (avatarPath != null && !avatarPath.isEmpty()) 
                ? getRoundedAvatarFromFile(avatarPath) 
                : getDefaultRoundedAvatar();
        } catch (SQLException e) {
            System.err.println("Error retrieving avatar for user " + username + ": " + e.getMessage());
            avatarIcon = getDefaultRoundedAvatar();
        }
        JLabel avatarLabel = new JLabel(avatarIcon);
        panel.add(avatarLabel);

        JButton userButton = new JButton(username);
        userButton.setBackground(Color.white);
        userButton.setBorderPainted(false);
        userButton.setHorizontalAlignment(SwingConstants.LEFT);

        // Điều chỉnh hành động khi nhấn button dựa trên chế độ
        if (isGroupChat) {
            userButton.addActionListener(e -> {
                // Trong chế độ nhóm, có thể hiển thị thông tin thành viên hoặc gửi lời mời
                appendMessage("Selected group member: " + username, "System");
                // Tùy chọn: Gọi groupManager để xử lý (ví dụ: gửi lời mời)
            });
        } else {
            userButton.addActionListener(e -> {
                setCurrentReceiver(username);
                resetChatArea();
                System.out.println("Selected user: " + username);
            });
        }

        panel.add(userButton);
        int len = jTextPaneOnlineList.getDocument().getLength();
        jTextPaneOnlineList.setCaretPosition(len);
        jTextPaneOnlineList.insertComponent(panel);
        sampleAppend();
    }
    jTextPaneOnlineList.setEditable(false);
    jTextPaneOnlineList.revalidate();
    jTextPaneOnlineList.repaint();
}
    
    private ImageIcon getRoundedAvatarFromFile(String path) {
    try {
        File avatarFile = new File(path);
        if (!avatarFile.exists()) {
            System.err.println("Avatar not found: " + path);
            return getDefaultRoundedAvatar(); // fallback nếu ảnh không tồn tại
        }

        BufferedImage rawImg = ImageIO.read(avatarFile);
        Image scaledImg = rawImg.getScaledInstance(32, 32, Image.SCALE_SMOOTH);

        BufferedImage circleImg = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = circleImg.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setClip(new Ellipse2D.Float(0, 0, 32, 32));
        g2.drawImage(scaledImg, 0, 0, null);
        g2.dispose();

        return new ImageIcon(circleImg);
    } catch(IOException e) {
        System.err.println("Error loading avatar from file: " + e.getMessage());
        return getDefaultRoundedAvatar(); // fallback nếu lỗi đọc ảnh
    }
}

private ImageIcon getDefaultRoundedAvatar() {
    try {
        BufferedImage defaultImg = ImageIO.read(getClass().getResource("/icons/avata2.jpg"));
        Image scaledImg = defaultImg.getScaledInstance(32, 32, Image.SCALE_SMOOTH);

        BufferedImage circleImg = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = circleImg.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setClip(new Ellipse2D.Float(0, 0, 32, 32));
        g2.drawImage(scaledImg, 0, 0, null);
        g2.dispose();

        return new ImageIcon(circleImg);
    } catch (IOException e) {
        System.err.println("Error loading default avatar: " + e.getMessage());
        return new ImageIcon(); // fallback rỗng
    }
}


    private void sampleAppend(){
        int len = jTextPaneOnlineList.getDocument().getLength();
        jTextPaneOnlineList.setCaretPosition(len);
        jTextPaneOnlineList.replaceSelection("\n");
    }
    
   private void showGroupSettings() {
    if (groupSettingsPanel == null) {
        groupSettingsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        addMemberButton = new JButton("Thêm");
        addMemberButton.addActionListener(e -> {
            try {
                // Hiển thị dialog chọn: Tạo nhóm mới hoặc tham gia nhóm hiện có
                Object[] options = {"Tạo nhóm mới", "Tham gia nhóm hiện có"};
                int choice = JOptionPane.showOptionDialog(
                    this,
                    "Chọn hành động:",
                    "Quản lý nhóm",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    options,
                    options[0]
                );

                if (choice == 0) { // Tạo nhóm mới
                    String groupName = JOptionPane.showInputDialog(this, "Nhập tên nhóm mới:", "Tạo nhóm", JOptionPane.PLAIN_MESSAGE);
                    if (groupName != null && !groupName.trim().isEmpty()) {
                        groupManager.createGroup(groupName);
                        // Hiển thị dialog chọn nhiều thành viên từ cơ sở dữ liệu
                        List<String> availableUsers = getAvailableUsersFromDatabase();
                        JList<String> userList = new JList<>(availableUsers.toArray(new String[0]));
                        userList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION); // Cho phép chọn nhiều
                        userList.setVisibleRowCount(5); // Số dòng hiển thị
                        JScrollPane scrollPane = new JScrollPane(userList);
                        int result = JOptionPane.showConfirmDialog(
                            this,
                            scrollPane,
                            "Chọn thành viên để thêm vào nhóm (Ctrl để chọn nhiều)",
                            JOptionPane.OK_CANCEL_OPTION,
                            JOptionPane.PLAIN_MESSAGE
                        );
                        if (result == JOptionPane.OK_OPTION) {
                            List<String> selectedUsers = userList.getSelectedValuesList();
                            if (!selectedUsers.isEmpty()) {
                                int creatorId = DatabaseConnection.getDatabaseConnection().getUserIdByUsername(getMyUsername());
                                for (String username : selectedUsers) {
                                    int userId = DatabaseConnection.getDatabaseConnection().getUserIdByUsername(username);
                                    if (userId != -1 && userId != creatorId) { // Không thêm chính mình
                                        groupManager.addMemberToGroup(userId);
                                    }
                                }
                                updateGroupPanel();
                                displayMembersInOnlineList();
                            }
                        }
                    }
                } else if (choice == 1) { // Tham gia nhóm hiện có
                    groupManager.showSelectGroupDialog();
                    updateGroupPanel();
                    displayMembersInOnlineList();
                }
            } catch (SQLException | IOException ex) {
                Logger.getLogger(ClientMainForm.class.getName()).log(Level.SEVERE, null, ex);
            }
        });
        groupSettingsPanel.add(addMemberButton);
    }
    jPanel4.removeAll();
    jPanel4.add(groupSettingsPanel);
    jPanel4.revalidate();
    jPanel4.repaint();
}
   
   private List<String> getAvailableUsersFromDatabase() throws SQLException {
    List<String> users = new ArrayList<>();
    try (var conn = DatabaseConnection.getDatabaseConnection().getConnection();
         var stmt = conn.prepareStatement("SELECT username FROM user")) {
        try (var rs = stmt.executeQuery()) {
            while (rs.next()) {
                users.add(rs.getString("username"));
            }
        }
    }
    return users;
}

private void displayMembersInOnlineList() throws SQLException {
    if (groupManager.getGroupName() != null) {
        List<String> members = groupManager.getMembers();
        StringBuilder html = new StringBuilder("<html>");
        for (String member : members) {
            html.append("<a href=\"").append(member).append("\">").append(member).append("</a><br>");
        }
        html.append("</html>");
        jTextPaneOnlineList.setText(html.toString());
        jTextPaneOnlineList.setVisible(true);
    }
}
    
    public void updateGroupPanel() throws SQLException {
    if (groupManager.getGroupName() != null && !groupManager.getGroupName().isEmpty()) {
        jPanel4.removeAll();
        JPanel groupPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel groupNameLabel = new JLabel("Nhóm: " + groupManager.getGroupName());
        groupNameLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        
        groupPanel.add(groupNameLabel);
        
        List<String> members = groupManager.getMembers();
        if (members != null && !members.isEmpty()) {
            JLabel membersLabel = new JLabel("Thành viên: " + String.join(", ", members));
            groupPanel.add(membersLabel);
        }
        
        jPanel4.add(groupPanel);
        jPanel4.revalidate();
        jPanel4.repaint();
    }
}

    public URL getImageFile(){
        URL url = this.getClass().getResource("/icons/icons8-active-state-24.png");
        return url;
    }
    
    public void setMyTitle(String s){
        setTitle(s);
    }

    public String getMyDownloadFolder(){
        return this.mydownloadfolder;
    }

    public String getMyHost(){
        return this.host;
    }

    public int getMyPort(){
        return this.port;
    }
    
    public String getMyUsername(){
        return this.username;
    }
    
    public void updateAttachment(boolean b){
        this.attachmentOpen = b;
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jTextFieldMessage = new javax.swing.JTextField();
        jPanel3 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jButtonSendMessage = new javax.swing.JButton();
        jLayeredPane1 = new javax.swing.JLayeredPane();
        menuButton_11 = new swing.MenuButton_1();
        menuButton_12 = new swing.MenuButton_1();
        jScrollPane3 = new javax.swing.JScrollPane();
        jTextPaneOnlineList = new javax.swing.JTextPane();
        emojiButton = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jPanel2 = new javax.swing.JPanel();
        jLayeredPaneEmoji = new javax.swing.JLayeredPane();
        jScrollPane2 = new javax.swing.JScrollPane();
        jPanel1 = new javax.swing.JPanel();
        emoji00 = new javax.swing.JLabel();
        emoji01 = new javax.swing.JLabel();
        emoji02 = new javax.swing.JLabel();
        emoji03 = new javax.swing.JLabel();
        emoji04 = new javax.swing.JLabel();
        emoji05 = new javax.swing.JLabel();
        emoji06 = new javax.swing.JLabel();
        emoji08 = new javax.swing.JLabel();
        emoji07 = new javax.swing.JLabel();
        emoji09 = new javax.swing.JLabel();
        emoji10 = new javax.swing.JLabel();
        emoji11 = new javax.swing.JLabel();
        emoji12 = new javax.swing.JLabel();
        emoji13 = new javax.swing.JLabel();
        emoji14 = new javax.swing.JLabel();
        emoji15 = new javax.swing.JLabel();
        emoji16 = new javax.swing.JLabel();
        emoji17 = new javax.swing.JLabel();
        emoji18 = new javax.swing.JLabel();
        emoji19 = new javax.swing.JLabel();
        emoji20 = new javax.swing.JLabel();
        emoji21 = new javax.swing.JLabel();
        emoji22 = new javax.swing.JLabel();
        emoji23 = new javax.swing.JLabel();
        emoji24 = new javax.swing.JLabel();
        emoji25 = new javax.swing.JLabel();
        emoji26 = new javax.swing.JLabel();
        emoji27 = new javax.swing.JLabel();
        emoji28 = new javax.swing.JLabel();
        emoji29 = new javax.swing.JLabel();
        emoji30 = new javax.swing.JLabel();
        emoji31 = new javax.swing.JLabel();
        emoji32 = new javax.swing.JLabel();
        emoji33 = new javax.swing.JLabel();
        emoji34 = new javax.swing.JLabel();
        emoji35 = new javax.swing.JLabel();
        emoji36 = new javax.swing.JLabel();
        emoji37 = new javax.swing.JLabel();
        emoji38 = new javax.swing.JLabel();
        emoji39 = new javax.swing.JLabel();
        emoji40 = new javax.swing.JLabel();
        emoji41 = new javax.swing.JLabel();
        emoji42 = new javax.swing.JLabel();
        emoji43 = new javax.swing.JLabel();
        emoji44 = new javax.swing.JLabel();
        emoji45 = new javax.swing.JLabel();
        emoji46 = new javax.swing.JLabel();
        emoji47 = new javax.swing.JLabel();
        emoji48 = new javax.swing.JLabel();
        emoji49 = new javax.swing.JLabel();
        emoji50 = new javax.swing.JLabel();
        emoji51 = new javax.swing.JLabel();
        emoji52 = new javax.swing.JLabel();
        emoji53 = new javax.swing.JLabel();
        emoji54 = new javax.swing.JLabel();
        emoji55 = new javax.swing.JLabel();
        emoji56 = new javax.swing.JLabel();
        emoji57 = new javax.swing.JLabel();
        emoji58 = new javax.swing.JLabel();
        emoji59 = new javax.swing.JLabel();
        emoji60 = new javax.swing.JLabel();
        emoji61 = new javax.swing.JLabel();
        emoji62 = new javax.swing.JLabel();
        emoji63 = new javax.swing.JLabel();
        emoji64 = new javax.swing.JLabel();
        emoji65 = new javax.swing.JLabel();
        emoji66 = new javax.swing.JLabel();
        emoji67 = new javax.swing.JLabel();
        emoji68 = new javax.swing.JLabel();
        emoji74 = new javax.swing.JLabel();
        emoji79 = new javax.swing.JLabel();
        emoji80 = new javax.swing.JLabel();
        emoji81 = new javax.swing.JLabel();
        emoji82 = new javax.swing.JLabel();
        emoji83 = new javax.swing.JLabel();
        emoji84 = new javax.swing.JLabel();
        emoji85 = new javax.swing.JLabel();
        emoji86 = new javax.swing.JLabel();
        emoji87 = new javax.swing.JLabel();
        emoji88 = new javax.swing.JLabel();
        emoji89 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        setBackground(new java.awt.Color(145, 53, 53));
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent evt) {
                formWindowClosing(evt);
            }
        });
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jTextFieldMessage.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextFieldMessageActionPerformed(evt);
            }
        });
        getContentPane().add(jTextFieldMessage, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 450, 430, 33));

        jLabel5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/icons8-video-message-24.png"))); // NOI18N
        jLabel5.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel5MouseClicked(evt);
            }
        });

        jLabel6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/icons8-administrative-tools-24.png"))); // NOI18N
        jLabel6.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel6MouseClicked(evt);
            }
        });

        jLabel4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/icons8-call-24.png"))); // NOI18N
        jLabel4.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel4MouseClicked(evt);
            }
        });

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 204, Short.MAX_VALUE)
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 295, Short.MAX_VALUE)
                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, 51, Short.MAX_VALUE)
                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        getContentPane().add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 10, 650, 50));

        jButtonSendMessage.setBackground(new java.awt.Color(0, 102, 255));
        jButtonSendMessage.setForeground(new java.awt.Color(255, 255, 255));
        jButtonSendMessage.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/icons8-send-letter-24.png"))); // NOI18N
        jButtonSendMessage.setEnabled(false);
        jButtonSendMessage.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonSendMessageActionPerformed(evt);
            }
        });
        getContentPane().add(jButtonSendMessage, new org.netbeans.lib.awtextra.AbsoluteConstraints(750, 450, 70, -1));

        menuButton_11.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        menuButton_11.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/message_selected1.png"))); // NOI18N

        menuButton_12.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        menuButton_12.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/group.png"))); // NOI18N

        jLayeredPane1.setLayer(menuButton_11, javax.swing.JLayeredPane.DEFAULT_LAYER);
        jLayeredPane1.setLayer(menuButton_12, javax.swing.JLayeredPane.DEFAULT_LAYER);

        javax.swing.GroupLayout jLayeredPane1Layout = new javax.swing.GroupLayout(jLayeredPane1);
        jLayeredPane1.setLayout(jLayeredPane1Layout);
        jLayeredPane1Layout.setHorizontalGroup(
            jLayeredPane1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jLayeredPane1Layout.createSequentialGroup()
                .addComponent(menuButton_11, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(menuButton_12, javax.swing.GroupLayout.PREFERRED_SIZE, 76, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        jLayeredPane1Layout.setVerticalGroup(
            jLayeredPane1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jLayeredPane1Layout.createSequentialGroup()
                .addGroup(jLayeredPane1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(menuButton_12, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(menuButton_11, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 0, Short.MAX_VALUE))
        );

        getContentPane().add(jLayeredPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 170, 60));

        jTextPaneOnlineList.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jTextPaneOnlineList.setForeground(new java.awt.Color(120, 14, 3));
        jTextPaneOnlineList.setAutoscrolls(false);
        jTextPaneOnlineList.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        jScrollPane3.setViewportView(jTextPaneOnlineList);

        getContentPane().add(jScrollPane3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 60, 170, 510));

        emojiButton.setBackground(new java.awt.Color(255, 255, 255));
        emojiButton.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/confused.png"))); // NOI18N
        emojiButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                emojiButtonMouseClicked(evt);
            }
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emojiButtonMousePressed(evt);
            }
        });
        getContentPane().add(emojiButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 450, 30, 30));

        jLabel7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/link.png"))); // NOI18N
        jLabel7.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel7MouseClicked(evt);
            }
        });
        getContentPane().add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(710, 450, 30, 30));

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/image.png"))); // NOI18N
        jLabel1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel1MouseClicked(evt);
            }
        });
        getContentPane().add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(670, 450, -1, 30));

        jScrollPane1.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        jScrollPane1.setToolTipText("");

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 851, Short.MAX_VALUE)
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 492, Short.MAX_VALUE)
        );

        jScrollPane1.setViewportView(jPanel2);

        getContentPane().add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 62, 680, 380));

        jLayeredPaneEmoji.setBackground(new java.awt.Color(255, 255, 255));

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        emoji00.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/0.gif"))); // NOI18N
        emoji00.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji00MousePressed(evt);
            }
        });

        emoji01.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/1.gif"))); // NOI18N
        emoji01.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji01MousePressed(evt);
            }
        });

        emoji02.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/2.gif"))); // NOI18N
        emoji02.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji02MousePressed(evt);
            }
        });

        emoji03.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/3.gif"))); // NOI18N
        emoji03.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji03MousePressed(evt);
            }
        });

        emoji04.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/4.gif"))); // NOI18N
        emoji04.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji04MousePressed(evt);
            }
        });

        emoji05.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/5.gif"))); // NOI18N
        emoji05.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji05MousePressed(evt);
            }
        });

        emoji06.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/6.gif"))); // NOI18N
        emoji06.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji06MousePressed(evt);
            }
        });

        emoji08.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/8.gif"))); // NOI18N
        emoji08.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji08MousePressed(evt);
            }
        });

        emoji07.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/7.gif"))); // NOI18N
        emoji07.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji07MousePressed(evt);
            }
        });

        emoji09.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/9.gif"))); // NOI18N
        emoji09.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji09MousePressed(evt);
            }
        });

        emoji10.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/10.gif"))); // NOI18N
        emoji10.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji10MousePressed(evt);
            }
        });

        emoji11.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/11.gif"))); // NOI18N
        emoji11.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji11MousePressed(evt);
            }
        });

        emoji12.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/12.gif"))); // NOI18N
        emoji12.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji12MousePressed(evt);
            }
        });

        emoji13.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/13.gif"))); // NOI18N
        emoji13.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji13MousePressed(evt);
            }
        });

        emoji14.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/14.gif"))); // NOI18N
        emoji14.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji14MousePressed(evt);
            }
        });

        emoji15.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/15.gif"))); // NOI18N
        emoji15.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji15MousePressed(evt);
            }
        });

        emoji16.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/16.gif"))); // NOI18N
        emoji16.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji16MousePressed(evt);
            }
        });

        emoji17.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/17.gif"))); // NOI18N
        emoji17.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji17MousePressed(evt);
            }
        });

        emoji18.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/18.gif"))); // NOI18N
        emoji18.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji18MousePressed(evt);
            }
        });

        emoji19.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/19.gif"))); // NOI18N
        emoji19.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji19MousePressed(evt);
            }
        });

        emoji20.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/20.gif"))); // NOI18N
        emoji20.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji20MousePressed(evt);
            }
        });

        emoji21.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/21.gif"))); // NOI18N
        emoji21.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji21MousePressed(evt);
            }
        });

        emoji22.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/22.gif"))); // NOI18N
        emoji22.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji22MousePressed(evt);
            }
        });

        emoji23.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/23.gif"))); // NOI18N
        emoji23.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji23MousePressed(evt);
            }
        });

        emoji24.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/24.gif"))); // NOI18N
        emoji24.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji24MousePressed(evt);
            }
        });

        emoji25.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/25.gif"))); // NOI18N
        emoji25.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji25MousePressed(evt);
            }
        });

        emoji26.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/26.gif"))); // NOI18N
        emoji26.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji26MousePressed(evt);
            }
        });

        emoji27.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/27.gif"))); // NOI18N
        emoji27.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji27MousePressed(evt);
            }
        });

        emoji28.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/28.gif"))); // NOI18N
        emoji28.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji28MousePressed(evt);
            }
        });

        emoji29.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/29.gif"))); // NOI18N
        emoji29.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji29MousePressed(evt);
            }
        });

        emoji30.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/30.gif"))); // NOI18N
        emoji30.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji30MousePressed(evt);
            }
        });

        emoji31.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/31.gif"))); // NOI18N
        emoji31.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji31MousePressed(evt);
            }
        });

        emoji32.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/32.gif"))); // NOI18N
        emoji32.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji32MousePressed(evt);
            }
        });

        emoji33.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/33.gif"))); // NOI18N
        emoji33.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji33MousePressed(evt);
            }
        });

        emoji34.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/34.gif"))); // NOI18N
        emoji34.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji34MousePressed(evt);
            }
        });

        emoji35.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/35.gif"))); // NOI18N
        emoji35.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji35MousePressed(evt);
            }
        });

        emoji36.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/36.gif"))); // NOI18N
        emoji36.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji36MousePressed(evt);
            }
        });

        emoji37.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/37.gif"))); // NOI18N
        emoji37.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji37MousePressed(evt);
            }
        });

        emoji38.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/38.gif"))); // NOI18N
        emoji38.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji38MousePressed(evt);
            }
        });

        emoji39.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/39.gif"))); // NOI18N
        emoji39.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji39MousePressed(evt);
            }
        });

        emoji40.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/40.gif"))); // NOI18N
        emoji40.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji40MousePressed(evt);
            }
        });

        emoji41.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/41.gif"))); // NOI18N
        emoji41.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji41MousePressed(evt);
            }
        });

        emoji42.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/42.gif"))); // NOI18N
        emoji42.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji42MousePressed(evt);
            }
        });

        emoji43.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/43.gif"))); // NOI18N
        emoji43.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji43MousePressed(evt);
            }
        });

        emoji44.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/44.gif"))); // NOI18N
        emoji44.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji44MousePressed(evt);
            }
        });

        emoji45.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/45.gif"))); // NOI18N
        emoji45.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji45MousePressed(evt);
            }
        });

        emoji46.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/46.gif"))); // NOI18N
        emoji46.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji46MousePressed(evt);
            }
        });

        emoji47.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/47.gif"))); // NOI18N
        emoji47.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji47MousePressed(evt);
            }
        });

        emoji48.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/48.gif"))); // NOI18N
        emoji48.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji48MousePressed(evt);
            }
        });

        emoji49.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/49.gif"))); // NOI18N
        emoji49.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji49MousePressed(evt);
            }
        });

        emoji50.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/50.gif"))); // NOI18N
        emoji50.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji50MousePressed(evt);
            }
        });

        emoji51.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/51.gif"))); // NOI18N
        emoji51.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji51MousePressed(evt);
            }
        });

        emoji52.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/52.gif"))); // NOI18N
        emoji52.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji52MousePressed(evt);
            }
        });

        emoji53.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/53.gif"))); // NOI18N
        emoji53.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji53MousePressed(evt);
            }
        });

        emoji54.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/54.gif"))); // NOI18N
        emoji54.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji54MousePressed(evt);
            }
        });

        emoji55.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/55.gif"))); // NOI18N
        emoji55.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji55MousePressed(evt);
            }
        });

        emoji56.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/56.gif"))); // NOI18N
        emoji56.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji56MousePressed(evt);
            }
        });

        emoji57.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/57.gif"))); // NOI18N
        emoji57.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji57MousePressed(evt);
            }
        });

        emoji58.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/58.gif"))); // NOI18N
        emoji58.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji58MousePressed(evt);
            }
        });

        emoji59.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/59.gif"))); // NOI18N
        emoji59.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji59MousePressed(evt);
            }
        });

        emoji60.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/60.gif"))); // NOI18N
        emoji60.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji60MousePressed(evt);
            }
        });

        emoji61.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/61.gif"))); // NOI18N
        emoji61.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji61MousePressed(evt);
            }
        });

        emoji62.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/62.gif"))); // NOI18N
        emoji62.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji62MousePressed(evt);
            }
        });

        emoji63.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/63.gif"))); // NOI18N
        emoji63.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji63MousePressed(evt);
            }
        });

        emoji64.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/64.gif"))); // NOI18N
        emoji64.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji64MousePressed(evt);
            }
        });

        emoji65.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/65.gif"))); // NOI18N
        emoji65.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji65MousePressed(evt);
            }
        });

        emoji66.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/66.gif"))); // NOI18N
        emoji66.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji66MousePressed(evt);
            }
        });

        emoji67.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/67.gif"))); // NOI18N
        emoji67.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji67MousePressed(evt);
            }
        });

        emoji68.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/68.gif"))); // NOI18N
        emoji68.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji68MousePressed(evt);
            }
        });

        emoji74.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/74.gif"))); // NOI18N
        emoji74.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji74MousePressed(evt);
            }
        });

        emoji79.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/79.gif"))); // NOI18N
        emoji79.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji79MousePressed(evt);
            }
        });

        emoji80.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/80.gif"))); // NOI18N
        emoji80.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji80MousePressed(evt);
            }
        });

        emoji81.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/81.gif"))); // NOI18N
        emoji81.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji81MousePressed(evt);
            }
        });

        emoji82.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/82.gif"))); // NOI18N
        emoji82.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji82MousePressed(evt);
            }
        });

        emoji83.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/83.gif"))); // NOI18N
        emoji83.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji83MousePressed(evt);
            }
        });

        emoji84.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/84.gif"))); // NOI18N
        emoji84.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji84MousePressed(evt);
            }
        });

        emoji85.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/85.gif"))); // NOI18N
        emoji85.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji85MousePressed(evt);
            }
        });

        emoji86.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/86.gif"))); // NOI18N
        emoji86.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji86MousePressed(evt);
            }
        });

        emoji87.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/87.gif"))); // NOI18N
        emoji87.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji87MousePressed(evt);
            }
        });

        emoji88.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/88.gif"))); // NOI18N
        emoji88.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji88MousePressed(evt);
            }
        });

        emoji89.setIcon(new javax.swing.ImageIcon(getClass().getResource("/emojis/89.gif"))); // NOI18N
        emoji89.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                emoji89MousePressed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(emoji14)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji15)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji16)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji17)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji18)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji19)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji20)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji21)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji24)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji25)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji26)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji27)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji28)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji29)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji30)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji31)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji32))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(emoji88)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji89)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji86)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji87)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji79)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji80)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji81)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji82)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji83)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji84)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji85))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(emoji00)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji01, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji02)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji03)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji04)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji05)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji06)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji07)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji08)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji09)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji10)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji11)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji12)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji13)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji22)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji23)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji33))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(emoji34)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji35)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji36)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji37)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji38)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji39)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji40)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji41)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji42)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji43)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji44)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji45)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji46)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji47)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji48)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji49)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji50))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(emoji51)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji52)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji53)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji54)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji65))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(emoji55)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji56)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji57)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji58)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji59)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji60)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji61)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji62)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji63)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji64)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji66)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji67)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji68)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(emoji74)))
                .addContainerGap(9, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(emoji10)
                    .addComponent(emoji09)
                    .addComponent(emoji04)
                    .addComponent(emoji08)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(emoji05, javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(emoji02)
                            .addComponent(emoji03)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(emoji00)
                                .addComponent(emoji01))))
                    .addComponent(emoji06)
                    .addComponent(emoji07)
                    .addComponent(emoji11)
                    .addComponent(emoji12)
                    .addComponent(emoji13)
                    .addComponent(emoji22)
                    .addComponent(emoji23)
                    .addComponent(emoji33))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(emoji16)
                        .addComponent(emoji14, javax.swing.GroupLayout.Alignment.TRAILING)
                        .addComponent(emoji15, javax.swing.GroupLayout.Alignment.TRAILING))
                    .addComponent(emoji17)
                    .addComponent(emoji18)
                    .addComponent(emoji19)
                    .addComponent(emoji20)
                    .addComponent(emoji21)
                    .addComponent(emoji24)
                    .addComponent(emoji25)
                    .addComponent(emoji27)
                    .addComponent(emoji28)
                    .addComponent(emoji29)
                    .addComponent(emoji26)
                    .addComponent(emoji30)
                    .addComponent(emoji31)
                    .addComponent(emoji32))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(emoji34)
                    .addComponent(emoji35)
                    .addComponent(emoji36)
                    .addComponent(emoji37)
                    .addComponent(emoji38)
                    .addComponent(emoji39)
                    .addComponent(emoji40)
                    .addComponent(emoji41)
                    .addComponent(emoji42)
                    .addComponent(emoji43)
                    .addComponent(emoji44)
                    .addComponent(emoji45)
                    .addComponent(emoji46)
                    .addComponent(emoji47)
                    .addComponent(emoji48)
                    .addComponent(emoji49)
                    .addComponent(emoji50))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(emoji51)
                    .addComponent(emoji52)
                    .addComponent(emoji53)
                    .addComponent(emoji54)
                    .addComponent(emoji65))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(emoji55)
                    .addComponent(emoji56)
                    .addComponent(emoji57)
                    .addComponent(emoji58)
                    .addComponent(emoji59)
                    .addComponent(emoji60)
                    .addComponent(emoji61)
                    .addComponent(emoji62)
                    .addComponent(emoji63)
                    .addComponent(emoji64)
                    .addComponent(emoji66)
                    .addComponent(emoji67)
                    .addComponent(emoji68)
                    .addComponent(emoji74))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(emoji79)
                    .addComponent(emoji80)
                    .addComponent(emoji81)
                    .addComponent(emoji82)
                    .addComponent(emoji83)
                    .addComponent(emoji84)
                    .addComponent(emoji85)
                    .addComponent(emoji86)
                    .addComponent(emoji87)
                    .addComponent(emoji88)
                    .addComponent(emoji89))
                .addContainerGap(216, Short.MAX_VALUE))
        );

        jScrollPane2.setViewportView(jPanel1);

        jLayeredPaneEmoji.setLayer(jScrollPane2, javax.swing.JLayeredPane.DEFAULT_LAYER);

        javax.swing.GroupLayout jLayeredPaneEmojiLayout = new javax.swing.GroupLayout(jLayeredPaneEmoji);
        jLayeredPaneEmoji.setLayout(jLayeredPaneEmojiLayout);
        jLayeredPaneEmojiLayout.setHorizontalGroup(
            jLayeredPaneEmojiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jLayeredPaneEmojiLayout.createSequentialGroup()
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 531, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 12, Short.MAX_VALUE))
        );
        jLayeredPaneEmojiLayout.setVerticalGroup(
            jLayeredPaneEmojiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jLayeredPaneEmojiLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        getContentPane().add(jLayeredPaneEmoji, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 470, -1, -1));

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void jButtonSendMessageActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonSendMessageActionPerformed
        // TODO add your handling code here:
        String message = jTextFieldMessage.getText().trim();
        if (message.isEmpty()) return; // Không gửi tin nhắn rỗng

//    try {
//        if (message.startsWith("/")) {
//            String sendToUser = message.substring(1, message.indexOf(" "));
//            String msgContent = message.substring(message.indexOf(" "));
//            String content = username + " " + sendToUser + " " + msgContent;
//            dos.writeUTF("CMD_CHAT " + content);
//            appendMyMessage(msgContent, username);
//        } else {
//            String content = username + " " + message;
//            dos.writeUTF("CMD_CHATALL " + content);
//            appendMyMessage(message, username);
//        }
//        jTextFieldMessage.setText("");
//    } catch (IOException iOException) {
//    }
       try {
        if (isGroupChat) {
            String content = username + " " + message;
            dos.writeUTF("CMD_CHATALL " + content);
            appendMyMessage(message, username);
        } else {
            if (currentReceiver == null || currentReceiver.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select a recipient from the online list!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String content = username + " " + currentReceiver + " " + message;
            dos.writeUTF("CMD_CHAT " + content);
            appendMyMessage(message, username);
            }
            jTextFieldMessage.setText("");
        } catch (IOException iOException) {
            JOptionPane.showMessageDialog(this, "Error sending message: " + iOException.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_jButtonSendMessageActionPerformed

    private void formWindowClosing(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowClosing
        // TODO add your handling code here:
        int confirm = JOptionPane.showConfirmDialog(this, "Close this Application.?");
        if(confirm == 0){
            try {
                socket.close();
            } catch (IOException iOException) {
                System.out.println(iOException.getMessage());
            }
            this.dispose();
            System.exit(0);
        }
    }//GEN-LAST:event_formWindowClosing

    private void emojiButtonMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emojiButtonMousePressed
        // TODO add your handling code here:
        if(!jLayeredPaneEmoji.isVisible()){
            jLayeredPaneEmoji.setVisible(true);
        } else {
            jLayeredPaneEmoji.setVisible(false);
        }
    }//GEN-LAST:event_emojiButtonMousePressed

    private void emoji00MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji00MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji00] ");
    }//GEN-LAST:event_emoji00MousePressed

    private void emoji01MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji01MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji01] ");        
    }//GEN-LAST:event_emoji01MousePressed

    private void emoji02MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji02MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji02] ");  
    }//GEN-LAST:event_emoji02MousePressed

    private void emoji03MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji03MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji03] ");
    }//GEN-LAST:event_emoji03MousePressed

    private void emoji04MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji04MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji04] ");        
    }//GEN-LAST:event_emoji04MousePressed

    private void emoji05MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji05MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji05] ");
    }//GEN-LAST:event_emoji05MousePressed

    private void emoji06MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji06MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji06] ");
    }//GEN-LAST:event_emoji06MousePressed

    private void emoji07MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji07MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji07] ");        
    }//GEN-LAST:event_emoji07MousePressed

    private void emoji08MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji08MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji08] ");        
    }//GEN-LAST:event_emoji08MousePressed

    private void emoji09MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji09MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji09] ");       
    }//GEN-LAST:event_emoji09MousePressed

    private void emoji10MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji10MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji10] ");
    }//GEN-LAST:event_emoji10MousePressed

    private void emoji11MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji11MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji11] ");
    }//GEN-LAST:event_emoji11MousePressed

    private void emoji12MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji12MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji12] ");
    }//GEN-LAST:event_emoji12MousePressed

    private void emoji13MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji13MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji13] ");
    }//GEN-LAST:event_emoji13MousePressed

    private void emoji14MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji14MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji14] ");
    }//GEN-LAST:event_emoji14MousePressed

    private void emoji15MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji15MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji15] ");
    }//GEN-LAST:event_emoji15MousePressed

    private void emoji16MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji16MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji16] ");
    }//GEN-LAST:event_emoji16MousePressed

    private void emoji17MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji17MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji17] ");
    }//GEN-LAST:event_emoji17MousePressed

    private void emoji18MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji18MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji18] ");
    }//GEN-LAST:event_emoji18MousePressed

    private void emoji19MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji19MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji19] ");
    }//GEN-LAST:event_emoji19MousePressed

    private void emoji20MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji20MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji20] ");
    }//GEN-LAST:event_emoji20MousePressed

    private void emoji21MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji21MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji21] ");
    }//GEN-LAST:event_emoji21MousePressed

    private void emoji22MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji22MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji22] ");
    }//GEN-LAST:event_emoji22MousePressed

    private void emoji23MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji23MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji23] ");
    }//GEN-LAST:event_emoji23MousePressed

    private void emoji24MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji24MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji24] ");
    }//GEN-LAST:event_emoji24MousePressed

    private void emoji25MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji25MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji25] ");
    }//GEN-LAST:event_emoji25MousePressed

    private void emoji26MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji26MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji26] ");
    }//GEN-LAST:event_emoji26MousePressed

    private void emoji27MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji27MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji27] ");
    }//GEN-LAST:event_emoji27MousePressed

    private void emoji28MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji28MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji28] ");
    }//GEN-LAST:event_emoji28MousePressed

    private void emoji29MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji29MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji29] ");
    }//GEN-LAST:event_emoji29MousePressed

    private void emoji30MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji30MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji30] ");
    }//GEN-LAST:event_emoji30MousePressed

    private void emoji31MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji31MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji31] ");
    }//GEN-LAST:event_emoji31MousePressed

    private void emoji32MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji32MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji32] ");
    }//GEN-LAST:event_emoji32MousePressed

    private void emoji33MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji33MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji33] ");
    }//GEN-LAST:event_emoji33MousePressed

    private void emoji34MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji34MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji34] ");
    }//GEN-LAST:event_emoji34MousePressed

    private void emoji35MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji35MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji35] ");
    }//GEN-LAST:event_emoji35MousePressed

    private void emoji36MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji36MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji36] ");
    }//GEN-LAST:event_emoji36MousePressed

    private void emoji37MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji37MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji37] ");
    }//GEN-LAST:event_emoji37MousePressed

    private void emoji38MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji38MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji38] ");
    }//GEN-LAST:event_emoji38MousePressed

    private void emoji39MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji39MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji39] ");
    }//GEN-LAST:event_emoji39MousePressed

    private void emoji40MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji40MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji40] ");
    }//GEN-LAST:event_emoji40MousePressed

    private void emoji41MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji41MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji41] ");
    }//GEN-LAST:event_emoji41MousePressed

    private void emoji42MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji42MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji42] ");
    }//GEN-LAST:event_emoji42MousePressed

    private void emoji43MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji43MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji43] ");
    }//GEN-LAST:event_emoji43MousePressed

    private void emoji44MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji44MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji44] ");
    }//GEN-LAST:event_emoji44MousePressed

    private void emoji45MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji45MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji45] ");
    }//GEN-LAST:event_emoji45MousePressed

    private void emoji46MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji46MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji46] ");
    }//GEN-LAST:event_emoji46MousePressed

    private void emoji47MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji47MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji47] ");
    }//GEN-LAST:event_emoji47MousePressed

    private void emoji48MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji48MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji48] ");
    }//GEN-LAST:event_emoji48MousePressed

    private void emoji49MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji49MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji49] ");
    }//GEN-LAST:event_emoji49MousePressed

    private void emoji50MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji50MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji50] ");
    }//GEN-LAST:event_emoji50MousePressed

    private void emoji51MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji51MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji51] ");
    }//GEN-LAST:event_emoji51MousePressed

    private void emoji52MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji52MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji52] ");
    }//GEN-LAST:event_emoji52MousePressed

    private void emoji53MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji53MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji53] ");
    }//GEN-LAST:event_emoji53MousePressed

    private void emoji54MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji54MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji54] ");
    }//GEN-LAST:event_emoji54MousePressed

    private void emoji55MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji55MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji55] ");
    }//GEN-LAST:event_emoji55MousePressed

    private void emoji56MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji56MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji56] ");
    }//GEN-LAST:event_emoji56MousePressed

    private void emoji57MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji57MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji57] ");
    }//GEN-LAST:event_emoji57MousePressed

    private void emoji58MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji58MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji58] ");
    }//GEN-LAST:event_emoji58MousePressed

    private void emoji59MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji59MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji59] ");
    }//GEN-LAST:event_emoji59MousePressed

    private void emoji60MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji60MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji60] ");
    }//GEN-LAST:event_emoji60MousePressed

    private void emoji61MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji61MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji61] ");        
    }//GEN-LAST:event_emoji61MousePressed

    private void emoji62MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji62MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji62] ");        
    }//GEN-LAST:event_emoji62MousePressed

    private void emoji63MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji63MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji63] ");
    }//GEN-LAST:event_emoji63MousePressed

    private void emoji64MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji64MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji64] ");
    }//GEN-LAST:event_emoji64MousePressed

    private void emoji65MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji65MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji65] ");
    }//GEN-LAST:event_emoji65MousePressed

    private void emoji66MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji66MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji66] ");
    }//GEN-LAST:event_emoji66MousePressed

    private void emoji67MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji67MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji67] ");
    }//GEN-LAST:event_emoji67MousePressed

    private void emoji68MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji68MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji68] ");
    }//GEN-LAST:event_emoji68MousePressed

    private void emoji74MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji74MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji74] ");
    }//GEN-LAST:event_emoji74MousePressed

    private void emoji79MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji79MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji79] ");
    }//GEN-LAST:event_emoji79MousePressed

    private void emoji80MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji80MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji80] ");
    }//GEN-LAST:event_emoji80MousePressed

    private void emoji81MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji81MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji81] ");
    }//GEN-LAST:event_emoji81MousePressed

    private void emoji82MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji82MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji82] ");
    }//GEN-LAST:event_emoji82MousePressed

    private void emoji83MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji83MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji83] ");
    }//GEN-LAST:event_emoji83MousePressed

    private void emoji84MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji84MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji84] ");
    }//GEN-LAST:event_emoji84MousePressed

    private void emoji85MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji85MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji85] ");
    }//GEN-LAST:event_emoji85MousePressed

    private void emoji86MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji86MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji86] ");
    }//GEN-LAST:event_emoji86MousePressed

    private void emoji87MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji87MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji87] ");
    }//GEN-LAST:event_emoji87MousePressed

    private void emoji88MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji88MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji88] ");
    }//GEN-LAST:event_emoji88MousePressed

    private void emoji89MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emoji89MousePressed
        // TODO add your handling code here:
        String messageCurrent = jTextFieldMessage.getText();
        jTextFieldMessage.setText(messageCurrent + " [emoji89] ");
    }//GEN-LAST:event_emoji89MousePressed

    private void jLabel4MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel4MouseClicked
        // TODO add your handling code here:
        java.awt.EventQueue.invokeLater(() -> {
            ClientVoiceChatForm clientVoiceChatForm =  new ClientVoiceChatForm();
            ImageIcon img = new ImageIcon("src/icons/icons8-outgoing-call-100.png");
            clientVoiceChatForm.setIconImage(img.getImage());
            clientVoiceChatForm.setLocationRelativeTo(null);
            clientVoiceChatForm.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
            clientVoiceChatForm.setVisible(true);
        });
        
    }//GEN-LAST:event_jLabel4MouseClicked

    private void jLabel5MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel5MouseClicked
        // TODO add your handling code here:
        java.awt.EventQueue.invokeLater(() -> {
            ClientVideoChatForm clientVideoChatForm =  new ClientVideoChatForm();
            ImageIcon img = new ImageIcon("src/icons/icons8-video-call-96.png");
            clientVideoChatForm.setIconImage(img.getImage());
            clientVideoChatForm.setLocationRelativeTo(null);;
            clientVideoChatForm.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
            clientVideoChatForm.setVisible(true);
        });   
    }//GEN-LAST:event_jLabel5MouseClicked

    private void jTextFieldMessageActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextFieldMessageActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextFieldMessageActionPerformed

    private void emojiButtonMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_emojiButtonMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_emojiButtonMouseClicked

    private void jLabel7MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel7MouseClicked
        // TODO add your handling code here:
         JFileChooser fileChooser = new JFileChooser();
        fileChooser.setCurrentDirectory(new File(System.getProperty("user.home")));
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
        File selectedFile = fileChooser.getSelectedFile();
        sendFile(selectedFile);
        }
    }//GEN-LAST:event_jLabel7MouseClicked

    private void jLabel6MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel6MouseClicked
        // TODO add your handling code here:
        Profile pro = new Profile();
        pro.setVisible(true);
    }//GEN-LAST:event_jLabel6MouseClicked

    private void jLabel1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel1MouseClicked
        // TODO add your handling code here:
        // Mở hộp thoại chọn file ảnh
    JFileChooser fileChooser = new JFileChooser();
    fileChooser.setDialogTitle("Chọn hình ảnh để gửi");
    fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Image Files", "jpg", "png", "gif"));

    int result = fileChooser.showOpenDialog(this);
    if (result == JFileChooser.APPROVE_OPTION) {
        File selectedFile = fileChooser.getSelectedFile();
        try {
            sendFile(selectedFile); // Sử dụng sendFile để gửi ảnh
            appendMyImageMessage(selectedFile, username); // Hiển thị ảnh trong giao diện người gửi
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error sending image: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    }//GEN-LAST:event_jLabel1MouseClicked
    
    private void addMouseListenerToOnlineList() {
    jTextPaneOnlineList.addHyperlinkListener(e -> {
        if (e.getEventType() == HyperlinkEvent.EventType.ACTIVATED) {
            String selectedUser = e.getDescription(); // Get the clicked username
            if (selectedUser != null && !selectedUser.trim().isEmpty()) {
                setCurrentReceiver(selectedUser);
            }
        }
    });
}
    
    private void sendFile(File file) {
    if (!isConnected()) {
        JOptionPane.showMessageDialog(this, "Not connected to server!", "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }
    if (!file.exists() || !file.canRead()) {
        JOptionPane.showMessageDialog(this, "File does not exist or cannot be read!", "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }

    if (isGroupChat) {
        JOptionPane.showMessageDialog(this, "Group file sending is not implemented yet. Please contact the server admin.", "Warning", JOptionPane.WARNING_MESSAGE);
        return;
    } else {
        if (currentReceiver == null || currentReceiver.trim().isEmpty()) {
            String firstUser = getFirstUserFromOnlineList();
            if (firstUser == null || firstUser.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "No recipient available. Please select a user from the online list!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            currentReceiver = firstUser;
        }

        try {
            Socket fileSocket = new Socket(host, port);
            SendingFileThread sendingThread = new SendingFileThread(fileSocket, file.getAbsolutePath(), currentReceiver, username, this);
            new Thread(sendingThread).start();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error initiating file transfer: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            System.err.println("[SendFileError]: " + e.getMessage());
        }
    }
}
    
    private String getFirstUserFromOnlineList() {
    try {
        String text = jTextPaneOnlineList.getText().trim();
        if (text.isEmpty()) return null;
        // Parse HTML to get the first <a> tag's href (username)
        int start = text.indexOf("<a href=\"");
        if (start == -1) return null;
        start += 9; // Move past "<a href=\""
        int end = text.indexOf("\"", start);
        if (end == -1) return null;
        return text.substring(start, end);
    } catch (Exception e) {
        System.err.println("[Error] Failed to parse online list: " + e.getMessage());
    }
    return null;
}
    
    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(ClientMainForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> {
            ClientMainForm clientMainForm = new ClientMainForm();
            ImageIcon img = new ImageIcon("src/icons/icons8-chat-96.png");
            clientMainForm.setIconImage(img.getImage());
            clientMainForm.setLocationRelativeTo(null);
            clientMainForm.setVisible(true);
         //</editor-fold>
        //</editor-fold>
        
       });
    }
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel emoji00;
    private javax.swing.JLabel emoji01;
    private javax.swing.JLabel emoji02;
    private javax.swing.JLabel emoji03;
    private javax.swing.JLabel emoji04;
    private javax.swing.JLabel emoji05;
    private javax.swing.JLabel emoji06;
    private javax.swing.JLabel emoji07;
    private javax.swing.JLabel emoji08;
    private javax.swing.JLabel emoji09;
    private javax.swing.JLabel emoji10;
    private javax.swing.JLabel emoji11;
    private javax.swing.JLabel emoji12;
    private javax.swing.JLabel emoji13;
    private javax.swing.JLabel emoji14;
    private javax.swing.JLabel emoji15;
    private javax.swing.JLabel emoji16;
    private javax.swing.JLabel emoji17;
    private javax.swing.JLabel emoji18;
    private javax.swing.JLabel emoji19;
    private javax.swing.JLabel emoji20;
    private javax.swing.JLabel emoji21;
    private javax.swing.JLabel emoji22;
    private javax.swing.JLabel emoji23;
    private javax.swing.JLabel emoji24;
    private javax.swing.JLabel emoji25;
    private javax.swing.JLabel emoji26;
    private javax.swing.JLabel emoji27;
    private javax.swing.JLabel emoji28;
    private javax.swing.JLabel emoji29;
    private javax.swing.JLabel emoji30;
    private javax.swing.JLabel emoji31;
    private javax.swing.JLabel emoji32;
    private javax.swing.JLabel emoji33;
    private javax.swing.JLabel emoji34;
    private javax.swing.JLabel emoji35;
    private javax.swing.JLabel emoji36;
    private javax.swing.JLabel emoji37;
    private javax.swing.JLabel emoji38;
    private javax.swing.JLabel emoji39;
    private javax.swing.JLabel emoji40;
    private javax.swing.JLabel emoji41;
    private javax.swing.JLabel emoji42;
    private javax.swing.JLabel emoji43;
    private javax.swing.JLabel emoji44;
    private javax.swing.JLabel emoji45;
    private javax.swing.JLabel emoji46;
    private javax.swing.JLabel emoji47;
    private javax.swing.JLabel emoji48;
    private javax.swing.JLabel emoji49;
    private javax.swing.JLabel emoji50;
    private javax.swing.JLabel emoji51;
    private javax.swing.JLabel emoji52;
    private javax.swing.JLabel emoji53;
    private javax.swing.JLabel emoji54;
    private javax.swing.JLabel emoji55;
    private javax.swing.JLabel emoji56;
    private javax.swing.JLabel emoji57;
    private javax.swing.JLabel emoji58;
    private javax.swing.JLabel emoji59;
    private javax.swing.JLabel emoji60;
    private javax.swing.JLabel emoji61;
    private javax.swing.JLabel emoji62;
    private javax.swing.JLabel emoji63;
    private javax.swing.JLabel emoji64;
    private javax.swing.JLabel emoji65;
    private javax.swing.JLabel emoji66;
    private javax.swing.JLabel emoji67;
    private javax.swing.JLabel emoji68;
    private javax.swing.JLabel emoji74;
    private javax.swing.JLabel emoji79;
    private javax.swing.JLabel emoji80;
    private javax.swing.JLabel emoji81;
    private javax.swing.JLabel emoji82;
    private javax.swing.JLabel emoji83;
    private javax.swing.JLabel emoji84;
    private javax.swing.JLabel emoji85;
    private javax.swing.JLabel emoji86;
    private javax.swing.JLabel emoji87;
    private javax.swing.JLabel emoji88;
    private javax.swing.JLabel emoji89;
    private javax.swing.JLabel emojiButton;
    private javax.swing.JButton jButtonSendMessage;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLayeredPane jLayeredPane1;
    private javax.swing.JLayeredPane jLayeredPaneEmoji;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTextField jTextFieldMessage;
    private javax.swing.JTextPane jTextPaneOnlineList;
    private swing.MenuButton_1 menuButton_11;
    private swing.MenuButton_1 menuButton_12;
    // End of variables declaration//GEN-END:variables
}
