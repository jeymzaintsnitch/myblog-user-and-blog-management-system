package com.taguig.pup.controller;

import com.taguig.pup.dto.common.PageResponse;
import com.taguig.pup.dto.request.UserRequest;
import com.taguig.pup.dto.response.UserResponse;
import com.taguig.pup.service.UserService;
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

@Validated
@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    public UserController(final UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public PageResponse<UserResponse> findUsers(
            @RequestParam(required = false) final String q,
            @RequestParam(required = false, name = "status_id") final Long statusId,
            @RequestParam(defaultValue = "1") @Min(value = 1, message = "Page must start at 1") final int page) {
        return userService.findUsers(q, statusId, page);
    }

    @GetMapping("/{id}")
    public UserResponse getUser(@PathVariable final Long id) {
        return userService.getUser(id);
    }

    @PostMapping
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody final UserRequest request) {
        return ResponseEntity.status(201).body(userService.createUser(request));
    }

    @PutMapping("/{id}")
    public UserResponse updateUser(@PathVariable final Long id,
                                   @Valid @RequestBody final UserRequest request) {
        return userService.updateUser(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable final Long id) {
        userService.softDeleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
