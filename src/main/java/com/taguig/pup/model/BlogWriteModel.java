package com.taguig.pup.model;

public class BlogWriteModel {
    private Long id;
    private final Long userId;
    private final Long categoryId;
    private final String title;
    private final String description;
    private final String body;

    public BlogWriteModel(Long userId, Long categoryId, String title, String description, String body) {
        this.userId = userId;
        this.categoryId = categoryId;
        this.title = title;
        this.description = description;
        this.body = body;
    }

    public Long getId() {
        return id;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getBody() {
        return body;
    }
}
