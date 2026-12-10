package com.trainerlink.app.models;

public class Workout {

    private String id;
    private String name;
    private String notes;
    private String trainerId;
    private String clientId;
    private long createdAt;

    public Workout() {
    }

    public Workout(String id, String name, String notes, String trainerId, String clientId, long createdAt) {
        this.id = id;
        this.name = name;
        this.notes = notes;
        this.trainerId = trainerId;
        this.clientId = clientId;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getTrainerId() {
        return trainerId;
    }

    public void setTrainerId(String trainerId) {
        this.trainerId = trainerId;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}
