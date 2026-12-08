package com.canteen.ui;

import com.canteen.util.BillGenerator;
import com.canteen.util.CanteenException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.print.PrinterException;
import java.io.File;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;

/** Shows a bill with Print and Save-as-text buttons. */
public class BillDialog extends JDialog {
    private final String billText;
    private final String fileName;

    public BillDialog(Component parent, String billText, String fileName) {
        super(SwingUtilities.getWindowAncestor(parent), "Bill", ModalityType.APPLICATION_MODAL);
        this.billText = billText;
        this.fileName = fileName;

        JTextArea area = new JTextArea(billText);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setBackground(Color.WHITE);
        area.setBorder(new EmptyBorder(16, 20, 16, 20));

        RoundButton print = RoundButton.dark("Print");
        RoundButton save = RoundButton.primary("Save as text file");
        RoundButton close = RoundButton.light("Close");
        print.addActionListener(e -> {
            try {
                area.print();
            } catch (PrinterException ex) {
                Theme.error(this, "Could not print: " + ex.getMessage());
            }
        });
        save.addActionListener(e -> saveToFile());
        close.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttons.add(print);
        buttons.add(save);
        buttons.add(close);

        setLayout(new BorderLayout());
        add(Theme.scroll(area), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        setSize(520, 560);
        setLocationRelativeTo(parent);
    }

    private void saveToFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File(fileName));
        chooser.setFileFilter(new FileNameExtensionFilter("Text file (*.txt)", "txt"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File f = chooser.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith(".txt")) f = new File(f.getParentFile(), f.getName() + ".txt");
        try {
            BillGenerator.saveToFile(billText, f.toPath());
            Theme.info(this, "Bill saved to:\n" + f.getAbsolutePath());
        } catch (CanteenException ex) {
            Theme.error(this, ex.getMessage());
        }
    }

    public static void show(Component parent, String billText, String fileName) {
        new BillDialog(parent, billText, fileName).setVisible(true);
    }
}
