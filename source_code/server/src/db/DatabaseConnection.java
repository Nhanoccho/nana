
package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DatabaseConnection {
    private static DatabaseConnection instance;
    private Connection connection;
    private static final String URL = "jdbc:mysql://localhost:3306/db_chatapp1?useSSL=false&serverTimezone=UTC";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "";

    private DatabaseConnection() throws SQLException {
        try {
            this.connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            System.out.println("[DatabaseConnection] New connection established.");
        } catch (SQLException e) {
            System.err.println("[DatabaseConnection] Failed to establish connection: " + e.getMessage());
            throw e;
        }
    }

    public static synchronized DatabaseConnection getDatabaseConnection() throws SQLException {
        if (instance == null || instance.connection == null || instance.connection.isClosed()) {
            synchronized (DatabaseConnection.class) {
                if (instance == null || instance.connection == null || instance.connection.isClosed()) {
                    instance = new DatabaseConnection();
                }
            }
        }
        return instance;
    }

    public synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            synchronized (DatabaseConnection.class) {
                if (connection == null || connection.isClosed()) {
                    connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
                    System.out.println("[DatabaseConnection] Re-established connection.");
                }
            }
        }
        return connection;
    }
    
    // Phương thức mới: Lấy avatarPath dựa trên username
    public String getAvatarPath(String username) throws SQLException {
        String avatarPath = "";
        Connection conn = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            conn = getConnection();
            String query = "SELECT avatarPath FROM user WHERE username = ?";
            preparedStatement = conn.prepareStatement(query);
            preparedStatement.setString(1, username);
            resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                avatarPath = resultSet.getString("avatarPath");
            }
        } finally {
            if (resultSet != null) resultSet.close();
            if (preparedStatement != null) preparedStatement.close();
        }
        return avatarPath;
    }
    
    public int getUserIdByUsername(String username) throws SQLException {
    Connection conn = getConnection();
    PreparedStatement pstmt = null;
    ResultSet rs = null;
    try {
        String sql = "SELECT userID FROM user WHERE username = ?";
        pstmt = conn.prepareStatement(sql);
        pstmt.setString(1, username);
        rs = pstmt.executeQuery();
        if (rs.next()) {
            return rs.getInt("user_id");
        }
        return -1;
    } finally {
        if (rs != null) rs.close();
        if (pstmt != null) pstmt.close();
    }
}

public String getUsernameById(int userId) throws SQLException {
    Connection conn = getConnection();
    PreparedStatement pstmt = null;
    ResultSet rs = null;
    try {
        String sql = "SELECT username FROM user WHERE userID = ?";
        pstmt = conn.prepareStatement(sql);
        pstmt.setInt(1, userId);
        rs = pstmt.executeQuery();
        if (rs.next()) {
            return rs.getString("username");
        }
        return null;
    } finally {
        if (rs != null) rs.close();
        if (pstmt != null) pstmt.close();
    }
    }

    public synchronized void closeConnection() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                    System.out.println("[DatabaseConnection] Connection closed.");
                }
            } catch (SQLException e) {
                System.err.println("[DatabaseConnection] Error closing connection: " + e.getMessage());
            } finally {
                connection = null;
                instance = null;
            }
        }
    }
}
