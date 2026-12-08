package com.canteen.ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;
import javax.swing.border.EmptyBorder;

/** Custom-painted rounded button, so it looks the same with any Look and Feel. */
public class RoundButton extends JButton {
    private Color base;
    private boolean hover;

    public RoundButton(String text, Color background, Color foreground) {
        super(text);
        this.base = background;
        setForeground(foreground);
        setFont(Theme.BOLD);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(9, 18, 9, 18));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
        });
    }

    public static RoundButton primary(String text) { return new RoundButton(text, Theme.ORANGE, Color.WHITE); }
    public static RoundButton dark(String text)    { return new RoundButton(text, Theme.NAVY, Color.WHITE); }
    public static RoundButton danger(String text)  { return new RoundButton(text, Theme.RED, Color.WHITE); }
    public static RoundButton light(String text)   { return new RoundButton(text, new Color(0xE9ECF3), Theme.NAVY); }

    public void setBase(Color c) { this.base = c; repaint(); }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color c = !isEnabled() ? new Color(0xD1D5DB) : (hover ? base.darker() : base);
        g2.setColor(c);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
        g2.dispose();
        super.paintComponent(g);
    }
}
