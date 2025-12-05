public class User {
    private String username;
    private String fullName;
    private String email;
    private String role;
    private String password;

    public User(String username, String fullName, String email, String role, String password) {
        this.username = username;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.password = password;
    }

    // Getters
    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public String getPassword() { return password; }
}

