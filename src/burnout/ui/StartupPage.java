package burnout.ui;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import burnout.features.User;

// The first screen of the program. A new user creates a profile here,
// and a returning user sees a welcome back message and goes to the app.
public class StartupPage extends JPanel {

    // What the start page asks the main window to do.
    public interface Listener {
        // The user clicked Continue. "newProfile" is true if the profile was just created.
        void onEnter(boolean newProfile);

        void onExit();
    }

    private final User user;
    private final Listener listener;
    private final JPanel cardHolder = new JPanel(new GridBagLayout());
    private Runnable enterAction;     // what the Enter key does on the card that is shown

    public StartupPage(User user, Listener listener) {
        super(new BorderLayout());
        this.user = user;
        this.listener = listener;

        add(new Hero(), BorderLayout.WEST);
        cardHolder.setBackground(Theme.BACKGROUND);
        add(cardHolder, BorderLayout.CENTER);

        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "enter");
        getActionMap().put("enter", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (enterAction != null) {
                    enterAction.run();
                }
            }
        });
        refresh();
    }

    // Shows "Welcome back" if there is a profile, or the sign-up form if there is none.
    public void refresh() {
        cardHolder.removeAll();
        JComponent card = user.hasProfile() ? buildWelcomeBack() : buildCreateProfile();
        cardHolder.add(card, new GridBagConstraints());
        cardHolder.revalidate();
        cardHolder.repaint();
    }

    // ---------------------------------------------------------------
    // Card for a returning user
    // ---------------------------------------------------------------
    private JComponent buildWelcomeBack() {
        Theme.Card card = new Theme.Card(new BorderLayout(0, 22));
        card.setBorder(new EmptyBorder(34, 40, 30, 40));
        card.setPreferredSize(new Dimension(420, 330));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        InitialsCircle circle = new InitialsCircle(user.getName());
        circle.setAlignmentX(LEFT_ALIGNMENT);
        top.add(circle);
        top.add(Box.createVerticalStrut(18));
        top.add(left(Theme.label("Welcome back,", Font.PLAIN, 14, Theme.MUTED)));
        top.add(Box.createVerticalStrut(2));
        top.add(left(Theme.label(user.getName(), Font.BOLD, 26, Theme.TEXT)));
        top.add(Box.createVerticalStrut(8));
        String details = user.getProgram() + "  -  " + user.getSchool();
        top.add(left(Theme.label(details, Font.PLAIN, 13, Theme.MUTED)));
        top.add(Box.createVerticalStrut(2));
        top.add(left(Theme.label("Working at " + user.getWorkplace(), Font.PLAIN, 13, Theme.MUTED)));
        card.add(top, BorderLayout.CENTER);

        Theme.FlatButton go = Theme.primaryButton("Continue");
        Theme.FlatButton exit = Theme.secondaryButton("Exit");
        go.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                listener.onEnter(false);
            }
        });
        exit.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                listener.onExit();
            }
        });
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttons.setOpaque(false);
        buttons.add(go);
        buttons.add(Box.createHorizontalStrut(8));
        buttons.add(exit);
        card.add(buttons, BorderLayout.SOUTH);

        enterAction = new Runnable() {
            @Override
            public void run() {
                listener.onEnter(false);
            }
        };
        return card;
    }

    // ---------------------------------------------------------------
    // Card for a new user
    // ---------------------------------------------------------------
    private JComponent buildCreateProfile() {
        Theme.Card card = new Theme.Card(new BorderLayout(0, 14));
        card.setBorder(new EmptyBorder(32, 40, 28, 40));
        card.setPreferredSize(new Dimension(440, 490));

        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        head.add(left(Theme.label("Create your profile", Font.BOLD, 22, Theme.TEXT)));
        head.add(Box.createVerticalStrut(4));
        head.add(left(Theme.label("It only takes a moment. You can edit it later.", Font.PLAIN, 13, Theme.MUTED)));
        card.add(head, BorderLayout.NORTH);

        final JTextField name = Theme.field(24);
        final JTextField program = Theme.field(24);
        final JTextField school = Theme.field(24);
        final JTextField workplace = Theme.field(24);
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        addField(form, "Full name", name);
        addField(form, "Program", program);
        addField(form, "School", school);
        addField(form, "Workplace", workplace);
        card.add(form, BorderLayout.CENTER);

        final JLabel error = Theme.label(" ", Font.PLAIN, 12, Theme.RED);
        final Runnable create = new Runnable() {
            @Override
            public void run() {
                String n = FormDialog.clean(name.getText());
                String p = FormDialog.clean(program.getText());
                String s = FormDialog.clean(school.getText());
                String w = FormDialog.clean(workplace.getText());
                if (n.isEmpty() || p.isEmpty() || s.isEmpty() || w.isEmpty()) {
                    error.setText("Please fill in all fields.");
                    return;
                }
                user.setName(n);
                user.setProgram(p);
                user.setSchool(s);
                user.setWorkplace(w);
                listener.onEnter(true);
            }
        };

        Theme.FlatButton go = Theme.primaryButton("Get Started");
        Theme.FlatButton exit = Theme.secondaryButton("Exit");
        go.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                create.run();
            }
        });
        exit.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                listener.onExit();
            }
        });
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttons.setOpaque(false);
        buttons.add(go);
        buttons.add(Box.createHorizontalStrut(8));
        buttons.add(exit);

        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.setOpaque(false);
        bottom.add(error, BorderLayout.NORTH);
        bottom.add(buttons, BorderLayout.SOUTH);
        card.add(bottom, BorderLayout.SOUTH);

        enterAction = create;
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                name.requestFocusInWindow();
            }
        });
        return card;
    }

    private static void addField(JPanel form, String label, JTextField field) {
        JLabel l = Theme.label(label, Font.BOLD, 12, Theme.TEXT);
        l.setAlignmentX(LEFT_ALIGNMENT);
        field.setAlignmentX(LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        form.add(l);
        form.add(Box.createVerticalStrut(5));
        form.add(field);
        form.add(Box.createVerticalStrut(13));
    }

    private static JComponent left(JComponent c) {
        c.setAlignmentX(LEFT_ALIGNMENT);
        return c;
    }

    // ---------------------------------------------------------------
    // The dark panel on the left with the logo and what the program does
    // ---------------------------------------------------------------
    private static class Hero extends JPanel {
        Hero() {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBackground(Theme.SIDEBAR);
            setBorder(new EmptyBorder(0, 56, 0, 48));
            setPreferredSize(new Dimension(500, 100));

            add(Box.createVerticalGlue());
            JLabel logo = new JLabel("<html><span style='color:#FFFFFF'>Burn</span>"
                    + "<span style='color:#E8794A'>Out</span></html>");
            logo.setFont(Theme.font(Font.BOLD, 54));
            add(left(logo));
            add(Box.createVerticalStrut(8));
            add(left(Theme.label("<html>Balance school, work and your budget<br>in one place.</html>",
                    Font.PLAIN, 17, new Color(0xD5, 0xDD, 0xE5))));
            add(Box.createVerticalStrut(38));
            add(feature("Schedules", "Plan classes and work shifts. Overlaps are flagged for you."));
            add(Box.createVerticalStrut(18));
            add(feature("Tasks", "Track deadlines and priorities so nothing slips."));
            add(Box.createVerticalStrut(18));
            add(feature("Finance", "Record income and expenses and see what is left."));
            add(Box.createVerticalGlue());
            add(left(Theme.label("Your records are saved on this computer.", Font.PLAIN, 11, Theme.SIDEBAR_TEXT)));
            add(Box.createVerticalStrut(26));
        }

        private static JComponent feature(String title, String text) {
            JPanel row = new JPanel(new BorderLayout(14, 0));
            row.setOpaque(false);
            row.setAlignmentX(LEFT_ALIGNMENT);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));

            JPanel dot = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(Theme.ACCENT);
                    g2.fillRoundRect(0, 4, 6, 40, 6, 6);
                    g2.dispose();
                }
            };
            dot.setOpaque(false);
            dot.setPreferredSize(new Dimension(6, 48));
            row.add(dot, BorderLayout.WEST);

            JPanel texts = new JPanel();
            texts.setOpaque(false);
            texts.setLayout(new BoxLayout(texts, BoxLayout.Y_AXIS));
            texts.add(Theme.label(title, Font.BOLD, 15, Color.WHITE));
            texts.add(Box.createVerticalStrut(3));
            texts.add(Theme.label(text, Font.PLAIN, 12, Theme.SIDEBAR_TEXT));
            row.add(texts, BorderLayout.CENTER);
            return row;
        }
    }

    // A circle with the user's initials.
    private static class InitialsCircle extends JPanel {
        private final String initials;

        InitialsCircle(String fullName) {
            String text = "";
            for (String part : fullName.trim().split("\\s+")) {
                if (!part.isEmpty() && text.length() < 2) {
                    text += Character.toUpperCase(part.charAt(0));
                }
            }
            initials = text.isEmpty() ? "?" : text;
            setOpaque(false);
            setPreferredSize(new Dimension(64, 64));
            setMaximumSize(new Dimension(64, 64));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(Theme.ACCENT);
            g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
            g2.setColor(Color.WHITE);
            g2.setFont(Theme.font(Font.BOLD, 22));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(initials, (getWidth() - fm.stringWidth(initials)) / 2,
                    (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }
}
