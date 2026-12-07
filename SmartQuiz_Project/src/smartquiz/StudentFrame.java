package smartquiz;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/** Screen 2: student menu (choose topic, start quiz, view history, logout). */
public class StudentFrame extends JFrame {
    private QuizManager qm;
    private User user;
    private JComboBox<String> topicBox;

    public StudentFrame(QuizManager qm, User user) {
        this.qm = qm;
        this.user = user;
        setTitle("Smart Quiz - Student Menu");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(Theme.BG);
        setLayout(new BorderLayout());
        add(Theme.header("Welcome, " + user.getName(), "Role: " + user.getRole()), BorderLayout.NORTH);

        JPanel body = new JPanel(new GridLayout(0, 1, 0, 12));
        body.setBackground(Theme.BG);
        body.setBorder(new EmptyBorder(24, 40, 24, 40));

        body.add(Theme.label("Choose a topic (or type one):"));
        topicBox = new JComboBox<>(qm.getTopics());          // plain String[] from backend
        topicBox.setEditable(true);
        topicBox.setFont(Theme.BODY);
        body.add(topicBox);

        JButton start = Theme.button("Start Quiz", Theme.PRIMARY);
        JButton history = Theme.button("View My History", Theme.ACCENT);
        JButton logout = Theme.button("Logout", Theme.NEUTRAL);
        start.addActionListener(e -> startQuiz());
        history.addActionListener(e -> new HistoryFrame(qm, user).setVisible(true));
        logout.addActionListener(e -> {
            dispose();
            new LoginFrame(qm).setVisible(true);
        });
        body.add(start);
        body.add(history);
        body.add(logout);
        add(body, BorderLayout.CENTER);

        pack();
        setSize(420, getHeight() + 20);
        setLocationRelativeTo(null);
    }

    private void startQuiz() {
        Object selected = topicBox.getSelectedItem();
        String topic = (selected == null) ? "" : selected.toString().trim();
        try {
            Question[] quiz = qm.getQuestionsByTopic(topic);
            new QuizFrame(qm, user, topic, quiz).setVisible(true);
        } catch (EmptyQuizException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }
}
