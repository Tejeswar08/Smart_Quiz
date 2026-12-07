package smartquiz;

/** AI feature (Track 1): explains incorrect answers. */
public class Tutor {

    public static String letter(int index) {
        return "" + (char) ('A' + index);
    }

    /** Builds the tutor message shown when a student answers wrongly. */
    public String explainIncorrect(Question q, int chosenIndex) {
        int correct = q.getCorrectIndex();
        return "Your answer: " + letter(chosenIndex) + ". " + q.getOption(chosenIndex) + "\n"
             + "Correct answer: " + letter(correct) + ". " + q.getOption(correct) + "\n"
             + "Why: " + q.getExplanation();
    }
}
