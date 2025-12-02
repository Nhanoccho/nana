/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import db.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
public class MessageController {
     private final DatabaseConnection dbConnection;

    public MessageController() throws SQLException {
        this.dbConnection = DatabaseConnection.getDatabaseConnection();
    }
    
    public static class Message {
        private int messageId;
        private int senderId;
        private int receiverId;
        private int groupId;
        private String content;
        private String type;
        private String status;
        private java.sql.Timestamp timestamp;
        private byte[] fileContent; // Thêm field fileContent

        public int getMessageId() { return messageId; }
        public void setMessageId(int messageId) { this.messageId = messageId; }

        public int getSenderId() { return senderId; }
        public void setSenderId(int senderId) { this.senderId = senderId; }

        public int getReceiverId() { return receiverId; }
        public void setReceiverId(int receiverId) { this.receiverId = receiverId; }
        
        public int getGroupId() { return groupId; }
        public void setGroupId(int groupId) { this.groupId = groupId; }

        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }

        public byte[] getFileContent() { return fileContent; }
        public void setFileContent(byte[] fileContent) { this.fileContent = fileContent; }
        
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }

        public java.sql.Timestamp getTimestamp() { return timestamp; }
        public void setTimestamp(java.sql.Timestamp timestamp) { this.timestamp = timestamp; }
    }
    
    public int getUserIdByUsername(String username) throws SQLException {
        int userId = -1;
        String query = "SELECT userID FROM user WHERE username = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    userId = rs.getInt("userID");
                }
            }
        }
        return userId;
    }
    
     public String getUsernameById(int userId) throws SQLException {
        String username = null;
        String query = "SELECT username FROM user WHERE userID = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    username = rs.getString("username");
                }
            }
        }
        return username;
    }
     
      public int getGroupIdByName(String groupName) throws SQLException {
        int groupId = -1;
        String query = "SELECT group_id FROM groups WHERE group_name = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, groupName);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    groupId = rs.getInt("group_id");
                }
            }
        }
        return groupId;
    }
    
    public String getGroupNameById(int groupId) throws SQLException {
        String groupName = null;
        String query = "SELECT group_name FROM groups WHERE group_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, groupId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    groupName = rs.getString("group_name");
                }
            }
        }
        return groupName;
    }


    // Lưu tin nhắn, file hoặc hình ảnh vào bảng messages (không có file_content)
    public void saveMessage(int senderId, int receiverId, String content, byte[] fileContent, String type, String status) throws SQLException {
    String sql = fileContent != null 
        ? "INSERT INTO messages (sender_id, receiver_id, content, file_content, type, status) VALUES (?, ?, ?, ?, ?, ?)"
        : "INSERT INTO messages (sender_id, receiver_id, content, type, status) VALUES (?, ?, ?, ?, ?)";
    try (Connection conn = dbConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        conn.setAutoCommit(false);
        pstmt.setInt(1, senderId);
        pstmt.setInt(2, receiverId);
        pstmt.setString(3, content);
        if (fileContent != null) {
            pstmt.setBytes(4, fileContent);
            pstmt.setString(5, type);
            pstmt.setString(6, status);
        } else {
            pstmt.setString(4, type);
            pstmt.setString(5, status);
        }
        pstmt.executeUpdate();
        conn.commit();
    }
}

    // Cập nhật trạng thái tin nhắn/file
   public void updateMessageStatus(int messageId, String status) throws SQLException {
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "UPDATE messages SET status = ? WHERE message_id = ?")) {
            pstmt.setString(1, status);
            pstmt.setInt(2, messageId);
            pstmt.executeUpdate();
        }
    }
   
   // Đánh dấu tất cả các tin nhắn trong hàng đợi là đã đọc đối với người dùng và người gửi
   public void markMessagesAsRead(int receiverId, int senderId) throws SQLException {
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "UPDATE messages SET status = 'read' WHERE receiver_id = ? AND sender_id = ? AND status = 'queued'")) {
            pstmt.setInt(1, receiverId);
            pstmt.setInt(2, senderId);
            pstmt.executeUpdate();
        }
    }
    
    // Get user ID by username
    public int getUserId(String username) throws SQLException {
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement("SELECT userID FROM user WHERE username = ?")) {
            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("userID");
                }
                throw new SQLException("User not found: " + username);
            }
        }
    }
    
    public int addMessage(int senderId, int receiverId, String content, byte[] fileContent, String type, int groupId) throws SQLException {
    String sql;
    // Đặt trạng thái ban đầu là "unread"
    String status = "unread"; // <-- Thêm dòng này

    if (groupId > 0) { // Tin nhắn nhóm
        sql = "INSERT INTO messages (sender_id, group_id, content, file_content, type, status) VALUES (?, ?, ?, ?, ?, ?)";
    } else { // Tin nhắn riêng tư
        sql = "INSERT INTO messages (sender_id, receiver_id, content, file_content, type, status) VALUES (?, ?, ?, ?, ?, ?)";
    }

    try (Connection conn = dbConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
        pstmt.setInt(1, senderId);
        if (groupId > 0) {
            pstmt.setInt(2, groupId);
        } else {
            pstmt.setInt(2, receiverId);
        }
        pstmt.setString(3, content);
        pstmt.setBytes(4, fileContent);
        pstmt.setString(5, type);
        pstmt.setString(6, status); // <-- Sử dụng biến trạng thái
        pstmt.executeUpdate();

        try (ResultSet rs = pstmt.getGeneratedKeys()) {
            if (rs.next()) {
                return rs.getInt(1); // Trả về message_id được tạo
            }
        }
    }
    return -1; // Cho biết thất bại
}

// Thêm một phương thức để cập nhật trạng thái tin nhắn
public void updateMessageStatusToRead(int messageId) throws SQLException {
    String sql = "UPDATE messages SET status = 'read' WHERE message_id = ?";
    try (Connection conn = dbConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setInt(1, messageId);
        pstmt.executeUpdate();
    }
}

    public List<Message> getPrivateMessages(int user1Id, int user2Id) throws SQLException {
        List<Message> messages = new ArrayList<>();
        // Lấy tin nhắn gửi từ user1 đến user2 HOẶC từ user2 đến user1
        String query = "SELECT message_id, sender_id, receiver_id, content, type, status, timestamp, file_content " +
                       "FROM messages " +
                       "WHERE group_id IS NULL AND " + // Đảm bảo đây là tin nhắn riêng tư
                       "((sender_id = ? AND receiver_id = ?) OR (sender_id = ? AND receiver_id = ?)) " +
                       "ORDER BY timestamp ASC";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, user1Id);
            pstmt.setInt(2, user2Id);
            pstmt.setInt(3, user2Id);
            pstmt.setInt(4, user1Id);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Message message = new Message();
                    message.setMessageId(rs.getInt("message_id"));
                    message.setSenderId(rs.getInt("sender_id"));
                    message.setReceiverId(rs.getInt("receiver_id"));
                    message.setContent(rs.getString("content"));
                    message.setType(rs.getString("type"));
                    message.setStatus(rs.getString("status"));
                    message.setTimestamp(rs.getTimestamp("timestamp"));
                    message.setFileContent(rs.getBytes("file_content"));
                    messages.add(message);
                }
            }
        }
        return messages;
    }

// Thêm một phương thức để lấy tin nhắn chưa đọc cho một người dùng cụ thể
public List<Message> getUnreadMessagesForUser(int userId) throws SQLException {
        List<Message> unreadMessages = new ArrayList<>();
        // Lấy tin nhắn riêng tư chưa đọc
        String privateQuery = "SELECT message_id, sender_id, receiver_id, content, type, status, timestamp, file_content " +
                              "FROM messages WHERE receiver_id = ? AND status = 'unread' AND group_id IS NULL ORDER BY timestamp ASC";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(privateQuery)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Message message = new Message();
                    message.setMessageId(rs.getInt("message_id"));
                    message.setSenderId(rs.getInt("sender_id"));
                    message.setReceiverId(rs.getInt("receiver_id"));
                    message.setContent(rs.getString("content"));
                    message.setType(rs.getString("type"));
                    message.setStatus(rs.getString("status"));
                    message.setTimestamp(rs.getTimestamp("timestamp"));
                    message.setFileContent(rs.getBytes("file_content"));
                    unreadMessages.add(message);
                }
            }
        }
        
        // Lấy tin nhắn nhóm chưa đọc (phức tạp hơn một chút vì cần kiểm tra thành viên nhóm)
        // Đây là một cách đơn giản, bạn có thể cần điều chỉnh tùy thuộc vào logic nhóm của bạn
        String groupQuery = "SELECT m.message_id, m.sender_id, m.group_id, m.content, m.type, m.status, m.timestamp, m.file_content " +
                            "FROM messages m " +
                            "JOIN group_members gm ON m.group_id = gm.group_id " +
                            "WHERE gm.user_id = ? AND m.status = 'unread' AND m.group_id IS NOT NULL " +
                            "ORDER BY m.timestamp ASC";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(groupQuery)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Message message = new Message();
                    message.setMessageId(rs.getInt("message_id"));
                    message.setSenderId(rs.getInt("sender_id"));
                    message.setGroupId(rs.getInt("group_id"));
                    message.setContent(rs.getString("content"));
                    message.setType(rs.getString("type"));
                    message.setStatus(rs.getString("status"));
                    message.setTimestamp(rs.getTimestamp("timestamp"));
                    message.setFileContent(rs.getBytes("file_content"));
                    unreadMessages.add(message);
                }
            }
        }
        return unreadMessages;
    }

    
//    public String getUsernameById(int userId) throws SQLException {
//    DatabaseConnection dbConn = DatabaseConnection.getDatabaseConnection();
//    return dbConn.getUsernameById(userId);
//}

    // Lấy lịch sử tin nhắn giữa hai người dùng
    public List<Message> getMessagesBetweenUsers(int userId1, int userId2) throws SQLException {
        List<Message> messages = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "SELECT message_id, sender_id, receiver_id, content, file_content, type, timestamp, status" +
                 "FROM messages" +
                 "WHERE (sender_id = ? AND receiver_id = ?) OR (sender_id = ? AND receiver_id = ?) " +
                 "ORDER BY timestamp ASC")) {
            pstmt.setInt(1, userId1);
            pstmt.setInt(2, userId2);
            pstmt.setInt(3, userId2);
            pstmt.setInt(4, userId1);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Message message = new Message();
                    message.setMessageId(rs.getInt("message_id"));
                    message.setSenderId(rs.getInt("sender_id"));
                    message.setReceiverId(rs.getInt("receiver_id"));
                    message.setContent(rs.getString("content"));
                    message.setFileContent(rs.getBytes("file_content"));
                    message.setType(rs.getString("type"));
                    message.setTimestamp(rs.getTimestamp("timestamp"));
                    message.setStatus(rs.getString("status"));
                    messages.add(message);
                }
            }
        }
        return messages;
    }
    // Lấy danh sách tin nhắn/file đang queued cho một người dùng
    public List<Message> getQueuedMessagesForUser(int receiverId) throws SQLException {
        List<Message> messages = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "SELECT message_id, sender_id, receiver_id, content, file_content, type, timestamp, status " +
                 "FROM messages " +
                 "WHERE receiver_id = ? AND status = 'queued'")) {
            pstmt.setInt(1, receiverId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Message message = new Message();
                    message.setMessageId(rs.getInt("message_id"));
                    message.setSenderId(rs.getInt("sender_id"));
                    message.setReceiverId(rs.getInt("receiver_id"));
                    message.setContent(rs.getString("content"));
                    message.setFileContent(rs.getBytes("file_content"));
                    message.setType(rs.getString("type"));
                    message.setTimestamp(rs.getTimestamp("timestamp"));
                    message.setStatus(rs.getString("status"));
                    messages.add(message);
                }
            }
        }
        return messages;
    }
    
    // Thêm phương thức để đếm tin nhắn chưa đọc theo từng người gửi
public Map<String, Integer> getUnreadMessageCounts(int receiverId) throws SQLException {
    Map<String, Integer> unreadCounts = new HashMap<>();
    List<Message> queuedMessages = getQueuedMessagesForUser(receiverId);
    
    for (Message msg : queuedMessages) {
        String sender = getUsernameById(msg.getSenderId());
        unreadCounts.put(sender, unreadCounts.getOrDefault(sender, 0) + 1);
    }
    
    return unreadCounts;
}
    
    // Tạo nhóm mới
public int createGroup(String groupName) throws SQLException {
    try (Connection conn = dbConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(
             "INSERT INTO groups (group_name) VALUES (?)", PreparedStatement.RETURN_GENERATED_KEYS)) {
        pstmt.setString(1, groupName);
        pstmt.executeUpdate();
        try (ResultSet rs = pstmt.getGeneratedKeys()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
            throw new SQLException("Không thể tạo nhóm");
        }
    }
}

// Thêm thành viên vào nhóm
public void addGroupMember(int groupId, int userId) throws SQLException {
    try (Connection conn = dbConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(
             "INSERT INTO group_members (group_id, user_id) VALUES (?, ?)")) {
        pstmt.setInt(1, groupId);
        pstmt.setInt(2, userId);
        pstmt.executeUpdate();
    }
}

// Lấy tất cả người dùng (để chọn thành viên)
public List<String> getAllUsers() throws SQLException {
    List<String> users = new ArrayList<>();
    try (Connection conn = dbConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement("SELECT username FROM user");
         ResultSet rs = pstmt.executeQuery()) {
        while (rs.next()) {
            users.add(rs.getString("username"));
        }
    }
    return users;
}

// Lưu tin nhắn nhóm
public void saveGroupMessage(int senderId, int groupId, String content, String type, String status) throws SQLException {
    try (Connection conn = dbConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(
             "INSERT INTO messages (sender_id, group_id, content, type, status) VALUES (?, ?, ?, ?, ?)")) {
        pstmt.setInt(1, senderId);
        pstmt.setInt(2, groupId);
        pstmt.setString(3, content);
        pstmt.setString(4, type);
        pstmt.setString(5, status);
        pstmt.executeUpdate();
    }
}

// Lấy tin nhắn nhóm
public List<Message> getGroupMessages(int groupId) throws SQLException {
    List<Message> messages = new ArrayList<>();
    try (Connection conn = dbConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(
             "SELECT message_id, sender_id, group_id, content, file_content, type, status, timestamp " +
             "FROM messages WHERE group_id = ? ORDER BY timestamp ASC")) {
        pstmt.setInt(1, groupId);
        try (ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                Message message = new Message();
                message.setMessageId(rs.getInt("message_id"));
                message.setSenderId(rs.getInt("sender_id"));
                message.setContent(rs.getString("content"));
                message.setFileContent(rs.getBytes("file_content"));
                message.setType(rs.getString("type"));
                message.setStatus(rs.getString("status"));
                message.setTimestamp(rs.getTimestamp("timestamp"));
                messages.add(message);
            }
        }
    }
    return messages;
}

// Lấy thành viên nhóm
public List<String> getGroupMembers(int groupId) throws SQLException {
    List<String> members = new ArrayList<>();
    try (Connection conn = dbConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(
             "SELECT u.username FROM group_members gm JOIN user u ON gm.user_id = u.userID WHERE gm.group_id = ?")) {
        pstmt.setInt(1, groupId);
        try (ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                members.add(rs.getString("username"));
            }
        }
    }
    return members;
} 
}
