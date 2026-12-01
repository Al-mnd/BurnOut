package burnout.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.DefaultListCellRenderer;
import java.awt.Rectangle;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.text.JTextComponent;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import burnout.features.FinanceManager;

// Colors, fonts and small reusable components used by every screen,
// so the whole interface looks the same.
public final class Theme {
    private Theme() { }

    // ---------- Colors ----------
    public static final Color SIDEBAR = new Color(0x22, 0x30, 0x3C);
    public static final Color SIDEBAR_HOVER = new Color(0x2D, 0x3E, 0x4D);
    public static final Color SIDEBAR_TEXT = new Color(0xAE, 0xBB, 0xC7);

    public static final Color ACCENT = new Color(0xD2, 0x5F, 0x2A);
    public static final Color ACCENT_HOVER = new Color(0xB8, 0x4E, 0x1E);

    public static final Color BACKGROUND = new Color(0xF4, 0xF5, 0xF7);
    public static final Color CARD = Color.WHITE;
    public static final Color BORDER = new Color(0xDC, 0xE0, 0xE5);
    public static final Color ROW_LINE = new Color(0xEC, 0xEE, 0xF1);
    public static final Color ROW_ALT = new Color(0xFA, 0xFA, 0xFB);
    public static final Color ROW_SELECTED = new Color(0xFC, 0xE8, 0xDD);

    public static final Color TEXT = new Color(0x1F, 0x29, 0x33);
    public static final Color MUTED = new Color(0x6B, 0x77, 0x85);

    public static final Color GREEN = new Color(0x2B, 0x7A, 0x58);
    public static final Color RED = new Color(0xB9, 0x35, 0x2B);
    public static final Color AMBER = new Color(0x9A, 0x6A, 0x0C);
    public static final Color BLUE = new Color(0x2A, 0x62, 0xA8);
    public static final Color TEAL = new Color(0x1C, 0x7C, 0x7D);

    private static final Color GREEN_BG = new Color(0xE3, 0xF2, 0xEA);
    private static final Color RED_BG = new Color(0xFB, 0xE6, 0xE4);
    private static final Color AMBER_BG = new Color(0xFB, 0xF0, 0xD9);
    private static final Color BLUE_BG = new Color(0xE3, 0xEE, 0xFA);
    private static final Color TEAL_BG = new Color(0xDF, 0xF1, 0xF1);
    private static final Color GRAY_BG = new Color(0xEC, 0xEF, 0xF2);

    // ---------- Fonts ----------
    private static final String FAMILY = pickFamily();

    // Uses the first font in this list that is installed on the computer.
    private static String pickFamily() {
        String[] preferred = {"Segoe UI", "Helvetica Neue", "SF Pro Text", "Roboto", "Inter", "Ubuntu", "DejaVu Sans"};
        Set<String> installed = new HashSet<String>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String name : preferred) {
            if (installed.contains(name)) {
                return name;
            }
        }
        return Font.SANS_SERIF;
    }

    public static Font font(int style, int size) {
        return new Font(FAMILY, style, size);
    }

    // Sets the look and feel. Nimbus is used because it looks the same on every computer.
    public static void install() {
        UIManager.put("control", BACKGROUND);
        UIManager.put("nimbusBase", new Color(0x4A, 0x5A, 0x6A));
        UIManager.put("nimbusFocus", ACCENT);
        UIManager.put("nimbusSelectionBackground", ACCENT);
        UIManager.put("text", TEXT);
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // If Nimbus is not available, the default look is used. Everything still works.
        }
        UIManager.getLookAndFeelDefaults().put("defaultFont", font(Font.PLAIN, 13));
        UIManager.put("OptionPane.messageFont", font(Font.PLAIN, 13));
        UIManager.put("OptionPane.buttonFont", font(Font.BOLD, 12));
    }

    // ---------- Labels ----------
    public static JLabel label(String text, int style, int size, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font(style, size));
        l.setForeground(color);
        return l;
    }

    public static String escapeHtml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    // ---------- Buttons ----------
    public static FlatButton primaryButton(String text) {
        return new FlatButton(text, ACCENT, ACCENT_HOVER, Color.WHITE, null);
    }

    public static FlatButton secondaryButton(String text) {
        return new FlatButton(text, Color.WHITE, new Color(0xF0, 0xF2, 0xF5), TEXT, BORDER);
    }

    public static FlatButton dangerButton(String text) {
        return new FlatButton(text, Color.WHITE, RED_BG, RED, new Color(0xE6, 0xB3, 0xAE));
    }

    // A button that we paint ourselves so it looks the same on every operating system.
    public static class FlatButton extends JButton {
        private final Color base;
        private final Color hover;
        private final Color textColor;
        private final Color line;
        private boolean over = false;

        public FlatButton(String label, Color base, Color hover, Color textColor, Color line) {
            super(label);
            this.base = base;
            this.hover = hover;
            this.textColor = textColor;
            this.line = line;
            setFont(font(Font.BOLD, 13));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setMargin(new Insets(0, 0, 0, 0));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    over = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    over = false;
                    repaint();
                }
            });
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(getFont());
            return new Dimension(fm.stringWidth(getText()) + 34, 36);
        }

        @Override
        public Dimension getMinimumSize() {
            return getPreferredSize();
        }

        @Override
        public Dimension getMaximumSize() {
            return getPreferredSize();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            Color fill = base;
            Color fg = textColor;
            Color outline = line;
            if (!isEnabled()) {
                fill = new Color(0xEE, 0xF0, 0xF2);
                fg = new Color(0xA3, 0xAB, 0xB4);
                outline = line == null ? null : BORDER;
            } else if (over || getModel().isPressed()) {
                fill = hover;
            }

            g2.setColor(fill);
            g2.fillRoundRect(0, 0, w, h, 8, 8);
            if (outline != null) {
                g2.setColor(outline);
                g2.drawRoundRect(0, 0, w - 1, h - 1, 8, 8);
            }
            if (isFocusOwner() && isEnabled()) {
                g2.setColor(new Color(ACCENT.getRed(), ACCENT.getGreen(), ACCENT.getBlue(), 140));
                g2.drawRoundRect(2, 2, w - 5, h - 5, 6, 6);
            }

            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int x = (w - fm.stringWidth(getText())) / 2;
            int y = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.setColor(fg);
            g2.drawString(getText(), x, y);
            g2.dispose();
        }
    }

    // ---------- Cards ----------
    // A white panel with a thin border and slightly rounded corners.
    public static class Card extends JPanel {
        public Card(LayoutManager layout) {
            super(layout);
            setOpaque(false);
            setBorder(new EmptyBorder(1, 1, 1, 1));
        }

        public Card() {
            this(new BorderLayout());
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(CARD);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            g2.setColor(BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            g2.dispose();
        }
    }

    // A small card that shows one number (for example Total Income).
    public static class StatCard extends Card {
        private final JLabel value = new JLabel("-");

        public StatCard(String title) {
            super(new BorderLayout(0, 4));
            setBorder(new EmptyBorder(16, 20, 16, 20));
            value.setFont(font(Font.BOLD, 24));
            value.setForeground(TEXT);
            add(label(title.toUpperCase(), Font.BOLD, 11, MUTED), BorderLayout.NORTH);
            add(value, BorderLayout.CENTER);
        }

        public void setValue(String text, Color color) {
            value.setText(text);
            value.setForeground(color);
        }
    }

    // A card with a title and rows of "name ... value".
    public static class InfoCard extends Card {
        private final JPanel rows = new JPanel(new GridBagLayout());
        private int nextRow = 0;

        public InfoCard(String title) {
            super(new BorderLayout());
            setBorder(new EmptyBorder(16, 20, 16, 20));
            rows.setOpaque(false);
            JPanel top = new JPanel(new BorderLayout(0, 12));
            top.setOpaque(false);
            top.add(label(title, Font.BOLD, 15, TEXT), BorderLayout.NORTH);
            top.add(rows, BorderLayout.CENTER);
            add(top, BorderLayout.NORTH);
        }

        // Adds a row and returns the label on the right so the page can change its text later.
        public JLabel addRow(String name) {
            GridBagConstraints c = new GridBagConstraints();
            c.gridy = nextRow++;
            c.insets = new Insets(0, 0, 10, 12);
            c.anchor = GridBagConstraints.WEST;
            c.gridx = 0;
            rows.add(label(name, Font.PLAIN, 13, MUTED), c);

            JLabel value = label("-", Font.BOLD, 13, TEXT);
            c.gridx = 1;
            c.weightx = 1;
            c.insets = new Insets(0, 0, 10, 0);
            c.anchor = GridBagConstraints.EAST;
            rows.add(value, c);
            return value;
        }
    }

    // ---------- Text fields ----------
    public static JTextField field(int columns) {
        JTextField f = new JTextField(columns);
        styleField(f);
        return f;
    }

    public static void styleField(final JTextComponent f) {
        f.setFont(font(Font.PLAIN, 13));
        f.setForeground(TEXT);
        f.setBackground(Color.WHITE);
        f.setCaretColor(TEXT);
        final Border normal = BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true), new EmptyBorder(6, 9, 6, 9));
        final Border focused = BorderFactory.createCompoundBorder(
                new LineBorder(ACCENT, 1, true), new EmptyBorder(6, 9, 6, 9));
        f.setBorder(normal);
        f.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                f.setBorder(focused);
            }

            @Override
            public void focusLost(FocusEvent e) {
                f.setBorder(normal);
            }
        });
    }


    // A text box that shows a hint (for example "Search tasks") when it is empty.
    public static class PlaceholderField extends JTextField {
        private final String hint;

        public PlaceholderField(int columns, String hint) {
            super(columns);
            this.hint = hint;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty() && !isFocusOwner()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setFont(getFont());
                g2.setColor(new Color(0x9A, 0xA4, 0xAF));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(hint, getInsets().left, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        }
    }

    public static JTextField searchField(int columns, String hint) {
        JTextField f = new PlaceholderField(columns, hint);
        styleField(f);
        return f;
    }

    // ---------- Dropdowns ----------
    // Gives a dropdown the same flat look as the text fields.
    public static <T> JComboBox<T> styleCombo(JComboBox<T> box) {
        box.setUI(new FlatComboBoxUI());
        box.setFont(font(Font.PLAIN, 13));
        box.setForeground(TEXT);
        box.setBackground(Color.WHITE);
        box.setBorder(new LineBorder(BORDER, 1, true));
        box.setMaximumRowCount(10);
        box.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, false);
                setBorder(new EmptyBorder(5, 9, 5, 6));
                setFont(font(Font.PLAIN, 13));
                setForeground(TEXT);
                setBackground(selected && index >= 0 ? ROW_SELECTED : Color.WHITE);
                return this;
            }
        });
        box.setPreferredSize(new Dimension(Math.max(box.getPreferredSize().width, 80), 34));
        return box;
    }

    private static class FlatComboBoxUI extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            JButton b = new JButton() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(MUTED);
                    g2.setStroke(new java.awt.BasicStroke(1.6f));
                    int cx = getWidth() / 2;
                    int cy = getHeight() / 2;
                    g2.drawLine(cx - 4, cy - 2, cx, cy + 2);
                    g2.drawLine(cx, cy + 2, cx + 4, cy - 2);
                    g2.dispose();
                }
            };
            b.setBorder(null);
            b.setContentAreaFilled(false);
            b.setFocusPainted(false);
            b.setFocusable(false);
            b.setOpaque(false);
            b.setPreferredSize(new Dimension(26, 20));
            return b;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
            g.setColor(Color.WHITE);
            g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
        }

        // Always shows the selected value in normal colors (not the orange selection color).
        @Override
        public void paintCurrentValue(Graphics g, Rectangle bounds, boolean hasFocus) {
            super.paintCurrentValue(g, bounds, false);
        }
    }

    // ---------- Message boxes ----------
    // Returns true if the user clicked the "yes" button. The safe choice is the default.
    public static boolean confirm(Component parent, String title, String message, String yesText, String noText) {
        Object[] options = {yesText, noText};
        int result = JOptionPane.showOptionDialog(parent, message, title, JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE, null, options, noText);
        return result == 0;
    }

    public static void showInfo(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showError(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.ERROR_MESSAGE);
    }

    // ---------- Tables ----------
    // A table model that cannot be edited by typing in the cells.
    public static class ReadOnlyModel extends DefaultTableModel {
        private final Class<?>[] types;

        public ReadOnlyModel(String[] columns, Class<?>... types) {
            super(columns, 0);
            this.types = types;
        }

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int column) {
            if (column < types.length && types[column] != null) {
                return types[column];
            }
            return Object.class;
        }
    }

    private static Color rowColor(boolean selected, int row) {
        if (selected) {
            return ROW_SELECTED;
        }
        return row % 2 == 0 ? CARD : ROW_ALT;
    }

    private static Border cellBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, ROW_LINE), new EmptyBorder(0, 12, 0, 12));
    }

    // Sets the common table look: row height, colors, header and renderers.
    public static void styleTable(final JTable table) {
        table.setRowHeight(40);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setBackground(CARD);
        table.setForeground(TEXT);
        table.setSelectionBackground(ROW_SELECTED);
        table.setSelectionForeground(TEXT);
        table.setFont(font(Font.PLAIN, 13));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);

        table.setDefaultRenderer(Object.class, new TextRenderer(DefaultTableCellRenderer.LEFT, TEXT, false));
        table.setDefaultRenderer(String.class, new TextRenderer(DefaultTableCellRenderer.LEFT, TEXT, false));
        table.setDefaultRenderer(Integer.class, new TextRenderer(DefaultTableCellRenderer.CENTER, MUTED, false));

        table.getTableHeader().setDefaultRenderer(new HeaderRenderer());
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(100, 38));
        table.getTableHeader().setBackground(BACKGROUND);
    }

    public static void setColumnWidths(JTable table, int... widths) {
        for (int i = 0; i < widths.length && i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    public static JScrollPane scroll(JComponent view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBorder(null);
        sp.getViewport().setBackground(CARD);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        JPanel corner = new JPanel();
        corner.setBackground(BACKGROUND);
        sp.setCorner(JScrollPane.UPPER_RIGHT_CORNER, corner);
        return sp;
    }

    // Plain text cell.
    public static class TextRenderer extends DefaultTableCellRenderer {
        private final int align;
        private final Color color;
        private final boolean bold;

        public TextRenderer(int align, Color color, boolean bold) {
            this.align = align;
            this.color = color;
            this.bold = bold;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focus, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, false, row, column);
            setBackground(rowColor(selected, row));
            setForeground(color);
            setFont(font(bold ? Font.BOLD : Font.PLAIN, 13));
            setBorder(cellBorder());
            setHorizontalAlignment(align);
            return this;
        }
    }

    // Money cell (right aligned). The model keeps the amount as a Double.
    public static class MoneyRenderer extends TextRenderer {
        public MoneyRenderer(Color color) {
            super(DefaultTableCellRenderer.RIGHT, color, true);
        }

        @Override
        protected void setValue(Object value) {
            if (value instanceof Double) {
                setText(FinanceManager.money((Double) value));
            } else {
                super.setValue(value);
            }
        }
    }

    // The small rounded label used for the Type, Priority and Status columns.
    private static class Chip extends JLabel {
        private Color fill = GRAY_BG;

        Chip() {
            setOpaque(false);
            setFont(font(Font.BOLD, 11));
            setBorder(new EmptyBorder(3, 10, 3, 10));
        }

        void setFill(Color c) {
            fill = c;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Chooses the text and background color of a chip based on its value.
    private static Color[] chipColors(String text) {
        if (text.equals("Class")) return new Color[]{BLUE, BLUE_BG};
        if (text.equals("Work")) return new Color[]{TEAL, TEAL_BG};
        if (text.equals("High")) return new Color[]{RED, RED_BG};
        if (text.equals("Medium")) return new Color[]{AMBER, AMBER_BG};
        if (text.equals("Low")) return new Color[]{GREEN, GREEN_BG};
        if (text.equals("Completed")) return new Color[]{GREEN, GREEN_BG};
        if (text.equals("Overdue")) return new Color[]{RED, RED_BG};
        if (text.equals("Conflict")) return new Color[]{RED, RED_BG};
        return new Color[]{MUTED, GRAY_BG};   // Pending and anything else
    }

    public static class ChipRenderer implements TableCellRenderer {
        private final JPanel panel = new JPanel(new GridBagLayout());
        private final Chip chip = new Chip();

        public ChipRenderer() {
            GridBagConstraints c = new GridBagConstraints();
            c.insets = new Insets(0, 12, 0, 12);
            c.anchor = GridBagConstraints.WEST;
            c.weightx = 1;
            panel.add(chip, c);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focus, int row, int column) {
            String text = value == null ? "" : value.toString();
            panel.setBackground(rowColor(selected, row));
            panel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, ROW_LINE));
            chip.setVisible(!text.isEmpty());
            chip.setText(text);
            Color[] colors = chipColors(text);
            chip.setForeground(colors[0]);
            chip.setFill(colors[1]);
            return panel;
        }
    }

    // Header cells with a small arrow that shows which column is sorted.
    private static class HeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focus, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column);
            String text = value == null ? "" : value.toString().toUpperCase();

            RowSorter<?> sorter = table.getRowSorter();
            if (sorter != null) {
                List<? extends RowSorter.SortKey> keys = sorter.getSortKeys();
                if (!keys.isEmpty() && keys.get(0).getColumn() == table.convertColumnIndexToModel(column)) {
                    if (keys.get(0).getSortOrder() == SortOrder.ASCENDING) {
                        text += "  \u25B2";
                    } else if (keys.get(0).getSortOrder() == SortOrder.DESCENDING) {
                        text += "  \u25BC";
                    }
                }
            }

            Class<?> type = table.getColumnClass(column);
            if (type == Integer.class) {
                setHorizontalAlignment(CENTER);
            } else if (type == Double.class) {
                setHorizontalAlignment(RIGHT);
            } else {
                setHorizontalAlignment(LEFT);
            }

            setText(text);
            setFont(font(Font.BOLD, 11));
            setForeground(MUTED);
            setBackground(BACKGROUND);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER), new EmptyBorder(0, 12, 0, 12)));
            return this;
        }
    }
}
