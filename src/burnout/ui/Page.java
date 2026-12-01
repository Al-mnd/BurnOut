package burnout.ui;

import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;

// The base class of all screens. It gives every screen the same header
// (title, short description, and buttons on the right) so the layout looks the same.
public abstract class Page extends JPanel {
    protected final AppContext app;
    protected final JPanel content = new JPanel(new BorderLayout(0, 16));
    private final JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));

    protected Page(AppContext app, String title, String subtitle) {
        super(new BorderLayout(0, 18));
        this.app = app;
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(26, 30, 26, 30));

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(Theme.label(title, Font.BOLD, 24, Theme.TEXT));
        titles.add(javax.swing.Box.createVerticalStrut(4));
        titles.add(Theme.label(subtitle, Font.PLAIN, 13, Theme.MUTED));

        actions.setOpaque(false);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(titles, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);

        content.setOpaque(false);
        add(header, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
    }

    protected void addAction(JComponent button) {
        actions.add(button);
    }

    // Called every time the screen is shown, so it always shows the latest data.
    public abstract void refresh();
}
