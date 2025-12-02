
package client;


import Controller.RegisterController;
import Model.User;
import java.awt.Image;
import java.io.File;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

public class Sign_up extends javax.swing.JFrame {

    /**
     * Creates new form Sign_up
     */
    public Sign_up() {
        initComponents();
        setLocationRelativeTo(null);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        Gender = new javax.swing.ButtonGroup();
        jLabel1 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        iconShowPasswordLogin = new javax.swing.JLabel();
        iconHidePasswordLogin = new javax.swing.JLabel();
        jPasswordField = new javax.swing.JPasswordField();
        iconShowPasswordLogin2 = new javax.swing.JLabel();
        iconHidePasswordLogin2 = new javax.swing.JLabel();
        jPasswordField1 = new javax.swing.JPasswordField();
        jLabel6 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jButton1 = new javax.swing.JButton();
        jLabel9 = new javax.swing.JLabel();
        jButton2 = new javax.swing.JButton();
        jLabel10 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(102, 153, 255));
        setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("DejaVu Sans Condensed", 1, 14)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 0));
        jLabel1.setText("Password");
        getContentPane().add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 120, -1, 27));

        jLabel4.setFont(new java.awt.Font("DejaVu Sans Condensed", 1, 14)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 0));
        jLabel4.setText("Username");
        getContentPane().add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 60, -1, 27));

        iconShowPasswordLogin.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/icons8-eye-16.png"))); // NOI18N
        iconShowPasswordLogin.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                iconShowPasswordLoginMousePressed(evt);
            }
        });
        getContentPane().add(iconShowPasswordLogin, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 120, 20, 30));

        iconHidePasswordLogin.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/icons8-hide-16.png"))); // NOI18N
        iconHidePasswordLogin.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                iconHidePasswordLoginMousePressed(evt);
            }
        });
        getContentPane().add(iconHidePasswordLogin, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 120, 20, 30));

        jPasswordField.setFocusAccelerator('*');
        jPasswordField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jPasswordFieldActionPerformed(evt);
            }
        });
        getContentPane().add(jPasswordField, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 120, 200, 30));

        iconShowPasswordLogin2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/icons8-eye-16.png"))); // NOI18N
        iconShowPasswordLogin2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                iconShowPasswordLogin2MousePressed(evt);
            }
        });
        getContentPane().add(iconShowPasswordLogin2, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 180, 20, 30));

        iconHidePasswordLogin2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/icons8-hide-16.png"))); // NOI18N
        iconHidePasswordLogin2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                iconHidePasswordLogin2MousePressed(evt);
            }
        });
        getContentPane().add(iconHidePasswordLogin2, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 180, 20, 30));

        jPasswordField1.setFocusAccelerator('*');
        jPasswordField1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jPasswordField1ActionPerformed(evt);
            }
        });
        getContentPane().add(jPasswordField1, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 180, 200, 30));

        jLabel6.setFont(new java.awt.Font("DejaVu Sans Condensed", 1, 14)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(255, 255, 0));
        jLabel6.setText("Confirm Password");
        getContentPane().add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 180, 140, 27));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        getContentPane().add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(303, 179, 129, -1));

        jTextField1.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        jTextField1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField1ActionPerformed(evt);
            }
        });
        getContentPane().add(jTextField1, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 60, 200, -1));

        jButton1.setBackground(new java.awt.Color(0, 255, 51));
        jButton1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton1.setText("Submit");
        jButton1.setMaximumSize(new java.awt.Dimension(99, 23));
        jButton1.setMinimumSize(new java.awt.Dimension(99, 23));
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });
        getContentPane().add(jButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 194, 100, -1));

        jLabel9.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/avata2.jpg"))); // NOI18N
        jLabel9.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel9MouseClicked(evt);
            }
        });
        getContentPane().add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(430, 20, 153, 137));

        jButton2.setBackground(new java.awt.Color(255, 51, 51));
        jButton2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton2.setText("Back to login");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });
        getContentPane().add(jButton2, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 229, -1, -1));

        jLabel10.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/background4.jpg"))); // NOI18N
        getContentPane().add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 610, 340));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
    String username = jTextField1.getText().trim();
    String password = new String(jPasswordField.getPassword());
    String confirmPassword = new String(jPasswordField1.getPassword());

    if (!password.equals(confirmPassword)) {
        javax.swing.JOptionPane.showMessageDialog(this, "Confirm password does not match", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        return;
    }
    if (username.isEmpty() || password.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Please fill all fields!", "Warning", JOptionPane.WARNING_MESSAGE);
        return;
    }
    
    User user = new User(0, username, password, selectedAvatarPath);


   try {
            boolean success = RegisterController.Register(user);
            if (success) {
                JOptionPane.showMessageDialog(this, "Registration successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();
                new LoginForm().setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Registration failed! Username may already exist.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (ClassNotFoundException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error during registration: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            Logger.getLogger(Sign_up.class.getName()).log(Level.SEVERE, null, ex);
        }
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
    LoginForm loginForm = new LoginForm(); // tạo form đăng nhập mới
    loginForm.setVisible(true);        // hiển thị lại form đăng nhập
    dispose(); 
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jLabel9MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel9MouseClicked
        // TODO add your handling code here:
         chooseAvatar();
    }//GEN-LAST:event_jLabel9MouseClicked

    private void jTextField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField1ActionPerformed

    private void iconShowPasswordLoginMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_iconShowPasswordLoginMousePressed
        // TODO add your handling code here:
        iconHidePasswordLogin.setVisible(true);
        iconShowPasswordLogin.setVisible(false);
        jPasswordField.setEchoChar((char)0);
    }//GEN-LAST:event_iconShowPasswordLoginMousePressed

    private void iconHidePasswordLoginMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_iconHidePasswordLoginMousePressed
        // TODO add your handling code here:
        iconShowPasswordLogin.setVisible(true);
        iconHidePasswordLogin.setVisible(false);
        jPasswordField.setEchoChar('*');
    }//GEN-LAST:event_iconHidePasswordLoginMousePressed

    private void jPasswordFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jPasswordFieldActionPerformed
        // TODO add your handling code here:
        
    }//GEN-LAST:event_jPasswordFieldActionPerformed

    private void jPasswordField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jPasswordField1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jPasswordField1ActionPerformed

    private void iconShowPasswordLogin2MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_iconShowPasswordLogin2MousePressed
        // TODO add your handling code here:
        iconHidePasswordLogin2.setVisible(true);
        iconShowPasswordLogin2.setVisible(false);
        jPasswordField1.setEchoChar((char)0);
    }//GEN-LAST:event_iconShowPasswordLogin2MousePressed

    private void iconHidePasswordLogin2MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_iconHidePasswordLogin2MousePressed
        // TODO add your handling code here:
         iconShowPasswordLogin2.setVisible(true);
        iconHidePasswordLogin2.setVisible(false);
        jPasswordField1.setEchoChar('*');
    }//GEN-LAST:event_iconHidePasswordLogin2MousePressed
    
    private void chooseAvatar() {
    JFileChooser fileChooser = new JFileChooser();
    fileChooser.setDialogTitle("Choose an avatar");
    fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
    int result = fileChooser.showOpenDialog(this);

    if (result == JFileChooser.APPROVE_OPTION) {
        File selectedFile = fileChooser.getSelectedFile();
        selectedAvatarPath = selectedFile.getAbsolutePath().replace("\\", "/");

        // Cập nhật hình ảnh vào jLabel9
        ImageIcon icon = new ImageIcon(new ImageIcon(selectedAvatarPath).getImage().getScaledInstance(153, 137, Image.SCALE_SMOOTH));
        jLabel9.setIcon(icon);
    }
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
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(Sign_up.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Sign_up.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Sign_up.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Sign_up.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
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
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Sign_up().setVisible(true);
            }
        });
    }
    
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.ButtonGroup Gender;
    private javax.swing.JLabel iconHidePasswordLogin;
    private javax.swing.JLabel iconHidePasswordLogin2;
    private javax.swing.JLabel iconShowPasswordLogin;
    private javax.swing.JLabel iconShowPasswordLogin2;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPasswordField jPasswordField;
    private javax.swing.JPasswordField jPasswordField1;
    private javax.swing.JTextField jTextField1;
    // End of variables declaration//GEN-END:variables
    private javax.swing.JButton btnChooseAvatar;
    private String selectedAvatarPath = "";
}

