package burnout.main;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import burnout.features.User;
import burnout.features.FileManager;
import burnout.features.FinanceManager;
import burnout.features.ScheduleManager;
import burnout.features.TaskManager;
import burnout.ui.MainPanel;
import burnout.ui.StartupPage;
import burnout.ui.Theme;

// The graphical (GUI) version of BurnOut. Run this class to open the application window.
// It uses the same classes and the same data file (burnout_data.txt) as the console version (BurnOut.java).
// The window opens on the start page first, then goes to the main screen.
public class BurnOutApp extends JFrame implements StartupPage.Listener {
    private static final String DATA_FILE = "burnout_data.txt";

    private final User user;
    private final ScheduleManager scheduleManager;
    private final TaskManager taskManager;
    private final FinanceManager financeManager;
    private final FileManager fileManager;

    private final CardLayout screens = new CardLayout();
    private final JPanel root = new JPanel(screens);
    private final StartupPage startPage;
    private MainPanel main;            // created every time the user enters the program

    public BurnOutApp(User user, ScheduleManager scheduleManager, TaskManager taskManager,
                      FinanceManager financeManager, FileManager fileManager) {
        super("BurnOut - Schedule, Task and Finance Manager for Working Students");
        this.user = user;
        this.scheduleManager = scheduleManager;
        this.taskManager = taskManager;
        this.financeManager = financeManager;
        this.fileManager = fileManager;

        startPage = new StartupPage(user, this);
        root.add(startPage, "start");
        setContentPane(root);
        setIconImage(createIcon());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1040, 640));
        setSize(1200, 740);
        setLocationRelativeTo(null);

        // Saves one last time when the window is closed (same as the console version when exiting).
        // Nothing is saved if there is no profile, so a deleted profile does not come back.
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (main != null && BurnOutApp.this.user.hasProfile()) {
                    main.save();
                }
            }
        });
        screens.show(root, "start");
    }

    // The user pressed Continue / Get Started on the start page.
    @Override
    public void onEnter(boolean newProfile) {
        if (newProfile) {
            save();
        }
        if (main != null) {
            root.remove(main);
        }
        main = new MainPanel(user, scheduleManager, taskManager, financeManager, fileManager,
                new Runnable() {
                    @Override
                    public void run() {
                        goToStartPage();
                    }
                });
        root.add(main, "main");
        screens.show(root, "main");
    }

    @Override
    public void onExit() {
        dispose();
        System.exit(0);
    }

    private void goToStartPage() {
        startPage.refresh();
        screens.show(root, "start");
    }

    private void save() {
        fileManager.saveData(user, scheduleManager.getSchedules(), taskManager.getTasks(),
                financeManager.getIncomeRecords(), financeManager.getExpenseRecords());
    }

    // A small program icon (an orange square with a B) so the window does not show the default Java icon.
    private static BufferedImage createIcon() {
        BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(Theme.ACCENT);
        g2.fillRoundRect(2, 2, 60, 60, 16, 16);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 40));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString("B", (64 - fm.stringWidth("B")) / 2, (64 - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
        return img;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                Theme.install();

                User user = new User();
                ScheduleManager scheduleManager = new ScheduleManager();
                TaskManager taskManager = new TaskManager();
                FinanceManager financeManager = new FinanceManager();
                FileManager fileManager = new FileManager(DATA_FILE);

                fileManager.loadData(user, scheduleManager.getSchedules(), taskManager.getTasks(),
                        financeManager.getIncomeRecords(), financeManager.getExpenseRecords());

                new BurnOutApp(user, scheduleManager, taskManager, financeManager, fileManager).setVisible(true);
            }
        });
    }
}
