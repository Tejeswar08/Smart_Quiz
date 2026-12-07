package smartquiz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;

/** Screen 3: one question at a time, tutor feedback after each answer, final score. */
public class QuizFrame extends JFrame {
    private QuizManager qm;
    private User user;
    private String topic;
    private Question[] quiz;
    private int current = 0;
    private int score = 0;
    private boolean answered = false;

    private JLabel progressLabel = new JLabel();
    private JTextArea questionArea = Theme.textArea(3);
    private JRadioButton[] optionButtons = new JRadioButton[4];
    private ButtonGroup group = new ButtonGroup();
    private JTextArea feedbackArea = Theme.textArea(5);
    private JButton actionButton = Theme.button("Submit Answer", Theme.PRIMARY);

    public QuizFrame(QuizManager qm, User user, String topic, Question[] quiz) {
        this.qm = qm;
        this.user = user;
        this.topic = topic;
        this.quiz = quiz;
        setTitle("Quiz - " + topic);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getContentPane().setBackground(Theme.BG);
        setLayout(new BorderLayout());
        add(Theme.header("Quiz: " + topic, null), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setBackground(Theme.BG);
        body.setBorder(new EmptyBorder(16, 24, 16, 24));

        progressLabel.setFont(Theme.BOLD);
        progressLabel.setForeground(Theme.PRIMARY);
        questionArea.setEditable(false);
        questionArea.setFont(Theme.BOLD);
        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setBackground(Theme.BG);
        top.add(progressLabel, BorderLayout.NORTH);
        top.add(new JScrollPane(questionArea), BorderLayout.CENTER);
        body.add(top, BorderLayout.NORTH);

        JPanel opts = new JPanel(new GridLayout(4, 1, 0, 6));
        opts.setBackground(Theme.BG);
        for (int i = 0; i < 4; i++) {
            optionButtons[i] = new JRadioButton();
            optionButtons[i].setFont(Theme.BODY);
            optionButtons[i].setBackground(Theme.BG);
            group.add(optionButtons[i]);
            opts.add(optionButtons[i]);
        }
        body.add(opts, BorderLayout.CENTER);

        feedbackArea.setEditable(false);
        JPanel fb = new JPanel(new BorderLayout(0, 4));
        fb.setBackground(Theme.BG);
        fb.add(Theme.label("Tutor feedback"), BorderLayout.NORTH);
        fb.add(new JScrollPane(feedbackArea), BorderLayout.CENTER);
        body.add(fb, BorderLayout.SOUTH);
        add(body, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        bottom.setBackground(Theme.BG);
        actionButton.addActionListener(e -> onAction());
        bottom.add(actionButton);
        add(bottom, BorderLayout.SOUTH);

        showQuestion();
        setSize(620, 600);
        setLocationRelativeTo(null);
    }

    private void showQuestion() {
        Question q = quiz[current];
        progressLabel.setText("Question " + (current + 1) + " of " + quiz.length
                + "     Score: " + score);
        questionArea.setText(q.getText());
        group.clearSelection();
        for (int i = 0; i < 4; i++) {
            optionButtons[i].setText(Tutor.letter(i) + ".  " + q.getOption(i));
            optionButtons[i].setEnabled(true);
        }
        feedbackArea.setText("");
        feedbackArea.setBackground(Color.WHITE);
        actionButton.setText("Submit Answer");
        answered = false;
    }

    private int selectedIndex() {
        for (int i = 0; i < 4; i++) {
            if (optionButtons[i].isSelected()) {
                return i;
            }
        }
        return -1;
    }

    private void onAction() {
        if (!answered) {
            int chosen = selectedIndex();
            Question q = quiz[current];
            try {
                boolean correct = qm.checkAnswer(q, chosen);      // throws if nothing selected
                feedbackArea.setText(qm.getFeedback(q, chosen));  // AI feature (Tutor)
                feedbackArea.setBackground(correct ? Theme.GOOD_BG : Theme.BAD_BG);
                if (correct) {
                    score++;
                }
                for (int i = 0; i < 4; i++) {
                    optionButtons[i].setEnabled(false);
                }
                answered = true;
                progressLabel.setText("Question " + (current + 1) + " of " + quiz.length
                        + "     Score: " + score);
                actionButton.setText(current == quiz.length - 1 ? "Finish" : "Next Question");
            } catch (InvalidAnswerException ex) {
                Theme.showError(this, ex.getMessage());
            }
        } else if (current == quiz.length - 1) {
            finishQuiz();
        } else {
            current++;
            showQuestion();
        }
    }

    private void finishQuiz() {
        try {
            qm.saveResult(user, topic, score, quiz.length);
            JOptionPane.showMessageDialog(this,
                    "Quiz finished!\nTopic: " + topic + "\nScore: " + score + " / " + quiz.length
                    + "\n\nYour result has been saved.",
                    "Result", JOptionPane.INFORMATION_MESSAGE);
        } catch (InvalidInputException | DataFileException ex) {
            Theme.showError(this, ex.getMessage());
        }
        dispose();
    }
}
