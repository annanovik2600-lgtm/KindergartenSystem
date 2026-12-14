package models;

public abstract class Employee extends User {
    protected String position;
    protected double salary;

    public Employee(String fullName, String phone, String email, String login, String passwordHash, String role, String position, double salary) {
        super(fullName, phone, email, login, passwordHash, role);
        this.position = position;
        this.salary = salary;
    }
}