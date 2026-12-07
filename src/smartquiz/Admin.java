package smartquiz;

/** An admin (lecturer): manages questions and views all results. */
public class Admin extends User {

    public Admin(String id, String name, String password) {
        super(id, name, password);
    }

    @Override
    public String getRole() { return "Admin"; }

    @Override
    public String[] getMenuOptions() {
        return new String[] { "Add Question", "Edit Question", "Delete Question",
                              "View All Results", "Logout" };
    }

    @Override
    public boolean hasAdminRights() { return true; }

    @Override
    public String toFileString() { return "ADM" + FileManager.SEP + baseFields(); }
}
