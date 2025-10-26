package com.walletwatch.view;

import com.walletwatch.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Arc2D;
import java.util.LinkedHashMap;
import java.util.Map;

/** Pie chart with percentage labels outside and right-aligned legend. */
public class PieChartPanel extends JPanel {
    private final Map<String, Double> data = new LinkedHashMap<>();
    private final Color[] colors = new Color[]{
        new Color(0x66,0x99,0xCC), new Color(0xFF,0x99,0x66), new Color(0x99,0xCC,0x66),
        new Color(0xCC,0x66,0x99), new Color(0x66,0xCC,0x99), new Color(0xCC,0x99,0x66),
        new Color(0x99,0x66,0xCC), new Color(0x66,0x99,0x66), new Color(0x99,0x66,0x66)
    };

    public PieChartPanel() {
        setOpaque(true);
        setBackground(Theme.PANEL);
    }

    public void setData(Map<String, Double> values) {
        data.clear();
        data.putAll(values);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (data.isEmpty()) return;

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int padding = 40;
        int legendWidth = 150;

        // Center the pie in the available space
        int availableWidth = getWidth() - padding - legendWidth;
        int size = Math.min(availableWidth, getHeight() - padding);
        int x = padding + (availableWidth - size) / 2;
        int y = (getHeight() - size) / 2;

        // Filter out zero values
        Map<String, Double> filtered = new LinkedHashMap<>();
        data.forEach((k,v) -> { if (v > 0) filtered.put(k,v); });

        double total = filtered.values().stream().mapToDouble(Double::doubleValue).sum();
        if (total <= 0) return;

        double start = -90;
        int idx = 0;
        int radius = size / 2;
        int cx = x + radius;
        int cy = y + radius;

        g2.setStroke(new BasicStroke(2f));
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        // Draw slices and labels
        for (Map.Entry<String, Double> e : filtered.entrySet()) {
            double value = e.getValue();
            double angle = (value / total) * 360.0;

            g2.setColor(colors[idx % colors.length]);
            g2.fill(new Arc2D.Double(x, y, size, size, start, angle, Arc2D.PIE));

            // Label position outside the pie
            double mid = Math.toRadians(start + angle / 2.0);
            int lx = cx + (int)(Math.cos(mid) * (radius + 25));
            int ly = cy + (int)(Math.sin(mid) * (radius + 25));

            double percent = value / total * 100;
            String label = String.format("%s %.1f%%", e.getKey(), percent);

            // Adjust text alignment by quadrant
            int tx = lx + (Math.cos(mid) >= 0 ? 0 : -g2.getFontMetrics().stringWidth(label));
            int ty = ly + g2.getFontMetrics().getAscent()/2;

            g2.setColor(Color.WHITE);
            g2.drawLine(cx + (int)(Math.cos(mid) * radius), cy + (int)(Math.sin(mid) * radius), lx, ly);
            g2.drawString(label, tx, ty);

            start += angle;
            idx++;
        }

        // Draw legend far to the right, including zero-value categories
        int legendX = getWidth() - legendWidth + 10;
        int legendY = y;
        int boxSize = 15;
        int gap = 8;
        idx = 0;
        for (String key : data.keySet()) {
            g2.setColor(colors[idx % colors.length]);
            g2.fillRect(legendX, legendY + idx * (boxSize + gap), boxSize, boxSize);
            g2.setColor(Color.WHITE);
            g2.drawString(key, legendX + boxSize + 6, legendY + idx * (boxSize + gap) + boxSize - 3);
            idx++;
        }
    }
}
