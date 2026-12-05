package burnout.ui;

import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.ArrayList;
import burnout.features.Expense;
import burnout.features.Income;
import burnout.features.FinanceManager;

// Finance Management screen: add income and expenses, see the records and the balance.
public class FinancePage extends Page {
    private static final String[] CATEGORIES = {"Food", "Transportation", "School", "Bills", "Others"};
    private static final String ALL_START = "0000-01-01";
    private static final String ALL_END = "9999-12-31";

    private final FinanceManager finance;
    private final Theme.ReadOnlyModel incomeModel;
    private final Theme.ReadOnlyModel expenseModel;
    private final TableCard incomeCard;
    private final TableCard expenseCard;
    private final JTable incomeTable;
    private final JTable expenseTable;
    private final Theme.FlatButton deleteIncomeButton = Theme.dangerButton("Delete Selected");
    private final Theme.FlatButton deleteExpenseButton = Theme.dangerButton("Delete Selected");
    private final Theme.StatCard incomeStat = new Theme.StatCard("Total income");
    private final Theme.StatCard expenseStat = new Theme.StatCard("Total expenses");
    private final Theme.StatCard balanceStat = new Theme.StatCard("Remaining balance");

    public FinancePage(AppContext app, FinanceManager finance) {
        super(app, "Finance", "Record your salary and daily expenses. Select a record to delete it.");
        this.finance = finance;

        // Totals at the top
        JPanel stats = new JPanel(new GridLayout(1, 3, 16, 0));
        stats.setOpaque(false);
        stats.add(incomeStat);
        stats.add(expenseStat);
        stats.add(balanceStat);

        // Income table
        incomeModel = new Theme.ReadOnlyModel(new String[]{"Date", "Description", "Amount"},
                String.class, String.class, Double.class);
        incomeTable = new JTable(incomeModel);
        Theme.styleTable(incomeTable);
        Theme.setColumnWidths(incomeTable, 100, 140, 130);
        incomeTable.getColumnModel().getColumn(0).setMinWidth(96);
        incomeTable.getColumnModel().getColumn(2).setCellRenderer(new Theme.MoneyRenderer(Theme.GREEN));
        incomeCard = new TableCard("Income", incomeTable);
        incomeCard.addFooterRight(deleteIncomeButton);

        // Expense table
        expenseModel = new Theme.ReadOnlyModel(new String[]{"Date", "Description", "Category", "Amount"},
                String.class, String.class, String.class, Double.class);
        expenseTable = new JTable(expenseModel);
        Theme.styleTable(expenseTable);
        Theme.setColumnWidths(expenseTable, 100, 150, 130, 130);
        expenseTable.getColumnModel().getColumn(0).setMinWidth(96);
        expenseTable.getColumnModel().getColumn(2).setMinWidth(110);
        expenseTable.getColumnModel().getColumn(2).setCellRenderer(
                new Theme.TextRenderer(javax.swing.SwingConstants.LEFT, Theme.MUTED, false));
        expenseTable.getColumnModel().getColumn(3).setCellRenderer(new Theme.MoneyRenderer(Theme.AMBER));
        expenseCard = new TableCard("Expenses", expenseTable);
        expenseCard.addFooterRight(deleteExpenseButton);

        // The expense table has one extra column, so it is given a little more width.
        JPanel tables = new JPanel(new GridBagLayout());
        tables.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.BOTH;
        gc.weighty = 1;
        gc.weightx = 0.42;
        gc.insets = new Insets(0, 0, 0, 16);
        tables.add(incomeCard, gc);
        gc.weightx = 0.58;
        gc.insets = new Insets(0, 0, 0, 0);
        tables.add(expenseCard, gc);

        content.add(stats, BorderLayout.NORTH);
        content.add(tables, BorderLayout.CENTER);

        Theme.FlatButton addIncome = Theme.secondaryButton("Add Income");
        Theme.FlatButton addExpense = Theme.primaryButton("Add Expense");
        addAction(addIncome);
        addAction(addExpense);
        addIncome.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addIncome();
            }
        });
        addExpense.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addExpense();
            }
        });

        deleteIncomeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteIncome();
            }
        });
        deleteExpenseButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteExpense();
            }
        });
        ListSelectionListener selectionChanged = new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                updateButtons();
            }
        };
        incomeTable.getSelectionModel().addListSelectionListener(selectionChanged);
        expenseTable.getSelectionModel().addListSelectionListener(selectionChanged);

        refresh();
    }

    private void updateButtons() {
        deleteIncomeButton.setEnabled(incomeTable.getSelectedRow() >= 0);
        deleteExpenseButton.setEnabled(expenseTable.getSelectedRow() >= 0);
    }

    // The table rows are in the same order as the lists, so the row number is the list index.
    private void deleteIncome() {
        int row = incomeTable.getSelectedRow();
        if (row < 0 || row >= finance.getIncomeRecords().size()) {
            return;
        }
        Income record = finance.getIncomeRecords().get(row);
        if (Theme.confirm(this, "Delete Income", "Delete \"" + record.getDescription() + "\" ("
                + FinanceManager.money(record.getAmount()) + ")?\nThis cannot be undone.", "Delete", "Cancel")) {
            finance.getIncomeRecords().remove(row);
            app.save();
            refresh();
        }
    }

    private void deleteExpense() {
        int row = expenseTable.getSelectedRow();
        if (row < 0 || row >= finance.getExpenseRecords().size()) {
            return;
        }
        Expense record = finance.getExpenseRecords().get(row);
        if (Theme.confirm(this, "Delete Expense", "Delete \"" + record.getDescription() + "\" ("
                + FinanceManager.money(record.getAmount()) + ")?\nThis cannot be undone.", "Delete", "Cancel")) {
            finance.getExpenseRecords().remove(row);
            app.save();
            refresh();
        }
    }

    @Override
    public void refresh() {
        ArrayList<Income> incomes = finance.getIncomeRecords();
        incomeModel.setRowCount(0);
        for (Income i : incomes) {
            incomeModel.addRow(new Object[]{i.getDate(), i.getDescription(), i.getAmount()});
        }
        if (incomes.isEmpty()) {
            incomeCard.showEmpty("No income recorded yet.");
        } else {
            incomeCard.showTable();
        }

        ArrayList<Expense> expenses = finance.getExpenseRecords();
        expenseModel.setRowCount(0);
        for (Expense e : expenses) {
            expenseModel.addRow(new Object[]{e.getDate(), e.getDescription(), e.getCategory(), e.getAmount()});
        }
        if (expenses.isEmpty()) {
            expenseCard.showEmpty("No expenses recorded yet.");
        } else {
            expenseCard.showTable();
        }

        double balance = finance.calculateBalance();
        incomeStat.setValue(FinanceManager.money(finance.getTotalIncome(ALL_START, ALL_END)), Theme.GREEN);
        expenseStat.setValue(FinanceManager.money(finance.getTotalExpenses(ALL_START, ALL_END)), Theme.AMBER);
        balanceStat.setValue(FinanceManager.money(balance), balance < 0 ? Theme.RED : Theme.TEXT);
        updateButtons();
    }

    // Reads an amount of money. Returns null if it is not a positive number.
    private static Double parseAmount(String text) {
        try {
            double value = Double.parseDouble(text.trim().replace(",", ""));
            if (value > 0 && value < 1e12) {
                return Math.round(value * 100) / 100.0;   // keep only two decimal places (centavos)
            }
        } catch (NumberFormatException e) {
            // null is returned below
        }
        return null;
    }

    private void addIncome() {
        final FormDialog dialog = new FormDialog(this, "Add Income",
                "The date is today unless you change it.", "Add Income");
        final JTextField description = Theme.field(22);
        final JTextField amount = Theme.field(22);
        final Pickers.DatePicker date = new Pickers.DatePicker(LocalDate.now(), true);
        dialog.addRow("Description", description);
        dialog.addRow("Amount (PHP)", amount);
        dialog.addRow("Date", date);
        description.setToolTipText("For example: Salary, Allowance");

        dialog.setValidator(new FormDialog.Validator() {
            @Override
            public String validate() {
                if (FormDialog.clean(description.getText()).isEmpty()) {
                    return "Please enter a description (for example: Salary).";
                }
                if (parseAmount(amount.getText()) == null) {
                    return "Amount must be a number greater than 0.";
                }
                return null;
            }
        });

        if (dialog.showDialog()) {
            finance.getIncomeRecords().add(new Income(FormDialog.clean(description.getText()),
                    parseAmount(amount.getText()), date.getValue()));
            app.save();
            refresh();
        }
    }

    private void addExpense() {
        final FormDialog dialog = new FormDialog(this, "Add Expense",
                "The date is today unless you change it.", "Add Expense");
        final JTextField description = Theme.field(22);
        final JComboBox<String> category = Theme.styleCombo(new JComboBox<String>(CATEGORIES));
        final JTextField amount = Theme.field(22);
        final Pickers.DatePicker date = new Pickers.DatePicker(LocalDate.now(), true);
        dialog.addRow("Description", description);
        dialog.addRow("Category", category);
        dialog.addRow("Amount (PHP)", amount);
        dialog.addRow("Date", date);

        dialog.setValidator(new FormDialog.Validator() {
            @Override
            public String validate() {
                if (FormDialog.clean(description.getText()).isEmpty()) {
                    return "Please enter a description.";
                }
                if (parseAmount(amount.getText()) == null) {
                    return "Amount must be a number greater than 0.";
                }
                return null;
            }
        });

        if (dialog.showDialog()) {
            finance.getExpenseRecords().add(new Expense(FormDialog.clean(description.getText()),
                    (String) category.getSelectedItem(), parseAmount(amount.getText()),
                    date.getValue()));
            app.save();
            refresh();
        }
    }
}
