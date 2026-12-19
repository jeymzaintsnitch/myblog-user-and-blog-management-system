package com.taguig.pup.service.impl;

import com.taguig.pup.dto.request.CommentRequest;
import com.taguig.pup.dto.response.CommentResponse;
import com.taguig.pup.dto.response.UserSummaryResponse;
import com.taguig.pup.exception.InvalidReferenceException;
import com.taguig.pup.exception.NotFoundException;
import com.taguig.pup.mapper.BlogMapper;
import com.taguig.pup.mapper.CommentMapper;
import com.taguig.pup.mapper.UserMapper;
import com.taguig.pup.model.CommentRow;
import com.taguig.pup.model.CommentWriteModel;
import com.taguig.pup.service.CommentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CommentServiceImpl implements CommentService {
    private final CommentMapper commentMapper;
    private final BlogMapper blogMapper;
    private final UserMapper userMapper;

    public CommentServiceImpl(final CommentMapper commentMapper,
                              final BlogMapper blogMapper,
                              final UserMapper userMapper) {
        this.commentMapper = commentMapper;
        this.blogMapper = blogMapper;
        this.userMapper = userMapper;
    }

    @Override
    public List<CommentResponse> findByBlogId(final Long blogId) {
        requireActiveBlog(blogId);
        return commentMapper.findByBlogId(blogId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public CommentResponse createComment(final Long blogId, final CommentRequest request) {
        requireActiveBlog(blogId);
        if (userMapper.findActiveById(request.userId()) == null) {
            throw new InvalidReferenceException("userId", "Active commenter not found: " + request.userId());
        }

        final CommentWriteModel comment = new CommentWriteModel(
                blogId,
                request.userId(),
                request.body().trim());
        commentMapper.insert(comment);
        final CommentRow saved = commentMapper.findById(comment.getId());
        return toResponse(saved);
    }

    @Override
    @Transactional
    public void deleteComment(final Long id) {
        if (commentMapper.findById(id) == null) {
            throw new NotFoundException("Comment not found: " + id);
        }
        if (commentMapper.deleteById(id) == 0) {
            throw new NotFoundException("Comment not found: " + id);
        }
    }

    private void requireActiveBlog(final Long blogId) {
        if (blogMapper.findActiveById(blogId) == null) {
            throw new NotFoundException("Blog not found: " + blogId);
        }
    }

    private CommentResponse toResponse(final CommentRow comment) {
        return new CommentResponse(
                comment.id(),
                comment.blogId(),
                new UserSummaryResponse(comment.userId(), comment.commenterName()),
                comment.body(),
                comment.createdAt());
    }
}
