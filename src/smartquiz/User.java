package smartquiz;

/** Abstract parent of all users. Subclasses override the abstract methods. */
public abstract class User {
    private String id;
    private String name;
    private String password;

    public User(String id, String name, String password) {
        this.id = id;
        this.name = name;
        this.password = password;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getPassword() { return password; }

    public boolean checkPassword(String input) {
        return password.equals(input);
    }

    // ---- Overridden by Student and Admin (polymorphism) ----
    public abstract String getRole();
    public abstract String[] getMenuOptions();
    public abstract boolean hasAdminRights();
    public abstract String toFileString();

    protected String baseFields() {
        return id + FileManager.SEP + name + FileManager.SEP + password;
    }
}
