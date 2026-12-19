package com.taguig.pup.model;

public class UserWriteModel {
    private Long id;
    private final String name;
    private final String email;
    private final Long statusId;

    public UserWriteModel(String name, String email, Long statusId) {
        this.name = name;
        this.email = email;
        this.statusId = statusId;
    }

    public Long getId() {
        return id;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public Long getStatusId() {
        return statusId;
    }
}
