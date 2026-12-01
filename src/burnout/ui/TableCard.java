package burnout.ui;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Font;

// A card that has a table, a toolbar on top and an optional footer for the row buttons.
// A message is shown instead of the table when there is nothing to show.
public class TableCard extends Theme.Card {
    private final CardLayout layout = new CardLayout();
    private final JPanel stack = new JPanel(layout);
    private final JLabel emptyLabel = new JLabel("", SwingConstants.CENTER);
    private final JPanel left = row();
    private final JPanel right = row();
    private final JPanel footerLeft = row();
    private final JPanel footerRight = row();
    private final JPanel footer = new JPanel(new BorderLayout());

    public TableCard(String title, JTable table) {
        super(new BorderLayout());

        // Toolbar (top)
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        toolbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER), new EmptyBorder(10, 13, 10, 13)));
        toolbar.add(left, BorderLayout.WEST);
        toolbar.add(right, BorderLayout.EAST);
        if (title != null) {
            addLeft(Theme.label(title, Font.BOLD, 15, Theme.TEXT));
        }
        add(toolbar, BorderLayout.NORTH);

        // Table or empty message (center)
        emptyLabel.setFont(Theme.font(Font.PLAIN, 14));
        emptyLabel.setForeground(Theme.MUTED);
        JPanel emptyPanel = new JPanel(new BorderLayout());
        emptyPanel.setOpaque(false);
        emptyPanel.add(emptyLabel, BorderLayout.CENTER);

        stack.setOpaque(false);
        stack.add(Theme.scroll(table), "table");
        stack.add(emptyPanel, "empty");
        add(stack, BorderLayout.CENTER);

        // Footer (bottom), only shown if something was added to it
        footer.setOpaque(false);
        footer.setVisible(false);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER), new EmptyBorder(10, 13, 10, 13)));
        footer.add(footerLeft, BorderLayout.WEST);
        footer.add(footerRight, BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);
    }

    // A horizontal row with its items centered vertically.
    private static JPanel row() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.X_AXIS));
        return p;
    }

    private static void put(JPanel p, JComponent c) {
        if (p.getComponentCount() > 0) {
            p.add(Box.createHorizontalStrut(10));
        }
        c.setAlignmentY(CENTER_ALIGNMENT);
        p.add(c);
    }

    public void addLeft(JComponent c) {
        put(left, c);
    }

    public void addRight(JComponent c) {
        put(right, c);
    }

    public void addFooterLeft(JComponent c) {
        footer.setVisible(true);
        put(footerLeft, c);
    }

    public void addFooterRight(JComponent c) {
        footer.setVisible(true);
        put(footerRight, c);
    }

    // Shows the table.
    public void showTable() {
        layout.show(stack, "table");
    }

    // Shows a message instead of the table.
    public void showEmpty(String message) {
        emptyLabel.setText(message);
        layout.show(stack, "empty");
    }
}
