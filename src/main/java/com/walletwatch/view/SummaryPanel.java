package com.walletwatch.view;

import com.walletwatch.controller.UIController;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * SummaryPanel shows monthly summary with selectable charts.
 * Bar and Pie charts now show categorical expenses.
 * Donut chart removed.
 */
public class SummaryPanel extends JPanel {
    private final UIController controller;

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Month", "Income", "Expense", "Balance"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };

    // Chart panels
    private final BarChartPanel barChart = new BarChartPanel();
    private final PieChartPanel pieChart = new PieChartPanel();
    private final LineChartPanel lineChart = new LineChartPanel();

    private final JPanel chartContainer = new JPanel(new CardLayout());

    public SummaryPanel(UIController controller) {
        this.controller = controller;
        com.walletwatch.util.Theme.applyDarkDefaults();
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        setBackground(com.walletwatch.util.Theme.BG);

        // Top section: header + chart selector
        JPanel topSection = new JPanel();
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));
        topSection.setBackground(com.walletwatch.util.Theme.PANEL);

        // Header with Back button
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(com.walletwatch.util.Theme.PANEL);
        header.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));

        JLabel title = new JLabel("Summary");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(com.walletwatch.util.Theme.TEXT);
        header.add(title, BorderLayout.WEST);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        JButton back = new JButton("← Back to Dashboard");
        back.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        back.addActionListener(e -> controller.goToDashboard(controller.getCurrentUser()));
        buttons.add(back);
        header.add(buttons, BorderLayout.EAST);

        topSection.add(header);

        // Chart selector
        JPanel chartSelectorPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        chartSelectorPanel.setBackground(com.walletwatch.util.Theme.PANEL);
        chartSelectorPanel.add(new JLabel("Select Chart: "));

        // Removed Donut Chart
        String[] charts = {"Bar Chart", "Pie Chart", "Line Chart"};
        JComboBox<String> chartCombo = new JComboBox<>(charts);
        chartSelectorPanel.add(chartCombo);
        topSection.add(chartSelectorPanel);

        add(topSection, BorderLayout.NORTH);

        // --- Chart container ---
        chartContainer.add(barChart, "Bar Chart");
        chartContainer.add(pieChart, "Pie Chart");
        chartContainer.add(lineChart, "Line Chart");
        add(chartContainer, BorderLayout.CENTER);

        // --- Table ---
        JTable table = new JTable(tableModel);
        JScrollPane sp = new JScrollPane(table);
        sp.getViewport().setBackground(com.walletwatch.util.Theme.PANEL);
        sp.setPreferredSize(new Dimension(0, 200));
        add(sp, BorderLayout.SOUTH);

        // --- ComboBox listener ---
        chartCombo.addActionListener(e -> {
            String selected = (String) chartCombo.getSelectedItem();
            CardLayout cl = (CardLayout) chartContainer.getLayout();
            cl.show(chartContainer, selected);
        });

        revalidate();
        repaint();
    }

    public void refresh() {
        // --- Table ---
        tableModel.setRowCount(0);
        Map<String, double[]> monthlyAgg = new LinkedHashMap<>();
        controller.getIncomes().forEach(i -> {
            String key = i.getDate().toLocalDate().withDayOfMonth(1).toString();
            monthlyAgg.computeIfAbsent(key, k -> new double[2])[0] += i.getAmount();
        });
        controller.getExpenses().forEach(ex -> {
            String key = ex.getDate().toLocalDate().withDayOfMonth(1).toString();
            monthlyAgg.computeIfAbsent(key, k -> new double[2])[1] += ex.getAmount();
        });

        NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("en","IN"));
        for (var e : monthlyAgg.entrySet()) {
            double inc = e.getValue()[0], exp = e.getValue()[1];
            tableModel.addRow(new Object[]{e.getKey(), nf.format(inc), nf.format(exp), nf.format(inc-exp)});
        }

        // --- Expense categories ---
        String[] categories = {"Other","Food","Leisure","Household","Clothing","Education","Healthcare"};
        Map<String, Double> categoryData = new LinkedHashMap<>();
        for (String cat : categories) {
            double sum = controller.getExpenses().stream()
                    .filter(ex -> ex.getCategory().equals(cat))
                    .mapToDouble(ex -> ex.getAmount())
                    .sum();
            categoryData.put(cat, sum);  // include zero values
        }

        // --- Charts ---
        barChart.setData(categoryData);
        pieChart.setData(categoryData);

        // --- Line Chart ---
        Map<String, Map<Integer, Double>> monthlyLineData = new LinkedHashMap<>();
        for (int i = 0; i < 3; i++) {
            YearMonth month = YearMonth.now().minusMonths(i);
            String monthLabel = month.getMonth().name() + " " + month.getYear();
            Map<Integer, Double> dailyExpenses = controller.getDailyExpensesByMonth(month.getYear(), month.getMonthValue());
            if (!dailyExpenses.isEmpty()) monthlyLineData.put(monthLabel, dailyExpenses);
        }
        lineChart.setData(monthlyLineData);

        revalidate();
        repaint();
    }
}
