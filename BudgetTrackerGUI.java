package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import model.Expense;
import model.Income;
import model.Transaction;
import service.TransactionService;

public class BudgetTrackerGUI extends JFrame {

    private JTextField txtId;
    private JTextField txtTitle;
    private JComboBox<String> cmbCategory;
    private JTextField txtAmount;
    private JTextField txtDate;
    private JComboBox<String> cmbType;
    private JLabel lblExtra;
    private JTextField txtExtra;
    private JTextField txtBudget;

    private JButton btnAdd;
    private JButton btnUpdate;
    private JButton btnDelete;
    private JButton btnSearch;
    private JButton btnClear;
    private JButton btnFilter;
    private JButton btnShowAll;
    private JButton btnSetBudget;

    private JLabel lblIncome;
    private JLabel lblExpense;
    private JLabel lblBalance;
    private JLabel lblBudgetStatus;

    private JTable transactionTable;
    private DefaultTableModel tableModel;

    private TransactionService service;
    private double budgetLimit = 0;

    public BudgetTrackerGUI() {
        service = new TransactionService();

        setTitle("Expense & Budget Tracker");
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ---------- NORTH: heading + summary ----------
        JPanel northPanel = new JPanel(new BorderLayout(5, 10));

        JLabel heading = new JLabel(
                "EXPENSE & BUDGET TRACKER", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 25));
        northPanel.add(heading, BorderLayout.NORTH);

        JPanel summaryPanel = new JPanel(new GridLayout(1, 4, 10, 10));
        summaryPanel.setBorder(BorderFactory.createTitledBorder("Summary"));

        lblIncome = new JLabel("Total Income: 0.00", SwingConstants.CENTER);
        lblExpense = new JLabel("Total Expense: 0.00", SwingConstants.CENTER);
        lblBalance = new JLabel("Balance: 0.00", SwingConstants.CENTER);
        lblBudgetStatus = new JLabel("Budget: Not set", SwingConstants.CENTER);

        Font summaryFont = new Font("Arial", Font.BOLD, 16);
        lblIncome.setFont(summaryFont);
        lblExpense.setFont(summaryFont);
        lblBalance.setFont(summaryFont);
        lblBudgetStatus.setFont(summaryFont);

        summaryPanel.add(lblIncome);
        summaryPanel.add(lblExpense);
        summaryPanel.add(lblBalance);
        summaryPanel.add(lblBudgetStatus);
        northPanel.add(summaryPanel, BorderLayout.CENTER);

        mainPanel.add(northPanel, BorderLayout.NORTH);

        // ---------- FORM ----------
        JPanel formPanel = new JPanel(new GridLayout(8, 2, 10, 12));
        formPanel.setBorder(
                BorderFactory.createTitledBorder("Transaction Information"));

        formPanel.add(new JLabel("Transaction ID:"));
        txtId = new JTextField();
        formPanel.add(txtId);

        formPanel.add(new JLabel("Title:"));
        txtTitle = new JTextField();
        formPanel.add(txtTitle);

        formPanel.add(new JLabel("Type:"));
        cmbType = new JComboBox<>(new String[]{"Income", "Expense"});
        formPanel.add(cmbType);

        formPanel.add(new JLabel("Category:"));
        cmbCategory = new JComboBox<>(new String[]{
                "Food", "Transport", "Bills", "Shopping",
                "Education", "Salary", "Tuition", "Gift", "Other"});
        cmbCategory.setEditable(true);
        formPanel.add(cmbCategory);

        formPanel.add(new JLabel("Amount:"));
        txtAmount = new JTextField();
        formPanel.add(txtAmount);

        formPanel.add(new JLabel("Date (yyyy-MM-dd):"));
        txtDate = new JTextField(LocalDate.now().toString());
        formPanel.add(txtDate);

        lblExtra = new JLabel("Source:");
        formPanel.add(lblExtra);
        txtExtra = new JTextField();
        formPanel.add(txtExtra);

        formPanel.add(new JLabel("Monthly Budget Limit:"));
        JPanel budgetRow = new JPanel(new BorderLayout(5, 0));
        txtBudget = new JTextField();
        btnSetBudget = new JButton("Set");
        budgetRow.add(txtBudget, BorderLayout.CENTER);
        budgetRow.add(btnSetBudget, BorderLayout.EAST);
        formPanel.add(budgetRow);

        // ---------- TABLE ----------
        String[] columns = {
                "ID", "Title", "Type", "Category",
                "Amount", "Date", "Source / Payment"};

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        transactionTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(transactionTable);
        scrollPane.setBorder(
                BorderFactory.createTitledBorder("Transaction Records"));

        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 15, 15));
        centerPanel.add(formPanel);
        centerPanel.add(scrollPane);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // ---------- BUTTONS ----------
        JPanel buttonPanel = new JPanel(new GridLayout(2, 4, 10, 10));

        btnAdd = new JButton("Add Transaction");
        btnUpdate = new JButton("Update");
        btnDelete = new JButton("Delete");
        btnSearch = new JButton("Search by ID");
        btnFilter = new JButton("Filter by Category");
        btnShowAll = new JButton("Show All");
        btnClear = new JButton("Clear");

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnSearch);
        buttonPanel.add(btnFilter);
        buttonPanel.add(btnShowAll);
        buttonPanel.add(btnClear);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(mainPanel);

        // ---------- EVENTS ----------
        btnAdd.addActionListener(e -> addTransaction());
        btnUpdate.addActionListener(e -> updateTransaction());
        btnDelete.addActionListener(e -> deleteTransaction());
        btnSearch.addActionListener(e -> searchTransaction());
        btnFilter.addActionListener(e -> filterByCategory());
        btnShowAll.addActionListener(e -> refreshTable(service.getAllTransactions()));
        btnClear.addActionListener(e -> clearFields());
        btnSetBudget.addActionListener(e -> setBudget());
        cmbType.addActionListener(e -> updateExtraLabel());

        transactionTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedTransaction();
            }
        });

        setVisible(true);
    }

    // ---------- CRUD ----------

    private void addTransaction() {
        if (!validateFields()) {
            return;
        }

        Transaction t = buildTransaction();
        boolean added = service.addTransaction(t);

        if (added) {
            refreshTable(service.getAllTransactions());
            refreshSummary();
            JOptionPane.showMessageDialog(this,
                    "Transaction added successfully!");
            clearFields();
            checkBudget();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Transaction ID already exists!");
        }
    }

    private void updateTransaction() {
        if (!validateFields()) {
            return;
        }

        String id = txtId.getText().trim();
        Transaction t = buildTransaction();
        boolean updated = service.updateTransaction(id, t);

        if (updated) {
            refreshTable(service.getAllTransactions());
            refreshSummary();
            JOptionPane.showMessageDialog(this,
                    "Transaction updated successfully!");
            clearFields();
            checkBudget();
        } else {
            JOptionPane.showMessageDialog(this, "Transaction not found!");
        }
    }

    private void deleteTransaction() {
        String id = txtId.getText().trim();

        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter Transaction ID.");
            return;
        }

        Transaction t = service.searchTransaction(id);
        if (t == null) {
            JOptionPane.showMessageDialog(this, "Transaction not found!");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this transaction?",
                "Delete Confirmation",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            service.deleteTransaction(id);
            refreshTable(service.getAllTransactions());
            refreshSummary();
            JOptionPane.showMessageDialog(this,
                    "Transaction deleted successfully!");
            clearFields();
        }
    }

    private void searchTransaction() {
        String id = txtId.getText().trim();

        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter Transaction ID.");
            return;
        }

        Transaction t = service.searchTransaction(id);

        if (t != null) {
            fillForm(t);
            JOptionPane.showMessageDialog(this,
                    "Transaction found successfully!");
        } else {
            JOptionPane.showMessageDialog(this, "Transaction not found!");
        }
    }

    private void filterByCategory() {
        Object selected = cmbCategory.getSelectedItem();
        String category = selected == null ? "" : selected.toString().trim();

        if (category.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please select a category to filter.");
            return;
        }

        ArrayList<Transaction> result = service.filterByCategory(category);

        if (result.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No transactions found in this category.");
        }
        refreshTable(result);
    }

    // ---------- BUDGET ----------

    private void setBudget() {
        String text = txtBudget.getText().trim();

        try {
            double limit = Double.parseDouble(text);
            if (limit <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Budget limit must be greater than 0.");
                return;
            }
            budgetLimit = limit;
            refreshSummary();
            JOptionPane.showMessageDialog(this, "Budget limit set!");
            checkBudget();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid budget amount.");
        }
    }

    private void checkBudget() {
        if (budgetLimit > 0 && service.getTotalExpense() > budgetLimit) {
            double over = service.getTotalExpense() - budgetLimit;
            JOptionPane.showMessageDialog(this,
                    "Over budget! You have exceeded your limit by "
                            + String.format("%.2f", over) + ".",
                    "Budget Warning",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    // ---------- HELPERS ----------

    private Transaction buildTransaction() {
        String id = txtId.getText().trim();
        String title = txtTitle.getText().trim();
        String category = cmbCategory.getSelectedItem().toString().trim();
        double amount = Double.parseDouble(txtAmount.getText().trim());
        String date = txtDate.getText().trim();
        String extra = txtExtra.getText().trim();
        String type = cmbType.getSelectedItem().toString();

        // Polymorphism: parent reference, child object
        if (type.equals("Income")) {
            return new Income(id, title, category, amount, date, extra);
        } else {
            return new Expense(id, title, category, amount, date, extra);
        }
    }

    private void fillForm(Transaction t) {
        txtId.setText(t.getId());
        txtTitle.setText(t.getTitle());
        cmbType.setSelectedItem(t.getType());
        cmbCategory.setSelectedItem(t.getCategory());
        txtAmount.setText(String.valueOf(t.getAmount()));
        txtDate.setText(t.getDate());
        txtExtra.setText(t.getExtraInfo());
        updateExtraLabel();
    }

    private void updateExtraLabel() {
        if (cmbType.getSelectedItem().toString().equals("Income")) {
            lblExtra.setText("Source:");
        } else {
            lblExtra.setText("Payment Method:");
        }
    }

    private void clearFields() {
        txtId.setText("");
        txtTitle.setText("");
        cmbType.setSelectedIndex(0);
        cmbCategory.setSelectedIndex(0);
        txtAmount.setText("");
        txtDate.setText(LocalDate.now().toString());
        txtExtra.setText("");
        transactionTable.clearSelection();
        updateExtraLabel();
    }

    private boolean validateFields() {
        String id = txtId.getText().trim();
        String title = txtTitle.getText().trim();
        Object cat = cmbCategory.getSelectedItem();
        String category = cat == null ? "" : cat.toString().trim();
        String amountText = txtAmount.getText().trim();
        String date = txtDate.getText().trim();
        String extra = txtExtra.getText().trim();

        if (id.isEmpty() || title.isEmpty() || category.isEmpty()
                || amountText.isEmpty() || date.isEmpty() || extra.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.");
            return false;
        }

        try {
            double amount = Double.parseDouble(amountText);
            if (amount <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Amount must be greater than 0.");
                return false;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid amount.");
            return false;
        }

        try {
            LocalDate.parse(date);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Date must be in yyyy-MM-dd format (e.g. 2026-12-21).");
            return false;
        }

        return true;
    }

    private void refreshTable(ArrayList<Transaction> list) {
        tableModel.setRowCount(0);

        for (Transaction t : list) {
            Object[] row = {
                    t.getId(),
                    t.getTitle(),
                    t.getType(),
                    t.getCategory(),
                    String.format("%.2f", t.getAmount()),
                    t.getDate(),
                    t.getExtraInfo()
            };
            tableModel.addRow(row);
        }
    }

    private void refreshSummary() {
        double income = service.getTotalIncome();
        double expense = service.getTotalExpense();
        double balance = service.getBalance();

        lblIncome.setText("Total Income: " + String.format("%.2f", income));
        lblExpense.setText("Total Expense: " + String.format("%.2f", expense));
        lblBalance.setText("Balance: " + String.format("%.2f", balance));

        if (balance < 0) {
            lblBalance.setForeground(Color.RED);
        } else {
            lblBalance.setForeground(new Color(0, 130, 0));
        }

        if (budgetLimit > 0) {
            double remaining = budgetLimit - expense;
            if (remaining < 0) {
                lblBudgetStatus.setText("Budget: OVER by "
                        + String.format("%.2f", -remaining));
                lblBudgetStatus.setForeground(Color.RED);
            } else {
                lblBudgetStatus.setText("Budget left: "
                        + String.format("%.2f", remaining));
                lblBudgetStatus.setForeground(new Color(0, 130, 0));
            }
        } else {
            lblBudgetStatus.setText("Budget: Not set");
            lblBudgetStatus.setForeground(Color.BLACK);
        }
    }

    private void loadSelectedTransaction() {
        int row = transactionTable.getSelectedRow();

        if (row >= 0) {
            String id = tableModel.getValueAt(row, 0).toString();
            Transaction t = service.searchTransaction(id);
            if (t != null) {
                fillForm(t);
            }
        }
    }
}
