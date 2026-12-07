package smartquiz;

/** A multiple-choice question with exactly 4 options and 1 correct answer. */
public class Question {
    private String id;
    private String topic;
    private String text;
    private String[] options = new String[4];
    private int correctIndex;      // 0 = A, 1 = B, 2 = C, 3 = D
    private String explanation;

    public Question(String id, String topic, String text, String[] options,
                    int correctIndex, String explanation) {
        this.id = id;
        this.topic = topic;
        this.text = text;
        for (int i = 0; i < 4; i++) {
            this.options[i] = options[i];
        }
        this.correctIndex = correctIndex;
        this.explanation = explanation;
    }

    public String getId() { return id; }
    public String getTopic() { return topic; }
    public String getText() { return text; }
    public String getOption(int i) { return options[i]; }
    public int getCorrectIndex() { return correctIndex; }
    public String getExplanation() { return explanation; }

    public String toFileString() {
        String s = FileManager.SEP;
        return id + s + topic + s + text + s + options[0] + s + options[1] + s
                + options[2] + s + options[3] + s + correctIndex + s + explanation;
    }
}
