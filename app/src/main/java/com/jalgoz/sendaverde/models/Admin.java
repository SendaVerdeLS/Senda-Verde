package com.jalgoz.sendaverde.models;

public class Admin {
    private String date;
    private String email;
    private String lastName;
    private int level;
    private String name;
    private String pass;
    private int phone;
    private String photo;
    private String role;
    private String UID;

    public Admin() {
    }

    public Admin(String date, String email, String lastName, int level, String name, String pass, int phone, String photo, String role, String UID) {
        this.date = date;
        this.email = email;
        this.lastName = lastName;
        this.level = level;
        this.name = name;
        this.pass = pass;
        this.phone = phone;
        this.photo = photo;
        this.role = role;
        this.UID = UID;
    }

    public String getUID() {
        return UID;
    }

    public void setUID(String UID) {
        this.UID = UID;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPass() {
        return pass;
    }

    public void setPass(String pass) {
        this.pass = pass;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public int getPhone() {
        return phone;
    }

    public void setPhone(int phone) {
        this.phone = phone;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public String getPhoto() {
        return photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }
}
