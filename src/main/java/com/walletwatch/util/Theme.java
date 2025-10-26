package com.walletwatch.util;

import java.awt.Color;
import java.awt.Font;
import javax.swing.JComponent;
import javax.swing.UIManager;

/** Shared dark theme colors and helpers. */
public class Theme {
    public static final Color BG = new Color(0x0F,0x0F,0x12);           // near-black
    public static final Color PANEL = new Color(0x17,0x18,0x1E);        // dark panel
    public static final Color TEXT = new Color(0xEE,0xEE,0xEE);         // light text
    public static final Color PURPLE = new Color(0x6F,0x4B,0xD8);       // primary accent
    public static final Color DARK_BLUE = new Color(0x1B,0x2A,0x4A);    // secondary accent
    public static final Color ACCENT = PURPLE;
    public static final Font  BASE_FONT = new Font("Segoe UI", Font.PLAIN, 13);

    public static void applyDarkDefaults() {
        UIManager.put("Panel.background", PANEL);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Table.background", PANEL);
        UIManager.put("Table.foreground", TEXT);
        UIManager.put("Table.gridColor", new Color(60,60,60));
        UIManager.put("Table.selectionBackground", new Color(55,55,55));
        UIManager.put("Table.selectionForeground", TEXT);
        UIManager.put("ScrollPane.background", PANEL);
        UIManager.put("TextField.background", new Color(32,32,32));
        UIManager.put("TextField.foreground", TEXT);
        UIManager.put("PasswordField.background", new Color(32,32,32));
        UIManager.put("PasswordField.foreground", TEXT);
        UIManager.put("ComboBox.background", new Color(32,32,32));
        UIManager.put("ComboBox.foreground", TEXT);
        UIManager.put("Button.background", ACCENT);
        UIManager.put("Button.foreground", Color.WHITE);
    }

    public static void tint(JComponent c) {
        c.setBackground(PANEL);
        c.setForeground(TEXT);
        c.setFont(BASE_FONT);
    }
}


