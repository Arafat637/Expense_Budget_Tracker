package model;

public class Income extends Transaction {

    private String source;

    public Income(String id, String title, String category,
                  double amount, String date, String source) {
        super(id, title, category, amount, date);
        this.source = source;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    @Override
    public String getType() {
        return "Income";
    }

    @Override
    public String getExtraInfo() {
        return source;
    }

    @Override
    public void displayDetails() {
        System.out.println("Type: Income");
        System.out.println("ID: " + getId());
        System.out.println("Title: " + getTitle());
        System.out.println("Category: " + getCategory());
        System.out.println("Amount: " + getAmount());
        System.out.println("Date: " + getDate());
        System.out.println("Source: " + source);
    }
}
