package smartquiz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;

/** Shared colours, fonts and small UI helpers (GUI only, no logic). */
public class Theme {
    public static final Color PRIMARY = new Color(52, 86, 139);
    public static final Color ACCENT = new Color(39, 134, 90);
    public static final Color DANGER = new Color(192, 57, 43);
    public static final Color NEUTRAL = new Color(110, 120, 135);
    public static final Color BG = new Color(245, 247, 250);
    public static final Color GOOD_BG = new Color(223, 245, 230);
    public static final Color BAD_BG = new Color(250, 224, 220);

    public static final Font TITLE = new Font("SansSerif", Font.BOLD, 22);
    public static final Font BODY = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font BOLD = new Font("SansSerif", Font.BOLD, 14);

    public static JButton button(String text, Color background) {
        JButton b = new JButton(text);
        b.setFont(BOLD);
        b.setBackground(background);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JPanel header(String title, String subtitle) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(PRIMARY);
        p.setBorder(new EmptyBorder(14, 20, 14, 20));
        JLabel t = new JLabel(title);
        t.setFont(TITLE);
        t.setForeground(Color.WHITE);
        p.add(t, BorderLayout.NORTH);
        if (subtitle != null) {
            JLabel s = new JLabel(subtitle);
            s.setFont(BODY);
            s.setForeground(new Color(214, 224, 240));
            p.add(s, BorderLayout.SOUTH);
        }
        return p;
    }

    public static JTextArea textArea(int rows) {
        JTextArea a = new JTextArea(rows, 30);
        a.setFont(BODY);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        return a;
    }

    public static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(BOLD);
        return l;
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }
}
