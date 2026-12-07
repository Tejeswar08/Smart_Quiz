package smartquiz;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Loads and saves the three data text files using java.io only.
 * Objects are returned in plain arrays (no Collections).
 *
 * users.txt     TYPE|ID|Name|Password
 * questions.txt ID|Topic|Text|A|B|C|D|CorrectIndex|Explanation
 * results.txt   StudentID|Topic|Score|Total|Date
 */
public class FileManager {
    public static final String SEP = "|";
    public static final String SPLIT = "\\|";

    private String usersPath;
    private String questionsPath;
    private String resultsPath;

    public FileManager(String folder) {
        File dir = new File(folder);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        usersPath = new File(dir, "users.txt").getPath();
        questionsPath = new File(dir, "questions.txt").getPath();
        resultsPath = new File(dir, "results.txt").getPath();
    }

    // ---------------- helpers ----------------

    private int countLines(String path) throws DataFileException {
        File f = new File(path);
        if (!f.exists()) {
            return 0;
        }
        int n = 0;
        try (BufferedReader in = new BufferedReader(new FileReader(f))) {
            while (in.readLine() != null) {
                n++;
            }
        } catch (IOException e) {
            throw new DataFileException("Cannot read " + path + ": " + e.getMessage());
        }
        return n;
    }

    // ---------------- load ----------------

    public User[] loadUsers() throws DataFileException {
        int lines = countLines(usersPath);
        User[] temp = new User[lines];
        int count = 0;
        if (lines > 0) {
            try (BufferedReader in = new BufferedReader(new FileReader(usersPath))) {
                String line;
                while ((line = in.readLine()) != null) {
                    String[] p = line.split(SPLIT, -1);
                    if (p.length != 4) {
                        continue;                       // skip malformed line
                    }
                    if (p[0].equals("STU")) {
                        temp[count++] = new Student(p[1], p[2], p[3]);
                    } else if (p[0].equals("ADM")) {
                        temp[count++] = new Admin(p[1], p[2], p[3]);
                    }
                }
            } catch (IOException e) {
                throw new DataFileException("Cannot read users file: " + e.getMessage());
            }
        }
        User[] result = new User[count];
        for (int i = 0; i < count; i++) {
            result[i] = temp[i];
        }
        return result;
    }

    public Question[] loadQuestions() throws DataFileException {
        int lines = countLines(questionsPath);
        Question[] temp = new Question[lines];
        int count = 0;
        if (lines > 0) {
            try (BufferedReader in = new BufferedReader(new FileReader(questionsPath))) {
                String line;
                while ((line = in.readLine()) != null) {
                    String[] p = line.split(SPLIT, -1);
                    if (p.length != 9) {
                        continue;
                    }
                    try {
                        String[] opts = { p[3], p[4], p[5], p[6] };
                        int correct = Integer.parseInt(p[7]);
                        if (correct < 0 || correct > 3) {
                            continue;
                        }
                        temp[count++] = new Question(p[0], p[1], p[2], opts, correct, p[8]);
                    } catch (NumberFormatException e) {
                        // skip line with a bad number
                    }
                }
            } catch (IOException e) {
                throw new DataFileException("Cannot read questions file: " + e.getMessage());
            }
        }
        Question[] result = new Question[count];
        for (int i = 0; i < count; i++) {
            result[i] = temp[i];
        }
        return result;
    }

    public Result[] loadResults() throws DataFileException {
        int lines = countLines(resultsPath);
        Result[] temp = new Result[lines];
        int count = 0;
        if (lines > 0) {
            try (BufferedReader in = new BufferedReader(new FileReader(resultsPath))) {
                String line;
                while ((line = in.readLine()) != null) {
                    String[] p = line.split(SPLIT, -1);
                    if (p.length != 5) {
                        continue;
                    }
                    try {
                        temp[count++] = new Result(p[0], p[1], Integer.parseInt(p[2]),
                                                   Integer.parseInt(p[3]), p[4]);
                    } catch (NumberFormatException e) {
                        count--;                         // undo: bad number, skip line
                    }
                }
            } catch (IOException e) {
                throw new DataFileException("Cannot read results file: " + e.getMessage());
            }
        }
        Result[] result = new Result[count];
        for (int i = 0; i < count; i++) {
            result[i] = temp[i];
        }
        return result;
    }

    // ---------------- save ----------------

    public void saveUsers(User[] users, int count) throws DataFileException {
        try (PrintWriter out = new PrintWriter(new FileWriter(usersPath))) {
            for (int i = 0; i < count; i++) {
                out.println(users[i].toFileString());
            }
        } catch (IOException e) {
            throw new DataFileException("Cannot write users file: " + e.getMessage());
        }
    }

    public void saveQuestions(Question[] questions, int count) throws DataFileException {
        try (PrintWriter out = new PrintWriter(new FileWriter(questionsPath))) {
            for (int i = 0; i < count; i++) {
                out.println(questions[i].toFileString());
            }
        } catch (IOException e) {
            throw new DataFileException("Cannot write questions file: " + e.getMessage());
        }
    }

    public void saveResults(Result[] results, int count) throws DataFileException {
        try (PrintWriter out = new PrintWriter(new FileWriter(resultsPath))) {
            for (int i = 0; i < count; i++) {
                out.println(results[i].toFileString());
            }
        } catch (IOException e) {
            throw new DataFileException("Cannot write results file: " + e.getMessage());
        }
    }
}
