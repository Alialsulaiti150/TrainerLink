package com.trainerlink.app.models;

public class User {

    private String uid;
    private String email;
    private String name;
    private String role;
    private String trainerCode;
    private String trainerId;

    public User() {
    }

    public User(String uid, String email, String name, String role, String trainerCode, String trainerId) {
        this.uid = uid;
        this.email = email;
        this.name = name;
        this.role = role;
        this.trainerCode = trainerCode;
        this.trainerId = trainerId;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getTrainerCode() {
        return trainerCode;
    }

    public void setTrainerCode(String trainerCode) {
        this.trainerCode = trainerCode;
    }

    public String getTrainerId() {
        return trainerId;
    }

    public void setTrainerId(String trainerId) {
        this.trainerId = trainerId;
    }
}
