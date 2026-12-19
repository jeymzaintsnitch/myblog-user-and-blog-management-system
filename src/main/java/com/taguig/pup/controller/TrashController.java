package com.taguig.pup.controller;

import com.taguig.pup.dto.response.BlogResponse;
import com.taguig.pup.dto.response.TrashBlogResponse;
import com.taguig.pup.dto.response.TrashUserResponse;
import com.taguig.pup.dto.response.UserResponse;
import com.taguig.pup.service.TrashService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/trash")
public class TrashController {
    private final TrashService trashService;

    public TrashController(final TrashService trashService) {
        this.trashService = trashService;
    }

    @GetMapping("/users")
    public List<TrashUserResponse> findDeletedUsers() {
        return trashService.findDeletedUsers();
    }

    @GetMapping("/blogs")
    public List<TrashBlogResponse> findDeletedBlogs() {
        return trashService.findDeletedBlogs();
    }

    @PostMapping("/users/{id}/restore")
    public UserResponse restoreUser(@PathVariable final Long id) {
        return trashService.restoreUser(id);
    }

    @PostMapping("/blogs/{id}/restore")
    public BlogResponse restoreBlog(@PathVariable final Long id) {
        return trashService.restoreBlog(id);
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUserPermanently(@PathVariable final Long id) {
        trashService.deleteUserPermanently(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/blogs/{id}")
    public ResponseEntity<Void> deleteBlogPermanently(@PathVariable final Long id) {
        trashService.deleteBlogPermanently(id);
        return ResponseEntity.noContent().build();
    }
}
