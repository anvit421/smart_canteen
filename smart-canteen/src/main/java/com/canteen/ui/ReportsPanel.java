package com.canteen.ui;

import com.canteen.dao.OrderDAO;
import com.canteen.service.OrderService;
import com.canteen.util.BillGenerator;
import com.canteen.util.CanteenException;
import com.canteen.util.MoneyUtil;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** Admin: sales report (daily sales + top selling items) with CSV export. */
public class ReportsPanel extends JPanel implements Refreshable {
    private static final String[] PERIODS = {"Last 7 days", "Last 30 days", "Last 90 days"};
    private static final int[] DAYS = {7, 30, 90};

    private final OrderService service = new OrderService();
    private final JComboBox<String> periodBox = new JComboBox<>(PERIODS);
    private final StatCard revenue = new StatCard("Revenue", Theme.GREEN);
    private final StatCard orderCount = new StatCard("Orders", Theme.BLUE);
    private final StatCard average = new StatCard("Average order value", Theme.ORANGE_DARK);
    private final DefaultTableModel dailyModel = Theme.model("Date", "Orders", "Revenue");
    private final DefaultTableModel monthlyModel = Theme.model("Month", "Orders", "Revenue");
    private final DefaultTableModel peakHourModel = Theme.model("Time", "Orders", "Revenue");
    private final DefaultTableModel topModel = Theme.model("Item", "Qty sold", "Revenue");
    private List<OrderDAO.DailySales> daily = new ArrayList<>();
    private List<OrderDAO.MonthlySales> monthly = new ArrayList<>();
    private List<OrderDAO.PeakHour> peakHours = new ArrayList<>();
    private List<OrderDAO.TopItem> top = new ArrayList<>();

    public ReportsPanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        periodBox.setPreferredSize(new Dimension(150, 38));
        periodBox.addActionListener(e -> refresh());
        RoundButton export = RoundButton.dark("Export CSV");
        export.addActionListener(e -> exportCsv());
        JPanel tools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tools.setOpaque(false);
        tools.add(periodBox);
        tools.add(export);
        add(Theme.pageHeader("Sales Reports", "Cancelled orders are not counted as revenue", tools), BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(1, 3, 16, 0));
        cards.setOpaque(false);
        cards.add(revenue);
        cards.add(orderCount);
        cards.add(average);
        cards.setPreferredSize(new Dimension(100, 100));

        JPanel tables = new JPanel(new GridLayout(2, 2, 16, 16));
        tables.setOpaque(false);
        tables.add(titled("Daily sales", Theme.table(dailyModel)));
        tables.add(titled("Monthly sales (last 12 months)", Theme.table(monthlyModel)));
        tables.add(titled("Peak hours (all time)", Theme.table(peakHourModel)));
        tables.add(titled("Top selling items (all time)", Theme.table(topModel)));

        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setOpaque(false);
        center.add(cards, BorderLayout.NORTH);
        center.add(tables, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    private JPanel titled(String title, JTable t) {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setOpaque(false);
        p.add(Theme.label(title, Theme.H2, Theme.NAVY), BorderLayout.NORTH);
        p.add(Theme.scroll(t), BorderLayout.CENTER);
        return p;
    }

    @Override
    public void refresh() {
        try {
            daily = service.getSalesByDay(DAYS[periodBox.getSelectedIndex()]);
            monthly = service.getSalesByMonth(12);
            peakHours = service.getSalesByHour();
            top = service.getTopItems(10);
        } catch (CanteenException e) {
            Theme.error(this, e.getMessage());
            return;
        }
        double total = 0;
        int count = 0;
        dailyModel.setRowCount(0);
        for (OrderDAO.DailySales d : daily) {
            dailyModel.addRow(new Object[]{d.date(), d.orders(), MoneyUtil.format(d.revenue())});
            total += d.revenue();
            count += d.orders();
        }
        monthlyModel.setRowCount(0);
        for (OrderDAO.MonthlySales m : monthly) {
            monthlyModel.addRow(new Object[]{m.month(), m.orders(), MoneyUtil.format(m.revenue())});
        }
        peakHourModel.setRowCount(0);
        for (OrderDAO.PeakHour h : peakHours) {
            peakHourModel.addRow(new Object[]{String.format("%02d:00-%02d:00", h.hour(), (h.hour() + 1) % 24),
                    h.orders(), MoneyUtil.format(h.revenue())});
        }
        topModel.setRowCount(0);
        for (OrderDAO.TopItem t : top) {
            topModel.addRow(new Object[]{t.foodName(), t.quantitySold(), MoneyUtil.format(t.revenue())});
        }
        revenue.setValue(MoneyUtil.format(total));
        orderCount.setValue(String.valueOf(count));
        average.setValue(MoneyUtil.format(count == 0 ? 0 : total / count));
    }

    private void exportCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("sales_report.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        StringBuilder sb = new StringBuilder("Daily sales (" + PERIODS[periodBox.getSelectedIndex()] + ")\n");
        sb.append("Date,Orders,Revenue\n");
        for (OrderDAO.DailySales d : daily) {
            sb.append(d.date()).append(',').append(d.orders()).append(',').append(String.format("%.2f", d.revenue())).append('\n');
        }
        sb.append("\nMonthly sales\nMonth,Orders,Revenue\n");
        for (OrderDAO.MonthlySales m : monthly) {
            sb.append(m.month()).append(',').append(m.orders()).append(',')
              .append(String.format("%.2f", m.revenue())).append('\n');
        }
        sb.append("\nPeak hours\nTime,Orders,Revenue\n");
        for (OrderDAO.PeakHour h : peakHours) {
            sb.append(String.format("%02d:00-%02d:00", h.hour(), (h.hour() + 1) % 24)).append(',')
              .append(h.orders()).append(',').append(String.format("%.2f", h.revenue())).append('\n');
        }
        sb.append("\nTop selling items\nItem,Quantity,Revenue\n");
        for (OrderDAO.TopItem t : top) {
            sb.append('"').append(t.foodName().replace("\"", "\"\"")).append("\",")
              .append(t.quantitySold()).append(',').append(String.format("%.2f", t.revenue())).append('\n');
        }
        try {
            BillGenerator.saveToFile(sb.toString(), chooser.getSelectedFile().toPath());
            Theme.info(this, "Report saved to:\n" + chooser.getSelectedFile().getAbsolutePath());
        } catch (CanteenException e) {
            Theme.error(this, e.getMessage());
        }
    }
}
