package com.canteen.ui;

import com.canteen.model.User;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/** Read-only profile card. */
public class ProfilePanel extends JPanel {
    public ProfilePanel(User user) {
        setLayout(new BorderLayout());
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));
        add(Theme.pageHeader("My Profile", "Your account details", null), BorderLayout.NORTH);

        RoundedPanel card = new RoundedPanel(16, Color.WHITE);
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(24, 28, 24, 28));
        String since = user.getCreatedAt() == null ? "-" : user.getCreatedAt().format(Theme.DATE_TIME);
        String[][] rows = {
                {"Full name", user.getFullName()}, {"Email", user.getEmail()},
                {"Phone", user.getPhone() == null ? "-" : user.getPhone()},
                {"Role", user.getRole()}, {"Member since", since}};
        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(8, 0, 8, 40);
        for (int i = 0; i < rows.length; i++) {
            c.gridy = i;
            c.gridx = 0;
            card.add(Theme.label(rows[i][0], Theme.BOLD, Theme.MUTED), c);
            c.gridx = 1;
            card.add(Theme.label(rows[i][1], Theme.H2.deriveFont(15f), Theme.NAVY), c);
        }
        JPanel holder = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));
        holder.setOpaque(false);
        holder.add(card);
        add(holder, BorderLayout.CENTER);
    }
}
