package com.walletwatch.view;

import com.walletwatch.controller.UIController;
import com.walletwatch.model.Expense;
import com.walletwatch.model.Income;
import com.walletwatch.model.User;

import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JScrollPane;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.BorderFactory;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridBagLayout;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.awt.Color;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.text.NumberFormat;

/**
 * Dashboard redesigned: month filter, stat cards, donut and gauge, and table.
 */
public class DashboardPanel extends JPanel {
    private final UIController controller;

    // Header & filters
    private final JLabel welcome = new JLabel();
    private final JComboBox<YearMonth> monthBox = new JComboBox<>();
    private double budget = 10000.0; // editable via button

    // Stat cards
    private final StatCard incomeCard = new StatCard("Income", new Color(0x66,0xCC,0x88));
    private final StatCard expenseCard = new StatCard("Expense", new Color(0xFF,0x66,0x66));
    private final StatCard cashCard = new StatCard("Cash in hand", new Color(0x6F,0x4B,0xD8));
    private final StatCard countCard = new StatCard("No of transactions", new Color(0xFF,0xB3,0x66));

    // Charts
    private final DonutChartPanel donut = new DonutChartPanel();
    private final GaugePanel gauge = new GaugePanel();

    private final DefaultTableModel model = new DefaultTableModel(new Object[]{"Type","Category/Source","Amount","Date","Notes"}, 0) {
        public boolean isCellEditable(int r,int c){return false;}
    };

    public DashboardPanel(UIController controller) {
        this.controller = controller;
        com.walletwatch.util.Theme.applyDarkDefaults();
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        setBackground(com.walletwatch.util.Theme.BG);

        // Header: title, month selector, actions
        JPanel header = new JPanel(new GridBagLayout());
        GridBagConstraints hg = new GridBagConstraints();
        hg.insets = new Insets(6,6,6,6);
        hg.gridx=0;hg.gridy=0;hg.anchor=GridBagConstraints.LINE_START; header.add(welcome, hg);

        // Month box with last 12 months
        for (int i=0;i<12;i++) monthBox.addItem(YearMonth.now().minusMonths(i));
        monthBox.setRenderer((list, value, index, isSelected, cellHasFocus) -> {
            JLabel l = new JLabel(value.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + value.getYear());
            l.setOpaque(true);
            l.setBackground(isSelected ? new Color(40,40,48) : com.walletwatch.util.Theme.PANEL);
            l.setForeground(com.walletwatch.util.Theme.TEXT);
            l.setBorder(BorderFactory.createEmptyBorder(2,8,2,8));
            return l;
        });
        hg.gridx=1;hg.gridy=0;hg.anchor=GridBagConstraints.LINE_START; header.add(monthBox, hg);

        hg.gridx=2;hg.gridy=0;hg.anchor=GridBagConstraints.LINE_END;
        JPanel actions = new JPanel();
        JButton addBtn = new JButton("Add Transaction");
        JButton summaryBtn = new JButton("View Summary");
        addBtn.addActionListener(e -> controller.goToAddTransaction());
        summaryBtn.addActionListener(e -> controller.goToSummary());
        actions.add(addBtn); actions.add(summaryBtn);
        header.add(actions, hg);
        header.setBackground(com.walletwatch.util.Theme.PANEL);
        add(header, BorderLayout.NORTH);

        // Middle: stat cards row and charts row
        JPanel middle = new JPanel(new BorderLayout());

        JPanel cards = new JPanel(new java.awt.GridLayout(1,4,12,12));
        cards.add(incomeCard); cards.add(expenseCard); cards.add(cashCard); cards.add(countCard);
        cards.setBackground(com.walletwatch.util.Theme.BG);
        middle.add(cards, BorderLayout.NORTH);

        JPanel charts = new JPanel(new java.awt.GridLayout(1,2,12,12));
        donut.setPreferredSize(new java.awt.Dimension(360, 260));
        gauge.setPreferredSize(new java.awt.Dimension(360, 260));
        charts.add(donut); charts.add(gauge);
        charts.setBackground(com.walletwatch.util.Theme.BG);
        middle.add(charts, BorderLayout.CENTER);

        add(middle, BorderLayout.CENTER);

        // Bottom: transactions table
        JTable table = new JTable(model);
        JScrollPane sp = new JScrollPane(table);
        sp.getViewport().setBackground(com.walletwatch.util.Theme.PANEL);
        add(sp, BorderLayout.SOUTH);

        monthBox.addActionListener(e -> refresh());
    }

    public void refresh() {
        User user = controller.getCurrentUser();
        welcome.setText("Dashboard");

        // Filter by selected month
        YearMonth ym = (YearMonth) monthBox.getSelectedItem();
        if (ym == null) ym = YearMonth.now();

        // Totals and table
        model.setRowCount(0);
        double incomeSum = 0, expenseSum = 0;
        int txCount = 0;
        
        // Get incomes for the selected month
        List<Income> incomes = controller.getIncomesByMonth(ym.getYear(), ym.getMonthValue());
        for (Income i : incomes) {
            model.addRow(new Object[]{"Income", i.getSource(), format(i.getAmount()), i.getDate().toString(), i.getNotes()});
            incomeSum += i.getAmount();
            txCount++;
        }
        
        // Get expenses for the selected month
        Map<String, Double> category = new LinkedHashMap<>();
        List<Expense> expenses = controller.getExpensesByMonth(ym.getYear(), ym.getMonthValue());
        for (Expense ex : expenses) {
            model.addRow(new Object[]{"Expense", ex.getCategory(), format(ex.getAmount()), ex.getDate().toString(), ex.getNotes()});
            expenseSum += ex.getAmount();
            txCount++;
            category.merge(ex.getCategory(), ex.getAmount(), Double::sum);
        }

        // Update cards
        incomeCard.setValueText(format(incomeSum));
        expenseCard.setValueText(format(expenseSum));
        cashCard.setValueText(format(incomeSum - expenseSum));
        countCard.setValueText(String.valueOf(txCount));

        // Charts
        donut.setData(category);
        gauge.setValues(expenseSum, budget);
    }

    private String format(double amount){
        return NumberFormat.getCurrencyInstance(new Locale("en","IN")).format(amount);
    }
}


