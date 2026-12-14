package models;

public class Teacher extends Employee {
    private String groupName;

    public Teacher(String fullName, String phone, String email, String login, String passwordHash, String role, String position, double salary, String groupName, String qualification) {
        super(fullName, phone, email, login, passwordHash, role, position, salary);
        this.groupName = groupName;
    }

    @Override
    public String getInfo() {
        return "Воспитатель группы " + groupName + ": " + fullName;
    }

}