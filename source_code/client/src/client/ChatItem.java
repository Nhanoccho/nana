/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package client;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import net.miginfocom.swing.MigLayout;

public class ChatItem extends javax.swing.JLayeredPane {
    private JLabel headerLabel;
    private boolean isRight;
    private JLabel timeLabel;
    private JPanel contentPanel; // Thay JLabel bằng JPanel để chứa văn bản và emoji
    private JPanel bubblePanel;
    private int fixedWidth;
    private JProgressBar progressBar; // Progress bar for file messages
    private boolean isFileMessage; // Flag to identify file messages
    private ClientMainForm mainForm;

    public ChatItem(boolean isRight, int fixedWidth, ClientMainForm mainForm) {
        this.isRight = isRight;
        this.fixedWidth = fixedWidth;
        initComponents();
        init();
        setOpaque(false);
    }

    private void init() {
        // Tạo panel bong bóng chat
        bubblePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics grphcs) {
                Graphics2D g2 = (Graphics2D) grphcs;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
                super.paintComponent(grphcs);
            }
        };
        bubblePanel.setOpaque(false);
        bubblePanel.setBackground(isRight ? new Color(179, 233, 255) : new Color(250, 250, 250)); // Đồng bộ màu với nền của ClientMainForm
        bubblePanel.setLayout(new MigLayout("insets 5 10 5 10", "[grow]", "[][][]"));
        bubblePanel.setPreferredSize(new Dimension(fixedWidth, bubblePanel.getPreferredSize().height));

        // Khởi tạo headerLabel cho tiêu đề
        headerLabel = new JLabel();
        headerLabel.setFont(new Font("Arial", Font.BOLD, 13));
        headerLabel.setForeground(isRight ? Color.BLUE : Color.BLACK);
        headerLabel.setOpaque(false);

        // Khởi tạo JPanel để chứa nội dung tin nhắn (văn bản và emoji)
        contentPanel = new JPanel();
        contentPanel.setOpaque(false);
        contentPanel.setLayout(new MigLayout("insets 0, nogrid, fillx")); // Sử dụng MigLayout để xếp các thành phần theo dòng

        // Khởi tạo timeLabel cho thời gian
        timeLabel = new JLabel();
        timeLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        timeLabel.setForeground(Color.GRAY);
        timeLabel.setOpaque(false);

        // Thêm các thành phần vào bubblePanel
        bubblePanel.add(headerLabel, "wrap");
        bubblePanel.add(contentPanel, "growx"); // Thêm contentPanel thay vì contentLabel
        bubblePanel.add(timeLabel, "wrap, " + (isRight ? "al right" : "al left"));

        // Thêm bubblePanel vào ChatItem
        setLayout(new MigLayout("fillx", isRight ? "[]5[fill]" : "[fill]5[]"));
        add(bubblePanel, isRight ? "al right" : "al left");
    }

    public void setTime(String time) {
        timeLabel.setText(time);
    }

    public void setHeader(String header) {
        headerLabel.setText(header);
    }

      public void setText(String text) {
        System.out.println("[ChatItem] Setting text: " + text);
        contentPanel.removeAll();
        isFileMessage = text.startsWith("File: ");
        if (isFileMessage) {
            String fileName = text.substring(6).trim();
            JLabel fileLabel = new JLabel("File: " + fileName);
            fileLabel.setForeground(Color.BLUE);
            fileLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
            fileLabel.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    try {
                        File file = new File(mainForm.getMyDownloadFolder() + fileName);
                        if (file.exists()) {
                            Desktop.getDesktop().open(file);
                        } else {
                            JOptionPane.showMessageDialog(mainForm, "File not found!", "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (IOException ex) {
                        JOptionPane.showMessageDialog(mainForm, "Error opening file: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            });
            contentPanel.add(fileLabel);

            // Add progress bar for file messages
//            progressBar = new JProgressBar(0, 100);
//            progressBar.setStringPainted(true);
//            progressBar.setVisible(true);
//            bubblePanel.add(progressBar, "growx, wrap", 2); // Insert before timeLabel
        } else {
            parseAndSetContent(text);
        }
        contentPanel.revalidate();
        contentPanel.repaint();
        bubblePanel.revalidate();
        bubblePanel.repaint();
    }
      
    public void setImage(File imageFile) {
    System.out.println("[ChatItem] Setting image: " + imageFile.getAbsolutePath());
    contentPanel.removeAll();
    isFileMessage = false; // Không hiển thị progress bar cho ảnh
    try {
        ImageIcon icon = new ImageIcon(imageFile.getAbsolutePath());
        Image scaledImage = icon.getImage().getScaledInstance(200, -1, Image.SCALE_SMOOTH); // Thu nhỏ ảnh
        icon = new ImageIcon(scaledImage);
        JLabel imageLabel = new JLabel(icon);
        imageLabel.setOpaque(false);
        imageLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        // Thêm sự kiện nhấp chuột để mở ảnh
        imageLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                try {
                    Desktop.getDesktop().open(imageFile);
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(null, "Error opening image: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        contentPanel.add(imageLabel);
    } catch (Exception e) {
        JLabel errorLabel = new JLabel("Error loading image: " + imageFile.getName());
        errorLabel.setForeground(Color.RED);
        contentPanel.add(errorLabel);
    }
    contentPanel.revalidate();
    contentPanel.repaint();
    bubblePanel.revalidate();
    bubblePanel.repaint();
}
      
      public void updateProgress(int percentage) {
        if (isFileMessage && progressBar != null) {
            SwingUtilities.invokeLater(() -> {
                progressBar.setValue(percentage);
                progressBar.setVisible(percentage > 0 && percentage < 100);
                bubblePanel.revalidate();
                bubblePanel.repaint();
            });
        }
    }

    public void setFixedWidth(int width) {
        this.fixedWidth = width;
        bubblePanel.setPreferredSize(new Dimension(fixedWidth, bubblePanel.getPreferredSize().height));
        revalidate();
        repaint();
    }

    public JPanel getBubblePanel() {
        return bubblePanel;
    }

    private void parseAndSetContent(String msg) {
    if (msg == null || msg.isEmpty()) {
        return;
    }
    // Tách chuỗi thành các phần văn bản và emoji
    String[] parts = msg.split("(?=\\[emoji\\d+\\])|(?<=\\[emoji\\d+\\])");
    int index = 0;

    while (index < parts.length) {
        String part = parts[index].trim();
        if (!part.isEmpty()) {
            if (part.matches("\\[emoji\\d+\\]")) {
                // Xử lý emoji
                String emojiNum = part.replace("[emoji", "").replace("]", "");
                try {
                    int num = Integer.parseInt(emojiNum);
                    String emojiPath = String.format("/emojis/%d.gif", num);
                    URL emojiUrl = getClass().getResource(emojiPath);
                    if (emojiUrl != null) {
                        ImageIcon icon = new ImageIcon(emojiUrl);
                        JLabel emojiLabel = new JLabel(icon);
                        emojiLabel.setOpaque(false);
                        contentPanel.add(emojiLabel);
                    } else {
                        JLabel textLabel = new JLabel(part);
                        textLabel.setFont(new Font("Arial", Font.PLAIN, 13));
                        textLabel.setForeground(Color.DARK_GRAY);
                        textLabel.setOpaque(false);
                        contentPanel.add(textLabel);
                    }
                } catch (NumberFormatException e) {
                    JLabel textLabel = new JLabel(part);
                    textLabel.setFont(new Font("Arial", Font.PLAIN, 13));
                    textLabel.setForeground(Color.DARK_GRAY);
                    textLabel.setOpaque(false);
                    contentPanel.add(textLabel);
                }
            } else {
                // Xử lý văn bản
                JLabel textLabel = new JLabel(part);
                textLabel.setFont(new Font("Arial", Font.PLAIN, 13));
                textLabel.setForeground(Color.DARK_GRAY);
                textLabel.setOpaque(false);
                contentPanel.add(textLabel);
            }
        }
        index++;
    }  
}
    public boolean isMyMessage() {
        return isRight;
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        setMinimumSize(new java.awt.Dimension(20, 36));
        setLayout(new javax.swing.BoxLayout(this, javax.swing.BoxLayout.PAGE_AXIS));
    }

    @Override
    protected void paintComponent(Graphics grphcs) {
        Graphics2D g2 = (Graphics2D) grphcs;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
        super.paintComponent(grphcs);
    }
}