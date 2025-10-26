package com.walletwatch.view;

import com.walletwatch.controller.UIController;

import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JButton;
import javax.swing.JTable;
import javax.swing.JScrollPane;
import javax.swing.BorderFactory;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridBagLayout;
import java.awt.GridBagConstraints;
import java.awt.Insets;

/**
 * SummaryPanel shows a simple monthly summary and a placeholder for a pie chart.
 */
public class SummaryPanel extends JPanel {
    private final UIController controller;
    private final DefaultTableModel model = new DefaultTableModel(new Object[]{"Month","Income","Expense","Balance"},0) {
        public boolean isCellEditable(int r,int c){return false;}
    };
    private final LineChartPanel lineChart = new LineChartPanel();

    public SummaryPanel(UIController controller) {
        this.controller = controller;
        com.walletwatch.util.Theme.applyDarkDefaults();
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        setBackground(com.walletwatch.util.Theme.BG);

        JPanel top = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6,6,6,6);
        gc.gridx=0;gc.gridy=0; top.add(new JLabel("Summary"), gc);
        gc.gridx=1; JButton export = new JButton("Export CSV (coming soon)"); export.setEnabled(false); top.add(export, gc);
        gc.gridx=2; JButton back = new JButton("Back to Dashboard"); back.addActionListener(e -> controller.goToDashboard(controller.getCurrentUser())); top.add(back, gc);
        top.setBackground(com.walletwatch.util.Theme.PANEL);
        add(top, BorderLayout.NORTH);

        // Top: Line chart for monthly expense comparison
        lineChart.setTitle("Daily Expense Trends - Last 3 Months");
        lineChart.setPreferredSize(new java.awt.Dimension(800, 300));
        add(lineChart, BorderLayout.NORTH);

        // Bottom: Left and Right panels
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(com.walletwatch.util.Theme.BG);

        // Left: totals bar (Income vs Expense)
        JPanel leftWrap = new JPanel(new java.awt.GridBagLayout());
        leftWrap.setBackground(com.walletwatch.util.Theme.PANEL);
        BarChartPanel totalsBar = new BarChartPanel();
        totalsBar.setPreferredSize(new java.awt.Dimension(300, 260));
        leftWrap.add(totalsBar, new java.awt.GridBagConstraints());
        bottomPanel.add(leftWrap, BorderLayout.WEST);

        // Right: category bar + legend
        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(com.walletwatch.util.Theme.PANEL);
        BarChartPanel categoryBar = new BarChartPanel();
        categoryBar.setPreferredSize(new java.awt.Dimension(300, 260));
        right.add(categoryBar, BorderLayout.CENTER);
        javax.swing.JTextArea legend = new javax.swing.JTextArea();
        legend.setEditable(false);
        legend.setOpaque(true);
        legend.setBackground(com.walletwatch.util.Theme.PANEL);
        legend.setForeground(com.walletwatch.util.Theme.TEXT);
        legend.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
        right.add(legend, BorderLayout.SOUTH);
        bottomPanel.add(right, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.CENTER);

        JTable table = new JTable(model);
        JScrollPane sp = new JScrollPane(table);
        sp.getViewport().setBackground(com.walletwatch.util.Theme.PANEL);
        add(sp, BorderLayout.SOUTH);
    }

    public void refresh() {
        model.setRowCount(0);
        // Simple aggregation by month from in-memory data (mock demonstration)
        java.util.Map<String,double[]> agg = new java.util.LinkedHashMap<>();
        controller.getIncomes().forEach(i -> {
            String key = i.getDate().toLocalDate().withDayOfMonth(1).toString();
            agg.computeIfAbsent(key, k -> new double[2])[0] += i.getAmount();
        });
        controller.getExpenses().forEach(ex -> {
            String key = ex.getDate().toLocalDate().withDayOfMonth(1).toString();
            agg.computeIfAbsent(key, k -> new double[2])[1] += ex.getAmount();
        });
        java.text.NumberFormat nf = java.text.NumberFormat.getCurrencyInstance(new java.util.Locale("en","IN"));
        for (var e : agg.entrySet()) {
            double inc = e.getValue()[0]; double exp = e.getValue()[1];
            model.addRow(new Object[]{e.getKey(), nf.format(inc), nf.format(exp), nf.format(inc-exp)});
        }

        // Update pie with Expense vs Income for current period total
        double incTotal = controller.getIncomes().stream().mapToDouble(v -> v.getAmount()).sum();
        double expTotal = controller.getExpenses().stream().mapToDouble(v -> v.getAmount()).sum();
        java.util.Map<String, Double> pieData = new java.util.LinkedHashMap<>();
        if (incTotal > 0) pieData.put("Income", incTotal);
        if (expTotal > 0) pieData.put("Expense", expTotal);
        java.awt.Component west = ((java.awt.BorderLayout)getLayout()).getLayoutComponent(java.awt.BorderLayout.WEST);
        BarChartPanel totals = (BarChartPanel)((javax.swing.JPanel)west).getComponent(0);
        totals.setData(pieData);

        // Category pie + legend
        java.util.Map<String, Double> category = new java.util.LinkedHashMap<>();
        controller.getExpenses().forEach(ex -> category.merge(ex.getCategory(), ex.getAmount(), Double::sum));
        java.awt.Component east = ((java.awt.BorderLayout)getLayout()).getLayoutComponent(java.awt.BorderLayout.EAST);
        BarChartPanel catBar = (BarChartPanel)((javax.swing.JPanel)east).getComponent(0);
        catBar.setData(category);
        javax.swing.JTextArea legendRef = (javax.swing.JTextArea)((javax.swing.JPanel)east).getComponent(1);
        java.text.NumberFormat nf2 = java.text.NumberFormat.getCurrencyInstance(new java.util.Locale("en","IN"));
        StringBuilder sb = new StringBuilder();
        category.forEach((k,v)-> sb.append(k).append(": ").append(nf2.format(v)).append("\n"));
        legendRef.setText(sb.toString());

        // Update line chart with last 3 months of data
        updateLineChart();
    }
    
    private void updateLineChart() {
        java.util.Map<String, java.util.Map<Integer, Double>> monthlyData = new java.util.LinkedHashMap<>();
        
        // Get data for last 3 months
        for (int i = 0; i < 3; i++) {
            java.time.YearMonth month = java.time.YearMonth.now().minusMonths(i);
            String monthLabel = month.getMonth().getDisplayName(java.time.format.TextStyle.SHORT, java.util.Locale.ENGLISH) + " " + month.getYear();
            
            java.util.Map<Integer, Double> dailyExpenses = controller.getDailyExpensesByMonth(month.getYear(), month.getMonthValue());
            if (!dailyExpenses.isEmpty()) {
                monthlyData.put(monthLabel, dailyExpenses);
            }
        }
        
        lineChart.setData(monthlyData);
    }
}


