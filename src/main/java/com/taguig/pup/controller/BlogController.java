package com.taguig.pup.controller;

import com.taguig.pup.dto.common.PageResponse;
import com.taguig.pup.dto.request.BlogRequest;
import com.taguig.pup.dto.request.CommentRequest;
import com.taguig.pup.dto.response.BlogListResponse;
import com.taguig.pup.dto.response.BlogResponse;
import com.taguig.pup.dto.response.CommentResponse;
import com.taguig.pup.service.BlogService;
import com.taguig.pup.service.CommentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/blogs")
public class BlogController {
    private final BlogService blogService;
    private final CommentService commentService;

    public BlogController(final BlogService blogService, final CommentService commentService) {
        this.blogService = blogService;
        this.commentService = commentService;
    }

    @GetMapping
    public PageResponse<BlogListResponse> findBlogs(
            @RequestParam(required = false) final String q,
            @RequestParam(required = false, name = "author_id") final Long authorId,
            @RequestParam(required = false, name = "category_id") final Long categoryId,
            @RequestParam(required = false, name = "tag_id") final Long tagId,
            @RequestParam(defaultValue = "1") @Min(value = 1, message = "Page must start at 1") final int page) {
        return blogService.findBlogs(q, authorId, categoryId, tagId, page);
    }

    @GetMapping("/{id}")
    public BlogResponse getBlog(@PathVariable final Long id) {
        return blogService.getBlog(id);
    }

    @PostMapping
    public ResponseEntity<BlogResponse> createBlog(@Valid @RequestBody final BlogRequest request) {
        return ResponseEntity.status(201).body(blogService.createBlog(request));
    }

    @PutMapping("/{id}")
    public BlogResponse updateBlog(@PathVariable final Long id,
                                   @Valid @RequestBody final BlogRequest request) {
        return blogService.updateBlog(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBlog(@PathVariable final Long id) {
        blogService.softDeleteBlog(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/comments")
    public List<CommentResponse> findComments(@PathVariable final Long id) {
        return commentService.findByBlogId(id);
    }

    @PostMapping("/{id}/comments")
    public ResponseEntity<CommentResponse> createComment(@PathVariable final Long id,
                                                         @Valid @RequestBody final CommentRequest request) {
        return ResponseEntity.status(201).body(commentService.createComment(id, request));
    }
}
