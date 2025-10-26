package com.walletwatch.view;

import com.walletwatch.controller.UIController;
import com.walletwatch.model.User;

import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.JPasswordField;
import javax.swing.JButton;
import javax.swing.BorderFactory;
import java.awt.BorderLayout;
import java.awt.GridBagLayout;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.util.List;

/**
 * LoginPanel handles mock login/registration with in-memory users.
 */
public class LoginPanel extends JPanel {
    private final UIController controller;
    private final JTextField emailField = new JTextField(22);
    private final JPasswordField passField = new JPasswordField(22);

    // Registration fields
    private boolean registering = false;
    private final JLabel nameLabel = new JLabel("Name:");
    private final JTextField nameField = new JTextField(22);
    private final JLabel confirmLabel = new JLabel("Confirm Password:");
    private final JPasswordField confirmField = new JPasswordField(22);
    private final JButton toggleRegisterBtn = new JButton("Register");
    private final JButton submitBtn = new JButton("Login");
    private final JLabel message = new JLabel(" ");

    public LoginPanel(UIController controller) {
        this.controller = controller;
        com.walletwatch.util.Theme.applyDarkDefaults();
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(24,24,24,24));
        setBackground(com.walletwatch.util.Theme.BG);

        // Main wrapper with split hero + form
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(com.walletwatch.util.Theme.BG);

        // Left hero panel
        JPanel hero = new JPanel() {
            protected void paintComponent(java.awt.Graphics g) {
                super.paintComponent(g);
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g;
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                // diagonal purple gradient
                java.awt.GradientPaint gp = new java.awt.GradientPaint(0,0, com.walletwatch.util.Theme.PURPLE, getWidth(), getHeight(), com.walletwatch.util.Theme.DARK_BLUE);
                g2.setPaint(gp);
                g2.fillRoundRect(0,0,getWidth(),getHeight(),22,22);
                // subtle decorative circles
                g2.setColor(new java.awt.Color(255,255,255,40));
                for(int i=0;i<6;i++) {
                    int s = 30 + i*12;
                    g2.drawOval(getWidth()/4 + i*12, getHeight()/4 - i*8, s, s);
                }
            }
        };
        hero.setPreferredSize(new java.awt.Dimension(420, 0));
        hero.setOpaque(false);
        javax.swing.JLabel welcome = new javax.swing.JLabel("Welcome back!");
        welcome.setForeground(java.awt.Color.WHITE);
        welcome.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 26));
        javax.swing.JLabel subtitle = new javax.swing.JLabel("You can sign in to access your existing account.");
        subtitle.setForeground(new java.awt.Color(240,240,240));
        hero.setLayout(new java.awt.GridBagLayout());
        java.awt.GridBagConstraints hg = new java.awt.GridBagConstraints();
        hg.gridx=0;hg.gridy=0;hg.insets=new java.awt.Insets(0,28,8,28); hero.add(welcome, hg);
        hg.gridy=1; hero.add(subtitle, hg);

        // Right form card
        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(java.awt.Color.WHITE);
        formCard.setBorder(BorderFactory.createEmptyBorder(24,24,24,24));

        JPanel form = formCard;
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0; gc.gridy = 0; gc.insets = new Insets(6,6,6,6); gc.anchor = GridBagConstraints.LINE_END;
        form.add(new JLabel("Username or email"), gc);
        gc.gridx = 1; gc.anchor = GridBagConstraints.LINE_START; form.add(emailField, gc);

        gc.gridx = 0; gc.gridy++; gc.anchor = GridBagConstraints.LINE_END; form.add(new JLabel("Password:"), gc);
        gc.gridx = 1; gc.anchor = GridBagConstraints.LINE_START; form.add(passField, gc);

        // Registration extras (hidden initially)
        gc.gridx = 0; gc.gridy++; gc.anchor = GridBagConstraints.LINE_END; form.add(nameLabel, gc);
        gc.gridx = 1; gc.anchor = GridBagConstraints.LINE_START; form.add(nameField, gc);

        gc.gridx = 0; gc.gridy++; gc.anchor = GridBagConstraints.LINE_END; form.add(confirmLabel, gc);
        gc.gridx = 1; gc.anchor = GridBagConstraints.LINE_START; form.add(confirmField, gc);

        // Buttons row
        gc.gridx = 0; gc.gridy++; gc.gridwidth = 2; gc.anchor = GridBagConstraints.CENTER;
        JPanel buttons = new JPanel();
        buttons.add(submitBtn);
        buttons.add(toggleRegisterBtn);
        form.add(buttons, gc);

        gc.gridy++; gc.gridwidth = 2; form.add(message, gc);

        form.setBackground(com.walletwatch.util.Theme.PANEL);
        wrapper.add(hero, BorderLayout.WEST);
        wrapper.add(formCard, BorderLayout.CENTER);
        add(wrapper, BorderLayout.CENTER);

        // Initial registration controls hidden
        setRegisterMode(false);

        toggleRegisterBtn.addActionListener(e -> setRegisterMode(!registering));
        submitBtn.addActionListener(e -> onSubmit());
    }

    private void setRegisterMode(boolean on) {
        registering = on;
        nameLabel.setVisible(on);
        nameField.setVisible(on);
        confirmLabel.setVisible(on);
        confirmField.setVisible(on);
        toggleRegisterBtn.setText(on ? "Back to Login" : "Register");
        submitBtn.setText(on ? "Create Account" : "Login");
        message.setText(" ");
        if (!on) { nameField.setText(""); confirmField.setText(""); }
        revalidate(); repaint();
    }

    private void onSubmit() {
    String email = emailField.getText().trim();
    String pass = new String(passField.getPassword());
    if (email.isEmpty() || pass.isEmpty()) { 
        message.setText("Enter email and password"); 
        return; 
    }

    if (registering) {
        String name = nameField.getText().trim();
        String confirm = new String(confirmField.getPassword());

        if (!email.contains("@") || !email.contains(".")) { 
            message.setText("Enter a valid email"); 
            return; 
        }
        if (name.isEmpty()) { 
            message.setText("Enter your name"); 
            return; 
        }
        if (!pass.equals(confirm)) { 
            message.setText("Passwords do not match"); 
            return; 
        }
        // Check if user already exists
        if (controller.userExists(email)) { 
            message.setText("Email already registered"); 
            return; 
        }

        // Register the user
        User u = new User(name, email, pass);
        controller.addUser(u);

        // Redirect back to login instead of dashboard
        setRegisterMode(false);
        message.setText("Registration successful! Please login.");
        emailField.setText("");
        passField.setText("");
        return;
    }

    // Database authentication for login
    User match = controller.authenticateUser(email, pass);
    if (match == null) { 
        message.setText("Invalid credentials"); 
        return; 
    }
    controller.goToDashboard(match);
}


    public void reset() {
        emailField.setText("");
        passField.setText("");
        nameField.setText("");
        confirmField.setText("");
        setRegisterMode(false);
    }
}


