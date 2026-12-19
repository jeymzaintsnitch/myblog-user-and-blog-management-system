package com.taguig.pup.service;

import com.taguig.pup.dto.request.CommentRequest;
import com.taguig.pup.dto.response.CommentResponse;

import java.util.List;

public interface CommentService {
    List<CommentResponse> findByBlogId(Long blogId);

    CommentResponse createComment(Long blogId, CommentRequest request);

    void deleteComment(Long id);
}
