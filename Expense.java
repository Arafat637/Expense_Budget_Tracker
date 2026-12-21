package model;

public class Expense extends Transaction {

    private String paymentMethod;

    public Expense(String id, String title, String category,
                   double amount, String date, String paymentMethod) {
        super(id, title, category, amount, date);
        this.paymentMethod = paymentMethod;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    @Override
    public String getType() {
        return "Expense";
    }

    @Override
    public String getExtraInfo() {
        return paymentMethod;
    }

    @Override
    public void displayDetails() {
        System.out.println("Type: Expense");
        System.out.println("ID: " + getId());
        System.out.println("Title: " + getTitle());
        System.out.println("Category: " + getCategory());
        System.out.println("Amount: " + getAmount());
        System.out.println("Date: " + getDate());
        System.out.println("Payment Method: " + paymentMethod);
    }
}
