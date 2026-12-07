package smartquiz;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Backend core. Stores everything in plain arrays with separate counters
 * (no Collections) and enforces all business rules.
 * The GUI must call these methods for ALL processing.
 */
public class QuizManager {
    private static final int INITIAL_CAPACITY = 10;

    private User[] users;
    private int userCount;
    private Question[] questions;
    private int questionCount;
    private Result[] results;
    private int resultCount;

    private FileManager files;
    private Tutor tutor = new Tutor();

    /** Loads all data from the text files (restores state on restart). */
    public QuizManager(String dataFolder) throws DataFileException {
        files = new FileManager(dataFolder);
        users = files.loadUsers();
        userCount = users.length;
        questions = files.loadQuestions();
        questionCount = questions.length;
        results = files.loadResults();
        resultCount = results.length;

        boolean seeded = false;
        if (userCount == 0) {
            seedUsers();
            seeded = true;
        }
        if (questionCount == 0) {
            seedQuestions();
            seeded = true;
        }
        if (seeded) {
            saveAll();
        }
    }

    // ======================= array helpers =======================

    private void ensureUserCapacity() {
        if (userCount == users.length) {
            int newCap = (users.length == 0) ? INITIAL_CAPACITY : users.length * 2;
            User[] bigger = new User[newCap];
            for (int i = 0; i < userCount; i++) {
                bigger[i] = users[i];
            }
            users = bigger;
        }
    }

    private void ensureQuestionCapacity() {
        if (questionCount == questions.length) {
            int newCap = (questions.length == 0) ? INITIAL_CAPACITY : questions.length * 2;
            Question[] bigger = new Question[newCap];
            for (int i = 0; i < questionCount; i++) {
                bigger[i] = questions[i];
            }
            questions = bigger;
        }
    }

    private void ensureResultCapacity() {
        if (resultCount == results.length) {
            int newCap = (results.length == 0) ? INITIAL_CAPACITY : results.length * 2;
            Result[] bigger = new Result[newCap];
            for (int i = 0; i < resultCount; i++) {
                bigger[i] = results[i];
            }
            results = bigger;
        }
    }

    private int findUserIndex(String id) {
        for (int i = 0; i < userCount; i++) {
            if (users[i].getId().equals(id)) {
                return i;
            }
        }
        return -1;
    }

    private int findQuestionIndex(String id) {
        for (int i = 0; i < questionCount; i++) {
            if (questions[i].getId().equals(id)) {
                return i;
            }
        }
        return -1;
    }

    // ======================= validation =======================

    private void validateField(String label, String value) throws InvalidInputException {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidInputException(label + " cannot be empty.");
        }
        if (value.contains(FileManager.SEP) || value.contains("\n") || value.contains("\r")) {
            throw new InvalidInputException(label + " cannot contain '" + FileManager.SEP
                                            + "' or line breaks.");
        }
    }

    private void validateQuestionData(String id, String topic, String text, String[] options,
                                      int correctIndex, String explanation)
            throws InvalidInputException {
        validateField("Question ID", id);
        validateField("Topic", topic);
        validateField("Question text", text);
        if (options == null || options.length != 4) {
            throw new InvalidInputException("A question must have exactly 4 options.");
        }
        for (int i = 0; i < 4; i++) {
            validateField("Option " + Tutor.letter(i), options[i]);
        }
        if (correctIndex < 0 || correctIndex > 3) {
            throw new InvalidInputException("Correct answer must be one of A, B, C or D.");
        }
        validateField("Explanation", explanation);
    }

    private void requireAdmin(User actor) throws AccessDeniedException {
        if (actor == null || !actor.hasAdminRights()) {      // polymorphic call
            throw new AccessDeniedException("Only an Admin can do this.");
        }
    }

    // ======================= users =======================

    /** Returns a Student or Admin object (polymorphism). */
    public User login(String id, String password) throws InvalidLoginException {
        if (id == null || password == null || id.trim().isEmpty() || password.isEmpty()) {
            throw new InvalidLoginException("ID and password are required.");
        }
        int index = findUserIndex(id.trim());
        if (index < 0 || !users[index].checkPassword(password)) {
            throw new InvalidLoginException("Invalid ID or password.");
        }
        return users[index];
    }

    public void registerStudent(String id, String name, String password)
            throws InvalidInputException, DuplicateIdException, DataFileException {
        validateField("User ID", id);
        validateField("Name", name);
        validateField("Password", password);
        if (findUserIndex(id.trim()) >= 0) {
            throw new DuplicateIdException("User ID " + id.trim() + " already exists.");
        }
        ensureUserCapacity();
        users[userCount] = new Student(id.trim(), name.trim(), password);
        userCount++;
        files.saveUsers(users, userCount);
    }

    // ======================= questions (Admin only) =======================

    public void addQuestion(User actor, String id, String topic, String text, String[] options,
                            int correctIndex, String explanation)
            throws AccessDeniedException, InvalidInputException, DuplicateIdException,
                   DataFileException {
        requireAdmin(actor);
        validateQuestionData(id, topic, text, options, correctIndex, explanation);
        if (findQuestionIndex(id.trim()) >= 0) {
            throw new DuplicateIdException("Question ID " + id.trim() + " already exists.");
        }
        ensureQuestionCapacity();
        questions[questionCount] = new Question(id.trim(), topic.trim(), text.trim(), options,
                                                correctIndex, explanation.trim());
        questionCount++;
        files.saveQuestions(questions, questionCount);
    }

    public void editQuestion(User actor, String id, String topic, String text, String[] options,
                             int correctIndex, String explanation)
            throws AccessDeniedException, InvalidInputException, QuestionNotFoundException,
                   DataFileException {
        requireAdmin(actor);
        validateQuestionData(id, topic, text, options, correctIndex, explanation);
        int index = findQuestionIndex(id.trim());
        if (index < 0) {
            throw new QuestionNotFoundException("Question ID " + id.trim() + " not found.");
        }
        questions[index] = new Question(id.trim(), topic.trim(), text.trim(), options,
                                        correctIndex, explanation.trim());
        files.saveQuestions(questions, questionCount);
    }

    public void deleteQuestion(User actor, String id)
            throws AccessDeniedException, QuestionNotFoundException, DataFileException {
        requireAdmin(actor);
        int index = (id == null) ? -1 : findQuestionIndex(id.trim());
        if (index < 0) {
            throw new QuestionNotFoundException("Question ID " + id + " not found.");
        }
        for (int i = index; i < questionCount - 1; i++) {     // shift left
            questions[i] = questions[i + 1];
        }
        questions[questionCount - 1] = null;
        questionCount--;
        files.saveQuestions(questions, questionCount);
    }

    public Question[] getAllQuestions() {
        Question[] copy = new Question[questionCount];
        for (int i = 0; i < questionCount; i++) {
            copy[i] = questions[i];
        }
        return copy;
    }

    public String[] getTopics() {
        String[] temp = new String[questionCount];
        int count = 0;
        for (int i = 0; i < questionCount; i++) {
            boolean found = false;
            for (int j = 0; j < count; j++) {
                if (temp[j].equalsIgnoreCase(questions[i].getTopic())) {
                    found = true;
                }
            }
            if (!found) {
                temp[count++] = questions[i].getTopic();
            }
        }
        String[] topics = new String[count];
        for (int i = 0; i < count; i++) {
            topics[i] = temp[i];
        }
        return topics;
    }

    // ======================= quiz =======================

    public Question[] getQuestionsByTopic(String topic) throws EmptyQuizException {
        int count = 0;
        for (int i = 0; i < questionCount; i++) {
            if (questions[i].getTopic().equalsIgnoreCase(topic)) {
                count++;
            }
        }
        if (count == 0) {
            throw new EmptyQuizException("No questions available for topic: " + topic);
        }
        Question[] quiz = new Question[count];
        int k = 0;
        for (int i = 0; i < questionCount; i++) {
            if (questions[i].getTopic().equalsIgnoreCase(topic)) {
                quiz[k++] = questions[i];
            }
        }
        return quiz;
    }

    /** chosenIndex: 0-3 for A-D, or -1 if nothing selected. */
    public boolean checkAnswer(Question q, int chosenIndex) throws InvalidAnswerException {
        if (chosenIndex < 0 || chosenIndex > 3) {
            throw new InvalidAnswerException("Please select an answer (A, B, C or D).");
        }
        return chosenIndex == q.getCorrectIndex();
    }

    /** AI feature: tutor message for the GUI to show after each answer. */
    public String getFeedback(Question q, int chosenIndex) throws InvalidAnswerException {
        if (checkAnswer(q, chosenIndex)) {
            return "Correct! " + q.getExplanation();
        }
        return tutor.explainIncorrect(q, chosenIndex);
    }

    // ======================= results =======================

    public void saveResult(User student, String topic, int score, int total)
            throws InvalidInputException, DataFileException {
        if (student == null || student.hasAdminRights()) {
            throw new InvalidInputException("Only a student can have quiz results.");
        }
        if (total <= 0 || score < 0 || score > total) {
            throw new InvalidInputException("Invalid score.");
        }
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        ensureResultCapacity();
        results[resultCount] = new Result(student.getId(), topic, score, total, date);
        resultCount++;
        files.saveResults(results, resultCount);
    }

    public Result[] getHistory(String studentId) {
        int count = 0;
        for (int i = 0; i < resultCount; i++) {
            if (results[i].getStudentId().equals(studentId)) {
                count++;
            }
        }
        Result[] history = new Result[count];
        int k = 0;
        for (int i = 0; i < resultCount; i++) {
            if (results[i].getStudentId().equals(studentId)) {
                history[k++] = results[i];
            }
        }
        return history;
    }

    public Result[] getAllResults(User actor) throws AccessDeniedException {
        requireAdmin(actor);
        Result[] copy = new Result[resultCount];
        for (int i = 0; i < resultCount; i++) {
            copy[i] = results[i];
        }
        return copy;
    }

    // ======================= save / seed =======================

    public void saveAll() throws DataFileException {
        files.saveUsers(users, userCount);
        files.saveQuestions(questions, questionCount);
        files.saveResults(results, resultCount);
    }

    private void seedUsers() {
        ensureUserCapacity();
        users[userCount++] = new Admin("A001", "Lecturer", "admin123");
        ensureUserCapacity();
        users[userCount++] = new Student("S001", "Aisha", "pass123");
    }

    private void seedQuestions() {
        addSeed("Q001", "Java", "Which keyword creates a new object?",
                new String[] { "class", "int", "new", "void" }, 2,
                "The new keyword allocates memory and calls the constructor.");
        addSeed("Q002", "Java", "Which loop always runs its body at least once?",
                new String[] { "for", "while", "do-while", "foreach" }, 2,
                "A do-while checks its condition after running the body.");
        addSeed("Q003", "Java", "What is the index of the first element of an array?",
                new String[] { "1", "0", "-1", "Depends on the array" }, 1,
                "Java arrays are zero-indexed.");
        addSeed("Q004", "Java", "Which keyword is used to inherit from a class?",
                new String[] { "implements", "extends", "inherits", "super" }, 1,
                "A subclass uses extends to inherit from its parent class.");
        addSeed("Q005", "Java", "Which block always runs after try/catch?",
                new String[] { "finally", "throw", "static", "default" }, 0,
                "The finally block runs whether or not an exception occurred.");
    }

    private void addSeed(String id, String topic, String text, String[] options,
                         int correct, String explanation) {
        ensureQuestionCapacity();
        questions[questionCount++] = new Question(id, topic, text, options, correct, explanation);
    }
}
