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
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import burnout.features.Task;
import burnout.features.TaskManager;

// Task Management screen: add, view (with filters), search, update,
// mark as completed, change priority and delete tasks.
public class TaskPage extends Page {
    private static final String[] COLUMNS = {"No.", "Task", "Description", "Deadline", "Priority", "Status"};
    private static final String[] PRIORITIES = {"High", "Medium", "Low"};
    private static final String[] FILTERS = {"All tasks", "Pending only", "Completed only", "High priority only", "Overdue only"};

    private final TaskManager manager;
    private final Theme.ReadOnlyModel model;
    private final JTable table;
    private final TableRowSorter<TableModel> sorter;
    private final TableCard card;
    private final JTextField searchField = Theme.searchField(16, "Search task name");
    private final JComboBox<String> filterBox = Theme.styleCombo(new JComboBox<String>(FILTERS));
    private final JLabel hintLabel = Theme.label("", Font.PLAIN, 12, Theme.MUTED);
    private final JLabel countLabel = Theme.label("", Font.PLAIN, 13, Theme.MUTED);
    private final Theme.FlatButton updateButton = Theme.secondaryButton("Update");
    private final Theme.FlatButton completeButton = Theme.secondaryButton("Mark Completed");   // changes to "Mark Pending" for completed tasks
    private final Theme.FlatButton priorityButton = Theme.secondaryButton("Change Priority");
    private final Theme.FlatButton deleteButton = Theme.dangerButton("Delete");

    public TaskPage(AppContext app, TaskManager manager) {
        super(app, "Tasks", "Track your academic and work tasks, deadlines and progress.");
        this.manager = manager;

        model = new Theme.ReadOnlyModel(COLUMNS, Integer.class, String.class, String.class,
                String.class, String.class, String.class);
        table = new JTable(model) {
            // Shows the full description when the mouse stays on a long description cell.
            @Override
            public String getToolTipText(MouseEvent e) {
                int row = rowAtPoint(e.getPoint());
                int col = columnAtPoint(e.getPoint());
                if (row >= 0 && col == 2) {
                    Object v = getValueAt(row, col);
                    if (v != null) {
                        return "<html><div style='width:280px'>" + Theme.escapeHtml(v.toString()) + "</div></html>";
                    }
                }
                return null;
            }
        };
        Theme.styleTable(table);
        sorter = new TableRowSorter<TableModel>(model);
        table.setRowSorter(sorter);
        Theme.setColumnWidths(table, 50, 200, 280, 110, 100, 120);
        table.getColumnModel().getColumn(4).setMinWidth(90);
        table.getColumnModel().getColumn(5).setMinWidth(112);
        table.getColumnModel().getColumn(2).setCellRenderer(
                new Theme.TextRenderer(javax.swing.SwingConstants.LEFT, Theme.MUTED, false));
        table.getColumnModel().getColumn(4).setCellRenderer(new Theme.ChipRenderer());
        table.getColumnModel().getColumn(5).setCellRenderer(new Theme.ChipRenderer());

        card = new TableCard(null, table);
        searchField.setToolTipText("Search by task name");
        searchField.setPreferredSize(new java.awt.Dimension(200, 34));
        searchField.setMaximumSize(new java.awt.Dimension(200, 34));
        filterBox.setPreferredSize(new java.awt.Dimension(170, 34));
        filterBox.setMaximumSize(new java.awt.Dimension(170, 34));
        card.addLeft(searchField);
        card.addLeft(filterBox);
        card.addRight(countLabel);
        card.addFooterLeft(hintLabel);
        card.addFooterRight(updateButton);
        card.addFooterRight(completeButton);
        card.addFooterRight(priorityButton);
        card.addFooterRight(deleteButton);
        content.add(card, BorderLayout.CENTER);

        Theme.FlatButton addButton = Theme.primaryButton("Add Task");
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
        completeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                completeSelected();
            }
        });
        priorityButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                changePriority();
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

    // A task that is not completed and past its deadline is shown as Overdue.
    private String statusToShow(Task t) {
        String today = LocalDate.now().toString();
        if (!t.isCompleted() && t.getDeadline().compareTo(today) < 0) {
            return "Overdue";
        }
        return t.getStatus();
    }

    @Override
    public void refresh() {
        ArrayList<Task> list = manager.getTasks();
        model.setRowCount(0);
        for (int i = 0; i < list.size(); i++) {
            Task t = list.get(i);
            model.addRow(new Object[]{i + 1, t.getTaskName(), t.getDescription(),
                    t.getDeadline(), t.getPriority(), statusToShow(t)});
        }
        applyFilter();
    }

    // Uses the search text and the dropdown filter on the table.
    private void applyFilter() {
        final String keyword = searchField.getText().trim().toLowerCase();
        final int mode = filterBox.getSelectedIndex();
        sorter.setRowFilter(new RowFilter<TableModel, Integer>() {
            @Override
            public boolean include(Entry<? extends TableModel, ? extends Integer> entry) {
                String name = entry.getStringValue(1).toLowerCase();
                String priority = entry.getStringValue(4);
                String status = entry.getStringValue(5);
                if (!keyword.isEmpty() && !name.contains(keyword)) {
                    return false;
                }
                if (mode == 1 && status.equals("Completed")) {
                    return false;
                }
                if (mode == 2 && !status.equals("Completed")) {
                    return false;
                }
                if (mode == 3 && !priority.equals("High")) {
                    return false;
                }
                if (mode == 4 && !status.equals("Overdue")) {
                    return false;
                }
                return true;
            }
        });

        int total = manager.getTasks().size();
        int shown = table.getRowCount();
        if (total == 0) {
            card.showEmpty("No tasks yet. Click \"Add Task\" to create your first one.");
            countLabel.setText("0 tasks");
        } else if (shown == 0) {
            card.showEmpty("No tasks match your search or filter.");
            countLabel.setText("0 of " + total);
        } else {
            card.showTable();
            countLabel.setText(shown == total ? total + (total == 1 ? " task" : " tasks")
                    : "Showing " + shown + " of " + total);
        }
        updateButtons();
    }

    private void updateButtons() {
        int index = selectedIndex();
        boolean selected = index >= 0 && index < manager.getTasks().size();
        hintLabel.setText(selected ? "Selected: " + manager.getTasks().get(index).getTaskName()
                : "Select a task in the table to use these actions.");
        updateButton.setEnabled(selected);
        priorityButton.setEnabled(selected);
        deleteButton.setEnabled(selected);
        completeButton.setEnabled(selected);
        // A completed task can be changed back to pending, for example if it was marked by mistake.
        completeButton.setText(selected && manager.getTasks().get(index).isCompleted()
                ? "Mark Pending" : "Mark Completed");
        completeButton.revalidate();
    }

    // Index of the selected task in the list, or -1. The "No." column shows the position + 1.
    private int selectedIndex() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return -1;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        int index = (Integer) model.getValueAt(modelRow, 0) - 1;
        return index < manager.getTasks().size() ? index : -1;
    }

    private void editSelected() {
        int index = selectedIndex();
        if (index >= 0) {
            openForm(manager.getTasks().get(index));
        }
    }

    private void completeSelected() {
        int index = selectedIndex();
        if (index >= 0) {
            Task task = manager.getTasks().get(index);
            if (task.isCompleted()) {
                task.markPending();
            } else {
                task.markCompleted();
            }
            app.save();
            refresh();
        }
    }

    private void changePriority() {
        int index = selectedIndex();
        if (index < 0) {
            return;
        }
        Task task = manager.getTasks().get(index);
        FormDialog dialog = new FormDialog(this, "Change Priority",
                "Task: " + task.getTaskName(), "Save");
        JComboBox<String> priority = Theme.styleCombo(new JComboBox<String>(PRIORITIES));
        priority.setSelectedItem(task.getPriority());
        dialog.addRow("Priority", priority);
        if (dialog.showDialog()) {
            task.setPriority((String) priority.getSelectedItem());
            app.save();
            refresh();
        }
    }

    private void deleteSelected() {
        int index = selectedIndex();
        if (index < 0) {
            return;
        }
        Task task = manager.getTasks().get(index);
        if (Theme.confirm(this, "Delete Task", "Delete \"" + task.getTaskName() + "\"?\nThis cannot be undone.",
                "Delete", "Cancel")) {
            manager.getTasks().remove(index);
            app.save();
            refresh();
        }
    }

    // One form is used for both adding (existing == null) and updating.
    private void openForm(final Task existing) {
        final boolean editing = existing != null;
        final FormDialog dialog = new FormDialog(this,
                editing ? "Update Task" : "Add Task",
                editing ? "Change the details below." : "Enter the details of the task.",
                editing ? "Save Changes" : "Add Task");

        final JTextField name = Theme.field(24);
        final JTextField description = Theme.field(24);
        final JComboBox<String> priority = Theme.styleCombo(new JComboBox<String>(PRIORITIES));
        final Pickers.DatePicker deadline;

        if (editing) {
            name.setText(existing.getTaskName());
            description.setText(existing.getDescription());
            priority.setSelectedItem(existing.getPriority());
            deadline = new Pickers.DatePicker(Pickers.parseDate(existing.getDeadline()), true);
        } else {
            priority.setSelectedIndex(1);   // Medium
            deadline = new Pickers.DatePicker(LocalDate.now(), true);
        }

        dialog.addRow("Task name", name);
        dialog.addRow("Description", description);
        dialog.addRow("Deadline", deadline);
        dialog.addRow("Priority", priority);

        dialog.setValidator(new FormDialog.Validator() {
            @Override
            public String validate() {
                if (FormDialog.clean(name.getText()).isEmpty()) {
                    return "Please enter a task name.";
                }
                if (FormDialog.clean(description.getText()).isEmpty()) {
                    return "Please enter a description.";
                }
                return null;
            }
        });

        if (dialog.showDialog()) {
            String n = FormDialog.clean(name.getText());
            String d = FormDialog.clean(description.getText());
            String p = (String) priority.getSelectedItem();
            if (editing) {
                existing.updateTask(n, d, deadline.getValue(), p);
            } else {
                manager.getTasks().add(new Task(n, d, deadline.getValue(), p));
            }
            app.save();
            refresh();
        }
    }
}
