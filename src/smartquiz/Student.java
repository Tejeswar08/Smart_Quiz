package smartquiz;

/** A student: takes quizzes and views their own history. */
public class Student extends User {

    public Student(String id, String name, String password) {
        super(id, name, password);
    }

    @Override
    public String getRole() { return "Student"; }

    @Override
    public String[] getMenuOptions() {
        return new String[] { "Take Quiz", "View My History", "Logout" };
    }

    @Override
    public boolean hasAdminRights() { return false; }

    @Override
    public String toFileString() { return "STU" + FileManager.SEP + baseFields(); }
}
