package burnout.ui;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import burnout.features.ClassSchedule;
import burnout.features.Schedule;
import burnout.features.WorkSchedule;
import burnout.features.ScheduleManager;
import burnout.features.TimeUtil;

// Schedule Management screen: add, view (with search and filter), update and delete
// class and work schedules. Times are shown in 12-hour format with AM/PM.
public class SchedulePage extends Page {
    private static final String[] COLUMNS = {"No.", "Type", "Title", "Date", "Start", "End", "Length", "Conflict"};
    private static final String[] FILTERS = {"All schedules", "Classes only", "Work only", "Conflicts only"};

    private final ScheduleManager manager;
    private final Theme.ReadOnlyModel model;
    private final JTable table;
    private final TableRowSorter<TableModel> sorter;
    private final TableCard card;
    private final JTextField searchField = Theme.searchField(16, "Search title");
    private final JComboBox<String> filterBox = Theme.styleCombo(new JComboBox<String>(FILTERS));
    private final JLabel countLabel = Theme.label("", java.awt.Font.PLAIN, 13, Theme.MUTED);
    private final JLabel hintLabel = Theme.label("", java.awt.Font.PLAIN, 12, Theme.MUTED);
    private final Theme.FlatButton updateButton = Theme.secondaryButton("Update");
    private final Theme.FlatButton deleteButton = Theme.dangerButton("Delete");

    public SchedulePage(AppContext app, ScheduleManager manager) {
        super(app, "Schedules", "Your class and work schedules. Overlapping entries are marked as conflicts.");
        this.manager = manager;

        model = new Theme.ReadOnlyModel(COLUMNS, Integer.class, String.class, String.class,
                String.class, String.class, String.class, String.class, String.class);
        table = new JTable(model);
        Theme.styleTable(table);
        sorter = new TableRowSorter<TableModel>(model);
        table.setRowSorter(sorter);
        // "8:00 AM" and "10:00 AM" must be sorted by the real time, not by the text.
        Comparator<String> byTime = new Comparator<String>() {
            @Override
            public int compare(String a, String b) {
                LocalTime x = TimeUtil.parse(a);
                LocalTime y = TimeUtil.parse(b);
                if (x == null || y == null) {
                    return a.compareTo(b);
                }
                return x.compareTo(y);
            }
        };
        sorter.setComparator(4, byTime);
        sorter.setComparator(5, byTime);
        sorter.setSortable(6, false);
        sorter.setSortable(7, false);
        Theme.setColumnWidths(table, 50, 90, 250, 110, 90, 90, 90, 100);
        table.getColumnModel().getColumn(1).setCellRenderer(new Theme.ChipRenderer());
        table.getColumnModel().getColumn(6).setCellRenderer(
                new Theme.TextRenderer(javax.swing.SwingConstants.LEFT, Theme.MUTED, false));
        table.getColumnModel().getColumn(7).setCellRenderer(new Theme.ChipRenderer());

        card = new TableCard(null, table);
        searchField.setToolTipText("Search by title");
        searchField.setPreferredSize(new java.awt.Dimension(200, 34));
        searchField.setMaximumSize(new java.awt.Dimension(200, 34));
        filterBox.setPreferredSize(new java.awt.Dimension(160, 34));
        filterBox.setMaximumSize(new java.awt.Dimension(160, 34));
        card.addLeft(searchField);
        card.addLeft(filterBox);
        card.addRight(countLabel);
        card.addFooterLeft(hintLabel);
        card.addFooterRight(updateButton);
        card.addFooterRight(deleteButton);
        content.add(card, java.awt.BorderLayout.CENTER);

        Theme.FlatButton addButton = Theme.primaryButton("Add Schedule");
        addAction(addButton);

        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openForm(null);
            }
        });
        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                editSelected();
            }
        });
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteSelected();
            }
        });
        filterBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                applyFilter();
            }
        });
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                applyFilter();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                applyFilter();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                applyFilter();
            }
        });
        table.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                updateButtons();
            }
        });
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    editSelected();
                }
            }
        });

        refresh();
    }

    @Override
    public void refresh() {
        ArrayList<Schedule> list = manager.getSchedules();
        Collections.sort(list, Schedule.BY_DATE_TIME);     // earliest first
        model.setRowCount(0);
        for (int i = 0; i < list.size(); i++) {
            Schedule s = list.get(i);
            boolean clash = findConflict(s, s) != null;
            model.addRow(new Object[]{
                    i + 1,
                    s.getType().equals("CLASS") ? "Class" : "Work",
                    s.getTitle(), s.getDate(),
                    TimeUtil.display(s.getStartTime()), TimeUtil.display(s.getEndTime()),
                    TimeUtil.length(s.getStartTime(), s.getEndTime()),
                    clash ? "Conflict" : ""});
        }
        applyFilter();
    }

    // Uses the search text and the dropdown filter, then updates the counts and the empty message.
    private void applyFilter() {
        final String keyword = searchField.getText().trim().toLowerCase();
        final int mode = filterBox.getSelectedIndex();
        sorter.setRowFilter(new RowFilter<TableModel, Integer>() {
            @Override
            public boolean include(Entry<? extends TableModel, ? extends Integer> entry) {
                if (!keyword.isEmpty() && !entry.getStringValue(2).toLowerCase().contains(keyword)) {
                    return false;
                }
                if (mode == 1 && !entry.getStringValue(1).equals("Class")) {
                    return false;
                }
                if (mode == 2 && !entry.getStringValue(1).equals("Work")) {
                    return false;
                }
                if (mode == 3 && !entry.getStringValue(7).equals("Conflict")) {
                    return false;
                }
                return true;
            }
        });

        int total = manager.getSchedules().size();
        int shown = table.getRowCount();
        int conflicts = 0;
        for (int i = 0; i < model.getRowCount(); i++) {
            if (model.getValueAt(i, 7).equals("Conflict")) {
                conflicts++;
            }
        }
        if (total == 0) {
            card.showEmpty("No schedules yet. Click \"Add Schedule\" to create your first one.");
            countLabel.setText("0 schedules");
        } else if (shown == 0) {
            card.showEmpty("No schedules match your search or filter.");
            countLabel.setText("0 of " + total);
        } else {
            card.showTable();
            String text = shown == total ? total + (total == 1 ? " schedule" : " schedules")
                    : "Showing " + shown + " of " + total;
            if (conflicts > 0) {
                text += "  -  " + conflicts + (conflicts == 1 ? " has a conflict" : " have conflicts");
            }
            countLabel.setText(text);
        }
        updateButtons();
    }

    private void updateButtons() {
        int index = selectedIndex();
        boolean selected = index >= 0 && index < manager.getSchedules().size();
        updateButton.setEnabled(selected);
        deleteButton.setEnabled(selected);
        hintLabel.setText(selected ? "Selected: " + manager.getSchedules().get(index).getTitle()
                : "Select a schedule in the table to update or delete it.");
    }

    // Index of the selected schedule in the list, or -1. The "No." column shows the position + 1.
    private int selectedIndex() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return -1;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        return (Integer) model.getValueAt(modelRow, 0) - 1;
    }

    private void editSelected() {
        int index = selectedIndex();
        if (index >= 0) {
            openForm(manager.getSchedules().get(index));
        }
    }

    private void deleteSelected() {
        int index = selectedIndex();
        if (index < 0) {
            return;
        }
        Schedule s = manager.getSchedules().get(index);
        if (Theme.confirm(this, "Delete Schedule", "Delete \"" + s.getTitle() + "\"?\nThis cannot be undone.",
                "Delete", "Cancel")) {
            manager.getSchedules().remove(index);
            app.save();
            refresh();
        }
    }

    // Checks if another schedule overlaps with "check" (same logic as the console version).
    private Schedule findConflict(Schedule check, Schedule ignore) {
        for (Schedule s : manager.getSchedules()) {
            if (s != ignore && check.conflictsWith(s)) {
                return s;
            }
        }
        return null;
    }

    private static Schedule build(boolean isClass, String title, String date, String start, String end) {
        if (isClass) {
            return new ClassSchedule(title, date, start, end);
        }
        return new WorkSchedule(title, date, start, end);
    }

    private static String describe(Schedule s) {
        String kind = s.getType().equals("CLASS") ? "Class" : "Work";
        return "[" + kind + "] " + s.getTitle() + ", " + s.getDate() + ", "
                + TimeUtil.display(s.getStartTime()) + " - " + TimeUtil.display(s.getEndTime());
    }

    // One form is used for both adding (existing == null) and updating.
    private void openForm(final Schedule existing) {
        final boolean editing = existing != null;
        final FormDialog dialog = new FormDialog(this,
                editing ? "Update Schedule" : "Add Schedule",
                editing ? "Change the details below." : "Enter the details of the class or work shift.",
                editing ? "Save Changes" : "Add Schedule");

        final JComboBox<String> type = Theme.styleCombo(new JComboBox<String>(new String[]{"Class", "Work"}));
        final javax.swing.JTextField title = Theme.field(22);
        final Pickers.DatePicker date;
        final Pickers.TimePicker start;
        final Pickers.TimePicker end;

        if (editing) {
            type.setSelectedIndex(existing.getType().equals("CLASS") ? 0 : 1);
            type.setEnabled(false);   // the type of an existing schedule cannot be changed (same as before)
            title.setText(existing.getTitle());
            date = new Pickers.DatePicker(Pickers.parseDate(existing.getDate()), true);
            start = new Pickers.TimePicker(existing.getStartTime(), "08:00");   // 8:00 AM
            end = new Pickers.TimePicker(existing.getEndTime(), "09:00");
        } else {
            date = new Pickers.DatePicker(LocalDate.now(), true);
            start = new Pickers.TimePicker("08:00", "08:00");
            end = new Pickers.TimePicker("09:00", "09:00");
        }

        dialog.addRow("Type", type);
        dialog.addRow("Title", title);
        dialog.addRow("Date", date);
        dialog.addRow("Start time", start);
        dialog.addRow("End time", end);
        dialog.addRow("", Theme.label("Times are in 12-hour format (AM / PM).", java.awt.Font.PLAIN, 11, Theme.MUTED));

        dialog.setValidator(new FormDialog.Validator() {
            @Override
            public String validate() {
                String t = FormDialog.clean(title.getText());
                if (t.isEmpty()) {
                    return "Please enter a title.";
                }
                String s = start.getValue();
                String e = end.getValue();
                if (e.compareTo(s) <= 0) {
                    return "End time must be later than the start time (a schedule cannot go past midnight).";
                }
                Schedule candidate = build(type.getSelectedIndex() == 0, t, date.getValue(), s, e);
                Schedule clash = findConflict(candidate, existing);
                if (clash != null) {
                    String message = "This schedule overlaps with:\n" + describe(clash) + "\n\nSave it anyway?";
                    if (!Theme.confirm(dialog.getWindow(), "Schedule Conflict", message, "Save Anyway", "Go Back")) {
                        return "Change the date or time to avoid the conflict.";
                    }
                }
                return null;
            }
        });

        if (dialog.showDialog()) {
            String t = FormDialog.clean(title.getText());
            if (editing) {
                existing.updateSchedule(t, date.getValue(), start.getValue(), end.getValue());
            } else {
                manager.getSchedules().add(build(type.getSelectedIndex() == 0, t,
                        date.getValue(), start.getValue(), end.getValue()));
            }
            app.save();
            refresh();
        }
    }
}
