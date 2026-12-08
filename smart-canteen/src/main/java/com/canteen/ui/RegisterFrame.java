package com.canteen.ui;

import com.canteen.service.AuthenticationService;
import com.canteen.util.CanteenException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** New student registration. */
public class RegisterFrame extends JFrame {
    private final AuthenticationService auth = new AuthenticationService();
    private final JFrame loginFrame;

    private final JTextField nameField = Theme.field();
    private final JTextField emailField = Theme.field();
    private final JTextField phoneField = Theme.field();
    private final JPasswordField passField = Theme.password();
    private final JPasswordField confirmField = Theme.password();
    private final JLabel errorLabel = Theme.label(" ", Theme.SMALL, Theme.RED);

    public RegisterFrame(JFrame loginFrame) {
        super("Smart Canteen - Register");
        this.loginFrame = loginFrame;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(520, 700);
        setMinimumSize(new Dimension(460, 660));
        setLocationRelativeTo(loginFrame);
        getContentPane().setBackground(Color.WHITE);
        setLayout(new GridBagLayout());

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(380, 600));

        JLabel title = Theme.label("Create your account", Theme.TITLE, Theme.NAVY);
        JLabel sub = Theme.label("Students only. It takes less than a minute.", Theme.BODY, Theme.MUTED);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        RoundButton register = RoundButton.primary("Register");
        register.setAlignmentX(Component.LEFT_ALIGNMENT);
        register.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        register.addActionListener(e -> doRegister());
        RoundButton back = RoundButton.light("Back to login");
        back.setAlignmentX(Component.LEFT_ALIGNMENT);
        back.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        back.addActionListener(e -> dispose());

        form.add(title);
        form.add(Box.createVerticalStrut(4));
        form.add(sub);
        form.add(Box.createVerticalStrut(20));
        form.add(Theme.fieldGroup("Full name", nameField));
        form.add(Box.createVerticalStrut(12));
        form.add(Theme.fieldGroup("Email", emailField));
        form.add(Box.createVerticalStrut(12));
        form.add(Theme.fieldGroup("Phone (10 digits)", phoneField));
        form.add(Box.createVerticalStrut(12));
        form.add(Theme.fieldGroup("Password (min 6 characters)", passField));
        form.add(Box.createVerticalStrut(12));
        form.add(Theme.fieldGroup("Confirm password", confirmField));
        form.add(Box.createVerticalStrut(8));
        form.add(errorLabel);
        form.add(Box.createVerticalStrut(8));
        form.add(register);
        form.add(Box.createVerticalStrut(10));
        form.add(back);
        add(form);
        getRootPane().setDefaultButton(register);

        // Whenever this window closes (X, Back, or success) show the login screen again
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent e) { loginFrame.setVisible(true); }
        });
    }

    private void doRegister() {
        errorLabel.setText(" ");
        try {
            auth.register(nameField.getText(), emailField.getText(), phoneField.getText(),
                    new String(passField.getPassword()), new String(confirmField.getPassword()));
            Theme.info(this, "Account created! You can log in now.");
            dispose();
        } catch (CanteenException ex) {
            errorLabel.setText(Theme.wrap(ex.getMessage(), 360));
        }
    }
}
