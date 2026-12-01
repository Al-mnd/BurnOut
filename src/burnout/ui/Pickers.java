package burnout.ui;

import javax.swing.JComboBox;
import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Month;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.time.format.TextStyle;
import java.util.Locale;

// Date and time inputs made with dropdowns/spinners, so the user cannot type
// an invalid date or time. They return the same text formats the system already uses.
public final class Pickers {
    private Pickers() { }

    // Reads "YYYY-MM-DD". Uses today's date if the saved text is damaged.
    public static LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text);
        } catch (DateTimeParseException e) {
            return LocalDate.now();
        }
    }

    // Reads "HH:MM". Uses the given default if the saved text is damaged.
    public static LocalTime parseTime(String text, String fallback) {
        try {
            return LocalTime.parse(text);
        } catch (DateTimeParseException e) {
            return LocalTime.parse(fallback);
        }
    }

    // ---------------------------------------------------------------
    // Month / Day / Year dropdowns. If showDay = false, only Month / Year are shown.
    // ---------------------------------------------------------------
    public static class DatePicker extends JPanel {
        private final boolean showDay;
        private final JComboBox<String> monthBox = new JComboBox<String>();
        private final JComboBox<Integer> dayBox = new JComboBox<Integer>();
        private final JComboBox<Integer> yearBox = new JComboBox<Integer>();
        private boolean updating = false;
        private Runnable onChange;

        public DatePicker(LocalDate initial, boolean showDay) {
            super(new FlowLayout(FlowLayout.LEFT, 0, 0));
            this.showDay = showDay;
            setOpaque(false);

            for (int m = 1; m <= 12; m++) {
                monthBox.addItem(Month.of(m).getDisplayName(TextStyle.SHORT, Locale.ENGLISH));
            }
            int thisYear = LocalDate.now().getYear();
            int firstYear = Math.min(initial.getYear(), thisYear - 3);
            int lastYear = Math.max(initial.getYear(), thisYear + 8);
            for (int y = firstYear; y <= lastYear; y++) {
                yearBox.addItem(y);
            }

            Theme.styleCombo(monthBox);
            Theme.styleCombo(dayBox);
            Theme.styleCombo(yearBox);
            monthBox.setPreferredSize(new Dimension(90, 34));
            dayBox.setPreferredSize(new Dimension(76, 34));
            yearBox.setPreferredSize(new Dimension(98, 34));

            monthBox.setSelectedIndex(initial.getMonthValue() - 1);
            yearBox.setSelectedItem(initial.getYear());
            rebuildDays(initial.getDayOfMonth());

            add(monthBox);
            add(javax.swing.Box.createHorizontalStrut(6));
            if (showDay) {
                add(dayBox);
                add(javax.swing.Box.createHorizontalStrut(6));
            }
            add(yearBox);

            java.awt.event.ActionListener monthOrYearChanged = new java.awt.event.ActionListener() {
                @Override
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    if (updating) {
                        return;
                    }
                    Object selectedDay = dayBox.getSelectedItem();
                    rebuildDays(selectedDay == null ? 1 : (Integer) selectedDay);
                    fireChange();
                }
            };
            monthBox.addActionListener(monthOrYearChanged);
            yearBox.addActionListener(monthOrYearChanged);
            dayBox.addActionListener(new java.awt.event.ActionListener() {
                @Override
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    if (!updating) {
                        fireChange();
                    }
                }
            });
        }

        // Fills the Day dropdown with the correct number of days for the selected month and year.
        private void rebuildDays(int keepDay) {
            updating = true;
            int year = (Integer) yearBox.getSelectedItem();
            int month = monthBox.getSelectedIndex() + 1;
            int length = YearMonth.of(year, month).lengthOfMonth();
            dayBox.removeAllItems();
            for (int d = 1; d <= length; d++) {
                dayBox.addItem(d);
            }
            dayBox.setSelectedItem(Math.min(keepDay, length));
            updating = false;
        }

        private void fireChange() {
            if (onChange != null) {
                onChange.run();
            }
        }

        public void setOnChange(Runnable onChange) {
            this.onChange = onChange;
        }

        public LocalDate getDate() {
            int year = (Integer) yearBox.getSelectedItem();
            int month = monthBox.getSelectedIndex() + 1;
            int day = showDay ? (Integer) dayBox.getSelectedItem() : 1;
            return LocalDate.of(year, month, day);
        }

        // "YYYY-MM-DD", or "YYYY-MM" if the day is hidden.
        public String getValue() {
            LocalDate d = getDate();
            if (showDay) {
                return d.toString();
            }
            return String.format("%04d-%02d", d.getYear(), d.getMonthValue());
        }
    }

    // ---------------------------------------------------------------
    // Hour : Minute AM/PM dropdowns (12-hour clock).
    // The saved value is still 24-hour "HH:MM", so the data file stays the same.
    // ---------------------------------------------------------------
    public static class TimePicker extends JPanel {
        private final JComboBox<String> hourBox = new JComboBox<String>();
        private final JComboBox<String> minuteBox = new JComboBox<String>();
        private final JComboBox<String> periodBox = new JComboBox<String>(new String[]{"AM", "PM"});

        public TimePicker(String initial, String fallback) {
            super(new FlowLayout(FlowLayout.LEFT, 0, 0));
            setOpaque(false);
            LocalTime time = parseTime(initial, fallback);

            for (int h = 1; h <= 12; h++) {
                hourBox.addItem(String.valueOf(h));
            }
            // Minutes go up by 5. If a saved time has a different minute (for example 8:07),
            // it is added to the list so it is not lost when the schedule is edited.
            for (int m = 0; m < 60; m++) {
                if (m % 5 == 0 || m == time.getMinute()) {
                    minuteBox.addItem(String.format("%02d", m));
                }
            }
            int hour12 = time.getHour() % 12 == 0 ? 12 : time.getHour() % 12;
            hourBox.setSelectedItem(String.valueOf(hour12));
            minuteBox.setSelectedItem(String.format("%02d", time.getMinute()));
            periodBox.setSelectedIndex(time.getHour() >= 12 ? 1 : 0);

            Theme.styleCombo(hourBox);
            Theme.styleCombo(minuteBox);
            Theme.styleCombo(periodBox);
            hourBox.setPreferredSize(new Dimension(72, 34));
            minuteBox.setPreferredSize(new Dimension(72, 34));
            periodBox.setPreferredSize(new Dimension(78, 34));

            add(hourBox);
            add(javax.swing.Box.createHorizontalStrut(8));
            add(Theme.label(":", java.awt.Font.BOLD, 14, Theme.MUTED));
            add(javax.swing.Box.createHorizontalStrut(8));
            add(minuteBox);
            add(javax.swing.Box.createHorizontalStrut(8));
            add(periodBox);
        }

        // "HH:MM" in 24-hour format, the same as what the schedule files already use.
        public String getValue() {
            int hour = Integer.parseInt((String) hourBox.getSelectedItem()) % 12;   // 12 becomes 0
            if (periodBox.getSelectedIndex() == 1) {
                hour += 12;
            }
            return String.format("%02d:%s", hour, minuteBox.getSelectedItem());
        }
    }
}
