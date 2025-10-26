package com.walletwatch.view;

import com.walletwatch.util.Theme;

import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.BorderFactory;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

/** Compact summary tile with title and a prominent value. */
public class StatCard extends JPanel {
    private final JLabel titleLabel = new JLabel();
    private final JLabel valueLabel = new JLabel();

    public StatCard(String title, Color accent) {
        setLayout(new BorderLayout());
        setBackground(Theme.PANEL);
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(2,2,2,2, new Color(40,40,48)),
            BorderFactory.createEmptyBorder(14,14,14,14)
        ));

        titleLabel.setText(title);
        titleLabel.setForeground(new Color(200,200,210));
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        valueLabel.setForeground(accent);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));

        add(titleLabel, BorderLayout.NORTH);
        add(valueLabel, BorderLayout.CENTER);
    }

    public void setValueText(String text) {
        valueLabel.setText(text);
    }
}


