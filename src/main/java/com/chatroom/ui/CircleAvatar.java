package com.chatroom.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;

public class CircleAvatar extends JComponent {
    private int size;
    private String text;
    private Color bgColor;

    public CircleAvatar(int size, String text, Color bgColor) {
        this.size = size;
        this.text = text != null && !text.isEmpty() ? text.substring(0, 1).toUpperCase() : "?";
        this.bgColor = bgColor;
        setPreferredSize(new Dimension(size, size));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw circle
        g2.setColor(bgColor);
        g2.fill(new Ellipse2D.Double(0, 0, size - 1, size - 1));

        // Draw text
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, size / 2));
        FontMetrics fm = g2.getFontMetrics();
        int x = (size - fm.stringWidth(text)) / 2;
        int y = ((size - fm.getHeight()) / 2) + fm.getAscent();
        g2.drawString(text, x, y);

        g2.dispose();
    }
}
