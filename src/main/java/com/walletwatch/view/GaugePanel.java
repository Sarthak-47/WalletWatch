package com.walletwatch.view;

import com.walletwatch.util.Theme;
import javax.swing.JPanel;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Color;
import java.awt.BasicStroke;

/** Clean semicircular gauge for budget vs spent (no dots or labels). */
public class GaugePanel extends JPanel {
    private double spent;
    private double budget;

    public GaugePanel() {
        setOpaque(true);
        setBackground(Theme.PANEL);
    }

    public void setValues(double spent, double budget) {
        this.spent = Math.max(0, spent);
        this.budget = Math.max(0, budget);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int size = Math.min(w, h * 2) - 24; // semicircle width
        int stroke = Math.max(16, (int)(size * 0.10));
        int d = size - stroke;
        int x = (w - d) / 2;
        int y = (h - d / 2) - 6;

        // Use CAP_BUTT to avoid dots
        g2.setStroke(new BasicStroke(stroke, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));

        // Background arc (full semicircle)
        g2.setColor(new Color(60, 60, 70));
        g2.drawArc(x, y, d, d, 180, 180);

        // Foreground arc (spent portion)
        double pct = budget <= 0 ? 0 : Math.min(1.0, spent / budget);
        int angle = (int) Math.round(180 * pct);
        g2.setColor(new Color(0xFF, 0x66, 0x66));
        g2.drawArc(x, y, d, d, 180, angle);

        // Remaining arc (green portion)
        g2.setColor(new Color(0x66, 0xCC, 0x88));
        g2.drawArc(x, y, d, d, 180 + angle, 180 - angle);
    }
}
