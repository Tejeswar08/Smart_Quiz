package smartquiz;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/** Program entry point: loads data through the backend and opens the login screen. */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                QuizManager qm = new QuizManager("data");
                new LoginFrame(qm).setVisible(true);
            } catch (DataFileException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "Cannot start",
                                              JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
