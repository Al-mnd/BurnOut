package burnout.ui;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import burnout.features.Expense;
import burnout.features.Schedule;
import burnout.features.Task;
import burnout.features.FinanceManager;
import burnout.features.ScheduleManager;
import burnout.features.TaskManager;

// Weekly / Monthly summary screen. The date rules are the same as the console version (Summary.java).
public class SummaryPage extends Page {
    private static final String[] CATEGORIES = {"Food", "Transportation", "School", "Bills", "Others"};

    private final ScheduleManager scheduleManager;
    private final TaskManager taskManager;
    private final FinanceManager finance;

    private final JComboBox<String> periodBox = Theme.styleCombo(
            new JComboBox<String>(new String[]{"Weekly", "Monthly", "All records"}));
    private final Pickers.DatePicker weekStart;
    private final Pickers.DatePicker monthPicker;
    private final JPanel pickerCards = new JPanel(new CardLayout());
    private final JLabel rangeLabel = Theme.label("", Font.BOLD, 13, Theme.TEXT);

    private final Theme.StatCard incomeStat = new Theme.StatCard("Total income");
    private final Theme.StatCard expenseStat = new Theme.StatCard("Total expenses");
    private final Theme.StatCard balanceStat = new Theme.StatCard("Remaining balance");

    private final Theme.InfoCard taskCard = new Theme.InfoCard("Tasks");
    private final JLabel completedValue = taskCard.addRow("Completed");
    private final JLabel pendingValue = taskCard.addRow("Pending");
    private final JLabel nextValue = taskCard.addRow("Next deadline");

    private final Theme.InfoCard scheduleCard = new Theme.InfoCard("Schedules");
    private final JLabel classValue = scheduleCard.addRow("Class schedules");
    private final JLabel workValue = scheduleCard.addRow("Work schedules");

    private final BarsPanel bars = new BarsPanel();

    public SummaryPage(AppContext app, ScheduleManager scheduleManager, TaskManager taskManager,
                       FinanceManager finance) {
        super(app, "Summary", "Overview of your tasks, schedules and finances for a chosen period.");
        this.scheduleManager = scheduleManager;
        this.taskManager = taskManager;
        this.finance = finance;

        LocalDate monday = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        weekStart = new Pickers.DatePicker(monday, true);
        monthPicker = new Pickers.DatePicker(LocalDate.now(), false);

        // ----- Period controls -----
        pickerCards.setOpaque(false);
        pickerCards.add(wrapPicker("Week starting", weekStart), "0");
        pickerCards.add(wrapPicker("Month", monthPicker), "1");
        pickerCards.add(new JPanel() {
            {
                setOpaque(false);
            }
        }, "2");

        JPanel controlsLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        controlsLeft.setOpaque(false);
        controlsLeft.add(Theme.label("Period", Font.BOLD, 12, Theme.MUTED));
        periodBox.setPreferredSize(new Dimension(140, 34));
        controlsLeft.add(periodBox);
        controlsLeft.add(pickerCards);

        Theme.Card controls = new Theme.Card(new BorderLayout());
        controls.setBorder(new EmptyBorder(14, 20, 14, 20));
        controls.add(controlsLeft, BorderLayout.WEST);
        controls.add(rangeLabel, BorderLayout.EAST);

        // ----- Finance numbers -----
        JPanel stats = new JPanel(new GridLayout(1, 3, 16, 0));
        stats.setOpaque(false);
        stats.add(incomeStat);
        stats.add(expenseStat);
        stats.add(balanceStat);

        // ----- Tasks and schedules on the left, expenses by category on the right -----
        JPanel left = new JPanel(new GridLayout(0, 1, 0, 16));
        left.setOpaque(false);
        left.add(taskCard);
        left.add(scheduleCard);

        Theme.Card categoryCard = new Theme.Card(new BorderLayout(0, 12));
        categoryCard.setBorder(new EmptyBorder(16, 20, 16, 20));
        categoryCard.add(Theme.label("Expenses by category", Font.BOLD, 15, Theme.TEXT), BorderLayout.NORTH);
        categoryCard.add(bars, BorderLayout.CENTER);

        JPanel lower = new JPanel(new GridLayout(1, 2, 16, 0));
        lower.setOpaque(false);
        lower.add(left);
        lower.add(categoryCard);

        // "lower" keeps its normal height instead of stretching to fill the window.
        JPanel lowerHolder = new JPanel(new BorderLayout());
        lowerHolder.setOpaque(false);
        lowerHolder.add(lower, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        body.add(stats, BorderLayout.NORTH);
        body.add(lowerHolder, BorderLayout.CENTER);

        // Scrolls on small screens so nothing is cut off.
        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.setBackground(Theme.BACKGROUND);
        scroll.getViewport().setBackground(Theme.BACKGROUND);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        content.add(controls, BorderLayout.NORTH);
        content.add(scroll, BorderLayout.CENTER);

        // Listeners are added last, after all the components are created.
        periodBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ((CardLayout) pickerCards.getLayout()).show(pickerCards, String.valueOf(periodBox.getSelectedIndex()));
                refresh();
            }
        });
        Runnable update = new Runnable() {
            @Override
            public void run() {
                refresh();
            }
        };
        weekStart.setOnChange(update);
        monthPicker.setOnChange(update);

        refresh();
    }

    private JPanel wrapPicker(String text, Pickers.DatePicker picker) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        p.setOpaque(false);
        p.add(Theme.label(text, Font.BOLD, 12, Theme.MUTED));
        p.add(picker);
        return p;
    }

    private static boolean inRange(String date, String start, String end) {
        return date.compareTo(start) >= 0 && date.compareTo(end) <= 0;
    }

    @Override
    public void refresh() {
        String start;
        String end;
        String label;
        switch (periodBox.getSelectedIndex()) {
            case 0:
                LocalDate first = weekStart.getDate();
                start = first.toString();
                end = first.plusDays(6).toString();
                label = "Week of " + start + " to " + end;
                break;
            case 1:
                String month = monthPicker.getValue();
                start = month + "-01";
                end = month + "-31";
                label = "Month of " + month;
                break;
            default:
                start = "0000-01-01";
                end = "9999-12-31";
                label = "All records";
        }
        rangeLabel.setText(label);

        // Tasks: counted by their deadline
        int completed = 0;
        int pending = 0;
        String nextDeadline = "";
        String nextTaskName = "";
        for (Task t : taskManager.getTasks()) {
            if (inRange(t.getDeadline(), start, end)) {
                if (t.isCompleted()) {
                    completed++;
                } else {
                    pending++;
                    if (nextDeadline.isEmpty() || t.getDeadline().compareTo(nextDeadline) < 0) {
                        nextDeadline = t.getDeadline();
                        nextTaskName = t.getTaskName();
                    }
                }
            }
        }
        completedValue.setText(String.valueOf(completed));
        completedValue.setForeground(Theme.GREEN);
        pendingValue.setText(String.valueOf(pending));
        nextValue.setText(nextDeadline.isEmpty() ? "None" : nextTaskName + " (" + nextDeadline + ")");

        // Schedules: counted by their date
        int classCount = 0;
        int workCount = 0;
        for (Schedule s : scheduleManager.getSchedules()) {
            if (inRange(s.getDate(), start, end)) {
                if (s.getType().equals("CLASS")) {
                    classCount++;
                } else {
                    workCount++;
                }
            }
        }
        classValue.setText(String.valueOf(classCount));
        workValue.setText(String.valueOf(workCount));

        // Finances
        double income = finance.getTotalIncome(start, end);
        double expenses = finance.getTotalExpenses(start, end);
        double balance = income - expenses;
        incomeStat.setValue(FinanceManager.money(income), Theme.GREEN);
        expenseStat.setValue(FinanceManager.money(expenses), Theme.RED);
        balanceStat.setValue(FinanceManager.money(balance), balance < 0 ? Theme.RED : Theme.TEXT);

        double[] totals = new double[CATEGORIES.length];
        for (int i = 0; i < CATEGORIES.length; i++) {
            for (Expense e : finance.getExpenseRecords()) {
                if (e.getCategory().equals(CATEGORIES[i]) && inRange(e.getDate(), start, end)) {
                    totals[i] += e.getAmount();
                }
            }
        }
        bars.setData(CATEGORIES, totals);
    }

    // Draws one horizontal bar for each expense category.
    private static class BarsPanel extends JPanel {
        private String[] names = new String[0];
        private double[] values = new double[0];

        BarsPanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(300, 5 * 44));
        }

        void setData(String[] names, double[] values) {
            this.names = names;
            this.values = values;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            double max = 0;
            for (double v : values) {
                max = Math.max(max, v);
            }

            int rowHeight = 44;
            int nameWidth = 110;
            int amountWidth = 120;
            int barX = nameWidth;
            int barWidth = Math.max(40, getWidth() - nameWidth - amountWidth - 8);

            for (int i = 0; i < names.length; i++) {
                int top = i * rowHeight;
                int mid = top + rowHeight / 2;

                g2.setFont(Theme.font(Font.PLAIN, 13));
                FontMetrics fm = g2.getFontMetrics();
                g2.setColor(Theme.TEXT);
                g2.drawString(names[i], 0, mid + fm.getAscent() / 2 - 1);

                g2.setColor(new java.awt.Color(0xEC, 0xEF, 0xF2));
                g2.fillRoundRect(barX, mid - 6, barWidth, 12, 12, 12);
                if (max > 0 && values[i] > 0) {
                    int fill = (int) Math.max(8, Math.round(barWidth * (values[i] / max)));
                    g2.setColor(Theme.ACCENT);
                    g2.fillRoundRect(barX, mid - 6, fill, 12, 12, 12);
                }

                String amount = FinanceManager.money(values[i]);
                g2.setFont(Theme.font(Font.BOLD, 13));
                fm = g2.getFontMetrics();
                g2.setColor(Theme.TEXT);
                g2.drawString(amount, getWidth() - fm.stringWidth(amount), mid + fm.getAscent() / 2 - 1);
            }
            g2.dispose();
        }
    }
}
