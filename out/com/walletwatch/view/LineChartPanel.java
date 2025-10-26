package com.walletwatch.view;

import javax.swing.JPanel;
import java.awt.*;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.util.*;
import java.util.List;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.YearMonth;

/**
 * LineChartPanel displays daily expense trends for multiple months with different colored lines.
 */
public class LineChartPanel extends JPanel {
    private Map<String, Map<Integer, Double>> monthlyData = new LinkedHashMap<>();
    private String title = "Daily Expense Trends";
    private double maxValue = 0;
    private Color[] lineColors = {
        new Color(0xFF, 0x66, 0x66), // Red
        new Color(0x66, 0xCC, 0x88), // Green
        new Color(0x6F, 0x4B, 0xD8), // Purple
        new Color(0xFF, 0xB3, 0x66), // Orange
        new Color(0x66, 0xCC, 0xFF), // Blue
        new Color(0xFF, 0x99, 0xCC), // Pink
        new Color(0x99, 0xFF, 0x99), // Light Green
        new Color(0xFF, 0xFF, 0x99)  // Yellow
    };

    public LineChartPanel() {
        setBackground(com.walletwatch.util.Theme.PANEL);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }

    public void setTitle(String title) {
        this.title = title;
        repaint();
    }

    public void setData(Map<String, Map<Integer, Double>> data) {
        this.monthlyData = new LinkedHashMap<>(data);
        calculateMaxValue();
        repaint();
    }

    public void addMonthData(String monthLabel, Map<Integer, Double> dailyExpenses) {
        monthlyData.put(monthLabel, new LinkedHashMap<>(dailyExpenses));
        calculateMaxValue();
        repaint();
    }

    public void clearData() {
        monthlyData.clear();
        maxValue = 0;
        repaint();
    }

    private void calculateMaxValue() {
        maxValue = 0;
        for (Map<Integer, Double> monthData : monthlyData.values()) {
            for (Double value : monthData.values()) {
                if (value > maxValue) {
                    maxValue = value;
                }
            }
        }
        // Add some padding
        maxValue *= 1.1;
        if (maxValue == 0) maxValue = 100; // Default max for empty data
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        int padding = 40;
        int chartWidth = width - 2 * padding;
        int chartHeight = height - 2 * padding;

        // Draw background
        g2d.setColor(com.walletwatch.util.Theme.PANEL);
        g2d.fillRect(0, 0, width, height);

        if (monthlyData.isEmpty()) {
            drawNoDataMessage(g2d, width, height);
            return;
        }

        // Draw title
        g2d.setColor(com.walletwatch.util.Theme.TEXT);
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 16));
        FontMetrics titleMetrics = g2d.getFontMetrics();
        int titleX = (width - titleMetrics.stringWidth(title)) / 2;
        g2d.drawString(title, titleX, 25);

        // Draw chart area
        g2d.setColor(com.walletwatch.util.Theme.TEXT);
        g2d.drawRect(padding, padding, chartWidth, chartHeight);

        // Draw grid lines and labels
        drawGridAndLabels(g2d, padding, chartWidth, chartHeight);

        // Draw lines for each month
        drawDataLines(g2d, padding, chartWidth, chartHeight);

        // Draw legend
        drawLegend(g2d, width, height);

        g2d.dispose();
    }

    private void drawNoDataMessage(Graphics2D g2d, int width, int height) {
        g2d.setColor(com.walletwatch.util.Theme.TEXT);
        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        FontMetrics metrics = g2d.getFontMetrics();
        String message = "No data available";
        int x = (width - metrics.stringWidth(message)) / 2;
        int y = height / 2;
        g2d.drawString(message, x, y);
    }

    private void drawGridAndLabels(Graphics2D g2d, int padding, int chartWidth, int chartHeight) {
        g2d.setColor(new Color(60, 60, 60));
        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 10));

        // Horizontal grid lines (Y-axis)
        int numHorizontalLines = 5;
        for (int i = 0; i <= numHorizontalLines; i++) {
            int y = padding + (i * chartHeight) / numHorizontalLines;
            g2d.drawLine(padding, y, padding + chartWidth, y);
            
            // Y-axis labels
            double value = maxValue - (i * maxValue) / numHorizontalLines;
            String label = formatCurrency(value);
            FontMetrics metrics = g2d.getFontMetrics();
            g2d.drawString(label, padding - metrics.stringWidth(label) - 5, y + metrics.getHeight() / 2);
        }

        // Vertical grid lines (X-axis) - days of month
        int maxDays = 31;
        int numVerticalLines = Math.min(10, maxDays);
        for (int i = 0; i <= numVerticalLines; i++) {
            int x = padding + (i * chartWidth) / numVerticalLines;
            g2d.drawLine(x, padding, x, padding + chartHeight);
            
            // X-axis labels
            int day = (i * maxDays) / numVerticalLines;
            String label = String.valueOf(day);
            FontMetrics metrics = g2d.getFontMetrics();
            g2d.drawString(label, x - metrics.stringWidth(label) / 2, padding + chartHeight + 15);
        }

        // Axis labels
        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        g2d.drawString("Days of Month", padding + chartWidth / 2 - 40, padding + chartHeight + 35);
        
        // Rotate for Y-axis label
        g2d.rotate(-Math.PI / 2);
        g2d.drawString("Amount", -padding - chartHeight / 2 - 20, 15);
        g2d.rotate(Math.PI / 2);
    }

    private void drawDataLines(Graphics2D g2d, int padding, int chartWidth, int chartHeight) {
        int colorIndex = 0;
        
        for (Map.Entry<String, Map<Integer, Double>> monthEntry : monthlyData.entrySet()) {
            String monthLabel = monthEntry.getKey();
            Map<Integer, Double> dailyData = monthEntry.getValue();
            
            if (dailyData.isEmpty()) continue;
            
            Color lineColor = lineColors[colorIndex % lineColors.length];
            g2d.setColor(lineColor);
            g2d.setStroke(new BasicStroke(2.5f));
            
            List<Point2D> points = new ArrayList<>();
            
            // Convert data to chart coordinates
            for (Map.Entry<Integer, Double> dayEntry : dailyData.entrySet()) {
                int day = dayEntry.getKey();
                double value = dayEntry.getValue();
                
                int x = padding + (day * chartWidth) / 31;
                int y = padding + chartHeight - (int) ((value / maxValue) * chartHeight);
                
                points.add(new Point2D.Double(x, y));
            }
            
            // Draw line connecting points
            if (points.size() > 1) {
                for (int i = 0; i < points.size() - 1; i++) {
                    Point2D p1 = points.get(i);
                    Point2D p2 = points.get(i + 1);
                    g2d.draw(new Line2D.Double(p1, p2));
                }
            }
            
            // Draw points
            g2d.setStroke(new BasicStroke(1.0f));
            for (Point2D point : points) {
                g2d.fillOval((int) point.getX() - 3, (int) point.getY() - 3, 6, 6);
            }
            
            colorIndex++;
        }
    }

    private void drawLegend(Graphics2D g2d, int width, int height) {
        if (monthlyData.isEmpty()) return;
        
        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        int legendX = width - 150;
        int legendY = 50;
        int colorIndex = 0;
        
        for (String monthLabel : monthlyData.keySet()) {
            Color lineColor = lineColors[colorIndex % lineColors.length];
            
            // Draw colored line
            g2d.setColor(lineColor);
            g2d.setStroke(new BasicStroke(2.5f));
            g2d.drawLine(legendX, legendY, legendX + 20, legendY);
            
            // Draw month label
            g2d.setColor(com.walletwatch.util.Theme.TEXT);
            g2d.drawString(monthLabel, legendX + 25, legendY + 4);
            
            legendY += 20;
            colorIndex++;
        }
    }

    private String formatCurrency(double amount) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));
        return nf.format(amount);
    }
}
