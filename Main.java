package main;

import javax.swing.SwingUtilities;
import ui.BudgetTrackerGUI;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new BudgetTrackerGUI();
        });
    }
}
