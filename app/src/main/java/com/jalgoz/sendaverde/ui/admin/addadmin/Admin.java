package com.jalgoz.sendaverde.ui.admin.addadmin;

public class Admin {
    private String UID;
    private String email;
    private String pass;
    private String name;
    private String lastName;
    private int phone;
    private String date;
    private String role;
    private int level;
    private String image;

    public Admin() {
    }

    public Admin(String UID, String email, String pass, String name, String lastName,
                 int phone, String date, String role, int level, String image) {
        this.UID = UID;
        this.email = email;
        this.pass = pass;
        this.name = name;
        this.lastName = lastName;
        this.phone = phone;
        this.date = date;
        this.role = role;
        this.level = level;
        this.image = image;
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

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }
}
