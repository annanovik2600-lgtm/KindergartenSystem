package models;

public class Admin extends Employee {
    private String accessLevel;

    public Admin(String fullName, String phone, String email, String login, String passwordHash, String role, String position, double salary, String accessLevel) {
        super(fullName, phone, email, login, passwordHash, role, position, salary);
        this.accessLevel = accessLevel;
    }

    @Override
    public String getInfo() {
        return "Администратор: " + fullName + " (уровень доступа: " + accessLevel + ")";
    }

}