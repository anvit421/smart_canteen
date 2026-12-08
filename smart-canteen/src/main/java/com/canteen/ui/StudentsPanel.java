package com.canteen.ui;

import com.canteen.model.User;
import com.canteen.service.OrderService;
import com.canteen.util.CanteenException;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** Admin: list of registered students (with search). */
public class StudentsPanel extends JPanel implements Refreshable {
    private final OrderService service = new OrderService();
    private final DefaultTableModel model = Theme.model("ID", "Name", "Email", "Phone", "Registered on");
    private final JTable table = Theme.table(model);
    private final JTextField searchField = Theme.field();
    private final List<User> students = new ArrayList<>();

    public StudentsPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        searchField.setPreferredSize(new Dimension(240, 38));
        searchField.setToolTipText("Search by name, email or phone");
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { fill(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { fill(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { fill(); }
        });
        JPanel search = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        search.setOpaque(false);
        search.add(new javax.swing.JLabel("Search:"));
        search.add(searchField);
        add(Theme.pageHeader("Students", "Registered student accounts", search), BorderLayout.NORTH);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        add(Theme.scroll(table), BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        try {
            students.clear();
            students.addAll(service.getAllStudents());
        } catch (CanteenException e) {
            Theme.error(this, e.getMessage());
            return;
        }
        fill();
    }

    private void fill() {
        String q = searchField.getText().trim().toLowerCase();
        model.setRowCount(0);
        for (User u : students) {
            String phone = u.getPhone() == null ? "" : u.getPhone();
            if (!q.isEmpty() && !(u.getFullName().toLowerCase().contains(q)
                    || u.getEmail().toLowerCase().contains(q) || phone.contains(q))) continue;
            model.addRow(new Object[]{u.getUserId(), u.getFullName(), u.getEmail(), phone,
                    u.getCreatedAt() == null ? "-" : u.getCreatedAt().format(Theme.DATE_TIME)});
        }
    }
}
