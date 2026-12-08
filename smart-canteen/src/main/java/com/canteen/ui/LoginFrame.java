package com.canteen.ui;

import com.canteen.model.Admin;
import com.canteen.model.User;
import com.canteen.service.AuthenticationService;
import com.canteen.util.CanteenException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

/** Login screen with two tabs: Student and Admin. */
public class LoginFrame extends JFrame {
    private final AuthenticationService auth = new AuthenticationService();
    private String role = "STUDENT";

    private final JTextField emailField = Theme.field();
    private final JPasswordField passField = Theme.password();
    private final JLabel errorLabel = Theme.label(" ", Theme.SMALL, Theme.RED);
    private final JLabel hintLabel = Theme.label(" ", Theme.SMALL, Theme.MUTED);
    private final RoundButton studentTab = RoundButton.primary("Student");
    private final RoundButton adminTab = RoundButton.light("Admin");
    private final RoundButton loginBtn = RoundButton.primary("Log in");
    private final JButton registerLink = new JButton("New student? Create an account");

    public LoginFrame() {
        super("Smart Canteen - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(960, 620);
        setMinimumSize(new Dimension(820, 580));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(buildBrandPanel(), BorderLayout.WEST);
        add(buildFormPanel(), BorderLayout.CENTER);
        getRootPane().setDefaultButton(loginBtn);
        selectRole("STUDENT");
    }

    private JPanel buildBrandPanel() {
        JPanel p = new JPanel();
        p.setBackground(Theme.NAVY);
        p.setPreferredSize(new Dimension(380, 100));
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(0, 44, 0, 36));

        JPanel bar = new JPanel();
        bar.setBackground(Theme.ORANGE);
        bar.setMaximumSize(new Dimension(56, 5));
        bar.setPreferredSize(new Dimension(56, 5));
        bar.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = Theme.label("Smart Canteen", Theme.TITLE.deriveFont(34f), Color.WHITE);
        JLabel tag = Theme.label("Order food. Skip the queue.", Theme.H2, new Color(0xFFB27A));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        tag.setAlignmentX(Component.LEFT_ALIGNMENT);

        p.add(Box.createVerticalGlue());
        p.add(bar);
        p.add(Box.createVerticalStrut(18));
        p.add(title);
        p.add(Box.createVerticalStrut(8));
        p.add(tag);
        p.add(Box.createVerticalStrut(28));
        for (String s : new String[]{"Browse the menu by category", "Add to cart and see your bill",
                "Track your order live", "No more waiting in line"}) {
            JLabel l = Theme.label("\u2022  " + s, Theme.BODY, new Color(0xC9D1E8));
            l.setAlignmentX(Component.LEFT_ALIGNMENT);
            p.add(l);
            p.add(Box.createVerticalStrut(8));
        }
        p.add(Box.createVerticalGlue());
        return p;
    }

    private JPanel buildFormPanel() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(Color.WHITE);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(360, 470));

        JLabel title = Theme.label("Welcome back", Theme.TITLE, Theme.NAVY);
        JLabel sub = Theme.label("Log in to continue", Theme.BODY, Theme.MUTED);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel tabs = new JPanel(new GridLayout(1, 2, 8, 0));
        tabs.setOpaque(false);
        tabs.add(studentTab);
        tabs.add(adminTab);
        tabs.setAlignmentX(Component.LEFT_ALIGNMENT);
        tabs.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        studentTab.addActionListener(e -> selectRole("STUDENT"));
        adminTab.addActionListener(e -> selectRole("ADMIN"));

        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        hintLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        loginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginBtn.addActionListener(e -> doLogin());

        registerLink.setBorderPainted(false);
        registerLink.setContentAreaFilled(false);
        registerLink.setFocusPainted(false);
        registerLink.setForeground(Theme.ORANGE_DARK);
        registerLink.setFont(Theme.BOLD);
        registerLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        registerLink.setAlignmentX(Component.LEFT_ALIGNMENT);
        registerLink.addActionListener(e -> {
            setVisible(false);
            new RegisterFrame(this).setVisible(true);
        });

        form.add(title);
        form.add(Box.createVerticalStrut(4));
        form.add(sub);
        form.add(Box.createVerticalStrut(22));
        form.add(tabs);
        form.add(Box.createVerticalStrut(20));
        form.add(Theme.fieldGroup("Email", emailField));
        form.add(Box.createVerticalStrut(14));
        form.add(Theme.fieldGroup("Password", passField));
        form.add(Box.createVerticalStrut(8));
        form.add(errorLabel);
        form.add(Box.createVerticalStrut(8));
        form.add(loginBtn);
        form.add(Box.createVerticalStrut(10));
        form.add(registerLink);
        form.add(hintLabel);
        outer.add(form);
        return outer;
    }

    private void selectRole(String newRole) {
        this.role = newRole;
        boolean student = "STUDENT".equals(newRole);
        studentTab.setBase(student ? Theme.ORANGE : new Color(0xE9ECF3));
        studentTab.setForeground(student ? Color.WHITE : Theme.NAVY);
        adminTab.setBase(student ? new Color(0xE9ECF3) : Theme.ORANGE);
        adminTab.setForeground(student ? Theme.NAVY : Color.WHITE);
        registerLink.setVisible(student);
        hintLabel.setText(student ? " " : "Demo admin: admin@canteen.com / admin123");
        errorLabel.setText(" ");
    }

    private void doLogin() {
        errorLabel.setText(" ");
        String email = emailField.getText().trim();
        char[] pw = passField.getPassword();
        try {
            User user = auth.login(email, new String(pw), role);
            passField.setText("");
            dispose();
            JFrame dashboard = (user instanceof Admin) ? new AdminDashboard(user) : new StudentDashboard(user);
            dashboard.setVisible(true);
        } catch (CanteenException ex) {
            errorLabel.setText(Theme.wrap(ex.getMessage(), 340));
        } finally {
            java.util.Arrays.fill(pw, '0');
        }
    }
}
