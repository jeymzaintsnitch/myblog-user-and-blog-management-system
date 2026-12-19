package com.taguig.pup.service;

import com.taguig.pup.dto.response.BlogResponse;
import com.taguig.pup.dto.response.TrashBlogResponse;
import com.taguig.pup.dto.response.TrashUserResponse;
import com.taguig.pup.dto.response.UserResponse;

import java.util.List;

public interface TrashService {
    List<TrashUserResponse> findDeletedUsers();

    List<TrashBlogResponse> findDeletedBlogs();

    UserResponse restoreUser(Long id);

    BlogResponse restoreBlog(Long id);

    void deleteUserPermanently(Long id);

    void deleteBlogPermanently(Long id);
}
