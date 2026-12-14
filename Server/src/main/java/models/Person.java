package models;

import java.io.Serializable;

public abstract class Person implements Serializable {
    protected String fullName;
    protected String phone;
    protected String email;

    public Person(String fullName, String phone, String email) {
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
    }

    public abstract String getInfo();

}