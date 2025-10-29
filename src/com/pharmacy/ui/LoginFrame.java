package com.pharmacy.ui;

import com.pharmacy.dao.UserDAO;
import com.pharmacy.model.User;
import java.awt.*;
import javax.swing.*;

public class LoginFrame extends JFrame {
    private JTextField txtUser;
    private JPasswordField txtPass;

    public LoginFrame() {
        setTitle("Pharmacy Management - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(350,200);
        setLocationRelativeTo(null);
        init();
    }

    private void init(){
        JPanel p = new JPanel(new GridLayout(3,2,5,5));
        p.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        p.add(new JLabel("Username:"));
        txtUser = new JTextField(); p.add(txtUser);
        p.add(new JLabel("Password:"));
        txtPass = new JPasswordField(); p.add(txtPass);

        JButton btnLogin = new JButton("Login");
        JButton btnExit = new JButton("Exit");
        p.add(btnLogin); p.add(btnExit);
        add(p);

        btnLogin.addActionListener(e -> {
            String username = txtUser.getText().trim();
            String password = new String(txtPass.getPassword());
            try {
                UserDAO dao = new UserDAO();
                User user = dao.authenticate(username, password);
                if (user!=null) {
                    SwingUtilities.invokeLater(() -> {
                        new DashboardFrame(user).setVisible(true);
                    });
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(LoginFrame.this, "Invalid credentials","Login Failed",JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(LoginFrame.this, "Error: "+ex.getMessage());
            }
        });

        btnExit.addActionListener(a -> System.exit(0));
    }
}
