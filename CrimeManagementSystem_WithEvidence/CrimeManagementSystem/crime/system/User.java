package crime.system;

import java.io.Serializable;

public class User implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String username;
    private String password;
    private String name;
    private String role;
    private String officerId;

    public User(String username, String password, String name, String role, String officerId) {
        this.username = username;
        this.password = password;
        this.name = name;
        this.role = role;
        this.officerId = officerId;
    }

    public boolean authenticate(String username, String password) {
        return this.username.equals(username) && this.password.equals(password);
    }

    // Convert to file format
    public String toFileString() {
        return username + "|" + password + "|" + name + "|" + role + "|" + officerId;
    }

    // Create from file format
    public static User fromFileString(String line) {
        String[] parts = line.split("\\|");
        if (parts.length == 5) {
            return new User(parts[0], parts[1], parts[2], parts[3], parts[4]);
        }
        return null;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getName() { return name; }
    public String getRole() { return role; }
    public String getOfficerId() { return officerId; }
}
