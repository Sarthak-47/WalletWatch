package com.walletwatch.view;

import com.walletwatch.controller.UIController;
import com.walletwatch.model.Expense;
import com.walletwatch.model.Income;

import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JComboBox;
import javax.swing.JRadioButton;
import javax.swing.ButtonGroup;
import javax.swing.JTextField;
import javax.swing.JButton;
import javax.swing.BorderFactory;
import java.awt.BorderLayout;
import java.awt.GridBagLayout;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.time.LocalDate;

/**
 * AddTransactionPanel captures a new Expense or Income into in-memory lists.
 */
public class AddTransactionPanel extends JPanel {
    private final UIController controller;
    private final JComboBox<String> type = new JComboBox<>(new String[]{"Expense","Income"});
    private final JTextField category = new JTextField(20);
    private final JTextField amount = new JTextField(20);
    private final JTextField date = new JTextField(20);
    private final JTextField notes = new JTextField(20);

    // Predefined expense categories (as per screenshot)
    private final String[] expenseCategories = new String[]{"Other","Food","Leisure","Household","Clothing","Education","Healthcare"};
    private final ButtonGroup categoryGroup = new ButtonGroup();
    private final JPanel categoryButtons = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));

    public AddTransactionPanel(UIController controller) {
        this.controller = controller;
        com.walletwatch.util.Theme.applyDarkDefaults();
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        setBackground(com.walletwatch.util.Theme.BG);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6,6,6,6);
        gc.gridx=0;gc.gridy=0;gc.anchor=GridBagConstraints.LINE_END; form.add(new JLabel("Type:"), gc);
        gc.gridx=1;gc.anchor=GridBagConstraints.LINE_START; form.add(type, gc);

        gc.gridx=0;gc.gridy++;gc.anchor=GridBagConstraints.LINE_END; form.add(new JLabel("Category/Source:"), gc);
        gc.gridx=1;gc.anchor=GridBagConstraints.LINE_START;
        JPanel catWrap = new JPanel(new BorderLayout());
        catWrap.setOpaque(false);
        // For Expense, show radio buttons; for Income, fall back to text
        buildCategoryButtons();
        catWrap.add(categoryButtons, BorderLayout.NORTH);
        category.setColumns(20);
        catWrap.add(category, BorderLayout.SOUTH);
        form.add(catWrap, gc);

        gc.gridx=0;gc.gridy++;gc.anchor=GridBagConstraints.LINE_END; form.add(new JLabel("Amount:"), gc);
        gc.gridx=1;gc.anchor=GridBagConstraints.LINE_START; form.add(amount, gc);

        gc.gridx=0;gc.gridy++;gc.anchor=GridBagConstraints.LINE_END; form.add(new JLabel("Date (yyyy-MM-dd):"), gc);
        gc.gridx=1;gc.anchor=GridBagConstraints.LINE_START; date.setText(LocalDate.now().toString()); form.add(date, gc);

        gc.gridx=0;gc.gridy++;gc.anchor=GridBagConstraints.LINE_END; form.add(new JLabel("Notes:"), gc);
        gc.gridx=1;gc.anchor=GridBagConstraints.LINE_START; form.add(notes, gc);

        gc.gridx=0;gc.gridy++;gc.gridwidth=2;gc.anchor=GridBagConstraints.CENTER;
        JPanel actions = new JPanel();
        JButton add = new JButton("Add Transaction");
        JButton cancel = new JButton("Cancel");
        add.addActionListener(e -> onAdd());
        cancel.addActionListener(e -> controller.goToDashboard(controller.getCurrentUser()));
        actions.add(add); actions.add(cancel);
        form.add(actions, gc);

        form.setBackground(com.walletwatch.util.Theme.PANEL);
        add(form, BorderLayout.CENTER);

        type.addActionListener(e -> onTypeChanged());
        onTypeChanged();
    }

    public void resetForm(){
        type.setSelectedIndex(0);
        category.setText("");
        amount.setText("");
        date.setText(LocalDate.now().toString());
        notes.setText("");
    }

    private void onAdd(){
        String t = (String) type.getSelectedItem();
        String cat = category.getText().trim();
        if ("Expense".equals(t)) {
            String selected = getSelectedCategory();
            if (selected != null && !selected.isEmpty()) cat = selected;
        }
        String amt = amount.getText().trim();
        String d = date.getText().trim();
        String n = notes.getText().trim();
        if (cat.isEmpty() || amt.isEmpty() || d.isEmpty()) return;
        try {
            double a = Double.parseDouble(amt);
            java.time.LocalDate ld = parseFlexibleDate(d);
            if ("Income".equals(t)) {
                Income income = new Income(cat, a, java.sql.Date.valueOf(ld), n);
                controller.addIncome(income);
            } else {
                Expense expense = new Expense(cat, a, java.sql.Date.valueOf(ld), n);
                controller.addExpense(expense);
            }
            controller.goToDashboard(controller.getCurrentUser());
        } catch (Exception ignored) {}
    }

    private void onTypeChanged() {
        boolean isExpense = "Expense".equals(type.getSelectedItem());
        categoryButtons.setVisible(isExpense);
        category.setVisible(!isExpense); // for income, use free text source
        revalidate(); repaint();
    }

    private void buildCategoryButtons() {
        categoryButtons.setOpaque(false);
        categoryGroup.clearSelection();
        categoryButtons.removeAll();
        for (String c : expenseCategories) {
            JRadioButton rb = new JRadioButton(c);
            rb.setOpaque(false);
            rb.setForeground(java.awt.Color.WHITE);
            categoryGroup.add(rb);
            categoryButtons.add(rb);
        }
    }

    private String getSelectedCategory() {
        java.util.Enumeration<javax.swing.AbstractButton> e = categoryGroup.getElements();
        while (e.hasMoreElements()) {
            javax.swing.AbstractButton b = e.nextElement();
            if (b.isSelected()) return b.getText();
        }
        return null;
    }

    private java.time.LocalDate parseFlexibleDate(String input) {
        String s = input.trim();
        java.time.format.DateTimeFormatter[] fmts = new java.time.format.DateTimeFormatter[] {
            java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd"),
            java.time.format.DateTimeFormatter.ofPattern("MM/dd/yyyy"),
            java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy"),
            java.time.format.DateTimeFormatter.ISO_LOCAL_DATE
        };
        for (java.time.format.DateTimeFormatter f : fmts) {
            try { return java.time.LocalDate.parse(s, f); } catch (Exception ignored) {}
        }
        // last resort: today
        return java.time.LocalDate.now();
    }
}


