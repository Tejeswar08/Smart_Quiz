package smartquiz;

/** One finished quiz attempt by a student. */
public class Result {
    private String studentId;
    private String topic;
    private int score;
    private int total;
    private String date;   // DD/MM/YYYY

    public Result(String studentId, String topic, int score, int total, String date) {
        this.studentId = studentId;
        this.topic = topic;
        this.score = score;
        this.total = total;
        this.date = date;
    }

    public String getStudentId() { return studentId; }
    public String getTopic() { return topic; }
    public int getScore() { return score; }
    public int getTotal() { return total; }
    public String getDate() { return date; }

    public String toFileString() {
        String s = FileManager.SEP;
        return studentId + s + topic + s + score + s + total + s + date;
    }
}
