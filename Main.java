
package UAS;

public class Main {
    public static void main(String[] args) {
        // Biar GUI lebih aman
        javax.swing.SwingUtilities.invokeLater(() -> {
            new MemoryGame().setVisible(true);
        });
    }
}
