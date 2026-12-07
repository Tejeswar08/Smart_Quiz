package smartquiz;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

/** Screen 5: admin question manager and all-results view. */
public class AdminFrame extends JFrame {
    private QuizManager qm;
    private User admin;

    private Question[] shown = new Question[0];
    private ArrayTableModel questionModel =
            new ArrayTableModel(new String[] { "ID", "Topic", "Question", "Answer" });
    private JTable questionTable = new JTable(questionModel);

    private JTextField idField = new JTextField(10);
    private JTextField topicField = new JTextField(14);
    private JTextArea textArea = Theme.textArea(2);
    private JTextField[] optionFields = new JTextField[4];
    private JComboBox<String> correctBox = new JComboBox<>(new String[] { "A", "B", "C", "D" });
    private JTextArea explanationArea = Theme.textArea(2);

    private ArrayTableModel resultModel =
            new ArrayTableModel(new String[] { "Student ID", "Topic", "Score", "Date" });

    public AdminFrame(QuizManager qm, User admin) {
        this.qm = qm;
        this.admin = admin;
        setTitle("Smart Quiz - Admin");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(Theme.BG);
        setLayout(new BorderLayout());
        add(Theme.header("Admin Panel", "Welcome, " + admin.getName() + "  |  Role: "
                + admin.getRole()), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Theme.BOLD);
        tabs.addTab("Manage Questions", buildQuestionsTab());
        tabs.addTab("All Results", buildResultsTab());
        add(tabs, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 8));
        bottom.setBackground(Theme.BG);
        JButton logout = Theme.button("Logout", Theme.NEUTRAL);
        logout.addActionListener(e -> {
            dispose();
            new LoginFrame(qm).setVisible(true);
        });
        bottom.add(logout);
        add(bottom, BorderLayout.SOUTH);

        refreshQuestions();
        refreshResults();
        setSize(960, 720);
        setLocationRelativeTo(null);
    }

    // ---------------- Questions tab ----------------

    private JPanel buildQuestionsTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Theme.BG);

        questionTable.setFont(Theme.BODY);
        questionTable.setRowHeight(24);
        questionTable.getTableHeader().setFont(Theme.BOLD);
        questionTable.getColumnModel().getColumn(0).setMaxWidth(80);
        questionTable.getColumnModel().getColumn(3).setMaxWidth(70);
        questionTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillForm(questionTable.getSelectedRow());
            }
        });

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(questionTable), buildForm());
        split.setResizeWeight(0.35);
        panel.add(split, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Theme.BG);
        form.setBorder(new EmptyBorder(10, 14, 10, 14));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0; form.add(Theme.label("Question ID"), c);
        c.gridx = 1; form.add(idField, c);
        c.gridx = 2; form.add(Theme.label("Topic"), c);
        c.gridx = 3; form.add(topicField, c);

        c.gridx = 0; c.gridy = 1; form.add(Theme.label("Question"), c);
        c.gridx = 1; c.gridwidth = 3; form.add(new JScrollPane(textArea), c);
        c.gridwidth = 1;

        for (int i = 0; i < 4; i++) {
            optionFields[i] = new JTextField(20);
        }
        c.gridx = 0; c.gridy = 2; form.add(Theme.label("Option A"), c);
        c.gridx = 1; form.add(optionFields[0], c);
        c.gridx = 2; form.add(Theme.label("Option B"), c);
        c.gridx = 3; form.add(optionFields[1], c);
        c.gridx = 0; c.gridy = 3; form.add(Theme.label("Option C"), c);
        c.gridx = 1; form.add(optionFields[2], c);
        c.gridx = 2; form.add(Theme.label("Option D"), c);
        c.gridx = 3; form.add(optionFields[3], c);

        c.gridx = 0; c.gridy = 4; form.add(Theme.label("Correct answer"), c);
        c.gridx = 1; form.add(correctBox, c);

        c.gridx = 0; c.gridy = 5; form.add(Theme.label("Explanation"), c);
        c.gridx = 1; c.gridwidth = 3; form.add(new JScrollPane(explanationArea), c);
        c.gridwidth = 1;

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        buttons.setBackground(Theme.BG);
        JButton add = Theme.button("Add", Theme.ACCENT);
        JButton update = Theme.button("Update", Theme.PRIMARY);
        JButton delete = Theme.button("Delete", Theme.DANGER);
        JButton clear = Theme.button("Clear", Theme.NEUTRAL);
        add.addActionListener(e -> addQuestion());
        update.addActionListener(e -> updateQuestion());
        delete.addActionListener(e -> deleteQuestion());
        clear.addActionListener(e -> clearForm());
        buttons.add(add);
        buttons.add(update);
        buttons.add(delete);
        buttons.add(clear);
        c.gridx = 1; c.gridy = 6; c.gridwidth = 3; form.add(buttons, c);

        return form;
    }

    private String[] readOptions() {
        return new String[] { optionFields[0].getText(), optionFields[1].getText(),
                              optionFields[2].getText(), optionFields[3].getText() };
    }

    private void addQuestion() {
        try {
            qm.addQuestion(admin, idField.getText(), topicField.getText(), textArea.getText(),
                    readOptions(), correctBox.getSelectedIndex(), explanationArea.getText());
            refreshQuestions();
            clearForm();
            Theme.showInfo(this, "Question added.");
        } catch (AccessDeniedException | InvalidInputException | DuplicateIdException
                 | DataFileException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void updateQuestion() {
        try {
            qm.editQuestion(admin, idField.getText(), topicField.getText(), textArea.getText(),
                    readOptions(), correctBox.getSelectedIndex(), explanationArea.getText());
            refreshQuestions();
            Theme.showInfo(this, "Question updated.");
        } catch (AccessDeniedException | InvalidInputException | QuestionNotFoundException
                 | DataFileException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void deleteQuestion() {
        int ok = JOptionPane.showConfirmDialog(this,
                "Delete question " + idField.getText().trim() + "?", "Confirm delete",
                JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            qm.deleteQuestion(admin, idField.getText());
            refreshQuestions();
            clearForm();
            Theme.showInfo(this, "Question deleted.");
        } catch (AccessDeniedException | QuestionNotFoundException | DataFileException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void clearForm() {
        idField.setText("");
        topicField.setText("");
        textArea.setText("");
        for (int i = 0; i < 4; i++) {
            optionFields[i].setText("");
        }
        correctBox.setSelectedIndex(0);
        explanationArea.setText("");
        questionTable.clearSelection();
    }

    private void fillForm(int row) {
        if (row < 0 || row >= shown.length) {
            return;
        }
        Question q = shown[row];
        idField.setText(q.getId());
        topicField.setText(q.getTopic());
        textArea.setText(q.getText());
        for (int i = 0; i < 4; i++) {
            optionFields[i].setText(q.getOption(i));
        }
        correctBox.setSelectedIndex(q.getCorrectIndex());
        explanationArea.setText(q.getExplanation());
    }

    private void refreshQuestions() {
        shown = qm.getAllQuestions();
        String[][] rows = new String[shown.length][];
        for (int i = 0; i < shown.length; i++) {
            Question q = shown[i];
            rows[i] = new String[] { q.getId(), q.getTopic(), q.getText(),
                                     Tutor.letter(q.getCorrectIndex()) };
        }
        questionModel.setData(rows);
    }

    // ---------------- Results tab ----------------

    private JPanel buildResultsTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Theme.BG);
        JTable table = new JTable(resultModel);
        table.setFont(Theme.BODY);
        table.setRowHeight(26);
        table.getTableHeader().setFont(Theme.BOLD);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        bar.setBackground(Theme.BG);
        JButton refresh = Theme.button("Refresh", Theme.PRIMARY);
        refresh.addActionListener(e -> refreshResults());
        bar.add(refresh);
        panel.add(bar, BorderLayout.NORTH);
        return panel;
    }

    private void refreshResults() {
        try {
            Result[] all = qm.getAllResults(admin);
            String[][] rows = new String[all.length][];
            for (int i = 0; i < all.length; i++) {
                Result r = all[i];
                rows[i] = new String[] { r.getStudentId(), r.getTopic(),
                                         r.getScore() + " / " + r.getTotal(), r.getDate() };
            }
            resultModel.setData(rows);
        } catch (AccessDeniedException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }
}
