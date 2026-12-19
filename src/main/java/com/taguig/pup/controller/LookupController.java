package com.taguig.pup.controller;

import com.taguig.pup.dto.response.CategoryResponse;
import com.taguig.pup.dto.response.StatusResponse;
import com.taguig.pup.dto.response.TagResponse;
import com.taguig.pup.dto.response.UserOptionResponse;
import com.taguig.pup.mapper.CategoryMapper;
import com.taguig.pup.mapper.StatusMapper;
import com.taguig.pup.mapper.TagMapper;
import com.taguig.pup.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class LookupController {
    private final UserService userService;
    private final StatusMapper statusMapper;
    private final CategoryMapper categoryMapper;
    private final TagMapper tagMapper;

    public LookupController(final UserService userService,
                            final StatusMapper statusMapper,
                            final CategoryMapper categoryMapper,
                            final TagMapper tagMapper) {
        this.userService = userService;
        this.statusMapper = statusMapper;
        this.categoryMapper = categoryMapper;
        this.tagMapper = tagMapper;
    }

    @GetMapping("/statuses")
    public List<StatusResponse> findStatuses() {
        return statusMapper.findAll()
                .stream()
                .map(status -> new StatusResponse(status.id(), status.name()))
                .toList();
    }

    @GetMapping("/categories")
    public List<CategoryResponse> findCategories() {
        return categoryMapper.findAll()
                .stream()
                .map(category -> new CategoryResponse(category.id(), category.name()))
                .toList();
    }

    @GetMapping("/tags")
    public List<TagResponse> findTags() {
        return tagMapper.findAll()
                .stream()
                .map(tag -> new TagResponse(tag.id(), tag.name()))
                .toList();
    }

    @GetMapping("/users/options")
    public List<UserOptionResponse> findUserOptions() {
        return userService.findActiveOptions();
    }
}
