package com.walletwatch.controller;

import com.walletwatch.model.User;
import com.walletwatch.model.Expense;
import com.walletwatch.model.Income;
import com.walletwatch.dao.DatabaseConnector;
import com.walletwatch.dao.UserDAO;
import com.walletwatch.dao.ExpenseDAO;
import com.walletwatch.dao.IncomeDAO;
import com.walletwatch.view.LoginPanel;
import com.walletwatch.view.DashboardPanel;
import com.walletwatch.view.AddTransactionPanel;
import com.walletwatch.view.SummaryPanel;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

/**
 * UIController manages navigation and database operations for the WalletWatch GUI.
 * It owns a JFrame with a CardLayout and orchestrates panel transitions.
 */
public class UIController {
    public static final String CARD_LOGIN = "login";
    public static final String CARD_DASHBOARD = "dashboard";
    public static final String CARD_ADD = "add";
    public static final String CARD_SUMMARY = "summary";

    private final JFrame frame;
    private final JPanel root;
    private JPanel chrome;
    private final CardLayout layout;

    // Database DAOs
    private final UserDAO userDAO;
    private final ExpenseDAO expenseDAO;
    private final IncomeDAO incomeDAO;

    private User currentUser;

    private final LoginPanel loginPanel;
    private final DashboardPanel dashboardPanel;
    private final AddTransactionPanel addTransactionPanel;
    private final SummaryPanel summaryPanel;

    public UIController() {
        com.walletwatch.util.Theme.applyDarkDefaults();
        frame = new JFrame("WalletWatch");
        layout = new CardLayout();
        root = new JPanel(layout);
        root.setBackground(com.walletwatch.util.Theme.BG);

        // Initialize database and DAOs
        DatabaseConnector.getInstance().initializeDatabase();
        userDAO = new UserDAO();
        expenseDAO = new ExpenseDAO();
        incomeDAO = new IncomeDAO();

        // Seed with a demo user if none exists
        if (!userDAO.userExists("demo@wallet.watch")) {
            User demoUser = new User("Demo User", "demo@wallet.watch", "demo123");
            userDAO.addUser(demoUser);
        }

        loginPanel = new LoginPanel(this);
        dashboardPanel = new DashboardPanel(this);
        addTransactionPanel = new AddTransactionPanel(this);
        summaryPanel = new SummaryPanel(this);

        root.add(loginPanel, CARD_LOGIN);
        root.add(dashboardPanel, CARD_DASHBOARD);
        root.add(addTransactionPanel, CARD_ADD);
        root.add(summaryPanel, CARD_SUMMARY);

        // Wrap cards with a top brand bar
        chrome = new JPanel(new java.awt.BorderLayout());
        chrome.setBackground(com.walletwatch.util.Theme.BG);
        chrome.add(buildHeaderBar(), java.awt.BorderLayout.NORTH);
        chrome.add(root, java.awt.BorderLayout.CENTER);

        frame.setContentPane(chrome);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(960, 640);
        frame.setLocationRelativeTo(null);
    }

    public void show() {
        layout.show(root, CARD_LOGIN);
        frame.setVisible(true);
    }

    // Navigation
    public void goToDashboard(User user) {
    this.currentUser = user;
    try {
        dashboardPanel.refresh();
    } catch (Exception ex) {
        ex.printStackTrace();
    }
    refreshHeader();
    layout.show(root, CARD_DASHBOARD);
    frame.revalidate();
    frame.repaint();
}


    public void goToAddTransaction() {
        addTransactionPanel.resetForm();
        layout.show(root, CARD_ADD);
        frame.revalidate();
        frame.repaint();
    }

    public void goToSummary() {
    try {
        summaryPanel.refresh();
    } catch (Exception ex) {
        ex.printStackTrace();
    }
    layout.show(root, CARD_SUMMARY);
    frame.revalidate();
    frame.repaint();
}


    public void logout() {
    this.currentUser = null;
    loginPanel.reset();
    refreshHeader();
    layout.show(root, CARD_LOGIN);
    root.revalidate();
    root.repaint();
    frame.revalidate();
    frame.repaint();

    // Give focus to the email field (if your LoginPanel has one)
    loginPanel.requestFocusInWindow();
}


    // Database data access
    public List<User> getUsers() { return userDAO.getAllUsers(); }
    public List<Expense> getExpenses() { 
        return currentUser != null ? expenseDAO.getExpensesByUser(currentUser.getId()) : List.of(); 
    }
    public List<Income> getIncomes() { 
        return currentUser != null ? incomeDAO.getIncomesByUser(currentUser.getId()) : List.of(); 
    }
    public User getCurrentUser() { return currentUser; }
    
    // User authentication
    public User authenticateUser(String email, String password) {
        return userDAO.getUserByEmailAndPassword(email, password);
    }
    
    public boolean userExists(String email) {
        return userDAO.userExists(email);
    }
    
    public void addUser(User user) {
        userDAO.addUser(user);
    }
    
    // Transaction management
    public void addExpense(Expense expense) {
        if (currentUser != null) {
            System.out.println("Adding expense for user: " + currentUser.getId());
            expenseDAO.addExpense(expense, currentUser.getId());
            System.out.println("Expense added successfully");
        } else {
            System.out.println("No current user - cannot add expense");
        }
    }
    
    public void addIncome(Income income) {
        if (currentUser != null) {
            System.out.println("Adding income for user: " + currentUser.getId());
            incomeDAO.addIncome(income, currentUser.getId());
            System.out.println("Income added successfully");
        } else {
            System.out.println("No current user - cannot add income");
        }
    }
    
    public List<Expense> getExpensesByMonth(int year, int month) {
        return currentUser != null ? expenseDAO.getExpensesByUserAndMonth(currentUser.getId(), year, month) : List.of();
    }
    
    public List<Income> getIncomesByMonth(int year, int month) {
        return currentUser != null ? incomeDAO.getIncomesByUserAndMonth(currentUser.getId(), year, month) : List.of();
    }
    
    public Map<Integer, Double> getDailyExpensesByMonth(int year, int month) {
        if (currentUser == null) return new LinkedHashMap<>();
        
        List<Expense> expenses = expenseDAO.getExpensesByUserAndMonth(currentUser.getId(), year, month);
        Map<Integer, Double> dailyExpenses = new LinkedHashMap<>();
        
        for (Expense expense : expenses) {
            int day = expense.getDate().toLocalDate().getDayOfMonth();
            dailyExpenses.merge(day, expense.getAmount(), Double::sum);
        }
        
        return dailyExpenses;
    }

    private javax.swing.JComponent buildHeaderBar() {
        javax.swing.JPanel bar = new javax.swing.JPanel(new java.awt.BorderLayout());
        bar.setBackground(com.walletwatch.util.Theme.PANEL);
        bar.setBorder(javax.swing.BorderFactory.createEmptyBorder(10,16,10,16));

        javax.swing.JLabel brand = new javax.swing.JLabel("WalletWatch");
        brand.setForeground(com.walletwatch.util.Theme.PURPLE);
        brand.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 20));
        brand.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        brand.setToolTipText("Go to Dashboard");
        brand.addMouseListener(new java.awt.event.MouseAdapter(){
            public void mouseClicked(java.awt.event.MouseEvent e){
                if (getCurrentUser() != null) goToDashboard(getCurrentUser());
            }
        });
        bar.add(brand, java.awt.BorderLayout.WEST);

        // User profile section (right side)
        javax.swing.JPanel userPanel = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));
        userPanel.setOpaque(false);
        
        if (getCurrentUser() != null) {
            // User info
            javax.swing.JLabel userLabel = new javax.swing.JLabel("👤 " + getCurrentUser().getName());
            userLabel.setForeground(com.walletwatch.util.Theme.TEXT);
            userLabel.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14));
            
            // Logout button
            javax.swing.JButton logoutBtn = new javax.swing.JButton("Logout");
            logoutBtn.setBackground(com.walletwatch.util.Theme.PURPLE);
            logoutBtn.setForeground(java.awt.Color.WHITE);
            logoutBtn.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 12, 6, 12));
            logoutBtn.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 12));
            logoutBtn.addActionListener(e -> logout());
            
            userPanel.add(userLabel);
            userPanel.add(logoutBtn);
        }
        
        bar.add(userPanel, java.awt.BorderLayout.EAST);

        return bar;
    }
    
    private void refreshHeader() {
    // Remove only the NORTH header, not the root content
    java.awt.Component header = ((java.awt.BorderLayout) chrome.getLayout())
            .getLayoutComponent(java.awt.BorderLayout.NORTH);
    if (header != null) {
        chrome.remove(header);
    }

    // Add new header based on current user
    javax.swing.JComponent newHeader = buildHeaderBar();
    chrome.add(newHeader, java.awt.BorderLayout.NORTH);

    chrome.revalidate();
    chrome.repaint();
}


}


