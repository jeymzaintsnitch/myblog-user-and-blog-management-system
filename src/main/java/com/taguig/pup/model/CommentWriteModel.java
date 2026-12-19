package com.taguig.pup.model;

public class CommentWriteModel {
    private Long id;
    private final Long blogId;
    private final Long userId;
    private final String body;

    public CommentWriteModel(Long blogId, Long userId, String body) {
        this.blogId = blogId;
        this.userId = userId;
        this.body = body;
    }

    public Long getId() {
        return id;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public Long getBlogId() {
        return blogId;
    }

    public Long getUserId() {
        return userId;
    }

    public String getBody() {
        return body;
    }
}
