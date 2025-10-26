package com.walletwatch.view;

import com.walletwatch.util.Theme;

import javax.swing.JPanel;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Color;
import java.awt.Font;
import java.util.LinkedHashMap;
import java.util.Map;

/** Simple bar chart panel for totals or category breakdowns. */
public class BarChartPanel extends JPanel {
    private final Map<String, Double> data = new LinkedHashMap<>();
    private final Color[] colors = new Color[]{
        new Color(0x6F,0x9A,0xD8), new Color(0xFF,0x99,0x66), new Color(0x99,0xCC,0x66),
        new Color(0xCC,0x66,0x99), new Color(0x66,0xCC,0x99), new Color(0xCC,0x99,0x66)
    };
    private java.util.List<BarInfo> bars = new java.util.ArrayList<>();

    public BarChartPanel() {
        setOpaque(true);
        setBackground(Theme.PANEL);
    }

    public void setData(Map<String, Double> values) {
        data.clear();
        if (values != null) data.putAll(values);
        repaint();
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        g2.setColor(Color.WHITE);

        if (data.isEmpty()) return;

        int padding = 20;
        int w = getWidth();
        int h = getHeight();
        int chartW = w - padding * 2;
        int chartH = h - padding * 3; // leave space for labels
        int x0 = padding;
        int y0 = padding;

        double max = data.values().stream().mapToDouble(Double::doubleValue).max().orElse(1.0);
        double sum = data.values().stream().mapToDouble(Double::doubleValue).sum();
        int n = data.size();
        int gap = 10;
        int barW = Math.max(12, (chartW - (gap * (n + 1))) / n);
        int i = 0;
        bars.clear();
        for (Map.Entry<String, Double> e : data.entrySet()) {
            double v = e.getValue();
            int barH = (int) Math.round((v / max) * chartH);
            int bx = x0 + gap + i * (barW + gap);
            int by = y0 + chartH - barH;
            g2.setColor(colors[i % colors.length]);
            g2.fillRect(bx, by, barW, barH);

            // value label above bar
            g2.setColor(Color.WHITE);
            String val = shortValue(v);
            String pct = sum > 0 ? String.format(" (%.0f%%)", (v / sum) * 100.0) : "";
            int tw = g2.getFontMetrics().stringWidth(val);
            String label = val + pct;
            tw = g2.getFontMetrics().stringWidth(label);
            g2.drawString(label, bx + (barW - tw) / 2, by - 4);

            // x-axis label
            String key = e.getKey();
            tw = g2.getFontMetrics().stringWidth(key);
            int tx = bx + (barW - tw) / 2;
            int ty = y0 + chartH + g2.getFontMetrics().getAscent() + 6;
            g2.drawString(key, tx, ty);

            // store for tooltip hit testing
            bars.add(new BarInfo(new java.awt.Rectangle(bx, by, barW, barH), key, v));
            i++;
        }
    }

    private String shortValue(double v) {
        // Compact INR-like formatting
        if (v >= 1_00_00_000) return String.format("%.1fCr", v / 1_00_00_000.0);
        if (v >= 1_00_000) return String.format("%.1fL", v / 1_00_000.0);
        if (v >= 1_000) return String.format("%.1fk", v / 1_000.0);
        return String.format("%.0f", v);
    }

    private static class BarInfo {
        final java.awt.Rectangle rect; final String key; final double value;
        BarInfo(java.awt.Rectangle r, String k, double v){ this.rect=r; this.key=k; this.value=v; }
    }

    {
        // install tooltip behavior
        setToolTipText("");
        addMouseMotionListener(new java.awt.event.MouseMotionAdapter(){
            public void mouseMoved(java.awt.event.MouseEvent e){
                java.text.NumberFormat nf = java.text.NumberFormat.getCurrencyInstance(new java.util.Locale("en","IN"));
                for (BarInfo b : bars) if (b.rect.contains(e.getPoint())) { setToolTipText("<html>"+b.key+": "+nf.format(b.value)+"</html>"); return; }
                setToolTipText(null);
            }
        });
    }
}


