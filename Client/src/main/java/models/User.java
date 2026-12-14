package models;

import java.io.Serializable;

public class User extends Person implements Serializable {
    protected String login;
    protected String passwordHash;
    protected String role;

    public User(String fullName, String phone, String email, String login, String passwordHash, String role) {
        super(fullName, phone, email);
        this.login = login;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    @Override
    public String getInfo() {
        return "Пользователь: " + fullName + " (" + role + ")";
    }
}