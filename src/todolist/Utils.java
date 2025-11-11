package todolist;

import javax.swing.*;

public class Utils {
    public static void showError(String message) {
        JOptionPane.showMessageDialog(null, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void showInfo(String message) {
        JOptionPane.showMessageDialog(null, message, "Info", JOptionPane.INFORMATION_MESSAGE);
    }

    public static int parsePriority(String prio) {
        return switch(prio.toLowerCase()) {
            case "high" -> 1;
            case "medium" -> 2;
            default -> 3;
        };
    }
}
