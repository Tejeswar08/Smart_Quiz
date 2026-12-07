package smartquiz;

import java.awt.BorderLayout;
import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;

/** Screen 4: the logged-in student's own quiz history. */
public class HistoryFrame extends JFrame {

    public HistoryFrame(QuizManager qm, User user) {
        setTitle("My History");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getContentPane().setBackground(Theme.BG);
        setLayout(new BorderLayout());
        add(Theme.header("My Quiz History", user.getName() + " (" + user.getId() + ")"),
            BorderLayout.NORTH);

        Result[] history = qm.getHistory(user.getId());
        String[][] rows = new String[history.length][];
        for (int i = 0; i < history.length; i++) {
            Result r = history[i];
            rows[i] = new String[] { r.getDate(), r.getTopic(),
                                     r.getScore() + " / " + r.getTotal() };
        }
        ArrayTableModel model = new ArrayTableModel(new String[] { "Date", "Topic", "Score" });
        model.setData(rows);
        JTable table = new JTable(model);
        table.setFont(Theme.BODY);
        table.setRowHeight(26);
        table.getTableHeader().setFont(Theme.BOLD);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new EmptyBorder(12, 16, 16, 16));
        scroll.getViewport().setBackground(Theme.BG);
        add(scroll, BorderLayout.CENTER);
        setSize(480, 360);
        setLocationRelativeTo(null);
    }
}
