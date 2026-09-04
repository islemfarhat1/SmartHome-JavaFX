package modele.utilisateurs;

import java.io.Serializable;

public class UtilisateurAuth implements Serializable {
    private static final long serialVersionUID = 1L;

    private String username;
    private String password;
    private String role;
    private String email;

    public UtilisateurAuth(String username, String password, String role, String email) {
        this.username = username;
        this.password = password;
        this.role = role.toUpperCase();
        this.email = email;
    }

    // Getters et setters
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getRole() { return role; }
    public String getEmail() { return email; }

    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    public void setRole(String role) { this.role = role.toUpperCase(); }
    public void setEmail(String email) { this.email = email; }

    @Override
    public String toString() {
        return username + " (" + role + ")";
    }


    
}