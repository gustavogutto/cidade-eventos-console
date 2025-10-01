package com.cidadeeventos.model;

public class User {
    private String name;
    private String email;
    private String city;
    private String phone;

    public User(String name, String email, String city, String phone) {
        this.name = name;
        this.email = email;
        this.city = city;
        this.phone = phone;
    }

    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getCity() { return city; }
    public String getPhone() { return phone; }

    @Override
    public String toString() {
        return name + " <" + email + "> (" + city + (phone==null||phone.isBlank()?"":", tel: "+phone) + ")";
    }
}
