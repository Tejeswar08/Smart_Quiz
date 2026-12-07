package smartquiz;

/**
 * Temporary test of the backend only (not the final program).
 * Delete or ignore it when the GUI is finished.
 */
public class BackendTest {
    public static void main(String[] args) {
        try {
            QuizManager qm = new QuizManager("data");

            // login (polymorphism: Student / Admin)
            User student = qm.login("S001", "pass123");
            User admin = qm.login("A001", "admin123");
            System.out.println("Logged in: " + student.getRole() + ", " + admin.getRole());

            // exception tests
            try { qm.login("S001", "wrong"); }
            catch (InvalidLoginException e) { System.out.println("Caught: " + e.getMessage()); }

            try { qm.getQuestionsByTopic("Physics"); }
            catch (EmptyQuizException e) { System.out.println("Caught: " + e.getMessage()); }

            try { qm.checkAnswer(qm.getAllQuestions()[0], -1); }
            catch (InvalidAnswerException e) { System.out.println("Caught: " + e.getMessage()); }

            try { qm.deleteQuestion(admin, "Q999"); }
            catch (QuestionNotFoundException e) { System.out.println("Caught: " + e.getMessage()); }

            try { qm.addQuestion(student, "Q100", "Java", "t", new String[]{"a","b","c","d"}, 0, "e"); }
            catch (AccessDeniedException e) { System.out.println("Caught: " + e.getMessage()); }

            String[] opts = { "a", "b", "c", "d" };
            try { qm.addQuestion(admin, "Q001", "Java", "dup", opts, 0, "e"); }
            catch (DuplicateIdException e) { System.out.println("Caught: " + e.getMessage()); }

            try { qm.addQuestion(admin, "Q100", "Java", "bad|text", opts, 0, "e"); }
            catch (InvalidInputException e) { System.out.println("Caught: " + e.getMessage()); }

            // quiz + AI feedback
            Question[] quiz = qm.getQuestionsByTopic("Java");
            int score = 0;
            for (int i = 0; i < quiz.length; i++) {
                int chosen = (i % 2 == 0) ? quiz[i].getCorrectIndex() : (quiz[i].getCorrectIndex() + 1) % 4;
                if (qm.checkAnswer(quiz[i], chosen)) score++;
                System.out.println("Q" + (i + 1) + " -> " + qm.getFeedback(quiz[i], chosen));
            }
            qm.saveResult(student, "Java", score, quiz.length);
            System.out.println("Score saved: " + score + "/" + quiz.length);

            // add + delete question
            qm.addQuestion(admin, "Q100", "Math", "2 + 2 = ?", new String[]{"3","4","5","6"}, 1, "Basic addition.");
            System.out.println("Topics: " + qm.getTopics().length + ", questions: " + qm.getAllQuestions().length);

            // restart: reload from files
            QuizManager reloaded = new QuizManager("data");
            System.out.println("After restart -> questions: " + reloaded.getAllQuestions().length
                    + ", history of S001: " + reloaded.getHistory("S001").length);
        } catch (Exception e) {
            System.out.println("Unexpected: " + e);
        }
    }
}
