package com.mycompany.group28assignment;
import java.awt.*;
import java.util.*;
import java.util.List;  
import java.nio.file.*;
import org.apache.commons.codec.digest.DigestUtils;
import javax.swing.*;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;


public class Group28Assignment{

    public static void main(String[] args) {
//        User m1 = new User("string","string","string","string","string","Manager","string");
//        m1.storeInFile();klk
   

    login();
}
     
    
    public static void login(){
        JFrame loginFrame = new JFrame("Login");

        JLabel loginTitle = new JLabel("Welcome to ...", SwingConstants.CENTER);
        loginTitle.setFont(new Font("SansSerif", Font.BOLD, 20));

        JLabel usernameLabel = new JLabel("Username:");
        JTextField usernameInput = new JTextField(15);
        JLabel passwordLabel = new JLabel("Password:");
        JPasswordField passwordInput = new JPasswordField(15);
        blockWhitespace(usernameInput);
        blockWhitespace(passwordInput);
        
        JCheckBox showPassword = new JCheckBox("Show password");
        showPassword.addActionListener(e -> {
            if (showPassword.isSelected()) {
                passwordInput.setEchoChar((char) 0);
            } else {
                passwordInput.setEchoChar('•');
            }
        });

        JPanel usernamePanel = new JPanel();
        usernamePanel.add(usernameLabel);
        usernamePanel.add(usernameInput);
        JPanel passwordPanel = new JPanel();
        passwordPanel.add(passwordLabel);
        passwordPanel.add(passwordInput);

        JPanel showPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        showPanel.add(showPassword);

        // add to frame
        JPanel mainPanel = new JPanel(new GridLayout(4, 1, 8, 8)); 
        mainPanel.add(loginTitle);
        mainPanel.add(usernamePanel);
        mainPanel.add(passwordPanel);
        mainPanel.add(showPanel);                                 

        JButton loginBtn = new JButton("Login");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttons.add(loginBtn);

        loginFrame.add(mainPanel, BorderLayout.CENTER);
        loginFrame.add(buttons, BorderLayout.SOUTH);

        loginFrame.pack();
        loginFrame.setSize(400, 250);
        loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        loginFrame.setLocationRelativeTo(null);
        loginFrame.setVisible(true);

        loginBtn.addActionListener(e -> {
            try {
                String username = usernameInput.getText().trim();
                String password = new String(passwordInput.getPassword()).trim();
                String passwordHash = DigestUtils.md5Hex(password);
                boolean found = false;

                if (username != null && !username.isEmpty() && password != null && !password.isEmpty()) {
                    List<String> lines = Files.readAllLines(Path.of("data/users.txt"));
                    for (String line : lines) {
                        if (line.isBlank()) {
                            continue;
                        }

                        String[] parts = line.split("\\|", -1);
                        String storedUsername = parts[1];
                        String storedPassword = parts[3];

                        if (storedUsername.equals(username) && storedPassword.equals(passwordHash) && parts[7].equals("true")) {
                            loginFrame.dispose();
                            accessControl(parts[0],parts[5]);
                            found = true;
                            break;
                        }
                    }
                    if (found == false){
                        JOptionPane.showMessageDialog(loginFrame,
                                "Invalid Username or Password !! ",
                                "Error",
                                JOptionPane.ERROR_MESSAGE);
                    }
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(loginFrame,
                "Error: " + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            } finally {
                passwordInput.setText(null);
                showPassword.setSelected(false);
                passwordInput.setEchoChar('•');

            
            }
        }); 
    }
    
   public static void accessControl(String userID, String userRole){
    try {
        final User currentUser;
        switch (userRole){
            case "Manager" -> currentUser = new Manager(userID);
            case "Instructor" -> currentUser = new Instructor(userID);
            case "Attendance Officer" -> currentUser = new AttendanceOfficer(userID);
            case "Student" -> currentUser = new Student(userID);
            case "Admin" -> currentUser = new Administrator(userID);
            case "Facility Officer" -> currentUser = new InventoryEquipmentManagement(userID);
            default -> {
                JOptionPane.showMessageDialog(null,
                        "Unknown role: " + userRole,
                        "Access denied", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        if (currentUser instanceof Student student){
            mainStudent dashboard = new mainStudent(student);
            dashboard.setVisible(true);
        }else {
            SwingUtilities.invokeLater(() -> {
                new MainFrame(currentUser).setVisible(true);
            });
        }
        
    } catch (Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage());
        }
    }
    
    public static void blockWhitespace(JTextField field) {
        ((AbstractDocument) field.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(DocumentFilter.FilterBypass fb, int offset, String text, AttributeSet attrs)
                    throws BadLocationException {
                if (text != null) {
                    text = text.replaceAll("\\s+", "");   // strip all whitespace
                }
                super.insertString(fb, offset, text, attrs);
            }

            @Override
            public void replace(DocumentFilter.FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                    throws BadLocationException {
                if (text != null) {
                    text = text.replaceAll("\\s+", "");
                }
                super.replace(fb, offset, length, text, attrs);
            }
        });
    }

}