package service;

import java.util.ArrayList;
import model.Expense;
import model.Income;
import model.Transaction;

public class TransactionService {

    private ArrayList<Transaction> transactions = new ArrayList<>();

    public boolean addTransaction(Transaction t) {
        if (searchTransaction(t.getId()) != null) {
            return false;
        }
        transactions.add(t);
        return true;
    }

    public ArrayList<Transaction> getAllTransactions() {
        return transactions;
    }

    public Transaction searchTransaction(String id) {
        for (Transaction t : transactions) {
            if (t.getId().equalsIgnoreCase(id)) {
                return t;
            }
        }
        return null;
    }

    // Replaces the old object, so the type (Income/Expense) can also change
    public boolean updateTransaction(String id, Transaction newTransaction) {
        for (int i = 0; i < transactions.size(); i++) {
            if (transactions.get(i).getId().equalsIgnoreCase(id)) {
                transactions.set(i, newTransaction);
                return true;
            }
        }
        return false;
    }

    public boolean deleteTransaction(String id) {
        Transaction t = searchTransaction(id);
        if (t != null) {
            transactions.remove(t);
            return true;
        }
        return false;
    }

    public ArrayList<Transaction> filterByCategory(String category) {
        ArrayList<Transaction> result = new ArrayList<>();
        for (Transaction t : transactions) {
            if (t.getCategory().equalsIgnoreCase(category)) {
                result.add(t);
            }
        }
        return result;
    }

    public double getTotalIncome() {
        double total = 0;
        for (Transaction t : transactions) {
            if (t instanceof Income) {
                total += t.getAmount();
            }
        }
        return total;
    }

    public double getTotalExpense() {
        double total = 0;
        for (Transaction t : transactions) {
            if (t instanceof Expense) {
                total += t.getAmount();
            }
        }
        return total;
    }

    public double getBalance() {
        return getTotalIncome() - getTotalExpense();
    }
}

