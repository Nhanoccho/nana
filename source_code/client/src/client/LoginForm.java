
package client;

import Controller.LoginController;
import Model.User;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class LoginForm extends javax.swing.JFrame {

    /**
     * Creates new form LoginForm
     */
    public LoginForm() {
        initComponents();
        setLocationRelativeTo(null);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanelLogin = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel22 = new javax.swing.JLabel();
        jTextFieldUsernameLogin = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jPasswordFieldLogin = new javax.swing.JPasswordField();
        jSpinnerFirstByte = new javax.swing.JSpinner();
        jSpinnerSecondByte = new javax.swing.JSpinner();
        jSpinnerThirdByte = new javax.swing.JSpinner();
        jSpinnerFourthByte = new javax.swing.JSpinner();
        jSpinnerPortNumber = new javax.swing.JSpinner();
        jLabel4 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        iconShowPasswordLogin = new javax.swing.JLabel();
        iconHidePasswordLogin = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jLabel20 = new javax.swing.JLabel();
        jLabel21 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Chat App Project");
        setResizable(false);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanelLogin.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("DejaVu Sans Condensed", 1, 14)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 0));
        jLabel1.setText("Username");
        jPanelLogin.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 120, -1, 27));

        jLabel22.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        jLabel22.setForeground(new java.awt.Color(255, 0, 0));
        jLabel22.setText("VKU Chat");
        jPanelLogin.add(jLabel22, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 60, 230, 50));

        jTextFieldUsernameLogin.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jTextFieldUsernameLogin.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextFieldUsernameLoginActionPerformed(evt);
            }
        });
        jPanelLogin.add(jTextFieldUsernameLogin, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 120, 252, 30));

        jLabel2.setFont(new java.awt.Font("DejaVu Sans Condensed", 1, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 0));
        jLabel2.setText("IP Address");
        jPanelLogin.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 230, -1, -1));

        jLabel3.setFont(new java.awt.Font("DejaVu Sans Condensed", 1, 14)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 0));
        jLabel3.setText("Port Number");
        jPanelLogin.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 270, -1, -1));

        jLabel5.setFont(new java.awt.Font("DejaVu Sans Condensed", 1, 14)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 0));
        jLabel5.setText("Password");
        jPanelLogin.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 160, -1, 30));

        jPasswordFieldLogin.setFocusAccelerator('*');
        jPasswordFieldLogin.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jPasswordFieldLoginActionPerformed(evt);
            }
        });
        jPanelLogin.add(jPasswordFieldLogin, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 160, 252, 30));

        jSpinnerFirstByte.setModel(new javax.swing.SpinnerNumberModel(127, 0, 255, 1));
        jPanelLogin.add(jSpinnerFirstByte, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 230, 80, -1));

        jSpinnerSecondByte.setModel(new javax.swing.SpinnerNumberModel(0, 0, 255, 1));
        jPanelLogin.add(jSpinnerSecondByte, new org.netbeans.lib.awtextra.AbsoluteConstraints(280, 230, 80, -1));

        jSpinnerThirdByte.setModel(new javax.swing.SpinnerNumberModel(0, 0, 255, 1));
        jPanelLogin.add(jSpinnerThirdByte, new org.netbeans.lib.awtextra.AbsoluteConstraints(380, 230, 80, -1));

        jSpinnerFourthByte.setModel(new javax.swing.SpinnerNumberModel(1, 0, 255, 1));
        jPanelLogin.add(jSpinnerFourthByte, new org.netbeans.lib.awtextra.AbsoluteConstraints(480, 230, 80, -1));

        jSpinnerPortNumber.setModel(new javax.swing.SpinnerNumberModel(4000, 1, 65536, 1));
        jPanelLogin.add(jSpinnerPortNumber, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 270, 80, -1));

        jLabel4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/logo7.png"))); // NOI18N
        jPanelLogin.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 20, -1, -1));

        jLabel7.setFont(new java.awt.Font("Consolas", 1, 36)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(0, 255, 0));
        jLabel7.setText("Welcome to");
        jPanelLogin.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 20, 210, 40));

        iconShowPasswordLogin.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/icons8-eye-16.png"))); // NOI18N
        iconShowPasswordLogin.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                iconShowPasswordLoginMousePressed(evt);
            }
        });
        jPanelLogin.add(iconShowPasswordLogin, new org.netbeans.lib.awtextra.AbsoluteConstraints(580, 160, 20, 30));

        iconHidePasswordLogin.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/icons8-hide-16.png"))); // NOI18N
        iconHidePasswordLogin.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                iconHidePasswordLoginMousePressed(evt);
            }
        });
        jPanelLogin.add(iconHidePasswordLogin, new org.netbeans.lib.awtextra.AbsoluteConstraints(580, 160, 20, 30));

        jButton1.setBackground(new java.awt.Color(0, 102, 204));
        jButton1.setFont(new java.awt.Font("DejaVu Sans Condensed", 1, 18)); // NOI18N
        jButton1.setForeground(new java.awt.Color(255, 255, 255));
        jButton1.setText("Login");
        jButton1.setPreferredSize(new java.awt.Dimension(149, 33));
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });
        jPanelLogin.add(jButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(280, 280, 140, 41));

        jButton2.setBackground(new java.awt.Color(0, 102, 204));
        jButton2.setFont(new java.awt.Font("DejaVu Sans Condensed", 1, 18)); // NOI18N
        jButton2.setForeground(new java.awt.Color(255, 255, 255));
        jButton2.setText("Register");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });
        jPanelLogin.add(jButton2, new org.netbeans.lib.awtextra.AbsoluteConstraints(430, 280, 150, 41));

        jLabel20.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/background4.jpg"))); // NOI18N
        jLabel20.setText("jLabel20");
        jPanelLogin.add(jLabel20, new org.netbeans.lib.awtextra.AbsoluteConstraints(-7, -4, 630, 330));
        jPanelLogin.add(jLabel21, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, -1));

        getContentPane().add(jPanelLogin, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 620, 330));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
        connectToServer();
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        // TODO add your handling code here:
//        jPanelLogin.setVisible(false);
//        jTextFieldUsernameRegister.setText("");
//        jPasswordFieldRegister.setText("");
//        jLayeredPaneForRegister.setVisible(true);
         Sign_up signUpForm = new Sign_up();
        signUpForm.setVisible(true);
        dispose();
    }//GEN-LAST:event_jButton2ActionPerformed

    private void iconShowPasswordLoginMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_iconShowPasswordLoginMousePressed
        // TODO add your handling code here:
        iconHidePasswordLogin.setVisible(true);
        iconShowPasswordLogin.setVisible(false);
        jPasswordFieldLogin.setEchoChar((char)0);
    }//GEN-LAST:event_iconShowPasswordLoginMousePressed

    private void iconHidePasswordLoginMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_iconHidePasswordLoginMousePressed
        // TODO add your handling code here:
        iconShowPasswordLogin.setVisible(true);
        iconHidePasswordLogin.setVisible(false);
        jPasswordFieldLogin.setEchoChar('*');
    }//GEN-LAST:event_iconHidePasswordLoginMousePressed

    private void jTextFieldUsernameLoginActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextFieldUsernameLoginActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextFieldUsernameLoginActionPerformed

    private void jPasswordFieldLoginActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jPasswordFieldLoginActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jPasswordFieldLoginActionPerformed

    private String getIpAddress(){
        return jSpinnerFirstByte.getValue().toString() 
                + "." + jSpinnerSecondByte.getValue().toString() 
                + "." +jSpinnerThirdByte.getValue().toString() 
                + "." + jSpinnerFourthByte.getValue().toString();
    }
    
    private Integer getPort(){
        return (Integer) jSpinnerPortNumber.getValue();
    }
    
    private String getUsername(){
        return this.jTextFieldUsernameLogin.getText();
    }
    
    private String getPassword(){
        return String.valueOf(this.jPasswordFieldLogin.getPassword());
    }
    
//    private String getUsernameRegisterString(){
//        return this.jTextFieldUsernameRegister.getText();
//    }
//    
//    private String getPasswordRegisterString(){
//        return String.valueOf(this.jPasswordFieldRegister.getPassword());
//    }
    
    /**
     * 
     */
    private void connectToServer() {
        String username = getUsername();
        String password = getPassword();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Incomplete form! Please fill all fields.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (username.length() > 25) {
            JOptionPane.showMessageDialog(this, "Username must be maximum of 25 characters including spaces!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            User user = LoginController.Login(username, password);
            if (user != null) {
                ClientMainForm main = new ClientMainForm();
                main.initFrame(user.getUsername(), getIpAddress(), getPort());
                if (main.isConnected()) {
                    main.setLocationRelativeTo(null);
                    main.setVisible(true);
                    this.dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to connect to the server!", "Connection Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password!", "Login Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException | ClassNotFoundException ex) {
            Logger.getLogger(LoginForm.class.getName()).log(Level.SEVERE, null, ex);
            JOptionPane.showMessageDialog(this, "Error during login: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            LoginForm lf = new LoginForm();
            ImageIcon img = new ImageIcon("src/icons/icon7.png");
            lf.setIconImage(img.getImage());
            lf.setLocationRelativeTo(null);
            lf.setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel iconHidePasswordLogin;
    private javax.swing.JLabel iconShowPasswordLogin;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanelLogin;
    private javax.swing.JPasswordField jPasswordFieldLogin;
    private javax.swing.JSpinner jSpinnerFirstByte;
    private javax.swing.JSpinner jSpinnerFourthByte;
    private javax.swing.JSpinner jSpinnerPortNumber;
    private javax.swing.JSpinner jSpinnerSecondByte;
    private javax.swing.JSpinner jSpinnerThirdByte;
    private javax.swing.JTextField jTextFieldUsernameLogin;
    // End of variables declaration//GEN-END:variables
}
