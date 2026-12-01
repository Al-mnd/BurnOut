package burnout.ui;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import burnout.features.User;
import burnout.features.FileManager;
import burnout.features.FinanceManager;
import burnout.features.ScheduleManager;
import burnout.features.TaskManager;

// The main screen: the sidebar menu on the left and the selected page on the right.
// It also saves all data to the file when a page asks for it.
public class MainPanel extends JPanel implements AppContext {
    private final User user;
    private final ScheduleManager scheduleManager;
    private final TaskManager taskManager;
    private final FinanceManager financeManager;
    private final FileManager fileManager;
    private final Runnable exitToStart;     // goes back to the start page

    private final CardLayout cards = new CardLayout();
    private final JPanel pagePanel = new JPanel(cards);
    private final Map<String, Page> pages = new LinkedHashMap<String, Page>();
    private final Map<String, NavButton> navButtons = new LinkedHashMap<String, NavButton>();

    private final Avatar avatar = new Avatar();
    private final JLabel userName = Theme.label(" ", Font.BOLD, 13, Color.WHITE);
    private final JLabel userDetail = Theme.label(" ", Font.PLAIN, 11, Theme.SIDEBAR_TEXT);
    private final JLabel saveStatus = Theme.label("Changes are saved automatically", Font.PLAIN, 11,
            Theme.SIDEBAR_TEXT);

    public MainPanel(User user, ScheduleManager scheduleManager, TaskManager taskManager,
                     FinanceManager financeManager, FileManager fileManager, Runnable exitToStart) {
        super(new BorderLayout());
        this.user = user;
        this.scheduleManager = scheduleManager;
        this.taskManager = taskManager;
        this.financeManager = financeManager;
        this.fileManager = fileManager;
        this.exitToStart = exitToStart;

        // The order is the same as in the console main menu.
        addPage("Schedules", new SchedulePage(this, scheduleManager));
        addPage("Tasks", new TaskPage(this, taskManager));
        addPage("Finance", new FinancePage(this, financeManager));
        addPage("Summary", new SummaryPage(this, scheduleManager, taskManager, financeManager));
        addPage("Profile", new ProfilePage(this, user));

        pagePanel.setBackground(Theme.BACKGROUND);
        add(buildSidebar(), BorderLayout.WEST);
        add(pagePanel, BorderLayout.CENTER);

        updateUserInfo();
        showPage("Schedules");
    }

    private void addPage(String name, Page page) {
        pages.put(name, page);
        pagePanel.add(page, name);
    }

    public void showPage(String name) {
        pages.get(name).refresh();
        cards.show(pagePanel, name);
        for (Map.Entry<String, NavButton> entry : navButtons.entrySet()) {
            entry.getValue().setActive(entry.getKey().equals(name));
        }
    }

    // Saves everything to the data file. Pages call this after every change.
    @Override
    public boolean save() {
        boolean ok = fileManager.saveData(user, scheduleManager.getSchedules(), taskManager.getTasks(),
                financeManager.getIncomeRecords(), financeManager.getExpenseRecords());
        if (ok) {
            saveStatus.setText("All changes saved at "
                    + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        } else {
            saveStatus.setText("Could not save your data!");
            Theme.showError(this, "Save Error",
                    "BurnOut could not write to the data file.\nCheck that the folder is not read-only.");
        }
        return ok;
    }

    // Deletes the profile, all records and the data file, then goes back to the start page.
    @Override
    public void deleteProfile() {
        user.clear();
        scheduleManager.getSchedules().clear();
        taskManager.getTasks().clear();
        financeManager.getIncomeRecords().clear();
        financeManager.getExpenseRecords().clear();
        if (!fileManager.deleteFile()) {
            Theme.showError(this, "Delete Error",
                    "Your profile was removed, but the data file could not be deleted.\n"
                    + "Delete burnout_data.txt by hand to remove it completely.");
        }
        exitToStart.run();
    }

    // Saves, then goes back to the start page. Nothing is deleted.
    @Override
    public void showStartPage() {
        save();
        exitToStart.run();
    }

    // Updates the name shown at the bottom of the sidebar.
    @Override
    public void updateUserInfo() {
        userName.setText(user.getName());
        userDetail.setText(user.getWorkplace());
        avatar.setPerson(user.getName());
        avatar.repaint();
    }

    // ---------------------------------------------------------------
    // Sidebar
    // ---------------------------------------------------------------
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Theme.SIDEBAR);
        sidebar.setPreferredSize(new Dimension(232, 100));

        // Logo
        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setBorder(new EmptyBorder(28, 24, 26, 24));
        JLabel logo = new JLabel("<html><span style='color:#FFFFFF'>Burn</span>"
                + "<span style='color:#E8794A'>Out</span></html>");
        logo.setFont(Theme.font(Font.BOLD, 26));
        JLabel tagline = Theme.label("School, work and budget", Font.PLAIN, 12, Theme.SIDEBAR_TEXT);
        brand.add(logo);
        brand.add(Box.createVerticalStrut(3));
        brand.add(tagline);
        sidebar.add(brand, BorderLayout.NORTH);

        // Menu buttons
        JPanel nav = new JPanel();
        nav.setOpaque(false);
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        for (final String name : pages.keySet()) {
            NavButton button = new NavButton(name);
            button.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    showPage(name);
                }
            });
            navButtons.put(name, button);
            nav.add(button);
        }
        // A button at the bottom of the menu that goes back to the start page.
        nav.add(Box.createVerticalGlue());
        NavButton startButton = new NavButton("Start Page");
        startButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showStartPage();
            }
        });
        nav.add(startButton);
        sidebar.add(nav, BorderLayout.CENTER);

        // User info and save status
        JPanel person = new JPanel(new BorderLayout(12, 0));
        person.setOpaque(false);
        JPanel texts = new JPanel();
        texts.setOpaque(false);
        texts.setLayout(new BoxLayout(texts, BoxLayout.Y_AXIS));
        texts.add(userName);
        texts.add(userDetail);
        person.add(avatar, BorderLayout.WEST);
        person.add(texts, BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0x34, 0x45, 0x54)),
                new EmptyBorder(16, 20, 16, 20)));
        person.setAlignmentX(LEFT_ALIGNMENT);
        saveStatus.setAlignmentX(LEFT_ALIGNMENT);
        bottom.add(person);
        bottom.add(Box.createVerticalStrut(12));
        bottom.add(saveStatus);
        sidebar.add(bottom, BorderLayout.SOUTH);

        return sidebar;
    }

    // A menu button in the sidebar. The current page has an orange bar on the left.
    private static class NavButton extends JButton {
        private boolean active = false;
        private boolean over = false;

        NavButton(String text) {
            super(text);
            setFont(Theme.font(Font.PLAIN, 14));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setFocusable(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            setPreferredSize(new Dimension(232, 46));
            setAlignmentX(LEFT_ALIGNMENT);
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

        void setActive(boolean active) {
            this.active = active;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            if (active || over) {
                g2.setColor(Theme.SIDEBAR_HOVER);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
            if (active) {
                g2.setColor(Theme.ACCENT);
                g2.fillRect(0, 0, 4, getHeight());
            }
            g2.setFont(Theme.font(active ? Font.BOLD : Font.PLAIN, 14));
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(active ? Color.WHITE : Theme.SIDEBAR_TEXT);
            g2.drawString(getText(), 28, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    // A circle with the user's initials.
    private static class Avatar extends JPanel {
        private String initials = "?";

        Avatar() {
            setOpaque(false);
            setPreferredSize(new Dimension(38, 38));
        }

        void setPerson(String fullName) {
            String[] parts = fullName.trim().split("\\s+");
            String text = "";
            for (int i = 0; i < parts.length && text.length() < 2; i++) {
                if (!parts[i].isEmpty()) {
                    text += Character.toUpperCase(parts[i].charAt(0));
                }
            }
            initials = text.isEmpty() ? "?" : text;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(Theme.ACCENT);
            g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
            g2.setColor(Color.WHITE);
            g2.setFont(Theme.font(Font.BOLD, 13));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(initials, (getWidth() - fm.stringWidth(initials)) / 2,
                    (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }
}
