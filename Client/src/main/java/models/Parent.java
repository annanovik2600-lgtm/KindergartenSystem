package models;

import java.util.ArrayList;
import java.util.List;

public class Parent extends User {
    private List<Integer> childrenIds;

    public Parent(String fullName, String phone, String email, String login, String passwordHash, String role) {
        super(fullName, phone, email, login, passwordHash, role);
        this.childrenIds = new ArrayList<>();
    }

    @Override
    public String getInfo() {
        return "Родитель: " + fullName + ", детей: " + childrenIds.size();
    }
}