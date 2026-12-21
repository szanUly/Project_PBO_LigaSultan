import view.HalamanAwalFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new HalamanAwalFrame().setVisible(true));
    }
}