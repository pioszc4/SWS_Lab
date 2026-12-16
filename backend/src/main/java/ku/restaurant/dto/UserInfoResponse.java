package ku.restaurant.dto;

public class UserInfoResponse {
    private String username;

    // Lab 8 homework: expose the role so the frontend can show different menus
    private String role;

    public UserInfoResponse(String username, String role) {
        this.username = username;
        this.role = role;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
