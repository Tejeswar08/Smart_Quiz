package smartquiz;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

/** Screen 1: login (and student registration). Calls QuizManager for all processing. */
public class LoginFrame extends JFrame {
    private QuizManager qm;
    private JTextField idField = new JTextField(16);
    private JPasswordField passField = new JPasswordField(16);

    public LoginFrame(QuizManager qm) {
        this.qm = qm;
        setTitle("Smart Quiz & Study Tutor - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(Theme.BG);
        setLayout(new BorderLayout());
        add(Theme.header("Smart Quiz & Study Tutor", "Please log in to continue"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Theme.BG);
        form.setBorder(new EmptyBorder(24, 30, 10, 30));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 6, 8, 6);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0; c.gridy = 0;
        form.add(Theme.label("User ID"), c);
        c.gridx = 1;
        idField.setFont(Theme.BODY);
        form.add(idField, c);
        c.gridx = 0; c.gridy = 1;
        form.add(Theme.label("Password"), c);
        c.gridx = 1;
        passField.setFont(Theme.BODY);
        form.add(passField, c);
        add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        buttons.setBackground(Theme.BG);
        buttons.setBorder(new EmptyBorder(0, 0, 18, 0));
        javax.swing.JButton login = Theme.button("Login", Theme.PRIMARY);
        javax.swing.JButton register = Theme.button("Register as Student", Theme.ACCENT);
        login.addActionListener(e -> doLogin());
        register.addActionListener(e -> doRegister());
        passField.addActionListener(e -> doLogin());
        buttons.add(login);
        buttons.add(register);
        add(buttons, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }

    private void doLogin() {
        try {
            User user = qm.login(idField.getText(), new String(passField.getPassword()));
            if (user.hasAdminRights()) {                       // polymorphic call
                new AdminFrame(qm, user).setVisible(true);
            } else {
                new StudentFrame(qm, user).setVisible(true);
            }
            dispose();
        } catch (InvalidLoginException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void doRegister() {
        JTextField id = new JTextField(14);
        JTextField name = new JTextField(14);
        JPasswordField pass = new JPasswordField(14);
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0; c.gridy = 0; p.add(Theme.label("User ID"), c);
        c.gridx = 1; p.add(id, c);
        c.gridx = 0; c.gridy = 1; p.add(Theme.label("Full name"), c);
        c.gridx = 1; p.add(name, c);
        c.gridx = 0; c.gridy = 2; p.add(Theme.label("Password"), c);
        c.gridx = 1; p.add(pass, c);

        int choice = JOptionPane.showConfirmDialog(this, p, "Register Student",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            qm.registerStudent(id.getText(), name.getText(), new String(pass.getPassword()));
            Theme.showInfo(this, "Registered. You can now log in.");
        } catch (InvalidInputException | DuplicateIdException | DataFileException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }
}
