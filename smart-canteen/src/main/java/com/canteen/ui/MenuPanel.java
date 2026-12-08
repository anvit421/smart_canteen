package com.canteen.ui;

import com.canteen.model.Cart;
import com.canteen.model.Category;
import com.canteen.model.FoodItem;
import com.canteen.service.FoodService;
import com.canteen.util.CanteenException;
import com.canteen.util.MoneyUtil;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

/** Food menu shown as cards; the number of columns adapts to the window width. */
public class MenuPanel extends JPanel implements Refreshable {
    private static final int MIN_CARD_WIDTH = 235;
    private static final int GAP = 16;

    private final FoodService foodService = new FoodService();
    private final Cart cart;
    private final Runnable onCartChanged;

    private final JTextField searchField = Theme.field();
    private final JComboBox<Category> categoryBox = new JComboBox<>();
    private final JLabel statusLabel = Theme.label(" ", Theme.BOLD, Theme.GREEN);
    private final GridHolder grid = new GridHolder();
    private final JScrollPane scroll;
    private final Timer statusTimer;

    private List<FoodItem> items = new ArrayList<>();
    private boolean updatingCombo;
    private int lastCols = -1;

    public MenuPanel(Cart cart, Runnable onCartChanged) {
        this.cart = cart;
        this.onCartChanged = onCartChanged;
        setLayout(new BorderLayout());
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        searchField.setPreferredSize(new Dimension(220, 38));
        categoryBox.setPreferredSize(new Dimension(170, 38));
        RoundButton searchBtn = RoundButton.primary("Search");
        JPanel tools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tools.setOpaque(false);
        tools.add(searchField);
        tools.add(searchBtn);
        tools.add(categoryBox);

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(Theme.pageHeader("Food Menu", "Pick something tasty", tools), BorderLayout.NORTH);
        statusLabel.setBorder(new EmptyBorder(0, 0, 8, 0));
        north.add(statusLabel, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        grid.setOpaque(false);
        JPanel wrapper = new ScrollableWrapper(grid);
        scroll = new JScrollPane(wrapper);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(scroll, BorderLayout.CENTER);

        scroll.getViewport().addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) {
                if (columns() != lastCols) rebuildCards();     // only when the column count changes
            }
        });

        searchBtn.addActionListener(e -> loadItems());
        searchField.addActionListener(e -> loadItems());
        categoryBox.addActionListener(e -> { if (!updatingCombo) loadItems(); });

        statusTimer = new Timer(2500, e -> statusLabel.setText(" "));
        statusTimer.setRepeats(false);
    }

    @Override
    public void refresh() {
        try {
            Category previous = (Category) categoryBox.getSelectedItem();
            updatingCombo = true;
            categoryBox.removeAllItems();
            categoryBox.addItem(new Category(0, "All Categories"));
            for (Category c : foodService.getCategories()) categoryBox.addItem(c);
            if (previous != null) {
                for (int i = 0; i < categoryBox.getItemCount(); i++) {
                    if (categoryBox.getItemAt(i).getCategoryId() == previous.getCategoryId()) {
                        categoryBox.setSelectedIndex(i);
                        break;
                    }
                }
            }
        } catch (CanteenException e) {
            Theme.error(this, e.getMessage());
        } finally {
            updatingCombo = false;
        }
        loadItems();
    }

    private void loadItems() {
        try {
            Category c = (Category) categoryBox.getSelectedItem();
            items = foodService.getMenu(searchField.getText(), c == null ? 0 : c.getCategoryId());
        } catch (CanteenException e) {
            items = new ArrayList<>();
            Theme.error(this, e.getMessage());
        }
        rebuildCards();
    }

    private int columns() {
        int w = scroll.getViewport().getWidth();
        if (w <= 0) w = 900;
        return Math.max(1, (w + GAP) / (MIN_CARD_WIDTH + GAP));
    }

    private void rebuildCards() {
        lastCols = columns();
        grid.removeAll();
        if (items.isEmpty()) {
            grid.setLayout(new BorderLayout());
            JLabel none = Theme.label("No food items found.", Theme.H2, Theme.MUTED);
            none.setHorizontalAlignment(SwingConstants.CENTER);
            none.setBorder(new EmptyBorder(60, 0, 0, 0));
            grid.add(none, BorderLayout.CENTER);
        } else {
            grid.setLayout(new GridLayout(0, lastCols, GAP, GAP));
            for (FoodItem f : items) grid.add(buildCard(f));
            // keep cards from stretching into huge blocks when there are very few items
            for (int i = items.size(); i % lastCols != 0; i++) {
                JPanel filler = new JPanel();
                filler.setOpaque(false);
                grid.add(filler);
            }
        }
        grid.revalidate();
        grid.repaint();
    }

    private JPanel buildCard(FoodItem f) {
        RoundedPanel card = new RoundedPanel(16, Color.WHITE);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(12, 12, 14, 12));

        // image (or a coloured placeholder with the first letter)
        RoundedPanel imageBox = new RoundedPanel(12, Theme.ORANGE_SOFT);
        imageBox.setBorderColor(null);
        imageBox.setLayout(new BorderLayout());
        imageBox.setPreferredSize(new Dimension(100, 96));
        ImageIcon icon = loadIcon(f.getImagePath());
        JLabel pic = new JLabel(icon);
        if (icon == null) {
            pic.setText(f.getFoodName().substring(0, 1).toUpperCase());
            pic.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 42));
            pic.setForeground(Theme.ORANGE);
        }
        pic.setHorizontalAlignment(SwingConstants.CENTER);
        imageBox.add(pic, BorderLayout.CENTER);
        card.add(imageBox, BorderLayout.NORTH);

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        JLabel name = Theme.label(f.getFoodName(), Theme.H2.deriveFont(15f), Theme.NAVY);
        JLabel cat = Theme.label(f.getCategoryName(), Theme.SMALL, Theme.MUTED);
        String desc = f.getDescription() == null ? "" : f.getDescription();
        if (desc.length() > 64) desc = desc.substring(0, 61) + "...";
        JLabel description = Theme.label(Theme.wrap(desc, 170), Theme.SMALL, Theme.TEXT);
        JLabel availability = f.isOrderable()
                ? Theme.label("\u25CF Available (" + f.getStockQuantity() + ")", Theme.SMALL, Theme.GREEN)
                : Theme.label(f.isAvailable() ? "\u25CF Out of stock" : "\u25CF Unavailable",
                        Theme.SMALL, Theme.RED);
        for (JLabel l : new JLabel[]{name, cat, description, availability}) l.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(name);
        info.add(cat);
        info.add(Box.createVerticalStrut(6));
        info.add(description);
        info.add(Box.createVerticalStrut(6));
        info.add(availability);
        card.add(info, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(Theme.label(MoneyUtil.format(f.getPrice()), Theme.H2, Theme.ORANGE_DARK), BorderLayout.WEST);
        RoundButton add = RoundButton.primary("Add to cart");
        add.setEnabled(f.isOrderable());
        add.addActionListener(e -> addToCart(f));
        bottom.add(add, BorderLayout.EAST);
        card.add(bottom, BorderLayout.SOUTH);
        return card;
    }

    private void addToCart(FoodItem f) {
        try {
            cart.add(f);
            onCartChanged.run();
            statusLabel.setForeground(Theme.GREEN);
            statusLabel.setText("Added " + f.getFoodName() + " to your cart  (" + cart.getTotalQuantity() + " items)");
            statusTimer.restart();
        } catch (CanteenException ex) {
            statusLabel.setForeground(Theme.RED);
            statusLabel.setText(ex.getMessage());
            statusTimer.restart();
        }
    }

    /** Looks for the image inside src/main/resources/images/. Returns null when there is none. */
    private ImageIcon loadIcon(String fileName) {
        if (fileName == null || fileName.isBlank()) return null;
        URL url = MenuPanel.class.getResource("/images/" + fileName.trim());
        if (url == null) return null;
        Image img = new ImageIcon(url).getImage().getScaledInstance(190, 96, Image.SCALE_SMOOTH);
        return new ImageIcon(img);
    }

    /** Panel that is always as wide as the scroll viewport, so the grid never scrolls sideways. */
    private static class ScrollableWrapper extends JPanel implements Scrollable {
        ScrollableWrapper(JPanel inner) {
            super(new BorderLayout());
            setOpaque(false);
            add(inner, BorderLayout.NORTH);
        }
        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 18; }
        @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return 120; }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }

    private static class GridHolder extends JPanel { }
}
