/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package client;
import db.DatabaseConnection;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class GroupManager {
    private int groupId;
    private List<Integer> memberIds;
    private ClientMainForm client;
    private DatabaseConnection dbConnection;

    public GroupManager(ClientMainForm client) {
        this.client = client;
        this.memberIds = new ArrayList<>();
        try {
            this.dbConnection = DatabaseConnection.getDatabaseConnection();
        } catch (SQLException e) {
            client.appendMessage("Lỗi khởi tạo kết nối cơ sở dữ liệu: " + e.getMessage(), "Lỗi");
        }
    }

    public void loadMembersFromDatabase() {
        if (dbConnection != null && groupId != 0) {
            try (var stmt = dbConnection.getConnection().prepareStatement("SELECT user_id FROM group_members WHERE group_id = ?")) {
                stmt.setInt(1, groupId);
                try (var rs = stmt.executeQuery()) {
                    memberIds.clear();
                    while (rs.next()) {
                        memberIds.add(rs.getInt("user_id"));
                    }
                    List<String> usernames = new ArrayList<>();
                    for (int userId : memberIds) {
                        String username = dbConnection.getUsernameById(userId);
                        if (username != null) usernames.add(username);
                    }
                    client.updateGroupPanel();
                }
            } catch (SQLException e) {
                client.appendMessage("Lỗi lấy thành viên từ cơ sở dữ liệu: " + e.getMessage(), "Lỗi");
            }
        }
    }

    public void createGroup(String groupName) {
        if (groupName == null) {
            groupName = JOptionPane.showInputDialog(client, "Enter group name:", "Create new group", JOptionPane.PLAIN_MESSAGE);
        }
        if (groupName != null && !groupName.trim().isEmpty()) {
            try {
                int userId = dbConnection.getUserIdByUsername(client.getMyUsername());
                if (userId != -1) {
                    try (var stmt = dbConnection.getConnection().prepareStatement("INSERT INTO groups (group_name) VALUES (?)", PreparedStatement.RETURN_GENERATED_KEYS)) {
                        stmt.setString(1, groupName.trim());
                        int rowsAffected = stmt.executeUpdate();
                        if (rowsAffected > 0) {
                            try (var rs = stmt.getGeneratedKeys()) {
                                if (rs.next()) {
                                    groupId = rs.getInt(1);
                                    System.out.println("Created groupId: " + groupId);
                                    addMemberToGroup(userId);
                                    client.appendMessage(groupName + " has been created.", "System");
                                    loadMembersFromDatabase();
                                } else {
                                    client.appendMessage("Không thể lấy groupId sau khi tạo nhóm.", "Lỗi");
                                }
                            }
                        }
                    }
                } else {
                    client.appendMessage("Không tìm thấy userID cho " + client.getMyUsername(), "Lỗi");
                }
            } catch (SQLException e) {
                client.appendMessage("Lỗi tạo nhóm: " + e.getMessage(), "Lỗi");
                e.printStackTrace();
            }
        } else {
            client.appendMessage("Tên nhóm không hợp lệ, vui lòng thử lại.", "Lỗi");
        }
    }

    public void addMemberToGroup(int userId) {
    if (dbConnection == null || groupId == 0) {
        client.appendMessage("Không thể thêm thành viên: Nhóm hoặc kết nối không hợp lệ.", "Lỗi");
        return;
    }
    if (memberIds.contains(userId)) {
        client.appendMessage("Thành viên đã tồn tại trong nhóm.", "Thông báo");
        return;
    }
    try (Connection conn = dbConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement("INSERT INTO group_members (group_id, user_id) VALUES (?, ?)")) {
        stmt.setInt(1, groupId);
        stmt.setInt(2, userId);
        int rowsAffected = stmt.executeUpdate();
        if (rowsAffected > 0) {
            memberIds.add(userId);
            client.appendMessage("Đã thêm thành viên vào nhóm " + getGroupName() + ".", "Hệ thống");
            loadMembersFromDatabase(); // Cập nhật danh sách thành viên
        } else {
            client.appendMessage("Thêm thành viên thất bại, không có thay đổi trong cơ sở dữ liệu.", "Lỗi");
        }
    } catch (SQLException e) {
        client.appendMessage("Lỗi thêm thành viên vào nhóm: " + e.getMessage(), "Lỗi");
    }
}
    
    public void showSelectGroupDialog() throws SQLException, IOException {
        List<String> groupNames = loadGroupNamesFromDatabase();
        if (groupNames.isEmpty()) {
            client.appendMessage("Không có nhóm nào để tham gia.", "Lỗi");
            return;
        }
        String selectedGroupName = (String) JOptionPane.showInputDialog(
            client,
            "Chọn nhóm để tham gia:",
            "Tham gia nhóm",
            JOptionPane.PLAIN_MESSAGE,
            null,
            groupNames.toArray(),
            groupNames.get(0)
        );
        if (selectedGroupName != null) {
            int selectedGroupId = getGroupIdByName(selectedGroupName);
            if (selectedGroupId != -1) {
                joinGroup(selectedGroupId);
            }
        }
    }

    private List<String> loadGroupNamesFromDatabase() throws SQLException {
        List<String> groupNames = new ArrayList<>();
        try (var conn = dbConnection.getConnection();
             var stmt = conn.prepareStatement("SELECT group_name FROM groups")) {
            try (var rs = stmt.executeQuery()) {
                while (rs.next()) {
                    groupNames.add(rs.getString("group_name"));
                }
            }
        }
        return groupNames;
    }

    private int getGroupIdByName(String groupName) throws SQLException {
        try (var conn = dbConnection.getConnection();
             var stmt = conn.prepareStatement("SELECT group_id FROM groups WHERE group_name = ?")) {
            stmt.setString(1, groupName);
            try (var rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("group_id");
                }
            }
        }
        return -1;
    }

    private void joinGroup(int groupId) throws SQLException, IOException {
        this.groupId = groupId;
        int userId = dbConnection.getUserIdByUsername(client.getMyUsername());
        if (userId != -1 && !memberIds.contains(userId)) {
            addMemberToGroup(userId);
            client.appendMessage("Bạn đã tham gia nhóm " + getGroupName() + ".", "Hệ thống");
            loadMembersFromDatabase();
            // Gửi lệnh đến server để cập nhật nhóm
            if (client.isConnected() && client.dos != null) {
                client.dos.writeUTF("CMD_JOIN_GROUP " + getGroupName() + " " + client.getMyUsername());
            }
        } else {
            client.appendMessage("Bạn đã ở trong nhóm hoặc lỗi xảy ra.", "Lỗi");
        }
    }

    public void processInviteResponse(int userId, boolean accepted) {
        // Không cần nữa vì không dùng lời mời, có thể xóa hoặc giữ để tương lai
    }

    public List<String> getMembers() throws SQLException {
        List<String> usernames = new ArrayList<>();
        for (int userId : memberIds) {
            String username = dbConnection.getUsernameById(userId);
            if (username != null) usernames.add(username);
        }
        return usernames;
    }

    public String getGroupName() {
        if (groupId != 0 && dbConnection != null) {
            try (var stmt = dbConnection.getConnection().prepareStatement("SELECT group_name FROM groups WHERE group_id = ?")) {
                stmt.setInt(1, groupId);
                try (var rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return rs.getString("group_name");
                    }
                }
            } catch (SQLException e) {
                client.appendMessage("Lỗi lấy tên nhóm: " + e.getMessage(), "Lỗi");
            }
        }
        return null;
    }
}