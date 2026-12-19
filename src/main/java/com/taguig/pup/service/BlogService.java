package com.taguig.pup.service;

import com.taguig.pup.dto.common.PageResponse;
import com.taguig.pup.dto.request.BlogRequest;
import com.taguig.pup.dto.response.BlogListResponse;
import com.taguig.pup.dto.response.BlogResponse;

public interface BlogService {
    PageResponse<BlogListResponse> findBlogs(String query,
                                             Long authorId,
                                             Long categoryId,
                                             Long tagId,
                                             int page);

    BlogResponse getBlog(Long id);

    BlogResponse createBlog(BlogRequest request);

    BlogResponse updateBlog(Long id, BlogRequest request);

    void softDeleteBlog(Long id);
}
