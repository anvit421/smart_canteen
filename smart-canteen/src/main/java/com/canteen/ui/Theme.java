package com.canteen.ui;

import com.canteen.model.OrderStatus;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Colours, fonts and small helpers so every screen looks the same (dark navy + white + orange). */
public final class Theme {
    public static final Color NAVY = new Color(0x0F1B3D);
    public static final Color NAVY_2 = new Color(0x1B2B5A);
    public static final Color ORANGE = new Color(0xFF7A1A);
    public static final Color ORANGE_DARK = new Color(0xE06500);
    public static final Color ORANGE_SOFT = new Color(0xFFF1E5);
    public static final Color BG = new Color(0xF4F6FA);
    public static final Color TEXT = new Color(0x1F2937);
    public static final Color MUTED = new Color(0x6B7280);
    public static final Color BORDER = new Color(0xE5E7EB);
    public static final Color GREEN = new Color(0x16A34A);
    public static final Color RED = new Color(0xDC2626);
    public static final Color BLUE = new Color(0x2563EB);
    public static final Color AMBER = new Color(0xD97706);

    public static final Font TITLE = new Font(Font.SANS_SERIF, Font.BOLD, 24);
    public static final Font H2 = new Font(Font.SANS_SERIF, Font.BOLD, 17);
    public static final Font BOLD = new Font(Font.SANS_SERIF, Font.BOLD, 13);
    public static final Font BODY = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    public static final Font SMALL = new Font(Font.SANS_SERIF, Font.PLAIN, 12);

    public static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private Theme() { }

    /** Uses FlatLaf if it is on the classpath (Maven adds it); otherwise the normal Swing look. */
    public static void installLookAndFeel() {
        try {
            UIManager.put("defaultFont", BODY);
            UIManager.put("Button.arc", 12);
            UIManager.put("Component.arc", 10);
            UIManager.put("TextComponent.arc", 10);
            UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf");
        } catch (Exception e) {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
                // keep the default look
            }
        }
    }

    // ---------------- small component factories ----------------

    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    public static JTextField field() {
        JTextField f = new JTextField();
        styleInput(f);
        return f;
    }

    public static JPasswordField password() {
        JPasswordField f = new JPasswordField();
        styleInput(f);
        return f;
    }

    public static void styleInput(JTextField f) {
        f.setFont(BODY);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true), new EmptyBorder(8, 10, 8, 10)));
    }

    /** A caption above an input: "Email" / [text field]. */
    public static JPanel fieldGroup(String caption, JComponent input) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel l = label(caption, BOLD, TEXT);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        input.setAlignmentX(Component.LEFT_ALIGNMENT);
        input.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        p.add(l);
        p.add(javax.swing.Box.createVerticalStrut(5));
        p.add(input);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }

    /** Page title (left) with an optional actions component on the right. */
    public static JPanel pageHeader(String title, String subtitle, JComponent actions) {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 16, 0));
        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(label(title, TITLE, NAVY));
        if (subtitle != null) {
            left.add(javax.swing.Box.createVerticalStrut(2));
            left.add(label(subtitle, BODY, MUTED));
        }
        header.add(left, BorderLayout.WEST);
        if (actions != null) header.add(actions, BorderLayout.EAST);
        return header;
    }

    public static JScrollPane scroll(JComponent c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(BorderFactory.createLineBorder(BORDER));
        sp.getViewport().setBackground(Color.WHITE);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    // ---------------- tables ----------------

    /** Non-editable table model. */
    public static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    public static JTable table(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setRowHeight(34);
        t.setFont(BODY);
        t.setShowVerticalLines(false);
        t.setGridColor(BORDER);
        t.setSelectionBackground(ORANGE_SOFT);
        t.setSelectionForeground(TEXT);
        t.setFillsViewportHeight(true);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setPreferredSize(new Dimension(0, 38));
        t.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean sel,
                                                           boolean focus, int row, int col) {
                super.getTableCellRendererComponent(table, value, false, false, row, col);
                setBackground(NAVY);
                setForeground(Color.WHITE);
                setFont(BOLD);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                setHorizontalAlignment(SwingConstants.LEFT);
                return this;
            }
        });
        t.setDefaultRenderer(Object.class, new PaddedRenderer());
        return t;
    }

    /** Body cell renderer with padding; colours cells that hold an OrderStatus. */
    public static class PaddedRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean sel,
                                                       boolean focus, int row, int col) {
            super.getTableCellRendererComponent(table, value, sel, false, row, col);
            setBorder(new EmptyBorder(0, 10, 0, 10));
            if (value instanceof OrderStatus s) {
                setForeground(statusColor(s));
                setFont(BOLD);
            } else {
                setForeground(TEXT);
                setFont(BODY);
            }
            if (!sel) setBackground(Color.WHITE);
            return this;
        }
    }

    public static Color statusColor(OrderStatus s) {
        return switch (s) {
            case PENDING -> AMBER;
            case ACCEPTED -> BLUE;
            case PREPARING -> BLUE;
            case READY -> GREEN;
            case COMPLETED -> MUTED;
            case CANCELLED -> RED;
        };
    }

    // ---------------- dialogs ----------------

    public static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Smart Canteen", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Please confirm",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /** Wraps long text so it fits inside a label. */
    public static String wrap(String text, int widthPx) {
        String safe = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        return "<html><body style='width:" + widthPx + "px'>" + safe + "</body></html>";
    }
}
