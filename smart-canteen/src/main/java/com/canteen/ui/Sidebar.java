package com.canteen.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/** Left navigation bar used by both dashboards. */
public class Sidebar extends JPanel {
    private final JPanel list = new JPanel();
    private final List<NavButton> buttons = new ArrayList<>();
    private final List<Runnable> actions = new ArrayList<>();

    public Sidebar(String brand, String tagline, String userName, String roleText, Runnable onLogout) {
        setLayout(new BorderLayout());
        setBackground(Theme.NAVY);
        setPreferredSize(new Dimension(230, 100));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBorder(new EmptyBorder(26, 22, 22, 22));
        JLabel b = Theme.label(brand, Theme.TITLE.deriveFont(20f), Color.WHITE);
        JLabel t = Theme.label(tagline, Theme.SMALL, new Color(0xA8B3D1));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(b);
        top.add(Box.createVerticalStrut(4));
        top.add(t);
        add(top, BorderLayout.NORTH);

        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBorder(new EmptyBorder(0, 12, 0, 12));
        add(list, BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setBorder(new EmptyBorder(14, 20, 22, 20));
        JLabel name = Theme.label(userName, Theme.BOLD, Color.WHITE);
        JLabel role = Theme.label(roleText, Theme.SMALL, new Color(0xA8B3D1));
        RoundButton logout = RoundButton.primary("Log out");
        logout.addActionListener(e -> onLogout.run());
        for (JLabel l : new JLabel[]{name, role}) l.setAlignmentX(Component.LEFT_ALIGNMENT);
        logout.setAlignmentX(Component.LEFT_ALIGNMENT);
        logout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        bottom.add(name);
        bottom.add(role);
        bottom.add(Box.createVerticalStrut(12));
        bottom.add(logout);
        add(bottom, BorderLayout.SOUTH);
    }

    /** @return index of the new item */
    public int addItem(String text, Runnable action) {
        NavButton btn = new NavButton(text);
        int index = buttons.size();
        buttons.add(btn);
        actions.add(action);
        btn.addActionListener(e -> select(index));
        list.add(btn);
        list.add(Box.createVerticalStrut(6));
        return index;
    }

    public void setItemText(int index, String text) { buttons.get(index).setText(text); }

    /** Highlights the item and runs its action (which shows the page). */
    public void select(int index) {
        for (int i = 0; i < buttons.size(); i++) buttons.get(i).setActive(i == index);
        actions.get(index).run();
    }

    private static class NavButton extends JButton {
        private boolean active;
        private boolean hover;

        NavButton(String text) {
            super(text);
            setForeground(Color.WHITE);
            setFont(Theme.BOLD.deriveFont(14f));
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(new EmptyBorder(0, 16, 0, 16));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            setPreferredSize(new Dimension(180, 44));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        void setActive(boolean a) { this.active = a; repaint(); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (active) {
                g2.setColor(Theme.ORANGE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            } else if (hover) {
                g2.setColor(Theme.NAVY_2);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
