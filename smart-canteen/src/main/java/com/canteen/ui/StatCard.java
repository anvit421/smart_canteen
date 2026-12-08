package com.canteen.ui;

import java.awt.Color;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.border.EmptyBorder;

/** Dashboard summary card: small caption + big number. */
public class StatCard extends RoundedPanel {
    private final JLabel value = Theme.label("-", new java.awt.Font(java.awt.Font.SANS_SERIF, java.awt.Font.BOLD, 28), Theme.NAVY);

    public StatCard(String caption, Color accent) {
        super(16, Color.WHITE);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(new EmptyBorder(16, 20, 16, 20));
        JLabel cap = Theme.label(caption, Theme.BOLD, Theme.MUTED);
        value.setForeground(accent);
        add(cap);
        add(javax.swing.Box.createVerticalStrut(8));
        add(value);
    }

    public void setValue(String text) { value.setText(text); }
}
