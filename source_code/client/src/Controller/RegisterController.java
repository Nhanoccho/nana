
package Controller;

import Model.User;
import db.DatabaseConnection;
import org.mindrot.jbcrypt.BCrypt;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class RegisterController {
    public static boolean Register(User user) throws SQLException, ClassNotFoundException {
        if (user.getUsername() != null && user.getPassword() != null && user.getUsername().length() > 0 && user.getPassword().length() > 0) {
            Connection connection = null;
            PreparedStatement preparedStatement = null;
            ResultSet resultSet = null;

            try {
                connection = DatabaseConnection.getDatabaseConnection().getConnection();
                // Kiểm tra xem username đã tồn tại chưa
                String checkSQL = "SELECT username FROM user WHERE username = ?";
                preparedStatement = connection.prepareStatement(checkSQL);
                preparedStatement.setString(1, user.getUsername());
                resultSet = preparedStatement.executeQuery();
                if (resultSet.next()) {
                    System.out.println("This username has already existed.");
                    return false;
                }

                // Mã hóa mật khẩu bằng BCrypt
                String hashedPassword = BCrypt.hashpw(user.getPassword(), BCrypt.gensalt());

                // Thêm vào bảng user
                String insertToUser = "INSERT INTO user (username, password, avatarPath) VALUES (?, ?, ?)";
                preparedStatement = connection.prepareStatement(insertToUser);
                preparedStatement.setString(1, user.getUsername());
                preparedStatement.setString(2, hashedPassword);
                preparedStatement.setString(3, user.getAvatarPath());
                int rowsAffected = preparedStatement.executeUpdate();

                if (rowsAffected == 1) {
                    System.out.println("[INSERT OBJECT] Successful insert to user table.");
                    return true;
                } else {
                    System.out.println("[INSERT OBJECT] Failed to insert to user table.");
                    return false;
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
                return false;
            } finally {
                if (resultSet != null) resultSet.close();
                if (preparedStatement != null) preparedStatement.close();
                if (connection != null) connection.close();
            }
        }
        return false;
    }
}
