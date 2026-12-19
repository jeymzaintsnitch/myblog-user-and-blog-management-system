package com.taguig.pup.service.impl;

import com.taguig.pup.dto.response.BlogResponse;
import com.taguig.pup.dto.response.TrashBlogResponse;
import com.taguig.pup.dto.response.TrashUserResponse;
import com.taguig.pup.dto.response.UserResponse;
import com.taguig.pup.dto.response.UserSummaryResponse;
import com.taguig.pup.exception.NotFoundException;
import com.taguig.pup.mapper.BlogMapper;
import com.taguig.pup.mapper.UserMapper;
import com.taguig.pup.model.TrashBlogRow;
import com.taguig.pup.service.BlogService;
import com.taguig.pup.service.TrashService;
import com.taguig.pup.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TrashServiceImpl implements TrashService {
    private final UserMapper userMapper;
    private final BlogMapper blogMapper;
    private final UserService userService;
    private final BlogService blogService;

    public TrashServiceImpl(final UserMapper userMapper,
                            final BlogMapper blogMapper,
                             final UserService userService,
                             final BlogService blogService) {
        this.userMapper = userMapper;
        this.blogMapper = blogMapper;
        this.userService = userService;
        this.blogService = blogService;
    }

    @Override
    public List<TrashUserResponse> findDeletedUsers() {
        return userMapper.findDeletedUsers()
                .stream()
                .map(user -> new TrashUserResponse(user.id(), user.name(), user.deletedAt()))
                .toList();
    }

    @Override
    public List<TrashBlogResponse> findDeletedBlogs() {
        return blogMapper.findDeletedBlogs()
                .stream()
                .map(this::toTrashBlogResponse)
                .toList();
    }

    @Override
    @Transactional
    public UserResponse restoreUser(final Long id) {
        if (userMapper.findDeletedById(id) == null || userMapper.restore(id) == 0) {
            throw new NotFoundException("Deleted user not found: " + id);
        }
        return userService.getUser(id);
    }

    @Override
    @Transactional
    public BlogResponse restoreBlog(final Long id) {
        if (blogMapper.findDeletedById(id) == null || blogMapper.restore(id) == 0) {
            throw new NotFoundException("Deleted blog not found: " + id);
        }
        return blogService.getBlog(id);
    }

    @Override
    @Transactional
    public void deleteUserPermanently(final Long id) {
        if (userMapper.findDeletedById(id) == null || userMapper.deletePermanently(id) == 0) {
            throw new NotFoundException("Deleted user not found: " + id);
        }
    }

    @Override
    @Transactional
    public void deleteBlogPermanently(final Long id) {
        if (blogMapper.findDeletedById(id) == null || blogMapper.deletePermanently(id) == 0) {
            throw new NotFoundException("Deleted blog not found: " + id);
        }
    }

    private TrashBlogResponse toTrashBlogResponse(final TrashBlogRow blog) {
        return new TrashBlogResponse(
                blog.id(),
                blog.title(),
                new UserSummaryResponse(blog.userId(), blog.authorName()),
                blog.deletedAt());
    }

}
